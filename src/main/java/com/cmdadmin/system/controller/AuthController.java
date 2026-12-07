package com.cmdadmin.system.controller;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.config.JwtProperties;
import com.cmdadmin.common.constants.BusinessType;
import com.cmdadmin.common.response.Result;
import com.cmdadmin.common.utils.CaptchaUtils;
import com.cmdadmin.common.utils.IpLocationUtils;
import com.cmdadmin.common.utils.IpUtils;
import com.cmdadmin.common.utils.JwtUtils;
import com.cmdadmin.common.utils.RedisUtils;
import com.cmdadmin.common.utils.SecurityUtils;
import com.cmdadmin.system.entity.SysLoginLog;
import com.cmdadmin.system.entity.SysUser;
import com.cmdadmin.system.service.SysLoginLogService;
import com.cmdadmin.system.service.SysMenuService;
import com.cmdadmin.system.service.SysUserService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证控制器
 * 处理用户登录、登出、获取用户信息等功能
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;
    private final SysMenuService sysMenuService;
    private final SysLoginLogService sysLoginLogService;
    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;
    private final JwtProperties jwtProperties;

    /**
     * 验证码Redis前缀
     */
    private static final String CAPTCHA_KEY_PREFIX = "captcha:";

    /**
     * 验证码过期时间（5分钟）
     */
    private static final long CAPTCHA_EXPIRATION = 5;

    /**
     * 登录请求参数 Record
     */
    public record LoginRequest(
            String username,
            String password,
            String captcha,
            String captchaKey,
            Boolean rememberMe
    ) {}

    /**
     * 生成验证码
     *
     * @return 验证码图片和唯一标识
     */
    @GetMapping("/captcha")
    public Result<Map<String, String>> generateCaptcha() {
        // 生成唯一标识
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");

        // 生成算术验证码
        CaptchaUtils.CaptchaResult captchaResult = CaptchaUtils.generateMathCaptcha(uuid);

        // 将正确答案存入Redis，设置5分钟过期
        String redisKey = CAPTCHA_KEY_PREFIX + uuid;
        redisUtils.set(redisKey, captchaResult.getResult(), CAPTCHA_EXPIRATION, TimeUnit.MINUTES);

        // 构建返回数据
        Map<String, String> data = new HashMap<>();
        data.put("captchaKey", uuid);
        data.put("captchaImage", captchaResult.getCode());

        return Result.success(data);
    }

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求参数
     * @param request HTTP请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @OperLog(title = "认证管理", businessType = BusinessType.INSERT, businessTypeName = "登录", operatorType = "0")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request) {
        // 获取客户端IP
        String loginIp = IpUtils.getClientIp(request);
        // 获取浏览器信息
        String userAgent = request.getHeader("User-Agent");
        // 解析浏览器和操作系统信息（使用 JDK 21 Switch 表达式）
        String browser = parseBrowser(userAgent);
        String os = parseOs(userAgent);

        // 1. 验证验证码
        if (loginRequest.captchaKey() == null || loginRequest.captchaKey().isEmpty()) {
            return Result.error("验证码不能为空");
        }

        String captchaRedisKey = CAPTCHA_KEY_PREFIX + loginRequest.captchaKey();
        String correctCaptcha = (String) redisUtils.get(captchaRedisKey);

        if (correctCaptcha == null) {
            return Result.error("验证码已过期，请重新获取");
        }

        if (!correctCaptcha.equalsIgnoreCase(loginRequest.captcha())) {
            // 验证码错误，删除旧的验证码
            redisUtils.delete(captchaRedisKey);
            return Result.error("验证码错误");
        }

        // 验证码验证通过，删除验证码（防止重复使用）
        redisUtils.delete(captchaRedisKey);

        // 2. 验证用户名和密码
        SysUser user = sysUserService.getUserByUserName(loginRequest.username());
        if (user == null) {
            // 记录登录失败日志
            recordLoginLog(null, loginRequest.username(), loginIp, browser, os, "1", "用户名或密码错误");
            return Result.error("用户名或密码错误");
        }

        // 验证密码
        if (!sysUserService.verifyPassword(loginRequest.password(), user.getPassword())) {
            // 记录登录失败日志
            recordLoginLog(user.getId(), user.getUserName(), loginIp, browser, os, "1", "用户名或密码错误");
            return Result.error("用户名或密码错误");
        }

        // 获取用户完整信息（包括角色和菜单）
        SysUser userInfo = sysUserService.getUserInfo(user.getId());

        // 3. 生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUserName());

        // 根据是否记住密码设置不同的过期时间
        boolean rememberMe = loginRequest.rememberMe() != null && loginRequest.rememberMe();
        long expiration = rememberMe ? jwtProperties.refreshExpiration() : jwtProperties.expiration();

        // 生成JWT访问令牌
        String accessToken = jwtUtils.generateAccessToken(claims, user.getId());

        // 将访问令牌存入Redis
        String redisKey = jwtProperties.redisKeyPrefix() + user.getId();
        redisUtils.set(redisKey, accessToken, expiration, TimeUnit.MILLISECONDS);

        // 记录登录成功日志
        recordLoginLog(user.getId(), user.getUserName(), loginIp, browser, os, "0", "登录成功");

        // 构建返回数据
        Map<String, Object> data = new HashMap<>();
        data.put("accessToken", accessToken);
        data.put("userInfo", userInfo);
        data.put("rememberMe", rememberMe);

        return Result.success(data, "登录成功");
    }

    /**
     * 解析浏览器类型（JDK 21 Switch 表达式）
     */
    private String parseBrowser(String userAgent) {
        if (userAgent == null) return "未知";
        return switch (userAgent) {
            case String s when s.contains("Chrome") -> "Chrome";
            case String s when s.contains("Firefox") -> "Firefox";
            case String s when s.contains("Safari") -> "Safari";
            case String s when s.contains("Edge") -> "Edge";
            case String s when s.contains("IE") -> "IE";
            default -> "未知";
        };
    }

    /**
     * 解析操作系统类型（JDK 21 Switch 表达式）
     */
    private String parseOs(String userAgent) {
        if (userAgent == null) return "未知";
        return switch (userAgent) {
            case String s when s.contains("Windows") -> "Windows";
            case String s when s.contains("Macintosh") -> "MacOS";
            case String s when s.contains("Linux") -> "Linux";
            case String s when s.contains("Android") -> "Android";
            case String s when s.contains("iOS") -> "iOS";
            default -> "未知";
        };
    }

    /**
     * 记录登录日志
     */
    private void recordLoginLog(String userId, String userName, String loginIp,
                                String browser, String os, String status, String msg) {
        // 获取 IP 地址对应的地理位置
        String loginLocation = IpLocationUtils.getLocation(loginIp);
        SysLoginLog loginLog = SysLoginLog.builder()
                .userId(userId)
                .userName(userName)
                .loginIp(loginIp)
                .loginLocation(loginLocation)
                .browser(browser)
                .os(os)
                .status(status)
                .msg(msg)
                .build();
        sysLoginLogService.recordLoginLog(loginLog);
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @GetMapping("/info")
    @OperLog(title = "认证管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<SysUser> getUserInfo() {
        // 从SecurityContext获取当前用户ID
        String userId = SecurityUtils.getCurrentUserId();
        SysUser userInfo = sysUserService.getUserInfo(userId);
        if (userInfo == null) {
            return Result.error("用户不存在");
        }
        return Result.success(userInfo);
    }

    /**
     * 用户登出
     *
     * @return 登出结果
     */
    @PostMapping("/logout")
    @OperLog(title = "认证管理", businessType = BusinessType.UPDATE, businessTypeName = "登出", operatorType = "0")
    public Result<Void> logout(HttpServletRequest request) {
        // 从请求头中获取Authorization
        String authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            try {
                // 获取token中的用户ID
                String userId = jwtUtils.getSubjectFromToken(token);
                // 从Redis中删除token
                String redisKey = jwtProperties.redisKeyPrefix() + userId;
                redisUtils.delete(redisKey);
            } catch (Exception e) {
                // 忽略解析异常，继续执行登出
            }
        }
        return Result.success(null, "登出成功");
    }

    /**
     * 获取前端动态路由数据
     * 返回前端路由格式的菜单数据，用于动态路由生成
     *
     * @return 前端路由格式的菜单列表
     */
    @GetMapping("/routers")
    @OperLog(title = "认证管理", businessType = BusinessType.SELECT, businessTypeName = "查询", operatorType = "0")
    public Result<List<Map<String, Object>>> getRouters() {
        // 从SecurityContext获取当前用户ID
        String userId = SecurityUtils.getCurrentUserId();
        List<Map<String, Object>> routers = sysMenuService.getRoutersByUserId(userId);
        return Result.success(routers);
    }

}

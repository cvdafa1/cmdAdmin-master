package com.cmdadmin.common.exception;

import com.cmdadmin.common.response.Result;
import com.cmdadmin.common.utils.SecurityUtils;
import com.cmdadmin.system.entity.SysExceptionLog;
import com.cmdadmin.system.service.SysExceptionLogService;
import com.alibaba.fastjson2.JSON;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 处理系统中的各种异常，返回统一的响应格式，并记录异常日志
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@ControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler {

    private final SysExceptionLogService sysExceptionLogService;

    /**
     * 处理权限不足异常
     * 当用户没有权限访问资源时，返回401状态码
     *
     * @param e AccessDeniedException异常
     * @return 统一响应格式
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleAccessDeniedException(AccessDeniedException e) {
        log.warn("Access denied: {}", e.getMessage());
        recordExceptionLog(e);
        return Result.error(401, "没有权限访问该资源");
    }

    /**
     * 处理认证失败异常 - 用户名或密码错误
     */
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleBadCredentialsException(BadCredentialsException e) {
        log.warn("Authentication failed - bad credentials: {}", e.getMessage());
        return Result.error(401, "用户名或密码错误");
    }

    /**
     * 处理账户被锁定异常
     */
    @ExceptionHandler(LockedException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleLockedException(LockedException e) {
        log.warn("Authentication failed - account locked: {}", e.getMessage());
        return Result.error(401, "账户已被锁定，请联系管理员");
    }

    /**
     * 处理账户被禁用异常
     */
    @ExceptionHandler(DisabledException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<Void> handleDisabledException(DisabledException e) {
        log.warn("Authentication failed - account disabled: {}", e.getMessage());
        return Result.error(401, "账户已被禁用，请联系管理员");
    }

    /**
     * 处理参数校验异常 - @Valid注解校验失败
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("参数校验失败");
        log.warn("Validation failed: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理参数绑定异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("参数绑定失败");
        log.warn("Bind failed: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理约束校验异常 - @Validated注解校验失败
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                .findFirst()
                .orElse("参数校验失败");
        log.warn("Constraint violation: {}", message);
        return Result.error(400, message);
    }

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("Business exception: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("Illegal argument: {}", e.getMessage());
        return Result.error(400, e.getMessage());
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleNullPointerException(NullPointerException e) {
        log.error("Null pointer exception", e);
        recordExceptionLog(e);
        return Result.error(500, "服务器内部错误：空指针异常");
    }

    /**
     * 处理其他所有异常
     *
     * @param e 异常对象
     * @return 统一响应格式
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("Unexpected exception", e);
        recordExceptionLog(e);
        return Result.error(500, "服务器内部错误: " + e.getMessage());
    }

    /**
     * 记录异常日志
     *
     * @param e 异常对象
     */
    private void recordExceptionLog(Exception e) {
        try {
            // 获取HttpServletRequest对象
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();

                // 获取当前登录用户信息
                String userId = SecurityUtils.getCurrentUserId();
                String userName = SecurityUtils.getCurrentUserNickName();

                // 使用 Builder 创建异常日志对象
                SysExceptionLog exceptionLog = SysExceptionLog.builder()
                        .exceptionType(e.getClass().getName())
                        .exceptionMsg(e.getMessage())
                        .method(request.getMethod())
                        .requestUrl(request.getRequestURI())
                        .requestMethod(request.getMethod())
                        .operIp(request.getRemoteAddr())
                        .userAgent(request.getHeader("User-Agent"))
                        .operId(userId)
                        .operName(userName)
                        .requestParam(parseRequestParam(request))
                        .exceptionStack(getExceptionStack(e))
                        .build();

                // 记录异常日志
                sysExceptionLogService.recordExceptionLog(exceptionLog);
            }
        } catch (Exception ex) {
            // 异常日志记录失败时，不影响原有功能
            log.error("Failed to record exception log", ex);
        }
    }

    /**
     * 解析请求参数
     */
    private String parseRequestParam(HttpServletRequest request) {
        try {
            Map<String, String[]> parameterMap = request.getParameterMap();
            return (parameterMap != null && !parameterMap.isEmpty())
                    ? JSON.toJSONString(parameterMap)
                    : null;
        } catch (Exception ex) {
            return "参数解析失败";
        }
    }

    /**
     * 获取异常堆栈信息（使用 Stream API）
     */
    private String getExceptionStack(Exception e) {
        return Optional.ofNullable(e.getStackTrace())
                .map(trace -> Arrays.stream(trace)
                        .map(StackTraceElement::toString)
                        .collect(Collectors.joining("\n")))
                .orElse("堆栈信息获取失败");
    }
}

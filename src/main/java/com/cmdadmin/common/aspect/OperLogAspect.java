package com.cmdadmin.common.aspect;

import com.cmdadmin.common.annotation.OperLog;
import com.cmdadmin.common.utils.IpLocationUtils;
import com.cmdadmin.common.utils.IpUtils;
import com.cmdadmin.common.utils.SecurityUtils;
import com.cmdadmin.system.entity.SysOperLog;
import com.cmdadmin.system.service.SysOperLogService;
import com.alibaba.fastjson2.JSON;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 操作日志AOP切面
 * 用于拦截带有@OperLog注解的方法，记录操作日志
 *
 * @author cmdAdmin
 * @since 1.0.0
 */
@Aspect
@Component
public class OperLogAspect {

    @Autowired
    private SysOperLogService sysOperLogService;

    

    /**
     * 定义切点，拦截带有@OperLog注解的方法
     */
    @Pointcut("@annotation(com.cmdadmin.common.annotation.OperLog)")
    public void operLogPointCut() {
    }

    /**
     * 环绕通知，用于记录操作日志
     *
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("operLogPointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取开始时间
        long startTime = System.currentTimeMillis();
        
        // 获取HttpServletRequest对象
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        assert attributes != null;
        HttpServletRequest request = attributes.getRequest();
        
        // 获取操作日志注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog operLogAnnotation = method.getAnnotation(OperLog.class);
        
        // 创建操作日志对象
        SysOperLog operLog = new SysOperLog();
        operLog.setTitle(operLogAnnotation.title());
        operLog.setBusinessType(operLogAnnotation.businessType());
        operLog.setBusinessTypeName(operLogAnnotation.businessTypeName());
        operLog.setOperatorType(operLogAnnotation.operatorType());
        String clientIp = IpUtils.getClientIp(request);
        operLog.setOperUrl(request.getRequestURI());
        operLog.setRequestMethod(request.getMethod());
        operLog.setMethod(method.getDeclaringClass().getName() + "." + method.getName());
        operLog.setOperIp(clientIp);
        operLog.setOperLocation(IpLocationUtils.getLocation(clientIp));
        // 初始化状态为成功，防止try块前异常导致status为null
        operLog.setStatus("0");
        
        // 获取当前登录用户信息
        String userId = SecurityUtils.getCurrentUserId();
        String userName = SecurityUtils.getCurrentUserNickName();
        operLog.setOperId(userId);
        operLog.setOperName(userName);
        
        // 保存请求参数
                if (operLogAnnotation.isSaveRequestData()) {
                    try {
                        Map<String, Object> requestParams = new HashMap<>();
                        // 获取请求参数
                        String[] paramNames = signature.getParameterNames();
                        Object[] paramValues = joinPoint.getArgs();
                        for (int i = 0; i < paramNames.length; i++) {
                            // 排除HttpServletRequest对象
                            if (paramValues[i] != null && paramValues[i] instanceof HttpServletRequest) {
                                continue;
                            }
                            requestParams.put(paramNames[i], paramValues[i]);
                        }
                        operLog.setOperParam(JSON.toJSONString(requestParams));
                    } catch (Exception e) {
                        operLog.setOperParam("参数解析失败");
                    }
                }
        
        Object result = null;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            
            // 保存返回参数
            if (operLogAnnotation.isSaveResponseData()) {
                try {
                    operLog.setJsonResult(JSON.toJSONString(result));
                } catch (Exception e) {
                    operLog.setJsonResult("返回值解析失败");
                }
            }
            
            // 设置操作状态为成功
            operLog.setStatus("0");
        } catch (Exception e) {
            // 设置操作状态为失败
            operLog.setStatus("1");
            operLog.setErrorMsg(e.getMessage());
            // 重新抛出异常
            throw e;
        } finally {
            // 计算耗时
            long costTime = System.currentTimeMillis() - startTime;
            operLog.setCostTime(costTime);
            // 记录操作时间
            operLog.setOperTime(LocalDateTime.now());
            // 保存操作日志
            sysOperLogService.recordOperLog(operLog);
        }
        
        return result;
    }

}

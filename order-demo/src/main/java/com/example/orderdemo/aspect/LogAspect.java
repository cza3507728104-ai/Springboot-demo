package com.example.orderdemo.aspect;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
public class LogAspect {
    // 切入所有 Controller 方法，统一记录请求路径、参数和耗时。
    @Around("execution(* com.example.orderdemo.controller..*(..))")
    public Object log(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes == null ? null : attributes.getRequest();
        try {
            return joinPoint.proceed();
        } finally {
            // finally 确保接口成功或异常时都能记录耗时。
            String path = request == null ? "unknown" : request.getRequestURI();
            long cost = System.currentTimeMillis() - start;
            System.out.println("接口：" + path + "，参数：" + Arrays.toString(joinPoint.getArgs()) + "，耗时：" + cost + "ms");
        }
    }
}

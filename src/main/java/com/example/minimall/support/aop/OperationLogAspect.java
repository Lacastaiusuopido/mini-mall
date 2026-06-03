package com.example.minimall.support.aop;

import com.example.minimall.common.trace.TraceContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/**
 * 操作日志切面。记录耗时、TraceId 和异常信息，方便本地联调时知道请求走到哪里。
 */
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);


    @Around("@annotation(operationLog)")
    public Object logOperation(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            log.info("operation={} traceId={} costMs={} status=success",
                    operationLog.value(), MDC.get(TraceContext.TRACE_ID), System.currentTimeMillis() - start);
            return result;
        } catch (Throwable throwable) {
            log.warn("operation={} traceId={} costMs={} status=fail message={}",
                    operationLog.value(), MDC.get(TraceContext.TRACE_ID), System.currentTimeMillis() - start, throwable.getMessage());
            throw throwable;
        }
    }
}

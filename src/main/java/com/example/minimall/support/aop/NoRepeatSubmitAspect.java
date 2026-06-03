package com.example.minimall.support.aop;

import com.example.minimall.common.api.ErrorCode;
import com.example.minimall.common.exception.BusinessException;
import com.example.minimall.common.user.UserContext;
import com.example.minimall.infrastructure.lock.DistributedLock;
import com.example.minimall.infrastructure.lock.LockToken;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 防重复提交。实现比较轻量
 */
@Aspect
@Component
public class NoRepeatSubmitAspect {

    private final DistributedLock distributedLock;
    public NoRepeatSubmitAspect(DistributedLock distributedLock) {
        this.distributedLock = distributedLock;
    }

    @Around("@annotation(noRepeatSubmit)")
    public Object preventRepeatSubmit(ProceedingJoinPoint joinPoint, NoRepeatSubmit noRepeatSubmit) throws Throwable {
        Duration ttl = Duration.of(noRepeatSubmit.ttl(), noRepeatSubmit.unit());
        String key = "lock:no-repeat:" + UserContext.currentUserId() + ":" + joinPoint.getSignature().toShortString();
        LockToken token = distributedLock.tryLock(key, ttl)
                .orElseThrow(() -> new BusinessException(ErrorCode.LOCK_BUSY, "请求频繁，请稍后再试"));
        try {
            return joinPoint.proceed();
        } finally {
            distributedLock.unlock(token);
        }
    }
}

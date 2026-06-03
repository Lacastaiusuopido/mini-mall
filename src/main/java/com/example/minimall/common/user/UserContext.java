package com.example.minimall.common.user;

import com.example.minimall.common.api.ErrorCode;
import com.example.minimall.common.exception.BusinessException;

/**
 * 用户上下文。项目没有登录系统，所以用请求头里的用户 ID 模拟当前用户。
 */
public final class UserContext {

    public static final String USER_ID_HEADER = "X-User-Id";
    private static final ThreadLocal<Long> CURRENT_USER_ID = new ThreadLocal<>();

    private UserContext() {
    }

    public static void setCurrentUserId(Long userId) {
        CURRENT_USER_ID.set(userId);
    }

    public static Long currentUserId() {
        Long userId = CURRENT_USER_ID.get();
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少用户上下文，请传入 X-User-Id");
        }
        return userId;
    }

    public static void clear() {
        CURRENT_USER_ID.remove();
    }
}

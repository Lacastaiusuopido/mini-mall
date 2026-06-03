package com.example.minimall.support.interceptor;

import com.example.minimall.common.api.ErrorCode;
import com.example.minimall.common.exception.BusinessException;
import com.example.minimall.common.user.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 模拟登录拦截器。没做账号系统，所以用 X-User-Id 请求头先把用户上下文补上。
 */
@Component
public class LoginMockInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String userId = request.getHeader(UserContext.USER_ID_HEADER);
        if (!StringUtils.hasText(userId)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "请在请求头传入 X-User-Id");
        }
        UserContext.setCurrentUserId(Long.parseLong(userId));
        return true;
    }



    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}

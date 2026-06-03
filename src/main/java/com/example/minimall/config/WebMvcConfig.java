package com.example.minimall.config;

import com.example.minimall.support.interceptor.LoginMockInterceptor;
import com.example.minimall.support.interceptor.TraceIdInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * MVC 拦截器配置。这里把 TraceId 和模拟登录串进请求链路
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final TraceIdInterceptor traceIdInterceptor;
    private final LoginMockInterceptor loginMockInterceptor;

    public WebMvcConfig(TraceIdInterceptor traceIdInterceptor, LoginMockInterceptor loginMockInterceptor) {
        this.traceIdInterceptor = traceIdInterceptor;
        this.loginMockInterceptor = loginMockInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(traceIdInterceptor).addPathPatterns("/**");
        registry.addInterceptor(loginMockInterceptor).addPathPatterns("/api/orders/**");
    }
}

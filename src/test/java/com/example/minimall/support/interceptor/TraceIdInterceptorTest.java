package com.example.minimall.support.interceptor;

import com.example.minimall.common.trace.TraceContext;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TraceId 拦截器测试。确认请求头透传和自动生成两种情况都能工作。
 */
class TraceIdInterceptorTest {

    private final TraceIdInterceptor interceptor = new TraceIdInterceptor();

    @Test
    void usesIncomingTraceIdAndCleansContextAfterCompletion() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/products");
        request.addHeader(TraceContext.TRACE_ID_HEADER, "trace-from-client");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean continueChain = interceptor.preHandle(request, response, new Object());

        assertThat(continueChain).isTrue();
        assertThat(MDC.get(TraceContext.TRACE_ID)).isEqualTo("trace-from-client");
        assertThat(response.getHeader(TraceContext.TRACE_ID_HEADER)).isEqualTo("trace-from-client");

        interceptor.afterCompletion(request, response, new Object(), null);

        assertThat(MDC.get(TraceContext.TRACE_ID)).isNull();
    }

    @Test
    void generatesTraceIdWhenHeaderIsMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/products");
        MockHttpServletResponse response = new MockHttpServletResponse();

        interceptor.preHandle(request, response, new Object());

        assertThat(MDC.get(TraceContext.TRACE_ID)).isNotBlank();
        assertThat(response.getHeader(TraceContext.TRACE_ID_HEADER)).isEqualTo(MDC.get(TraceContext.TRACE_ID));

        interceptor.afterCompletion(request, response, new Object(), null);
    }
}

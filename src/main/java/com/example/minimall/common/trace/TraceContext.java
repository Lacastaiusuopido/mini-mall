package com.example.minimall.common.trace;

/**
 * 请求 TraceId 的小工具。用 ThreadLocal 存一份，让日志、切面和拦截器在同一次请求里对齐ID
 */
public final class TraceContext {

    public static final String TRACE_ID = "traceId";
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    private TraceContext() {
    }
}

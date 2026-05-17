package com.campusops.shared.tracing;

import java.util.UUID;

public final class TraceContext {

    public static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();

    private TraceContext() {
    }

    public static void setTraceId(String traceId) {
        TRACE_ID.set(traceId);
    }

    public static String getTraceId() {
        String traceId = TRACE_ID.get();
        return traceId == null ? "unavailable" : traceId;
    }

    public static String newTraceId() {
        return UUID.randomUUID().toString();
    }

    public static void clear() {
        TRACE_ID.remove();
    }
}

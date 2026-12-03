package com.iris.pca.model;

import java.time.LocalDateTime;

public class PerformanceMetric {
    private final String methodName;
    private final long durationNanos;
    private final long memoryDeltaBytes;
    private final boolean success;
    private final LocalDateTime timestamp;

    public PerformanceMetric(String methodName, long durationNanos, long memoryDeltaBytes, boolean success) {
        this.methodName = methodName;
        this.durationNanos = durationNanos;
        this.memoryDeltaBytes = memoryDeltaBytes;
        this.success = success;
        this.timestamp = LocalDateTime.now();
    }

    public String getMethodName() {
        return methodName;
    }

    public long getDurationNanos() {
        return durationNanos;
    }

    public double getDurationMillis() {
        return durationNanos / 1_000_000.0;
    }

    public long getMemoryDeltaBytes() {
        return memoryDeltaBytes;
    }

    public double getMemoryDeltaKb() {
        return memoryDeltaBytes / 1024.0;
    }

    public boolean isSuccess() {
        return success;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

package com.iris.pca.aspect;

import com.iris.pca.metrics.PerformanceMetricsCollector;
import com.iris.pca.model.PerformanceMetric;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)
public class PerformanceAspect {
    private static final Logger log = LoggerFactory.getLogger(PerformanceAspect.class);
    private final PerformanceMetricsCollector collector;

    public PerformanceAspect(PerformanceMetricsCollector collector) {
        this.collector = collector;
    }

    @Around("execution(* com.iris.pca.service..*(..))")
    public Object measureExecutionTimeAndMemory(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();

        Runtime runtime = Runtime.getRuntime();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        long startTime = System.nanoTime();
        boolean success = true;

        try {
            return joinPoint.proceed();
        } catch (Throwable ex) {
            success = false;
            throw ex;
        } finally {
            long durationNanos = System.nanoTime() - startTime;
            long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
            long memoryDelta = memoryAfter - memoryBefore;

            PerformanceMetric metric = new PerformanceMetric(methodName, durationNanos, memoryDelta, success);
            collector.record(metric);

            log.info("[AOP-PERF] {} -> Sure: {} ms ({} ns) | Bellek Degisimi: {} KB | Durum: {}",
                    methodName,
                    String.format("%.4f", metric.getDurationMillis()),
                    durationNanos,
                    String.format("%.2f", metric.getMemoryDeltaKb()),
                    success ? "BASARILI" : "HATA");
        }
    }
}

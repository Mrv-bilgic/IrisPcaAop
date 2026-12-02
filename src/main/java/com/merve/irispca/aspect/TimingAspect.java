package com.merve.irispca.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

// Metot çağrılarının süresini ve bellek kullanımını ölçer
@Aspect
@Component
@Order(3)
public class TimingAspect {

    private static final Logger log = LoggerFactory.getLogger(TimingAspect.class);
    private final PerformanceMetrics metrics;

    public TimingAspect(PerformanceMetrics metrics) {
        this.metrics = metrics;
    }

    @Around("com.merve.irispca.aspect.LoggingAspect.serviceMethods()")
    public Object measure(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().toShortString();
        Runtime rt = Runtime.getRuntime();
        long memBefore = rt.totalMemory() - rt.freeMemory();
        long start = System.nanoTime();
        boolean success = true;
        try {
            return pjp.proceed(); // asıl metot burada çalışır
        } catch (Throwable t) {
            success = false;
            throw t;
        } finally {
            long elapsed = System.nanoTime() - start;
            long memUsed = Math.max(0, (rt.totalMemory() - rt.freeMemory()) - memBefore);
            metrics.record(method, elapsed, memUsed, success);
            log.info("[SÜRE] {} -> {} ms", method, String.format("%.3f", elapsed / 1_000_000.0));
        }
    }
}
package com.merve.irispca.aspect;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

// Aspect'lerin topladığı performans ölçümlerini saklar ve raporlar
@Component
public class PerformanceMetrics {

    private static final Logger log = LoggerFactory.getLogger("PERFORMANCE");

    // Her metot için tutulan istatistikler
    static class MethodStats {
        int calls;
        int failures;
        long totalNanos;
        long minNanos = Long.MAX_VALUE;
        long maxNanos;
        long totalMemoryBytes;

        double avgMs() { return calls == 0 ? 0 : totalNanos / 1_000_000.0 / calls; }
    }

    private final Map<String, MethodStats> stats = new LinkedHashMap<>();

    public synchronized void record(String method, long nanos, long memoryBytes, boolean success) {
        MethodStats s = stats.computeIfAbsent(method, k -> new MethodStats());
        s.calls++;
        if (!success) s.failures++;
        s.totalNanos += nanos;
        s.minNanos = Math.min(s.minNanos, nanos);
        s.maxNanos = Math.max(s.maxNanos, nanos);
        s.totalMemoryBytes += memoryBytes;
    }

    public synchronized void printReport() {
        log.info("================ PERFORMANS RAPORU ================");
        log.info(String.format("%-38s %5s %5s %9s %9s %9s %10s",
                "Metot", "Çağrı", "Hata", "Ort(ms)", "Min(ms)", "Max(ms)", "Bellek(KB)"));
        for (Map.Entry<String, MethodStats> e : stats.entrySet()) {
            MethodStats s = e.getValue();
            log.info(String.format("%-38s %5d %5d %9.3f %9.3f %9.3f %10d",
                    e.getKey(), s.calls, s.failures, s.avgMs(),
                    s.minNanos / 1_000_000.0, s.maxNanos / 1_000_000.0,
                    s.totalMemoryBytes / 1024));
        }
        log.info("===================================================");
    }

    public synchronized void saveCsv(String path) {
        try (PrintWriter w = new PrintWriter(new FileWriter(path))) {
            w.println("method,calls,failures,avg_ms,min_ms,max_ms,memory_kb");
            for (Map.Entry<String, MethodStats> e : stats.entrySet()) {
                MethodStats s = e.getValue();
                w.printf(java.util.Locale.US, "%s,%d,%d,%.3f,%.3f,%.3f,%d%n",
                        e.getKey(), s.calls, s.failures, s.avgMs(),
                        s.minNanos / 1_000_000.0, s.maxNanos / 1_000_000.0,
                        s.totalMemoryBytes / 1024);
            }
            log.info("Performans raporu kaydedildi: {}", path);
        } catch (IOException ex) {
            log.error("Performans raporu yazılamadı: {}", ex.getMessage());
        }
    }
}
package com.iris.pca.metrics;

import com.iris.pca.model.PerformanceMetric;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class PerformanceMetricsCollector {
    private static final Logger log = LoggerFactory.getLogger(PerformanceMetricsCollector.class);
    private final List<PerformanceMetric> metrics = Collections.synchronizedList(new ArrayList<>());

    public void record(PerformanceMetric metric) {
        metrics.add(metric);
    }

    public List<PerformanceMetric> getMetrics() {
        return new ArrayList<>(metrics);
    }

    public void printAndSaveReport(String outputDir) {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

        sb.append("\n==========================================================================================\n");
        sb.append("                          AOP PERFORMANS METRIKLERI RAPORU                                \n");
        sb.append("==========================================================================================\n");
        sb.append(String.format("%-38s | %-10s | %-12s | %-12s | %-8s%n",
                "Metot Adi", "Zaman", "Sure (ms)", "Bellek (KB)", "Durum"));
        sb.append("------------------------------------------------------------------------------------------\n");

        double totalMs = 0.0;
        int successCount = 0;
        int failCount = 0;

        for (PerformanceMetric m : metrics) {
            totalMs += m.getDurationMillis();
            if (m.isSuccess()) {
                successCount++;
            } else {
                failCount++;
            }
            sb.append(String.format("%-38s | %-10s | %12.4f | %12.2f | %-8s%n",
                    m.getMethodName(),
                    m.getTimestamp().format(fmt),
                    m.getDurationMillis(),
                    m.getMemoryDeltaKb(),
                    m.isSuccess() ? "BASARILI" : "HATA"));
        }

        sb.append("------------------------------------------------------------------------------------------\n");
        sb.append(String.format("Toplam Cagri: %d | Basarili: %d | Hata Yakalanan: %d | Toplam Sure: %.4f ms%n",
                metrics.size(), successCount, failCount, totalMs));
        sb.append("==========================================================================================\n");

        String report = sb.toString();
        log.info(report);

        try {
            Path dirPath = Path.of(outputDir);
            Files.createDirectories(dirPath);
            Path reportFile = dirPath.resolve("performance_report.txt");
            Files.writeString(reportFile, report);
            log.info("Performans raporu dosyaya kaydedildi: {}", reportFile.toAbsolutePath());
        } catch (IOException e) {
            log.error("Performans raporu kaydedilirken hata olustu: {}", e.getMessage());
        }
    }
}

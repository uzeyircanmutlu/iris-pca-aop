package com.iris.pca.runner;

import com.iris.pca.metrics.PerformanceMetricsCollector;
import com.iris.pca.model.IrisSample;
import com.iris.pca.model.PcaResult;
import com.iris.pca.service.IrisDataService;
import com.iris.pca.service.PcaService;
import com.iris.pca.service.VisualizationService;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class IrisPcaPipelineRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(IrisPcaPipelineRunner.class);

    private final IrisDataService irisDataService;
    private final PcaService pcaService;
    private final VisualizationService visualizationService;
    private final PerformanceMetricsCollector metricsCollector;

    @Value("${iris.dataset.path}")
    private String datasetPath;

    @Value("${iris.output.dir}")
    private String outputDir;

    public IrisPcaPipelineRunner(IrisDataService irisDataService,
                                 PcaService pcaService,
                                 VisualizationService visualizationService,
                                 PerformanceMetricsCollector metricsCollector) {
        this.irisDataService = irisDataService;
        this.pcaService = pcaService;
        this.visualizationService = visualizationService;
        this.metricsCollector = metricsCollector;
    }

    @Override
    public void run(String... args) {
        log.info("=== IRIS PCA & AOP ANALIZ SURECI BASLATILDI ===");

        List<IrisSample> samples = irisDataService.loadDataset(datasetPath);
        irisDataService.describeDataset(samples);
        RealMatrix standardizedData = irisDataService.preprocessData(samples);

        RealMatrix covarianceMatrix = pcaService.computeCovarianceMatrix(standardizedData);
        EigenDecomposition eigen = pcaService.performEigenDecomposition(covarianceMatrix);
        PcaResult pcaResult = pcaService.projectData(standardizedData, eigen, samples, 2);

        log.info("Ilk 5 ornegin 2B PCA koordinatlari:");
        for (int i = 0; i < Math.min(5, pcaResult.getProjectedData().length); i++) {
            log.info(String.format("  Ornek %d (%-10s) -> PC1: %7.4f | PC2: %7.4f",
                    i + 1,
                    pcaResult.getSpeciesList().get(i),
                    pcaResult.getProjectedData()[i][0],
                    pcaResult.getProjectedData()[i][1]));
        }

        visualizationService.createScatterPlot(pcaResult, outputDir, true);
        visualizationService.createScreePlot(pcaResult, outputDir, true);

        log.info("=== AOP HATA YONETIMI VE DOGRULAMA TESTLERI BASLATILDI ===");
        try {
            pcaService.projectData(standardizedData, eigen, samples, 6);
        } catch (Exception ignored) {
            log.info("Test 1: Gecersiz bilesen sayisi hatasi AOP tarafindan yakalandi ve yonetildi.");
        }

        try {
            irisDataService.loadDataset("src/main/resources/data/mevcut_olmayan.csv");
        } catch (Exception ignored) {
            log.info("Test 2: Olmayan dosya yolu hatasi AOP tarafindan yakalandi ve yonetildi.");
        }

        metricsCollector.printAndSaveReport(outputDir);
        log.info("=== TUM ISLEMLER TAMAMLANDI ===");
    }
}

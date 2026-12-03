package com.iris.pca.service;

import com.iris.pca.annotation.ValidateData;
import com.iris.pca.exception.InvalidDataException;
import com.iris.pca.model.PcaResult;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.style.Styler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VisualizationService {
    private static final Logger log = LoggerFactory.getLogger(VisualizationService.class);

    @ValidateData(description = "PCA Scatter Plot olusturma")
    public void createScatterPlot(PcaResult pcaResult, String outputDir, boolean showWindow) {
        double[][] data = pcaResult.getProjectedData();
        List<String> speciesList = pcaResult.getSpeciesList();
        double pc1Var = pcaResult.getExplainedVarianceRatios()[0] * 100.0;
        double pc2Var = pcaResult.getExplainedVarianceRatios()[1] * 100.0;

        XYChart chart = new XYChartBuilder()
                .width(900)
                .height(650)
                .title("Iris Veri Seti - 2B PCA Projeksiyonu (PC1 vs PC2)")
                .xAxisTitle(String.format("PC1 (Aciklanan Varyans: %% %.2f)", pc1Var))
                .yAxisTitle(String.format("PC2 (Aciklanan Varyans: %% %.2f)", pc2Var))
                .build();

        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setChartTitleVisible(true);
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);
        chart.getStyler().setMarkerSize(8);

        Map<String, List<Double>> xBySpecies = new LinkedHashMap<>();
        Map<String, List<Double>> yBySpecies = new LinkedHashMap<>();

        for (int i = 0; i < data.length; i++) {
            String sp = speciesList.get(i);
            xBySpecies.computeIfAbsent(sp, k -> new ArrayList<>()).add(data[i][0]);
            yBySpecies.computeIfAbsent(sp, k -> new ArrayList<>()).add(data[i][1]);
        }

        for (String species : xBySpecies.keySet()) {
            chart.addSeries(species, xBySpecies.get(species), yBySpecies.get(species));
        }

        try {
            Files.createDirectories(Path.of(outputDir));
            String filePrefix = Path.of(outputDir, "iris_pca_scatter").toString();
            BitmapEncoder.saveBitmapWithDPI(chart, filePrefix, BitmapEncoder.BitmapFormat.PNG, 300);
            log.info("Scatter Plot kaydedildi: {}.png", filePrefix);
        } catch (IOException e) {
            throw new InvalidDataException("Scatter Plot kaydedilemedi: " + e.getMessage(), e);
        }

        if (showWindow) {
            new SwingWrapper<>(chart).displayChart();
        }
    }

    @ValidateData(description = "PCA Scree Plot olusturma")
    public void createScreePlot(PcaResult pcaResult, String outputDir, boolean showWindow) {
        double[] ratios = pcaResult.getExplainedVarianceRatios();
        List<String> labels = new ArrayList<>();
        List<Double> percentages = new ArrayList<>();

        for (int i = 0; i < ratios.length; i++) {
            labels.add("PC" + (i + 1));
            percentages.add(ratios[i] * 100.0);
        }

        CategoryChart chart = new CategoryChartBuilder()
                .width(800)
                .height(550)
                .title("PCA Aciklanan Varyans Oranlari (Scree Plot)")
                .xAxisTitle("Temel Bilesenler")
                .yAxisTitle("Aciklanan Varyans (%)")
                .build();

        chart.getStyler().setLegendVisible(false);
        chart.getStyler().setLabelsVisible(true);
        chart.addSeries("Varyans (%)", labels, percentages);

        try {
            Files.createDirectories(Path.of(outputDir));
            String filePrefix = Path.of(outputDir, "iris_pca_scree").toString();
            BitmapEncoder.saveBitmapWithDPI(chart, filePrefix, BitmapEncoder.BitmapFormat.PNG, 300);
            log.info("Scree Plot kaydedildi: {}.png", filePrefix);
        } catch (IOException e) {
            throw new InvalidDataException("Scree Plot kaydedilemedi: " + e.getMessage(), e);
        }

        if (showWindow) {
            new SwingWrapper<>(chart).displayChart();
        }
    }
}

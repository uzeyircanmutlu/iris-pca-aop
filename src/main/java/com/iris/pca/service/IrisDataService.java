package com.iris.pca.service;

import com.iris.pca.annotation.ValidateData;
import com.iris.pca.exception.InvalidDataException;
import com.iris.pca.model.IrisSample;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.descriptive.moment.Mean;
import org.apache.commons.math3.stat.descriptive.moment.StandardDeviation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class IrisDataService {
    private static final Logger log = LoggerFactory.getLogger(IrisDataService.class);
    private static final String[] FEATURE_NAMES = {
            "Sepal Length (cm)", "Sepal Width (cm)", "Petal Length (cm)", "Petal Width (cm)"
    };

    @ValidateData(description = "CSV dosya yolu kontrolu")
    public List<IrisSample> loadDataset(String filePath) {
        List<IrisSample> samples = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filePath))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 5) {
                    throw new InvalidDataException("Satir " + lineNumber + " eksik sutun iceriyor: " + line);
                }
                if (lineNumber == 1 && !isNumeric(parts[0])) {
                    continue;
                }
                double sl = Double.parseDouble(parts[0].trim());
                double sw = Double.parseDouble(parts[1].trim());
                double pl = Double.parseDouble(parts[2].trim());
                double pw = Double.parseDouble(parts[3].trim());
                String species = parts[4].trim();

                samples.add(new IrisSample(sl, sw, pl, pw, species));
            }
        } catch (IOException | NumberFormatException e) {
            throw new InvalidDataException("CSV okuma/ayristirma hatasi: " + e.getMessage(), e);
        }

        if (samples.isEmpty()) {
            throw new InvalidDataException("CSV dosyasinda islenecek veri bulunamadi.");
        }
        return samples;
    }

    @ValidateData(description = "Veri seti ozet analizi")
    public void describeDataset(List<IrisSample> samples) {
        Map<String, Integer> speciesCounts = new LinkedHashMap<>();
        for (IrisSample s : samples) {
            speciesCounts.merge(s.getSpecies(), 1, Integer::sum);
        }

        log.info("---------------- IRIS VERI SETI OZETI ----------------");
        log.info("Toplam Ornek Sayisi : {}", samples.size());
        log.info("Ozellik Sayisi      : 4 (Sepal Length, Sepal Width, Petal Length, Petal Width)");
        log.info("Sinif Dagilimi      : {}", speciesCounts);

        Mean meanCalc = new Mean();
        StandardDeviation stdCalc = new StandardDeviation();

        for (int col = 0; col < 4; col++) {
            double[] columnValues = new double[samples.size()];
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            for (int row = 0; row < samples.size(); row++) {
                double val = samples.get(row).toFeatureArray()[col];
                columnValues[row] = val;
                if (val < min) min = val;
                if (val > max) max = val;
            }
            log.info(String.format("  %-18s -> Min: %.2f | Max: %.2f | Ort: %.4f | StdSapma: %.4f",
                    FEATURE_NAMES[col], min, max, meanCalc.evaluate(columnValues), stdCalc.evaluate(columnValues)));
        }
        log.info("------------------------------------------------------");
    }

    @ValidateData(description = "Z-Score standardizasyon on isleme")
    public RealMatrix preprocessData(List<IrisSample> samples) {
        int rows = samples.size();
        int cols = 4;
        double[][] rawData = new double[rows][cols];

        for (int i = 0; i < rows; i++) {
            rawData[i] = samples.get(i).toFeatureArray();
        }

        double[][] standardized = new double[rows][cols];
        Mean meanCalc = new Mean();
        StandardDeviation stdCalc = new StandardDeviation();

        for (int c = 0; c < cols; c++) {
            double[] colValues = new double[rows];
            for (int r = 0; r < rows; r++) {
                colValues[r] = rawData[r][c];
            }
            double mean = meanCalc.evaluate(colValues);
            double std = stdCalc.evaluate(colValues);

            if (std == 0.0) {
                throw new InvalidDataException("Sutun " + c + " standart sapmasi 0; standardizasyon yapilamaz.");
            }

            for (int r = 0; r < rows; r++) {
                standardized[r][c] = (rawData[r][c] - mean) / std;
            }
        }

        log.info("On isleme tamamlandi: {}x{} matris Z-Score ile standardize edildi (Ortalama=0, StdSapma=1).", rows, cols);
        return new Array2DRowRealMatrix(standardized);
    }

    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}

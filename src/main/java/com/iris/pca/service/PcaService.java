package com.iris.pca.service;

import com.iris.pca.annotation.ValidateData;
import com.iris.pca.model.IrisSample;
import com.iris.pca.model.PcaResult;
import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

@Service
public class PcaService {
    private static final Logger log = LoggerFactory.getLogger(PcaService.class);

    @ValidateData(description = "Kovaryans matrisi hesaplama")
    public RealMatrix computeCovarianceMatrix(RealMatrix standardizedData) {
        Covariance covariance = new Covariance(standardizedData);
        RealMatrix covMatrix = covariance.getCovarianceMatrix();
        log.info("4x4 Kovaryans matrisi basariyla hesaplandi.");
        return covMatrix;
    }

    @ValidateData(description = "Ozdeger ve ozvektor ayristirmasi")
    public EigenDecomposition performEigenDecomposition(RealMatrix covarianceMatrix) {
        EigenDecomposition eigen = new EigenDecomposition(covarianceMatrix);
        log.info("Ozdeger (Eigenvalue) ve Ozvektor (Eigenvector) ayristirmasi tamamlandi.");
        return eigen;
    }

    @ValidateData(description = "PCA boyut indirgeme ve projeksiyon")
    public PcaResult projectData(RealMatrix standardizedData,
                                 EigenDecomposition eigen,
                                 List<IrisSample> samples,
                                 int numComponents) {
        double[] rawEigenvalues = eigen.getRealEigenvalues();
        int totalFeatures = rawEigenvalues.length;

        Integer[] indices = new Integer[totalFeatures];
        for (int i = 0; i < totalFeatures; i++) {
            indices[i] = i;
        }
        Arrays.sort(indices, Comparator.comparingDouble((Integer i) -> rawEigenvalues[i]).reversed());

        double[] sortedEigenvalues = new double[totalFeatures];
        double[][] sortedEigenvectors = new double[totalFeatures][totalFeatures];
        double totalVariance = 0.0;

        for (int i = 0; i < totalFeatures; i++) {
            int origIdx = indices[i];
            sortedEigenvalues[i] = rawEigenvalues[origIdx];
            sortedEigenvectors[i] = eigen.getEigenvector(origIdx).toArray();
            totalVariance += sortedEigenvalues[i];
        }

        double[] explainedVarianceRatios = new double[totalFeatures];
        for (int i = 0; i < totalFeatures; i++) {
            explainedVarianceRatios[i] = sortedEigenvalues[i] / totalVariance;
        }

        RealMatrix projectionMatrix = new Array2DRowRealMatrix(totalFeatures, numComponents);
        for (int col = 0; col < numComponents; col++) {
            projectionMatrix.setColumn(col, sortedEigenvectors[col]);
        }

        RealMatrix projectedMatrix = standardizedData.multiply(projectionMatrix);

        List<String> speciesList = samples.stream().map(IrisSample::getSpecies).toList();

        log.info("---------------- PCA ANALIZ SONUCLARI ----------------");
        double cumulative = 0.0;
        for (int i = 0; i < totalFeatures; i++) {
            cumulative += explainedVarianceRatios[i];
            log.info(String.format("  PC%d -> Ozdeger: %.4f | Aciklanan Varyans: %% %.2f | Kumulatif: %% %.2f",
                    i + 1, sortedEigenvalues[i], explainedVarianceRatios[i] * 100, cumulative * 100));
        }
        log.info("Veri 4 boyuttan {} boyuta basariyla indirgendi.", numComponents);
        log.info("------------------------------------------------------");

        return new PcaResult(
                projectedMatrix.getData(),
                sortedEigenvalues,
                explainedVarianceRatios,
                sortedEigenvectors,
                speciesList
        );
    }
}

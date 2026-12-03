package com.iris.pca.model;

import java.util.List;

public class PcaResult {
    private final double[][] projectedData;
    private final double[] eigenvalues;
    private final double[] explainedVarianceRatios;
    private final double[][] eigenvectors;
    private final List<String> speciesList;

    public PcaResult(double[][] projectedData,
                     double[] eigenvalues,
                     double[] explainedVarianceRatios,
                     double[][] eigenvectors,
                     List<String> speciesList) {
        this.projectedData = projectedData;
        this.eigenvalues = eigenvalues;
        this.explainedVarianceRatios = explainedVarianceRatios;
        this.eigenvectors = eigenvectors;
        this.speciesList = speciesList;
    }

    public double[][] getProjectedData() {
        return projectedData;
    }

    public double[] getEigenvalues() {
        return eigenvalues;
    }

    public double[] getExplainedVarianceRatios() {
        return explainedVarianceRatios;
    }

    public double[][] getEigenvectors() {
        return eigenvectors;
    }

    public List<String> getSpeciesList() {
        return speciesList;
    }
}

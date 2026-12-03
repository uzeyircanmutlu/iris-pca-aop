package com.iris.pca.model;

public class IrisSample {
    private final double sepalLength;
    private final double sepalWidth;
    private final double petalLength;
    private final double petalWidth;
    private final String species;

    public IrisSample(double sepalLength, double sepalWidth, double petalLength, double petalWidth, String species) {
        this.sepalLength = sepalLength;
        this.sepalWidth = sepalWidth;
        this.petalLength = petalLength;
        this.petalWidth = petalWidth;
        this.species = species;
    }

    public double getSepalLength() {
        return sepalLength;
    }

    public double getSepalWidth() {
        return sepalWidth;
    }

    public double getPetalLength() {
        return petalLength;
    }

    public double getPetalWidth() {
        return petalWidth;
    }

    public String getSpecies() {
        return species;
    }

    public double[] toFeatureArray() {
        return new double[]{sepalLength, sepalWidth, petalLength, petalWidth};
    }

    @Override
    public String toString() {
        return String.format("IrisSample{SL=%.2f, SW=%.2f, PL=%.2f, PW=%.2f, species='%s'}",
                sepalLength, sepalWidth, petalLength, petalWidth, species);
    }
}

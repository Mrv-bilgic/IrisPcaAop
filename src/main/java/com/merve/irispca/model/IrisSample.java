package com.merve.irispca.model;

// Veri setindeki tek bir çiçeği temsil eder
public record IrisSample(double sepalLength, double sepalWidth,
                         double petalLength, double petalWidth,
                         String species) {

    public static final String[] FEATURE_NAMES =
            {"sepal_length", "sepal_width", "petal_length", "petal_width"};

    public double[] features() {
        return new double[]{sepalLength, sepalWidth, petalLength, petalWidth};
    }
}
package com.merve.irispca.model;

// PCA sonucunu taşıyan nesne
public record PcaResult(double[] eigenvalues,
                        double[] explainedVarianceRatio,
                        double[][] components,
                        double[][] projectedData) {
}
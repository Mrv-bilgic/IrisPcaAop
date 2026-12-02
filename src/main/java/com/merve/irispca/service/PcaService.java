package com.merve.irispca.service;

import com.merve.irispca.annotation.ValidateData;
import com.merve.irispca.model.PcaResult;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;

// Temel Bileşenler Analizi (PCA)
@Service
public class PcaService {

    @ValidateData
    public PcaResult fit(double[][] standardizedData, int componentCount) {
        RealMatrix x = MatrixUtils.createRealMatrix(standardizedData);
        int n = x.getRowDimension();
        int m = x.getColumnDimension();

        // 1) Kovaryans matrisi: (X^T * X) / (n - 1)
        RealMatrix covariance = x.transpose().multiply(x).scalarMultiply(1.0 / (n - 1));

        // 2) Özdeğer ve özvektörler
        EigenDecomposition eigen = new EigenDecomposition(covariance);
        double[] values = eigen.getRealEigenvalues();

        // 3) Özdeğerleri büyükten küçüğe sırala
        Integer[] order = new Integer[m];
        for (int i = 0; i < m; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingDouble(i -> -values[i]));

        double total = Arrays.stream(values).sum();
        double[] sortedValues = new double[m];
        double[] ratios = new double[m];
        RealMatrix w = MatrixUtils.createRealMatrix(m, componentCount);

        for (int k = 0; k < m; k++) {
            sortedValues[k] = values[order[k]];
            ratios[k] = sortedValues[k] / total;
            if (k < componentCount) {
                w.setColumnVector(k, eigen.getEigenvector(order[k]));
            }
        }

        // 4) Veriyi yeni eksenlere izdüşür: X * W
        RealMatrix projected = x.multiply(w);

        return new PcaResult(sortedValues, ratios,
                w.transpose().getData(), projected.getData());
    }
}
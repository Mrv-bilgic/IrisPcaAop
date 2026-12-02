package com.merve.irispca.service;

import com.merve.irispca.annotation.ValidateData;
import com.merve.irispca.model.IrisSample;
import org.springframework.stereotype.Service;

import java.util.List;

// Veriyi matrise çevirir ve standartlaştırır (z-score)
@Service
public class DataPreprocessor {

    @ValidateData
    public double[][] toMatrix(List<IrisSample> samples) {
        double[][] matrix = new double[samples.size()][];
        for (int i = 0; i < samples.size(); i++) {
            matrix[i] = samples.get(i).features();
        }
        return matrix;
    }

    // Her sütun için: (değer - ortalama) / standart sapma
    @ValidateData
    public double[][] standardize(double[][] data) {
        int n = data.length;
        int m = data[0].length;
        double[][] result = new double[n][m];

        for (int j = 0; j < m; j++) {
            double mean = 0;
            for (double[] row : data) mean += row[j];
            mean /= n;

            double variance = 0;
            for (double[] row : data) variance += Math.pow(row[j] - mean, 2);
            double std = Math.sqrt(variance / (n - 1));

            for (int i = 0; i < n; i++) {
                result[i][j] = (data[i][j] - mean) / std;
            }
        }
        return result;
    }
}
package com.merve.irispca.service;

import com.merve.irispca.model.IrisSample;
import com.merve.irispca.model.PcaResult;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.internal.chartpart.Chart;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// PCA sonuçlarını PNG grafik olarak kaydeder
@Service
public class Visualizer {

    private static final String OUTPUT_DIR = "output";

    // PC1 - PC2 saçılım grafiği (türlere göre renkli)
    public String drawScatter(PcaResult result, List<IrisSample> samples) throws IOException {
        XYChart chart = new XYChartBuilder().width(800).height(600)
                .title("Iris Veri Seti - PCA (PC1 vs PC2)")
                .xAxisTitle("PC1").yAxisTitle("PC2").build();
        chart.getStyler().setDefaultSeriesRenderStyle(XYSeries.XYSeriesRenderStyle.Scatter);
        chart.getStyler().setMarkerSize(8);

        Map<String, List<Double>> xs = new LinkedHashMap<>();
        Map<String, List<Double>> ys = new LinkedHashMap<>();
        double[][] data = result.projectedData();
        for (int i = 0; i < samples.size(); i++) {
            String species = samples.get(i).species();
            xs.computeIfAbsent(species, k -> new ArrayList<>()).add(data[i][0]);
            ys.computeIfAbsent(species, k -> new ArrayList<>()).add(data[i][1]);
        }
        for (String species : xs.keySet()) {
            chart.addSeries(species, xs.get(species), ys.get(species));
        }
        return save(chart, "pca_scatter");
    }

    // Her bileşenin açıkladığı varyans oranı (%)
    public String drawExplainedVariance(PcaResult result) throws IOException {
        CategoryChart chart = new CategoryChartBuilder().width(800).height(600)
                .title("Bileşenlerin Açıkladığı Varyans")
                .xAxisTitle("Bileşen").yAxisTitle("Varyans (%)").build();

        List<String> names = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        double[] ratios = result.explainedVarianceRatio();
        for (int i = 0; i < ratios.length; i++) {
            names.add("PC" + (i + 1));
            values.add(ratios[i] * 100);
        }
        chart.addSeries("Açıklanan varyans", names, values);
        return save(chart, "explained_variance");
    }

    private String save(Chart<?, ?> chart, String name) throws IOException {
        new File(OUTPUT_DIR).mkdirs();
        String path = OUTPUT_DIR + "/" + name;
        BitmapEncoder.saveBitmap(chart, path, BitmapEncoder.BitmapFormat.PNG);
        return path + ".png";
    }
}
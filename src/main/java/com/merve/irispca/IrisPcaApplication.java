package com.merve.irispca;

import com.merve.irispca.aspect.PerformanceMetrics;
import com.merve.irispca.model.IrisSample;
import com.merve.irispca.model.PcaResult;
import com.merve.irispca.service.DataPreprocessor;
import com.merve.irispca.service.DatasetDescriber;
import com.merve.irispca.service.DatasetLoader;
import com.merve.irispca.service.PcaService;
import com.merve.irispca.service.Visualizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

@SpringBootApplication
public class IrisPcaApplication implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(IrisPcaApplication.class);

    private final DatasetLoader loader;
    private final DatasetDescriber describer;
    private final DataPreprocessor preprocessor;
    private final PcaService pcaService;
    private final Visualizer visualizer;
    private final PerformanceMetrics metrics;

    // Spring nesneleri yapıcı metot ile verir (Dependency Injection)
    public IrisPcaApplication(DatasetLoader loader, DatasetDescriber describer,
                              DataPreprocessor preprocessor, PcaService pcaService,
                              Visualizer visualizer, PerformanceMetrics metrics) {
        this.loader = loader;
        this.describer = describer;
        this.preprocessor = preprocessor;
        this.pcaService = pcaService;
        this.visualizer = visualizer;
        this.metrics = metrics;
    }

    public static void main(String[] args) {
        SpringApplication.run(IrisPcaApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // 1) Veri setini yükle
        List<IrisSample> samples = loader.load("iris.csv");

        // 2) Veri setini tanıt
        describer.describe(samples);

        // 3) Ön işleme: matrise çevir ve standartlaştır
        double[][] raw = preprocessor.toMatrix(samples);
        double[][] standardized = preprocessor.standardize(raw);

        // 4) PCA uygula (4 boyut -> 2 boyut)
        PcaResult result = pcaService.fit(standardized, 2);
        printPcaResult(result);

        // 5) Görselleştir
        visualizer.drawScatter(result, samples);
        visualizer.drawExplainedVariance(result);

        // 6) Hata yönetimini göster: bilerek hatalı veri gönderiyoruz
        demonstrateErrors(standardized);

        // 7) Performans raporu
        metrics.printReport();
        metrics.saveCsv("output/performance_report.csv");
    }

    private void printPcaResult(PcaResult r) {
        log.info("------------- PCA SONUÇLARI -------------");
        double cumulative = 0;
        for (int i = 0; i < r.eigenvalues().length; i++) {
            cumulative += r.explainedVarianceRatio()[i];
            log.info(String.format("PC%d  özdeğer=%.4f  varyans=%%%.2f  kümülatif=%%%.2f",
                    i + 1, r.eigenvalues()[i], r.explainedVarianceRatio()[i] * 100, cumulative * 100));
        }
        for (int i = 0; i < r.components().length; i++) {
            StringBuilder sb = new StringBuilder("PC" + (i + 1) + " katsayıları: ");
            for (int j = 0; j < IrisSample.FEATURE_NAMES.length; j++) {
                sb.append(String.format("%s=%.3f  ", IrisSample.FEATURE_NAMES[j], r.components()[i][j]));
            }
            log.info(sb.toString());
        }
    }

    private void demonstrateErrors(double[][] data) {
        log.info("------------- HATA YÖNETİMİ TESTLERİ -------------");
        try {
            pcaService.fit(data, 7); // 4 sütun var, 7 bileşen istenemez
        } catch (IllegalArgumentException e) {
            log.warn("Test 1 yakalandı: {}", e.getMessage());
        }
        try {
            double[][] bad = {{1.0, 2.0}, {Double.NaN, 3.0}};
            preprocessor.standardize(bad); // NaN içeren veri
        } catch (IllegalArgumentException e) {
            log.warn("Test 2 yakalandı: {}", e.getMessage());
        }
        try {
            loader.load("olmayan_dosya.csv"); // olmayan dosya
        } catch (Exception e) {
            log.warn("Test 3 yakalandı: {}", e.getMessage());
        }
    }
}
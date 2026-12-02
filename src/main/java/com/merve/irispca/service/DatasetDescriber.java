package com.merve.irispca.service;

import com.merve.irispca.model.IrisSample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Veri setinin içeriğini özetler: örnek sayısı, türler, özellik istatistikleri
@Service
public class DatasetDescriber {

    private static final Logger log = LoggerFactory.getLogger(DatasetDescriber.class);

    public void describe(List<IrisSample> samples) {
        log.info("Toplam örnek sayısı: {}", samples.size());
        log.info("Özellik sayısı: {} {}", IrisSample.FEATURE_NAMES.length,
                String.join(", ", IrisSample.FEATURE_NAMES));

        Map<String, Integer> counts = new TreeMap<>();
        for (IrisSample s : samples) {
            counts.merge(s.species(), 1, Integer::sum);
        }
        log.info("Türlere göre dağılım: {}", counts);

        for (int j = 0; j < IrisSample.FEATURE_NAMES.length; j++) {
            double min = Double.MAX_VALUE, max = -Double.MAX_VALUE, sum = 0;
            for (IrisSample s : samples) {
                double v = s.features()[j];
                min = Math.min(min, v);
                max = Math.max(max, v);
                sum += v;
            }
            log.info(String.format("%-13s min=%.2f  max=%.2f  ortalama=%.2f (cm)",
                    IrisSample.FEATURE_NAMES[j], min, max, sum / samples.size()));
        }
    }
}
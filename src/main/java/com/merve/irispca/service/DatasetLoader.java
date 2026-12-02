package com.merve.irispca.service;

import com.merve.irispca.model.IrisSample;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// CSV dosyasını okuyup IrisSample listesine çevirir
@Service
public class DatasetLoader {

    public List<IrisSample> load(String fileName) throws IOException {
        InputStream input = getClass().getClassLoader().getResourceAsStream(fileName);
        if (input == null) {
            throw new IOException("Dosya bulunamadı: " + fileName);
        }

        List<IrisSample> samples = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            reader.readLine(); // başlık satırını atla
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] p = line.split(",");
                samples.add(new IrisSample(
                        Double.parseDouble(p[0]), Double.parseDouble(p[1]),
                        Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                        p[4].trim()));
            }
        }
        return samples;
    }
}
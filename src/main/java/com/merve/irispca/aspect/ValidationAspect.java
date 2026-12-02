package com.merve.irispca.aspect;

import com.merve.irispca.model.IrisSample;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

// Veri doğrulama: @ValidateData etiketli metotların parametrelerini kontrol eder
@Aspect
@Component
@Order(4)
public class ValidationAspect {

    private static final Logger log = LoggerFactory.getLogger(ValidationAspect.class);

    @Before("@annotation(com.merve.irispca.annotation.ValidateData)")
    public void validateArguments(JoinPoint jp) {
        String method = jp.getSignature().toShortString();
        Object[] args = jp.getArgs();
        int columns = -1;

        for (Object arg : args) {
            if (arg == null) {
                throw new IllegalArgumentException(method + ": parametre null olamaz");
            }
            if (arg instanceof List<?> list) {
                checkSamples(method, list);
            }
            if (arg instanceof double[][] matrix) {
                columns = checkMatrix(method, matrix);
            }
            if (arg instanceof Integer k) {
                if (k <= 0 || (columns > 0 && k > columns)) {
                    throw new IllegalArgumentException(method
                            + ": bileşen sayısı 1 ile " + columns + " arasında olmalı, gelen: " + k);
                }
            }
        }
        log.info("[DOĞRULAMA] başarılı: {}", method);
    }

    // Yüklenen veri setinin sonradan kontrolü
    @AfterReturning(pointcut = "execution(* com.merve.irispca.service.DatasetLoader.load(..))",
            returning = "result")
    public void validateLoadedData(List<IrisSample> result) {
        checkSamples("DatasetLoader.load", result);
        log.info("[DOĞRULAMA] yüklenen veri geçerli: {} örnek", result.size());
    }

    private void checkSamples(String method, List<?> list) {
        if (list.isEmpty()) {
            throw new IllegalArgumentException(method + ": veri listesi boş");
        }
        for (Object o : list) {
            if (o instanceof IrisSample s) {
                for (double v : s.features()) {
                    if (Double.isNaN(v) || v <= 0) {
                        throw new IllegalArgumentException(method + ": geçersiz ölçüm değeri " + v);
                    }
                }
                if (s.species() == null || s.species().isBlank()) {
                    throw new IllegalArgumentException(method + ": tür bilgisi eksik");
                }
            }
        }
    }

    private int checkMatrix(String method, double[][] matrix) {
        if (matrix.length < 2) {
            throw new IllegalArgumentException(method + ": en az 2 satır gerekli");
        }
        int cols = matrix[0].length;
        for (int i = 0; i < matrix.length; i++) {
            if (matrix[i].length != cols) {
                throw new IllegalArgumentException(method + ": satır " + i + " sütun sayısı farklı");
            }
            for (double v : matrix[i]) {
                if (Double.isNaN(v) || Double.isInfinite(v)) {
                    throw new IllegalArgumentException(method + ": satır " + i + " NaN/sonsuz değer içeriyor");
                }
            }
        }
        return cols;
    }
}
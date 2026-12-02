package com.merve.irispca.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

// Hata yönetimi: service katmanında fırlatılan tüm hataları yakalayıp loglar
@Aspect
@Component
@Order(1)
public class ExceptionHandlingAspect {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

    @AfterThrowing(pointcut = "com.merve.irispca.aspect.LoggingAspect.serviceMethods()",
            throwing = "ex")
    public void handle(JoinPoint jp, Throwable ex) {
        String method = jp.getSignature().toShortString();
        String type;
        if (ex instanceof NumberFormatException) {
            type = "SAYI DÖNÜŞÜM HATASI";
        } else if (ex instanceof IllegalArgumentException) {
            type = "VERİ DOĞRULAMA HATASI";
        } else if (ex instanceof IOException) {
            type = "DOSYA HATASI";
        } else {
            type = "BEKLENMEYEN HATA";
        }
        log.error("[HATA] {} | metot: {} | mesaj: {}", type, method, ex.getMessage());
    }
}
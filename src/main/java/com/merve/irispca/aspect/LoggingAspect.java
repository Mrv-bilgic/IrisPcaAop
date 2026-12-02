package com.merve.irispca.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;

// İşlem adımlarının loglanması: metoda girişi ve başarılı çıkışı kaydeder
@Aspect
@Component
@Order(2)
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // service paketindeki tüm public metotlar
    @Pointcut("execution(public * com.merve.irispca.service..*(..))")
    public void serviceMethods() {
    }

    @Before("serviceMethods()")
    public void logStart(JoinPoint jp) {
        log.info("[BAŞLADI] {} | parametreler: {}",
                jp.getSignature().toShortString(), describe(jp.getArgs()));
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logEnd(JoinPoint jp, Object result) {
        log.info("[BİTTİ] {} | sonuç: {}",
                jp.getSignature().toShortString(), describe(result));
    }

    // Büyük dizileri loga basmak yerine sadece boyutlarını yazar
    private String describe(Object o) {
        if (o == null) return "yok";
        if (o instanceof Object[] arr && !(o instanceof double[][])) {
            return Arrays.stream(arr).map(this::describe).toList().toString();
        }
        if (o instanceof double[][] m) return "matris[" + m.length + "x" + (m.length > 0 ? m[0].length : 0) + "]";
        if (o instanceof Collection<?> c) return "liste(" + c.size() + " eleman)";
        return o.getClass().isRecord() ? o.getClass().getSimpleName() : String.valueOf(o);
    }
}
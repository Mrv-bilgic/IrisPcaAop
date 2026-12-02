# Iris Veri Seti Üzerinde PCA ve AOP ile İzleme

Bu proje, makine öğrenmesinde sıklıkla kullanılan **Iris veri seti** üzerinde **Temel Bileşenler Analizi (PCA)** uygular ve tüm süreci **Aspect Oriented Programming (AOP)** yaklaşımıyla izler. Metot çağrılarının süresi ölçülür, veriler doğrulanır, işlem adımları loglanır, hatalar merkezi olarak yönetilir ve performans metrikleri raporlanır.

## Öğrenci Bilgileri

| Bilgi | Değer |
|---|---|
| Ad Soyad | Merve Bilgiç |
| Öğrenci No | 1250505009 |
| Bölüm | Kırklareli Üniversitesi Yazılım Mühendisliği |
| Ders | Nesneye Yönelik Programlama |

## Özellikler

- Iris veri setinin CSV dosyasından yüklenmesi ve ön işlenmesi (z-score standartlaştırma)
- Veri setinin içeriğinin özetlenmesi (örnek sayısı, türler, min/max/ortalama değerler)
- Kovaryans matrisi ve özdeğer ayrışımı ile PCA (4 boyut → 2 boyut)
- Sonuçların PNG grafik olarak görselleştirilmesi
- AOP ile zamanlama, veri doğrulama, loglama, hata yönetimi ve performans metrikleri
- Logların konsola ve üç ayrı dosyaya (genel, hata, performans) yazılması

## Kullanılan Teknolojiler

| Teknoloji | Kullanım Amacı |
|---|---|
| Java 17+ | Programlama dili |
| Maven | Bağımlılık ve proje yönetimi |
| Spring Boot 3.3 + Spring AOP (AspectJ) | Aspect tanımları ve bağımlılık enjeksiyonu |
| Apache Commons Math 3.6.1 | Matris işlemleri ve özdeğer ayrışımı |
| XChart 3.8.8 | Grafik çizimi |
| SLF4J + Logback | Loglama |

## Kurulum ve Çalıştırma

```bash
git clone https://github.com/Mrv-bilgic/IrisPcaAop.git
cd IrisPcaAop
mvn spring-boot:run
```

IntelliJ IDEA ile çalıştırmak için projeyi açın, Maven bağımlılıklarının yüklenmesini bekleyin ve `IrisPcaApplication` sınıfını çalıştırın.

Program çalıştıktan sonra şu dosyalar oluşur:

| Dosya | İçerik |
|---|---|
| `output/pca_scatter.png` | PC1–PC2 saçılım grafiği |
| `output/explained_variance.png` | Bileşenlerin açıkladığı varyans grafiği |
| `output/performance_report.csv` | Performans metrikleri tablosu |
| `logs/application.log` | Tüm loglar |
| `logs/errors.log` | Sadece uyarı ve hata logları |
| `logs/performance.log` | Süre ölçümleri ve performans raporu |

## Proje Yapısı

```
IrisPcaAop
├── pom.xml
└── src/main
    ├── java/com/merve/irispca
    │   ├── IrisPcaApplication.java      # Uygulamanın giriş noktası ve iş akışı
    │   ├── annotation
    │   │   └── ValidateData.java        # Doğrulama yapılacak metotları işaretleyen etiket
    │   ├── model
    │   │   ├── IrisSample.java          # Tek bir çiçek örneği
    │   │   └── PcaResult.java           # PCA sonuçları
    │   ├── service
    │   │   ├── DatasetLoader.java       # CSV dosyasını okur
    │   │   ├── DatasetDescriber.java    # Veri setini özetler
    │   │   ├── DataPreprocessor.java    # Matrise çevirir ve standartlaştırır
    │   │   ├── PcaService.java          # PCA hesaplamaları
    │   │   └── Visualizer.java          # Grafik çizimi
    │   └── aspect
    │       ├── LoggingAspect.java       # İşlem adımlarının loglanması
    │       ├── TimingAspect.java        # Metot sürelerinin ölçülmesi
    │       ├── ValidationAspect.java    # Veri doğrulama kontrolleri
    │       ├── ExceptionHandlingAspect.java  # Hata yönetimi
    │       └── PerformanceMetrics.java  # Performans metriklerinin toplanması
    └── resources
        ├── iris.csv                     # Iris veri seti
        ├── application.properties
        └── logback-spring.xml           # Log ayarları
```

## Iris Veri Seti

Veri seti, üç farklı iris türüne ait **150 çiçek örneğinden** oluşur. Her türden 50 örnek vardır. Her örnek için dört ölçüm (cm) bulunur:

| Özellik | Açıklama | Min | Max | Ortalama |
|---|---|---|---|---|
| sepal_length | Çanak yaprak uzunluğu | 4.30 | 7.90 | 5.84 |
| sepal_width | Çanak yaprak genişliği | 2.00 | 4.40 | 3.06 |
| petal_length | Taç yaprak uzunluğu | 1.00 | 6.90 | 3.76 |
| petal_width | Taç yaprak genişliği | 0.10 | 2.50 | 1.20 |

Türler: *Iris-setosa*, *Iris-versicolor*, *Iris-virginica*

## PCA (Temel Bileşenler Analizi)

PCA, çok boyutlu veriyi bilgi kaybını en aza indirerek daha az boyutla ifade eden bir boyut indirgeme yöntemidir. Projede şu adımlar uygulanır:

1. **Standartlaştırma:** Her özellik için `z = (x − ortalama) / standart sapma` hesaplanır. Böylece farklı ölçekteki özellikler eşit ağırlık kazanır.
2. **Kovaryans matrisi:** `C = (Xᵀ · X) / (n − 1)` ile 4×4 kovaryans matrisi oluşturulur.
3. **Özdeğer ayrışımı:** Kovaryans matrisinin özdeğerleri ve özvektörleri hesaplanır.
4. **Sıralama:** Özdeğerler büyükten küçüğe sıralanır. Her özdeğer, ilgili bileşenin taşıdığı varyans miktarını gösterir.
5. **İzdüşüm:** Veri, en büyük iki özdeğere ait özvektörlerin oluşturduğu yeni eksenlere izdüşürülür: `Y = X · W`

### Sonuçlar

| Bileşen | Özdeğer | Açıklanan Varyans | Kümülatif |
|---|---|---|---|
| PC1 | 2.9185 | %72.96 | %72.96 |
| PC2 | 0.9140 | %22.85 | %95.81 |
| PC3 | 0.1468 | %3.67 | %99.48 |
| PC4 | 0.0207 | %0.52 | %100.00 |

İlk iki bileşen toplam varyansın **%95.81**'ini açıklamaktadır. Dolayısıyla 4 boyutlu veri, çok az bilgi kaybıyla 2 boyutta gösterilebilir. Bu sonuçlar, Python scikit-learn kütüphanesinin PCA sonuçlarıyla birebir aynıdır.

![PCA saçılım grafiği](output/pca_scatter.png)

![Açıklanan varyans grafiği](output/explained_variance.png)

Saçılım grafiğinde *Iris-setosa* türünün diğer iki türden belirgin şekilde ayrıldığı, *versicolor* ve *virginica* türlerinin ise birbirine yakın olduğu görülmektedir.

## AOP (Aspect Oriented Programming)

AOP, loglama, zaman ölçümü ve hata yönetimi gibi **programın birçok yerini ilgilendiren (cross-cutting) işlemleri** ana iş mantığından ayırmayı sağlar. Bu projede service sınıflarında hiçbir log veya süre ölçüm kodu yoktur. Bu işlemlerin hepsi aspect sınıfları tarafından otomatik olarak eklenir.

### Temel Kavramlar

| Kavram | Açıklama | Projedeki Örneği |
|---|---|---|
| Aspect | Ortak işlemleri barındıran sınıf | `LoggingAspect`, `TimingAspect` |
| Join Point | Aspect'in devreye girebildiği nokta (metot çağrısı) | `PcaService.fit(..)` çağrısı |
| Pointcut | Hangi metotlarda devreye girileceğini belirten ifade | `execution(public * com.merve.irispca.service..*(..))` |
| Advice | Aspect'in çalıştırdığı kod ve zamanı | `@Before`, `@AfterReturning`, `@Around`, `@AfterThrowing` |

### Aspect Sınıfları

| Aspect | Advice Türü | Görevi |
|---|---|---|
| `ExceptionHandlingAspect` | `@AfterThrowing` | Service katmanındaki hataları yakalar, türüne göre sınıflandırıp loglar |
| `LoggingAspect` | `@Before`, `@AfterReturning` | Her metodun başlangıcını, parametrelerini ve sonucunu loglar |
| `TimingAspect` | `@Around` | Metodun çalışma süresini ve bellek kullanımını ölçer |
| `ValidationAspect` | `@Before`, `@AfterReturning` | `@ValidateData` etiketli metotların verilerini kontrol eder |

Aspect'lerin çalışma sırası `@Order` ile belirlenmiştir: Hata Yönetimi → Loglama → Zamanlama → Doğrulama → Asıl metot.

### Veri Doğrulama

`ValidationAspect` şu kontrolleri yapar:

- Parametre `null` olamaz
- Veri listesi boş olamaz
- Ölçüm değerleri pozitif olmalı, tür bilgisi eksik olmamalıdır
- Matriste en az 2 satır olmalı ve tüm satırların sütun sayısı eşit olmalıdır
- Matriste `NaN` veya sonsuz değer bulunamaz
- PCA bileşen sayısı 1 ile sütun sayısı arasında olmalıdır

### Hata Yönetimi

Program sonunda hata mekanizmasını göstermek için bilerek üç hatalı çağrı yapılır:

| Test | Hatalı Çağrı | Yakalanan Hata |
|---|---|---|
| 1 | `pcaService.fit(data, 7)` | VERİ DOĞRULAMA HATASI: bileşen sayısı 1 ile 4 arasında olmalı |
| 2 | `NaN` içeren matrisin standartlaştırılması | VERİ DOĞRULAMA HATASI: NaN/sonsuz değer |
| 3 | Olmayan dosyanın yüklenmesi | DOSYA HATASI: Dosya bulunamadı |

### Örnek Log Çıktısı

```
[LoggingAspect      ] [BAŞLADI] PcaService.fit(..) | parametreler: [matris[150x4], 2]
[ValidationAspect   ] [DOĞRULAMA] başarılı: PcaService.fit(..)
[TimingAspect       ] [SÜRE] PcaService.fit(..) -> 7,865 ms
[LoggingAspect      ] [BİTTİ] PcaService.fit(..) | sonuç: PcaResult
[ExceptionHandlingAspect] [HATA] DOSYA HATASI | metot: DatasetLoader.load(..) | mesaj: Dosya bulunamadı: olmayan_dosya.csv
```

### Performans Raporu

`PerformanceMetrics` her metot için çağrı sayısı, hata sayısı, ortalama/minimum/maksimum süre ve bellek kullanımını toplar. Rapor konsola, `logs/performance.log` dosyasına ve `output/performance_report.csv` dosyasına yazılır.

| Metot | Çağrı | Hata | Ort (ms) | Bellek (KB) |
|---|---|---|---|---|
| DatasetLoader.load(..) | 2 | 1 | 0.548 | 0 |
| DatasetDescriber.describe(..) | 1 | 0 | 0.441 | 0 |
| DataPreprocessor.toMatrix(..) | 1 | 0 | 0.818 | 0 |
| DataPreprocessor.standardize(..) | 2 | 1 | 0.063 | 0 |
| PcaService.fit(..) | 2 | 1 | 4.077 | 2070 |
| Visualizer.drawScatter(..) | 1 | 0 | 1643.685 | 18693 |
| Visualizer.drawExplainedVariance(..) | 1 | 0 | 15.901 | 2930 |

En uzun süren işlem, grafik kütüphanesinin ilk kez yüklendiği `drawScatter` metodudur. PCA hesaplamasının kendisi yalnızca birkaç milisaniye sürmektedir.

## Lisans

Bu proje eğitim amaçlı hazırlanmıştır.

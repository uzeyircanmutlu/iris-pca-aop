# Iris Veri Seti Üzerinde PCA Analizi ve Spring AOP Tabanlı İzleme Mimarisi

Bu proje, makine öğrenmesi ve veri bilimi literatürünün temel veri setlerinden biri olan **Iris** veri seti üzerinde **Temel Bileşenler Analizi (Principal Component Analysis - PCA)** uygulanmasını ve uçtan uca tüm veri işleme hattının **Kesit Yönelimli Programlama (Aspect-Oriented Programming - AOP)** prensipleriyle izlenmesini, doğrulanmasını, loglanmasını ve performansının ölçülmesini konu almaktadır.

Uygulama; iş mantığını (veri yükleme, ön işleme, matematiksel boyut indirgeme ve grafik üretimi) kesişen ilgilerden (*cross-cutting concerns*) tamamen soyutlayarak modüler, bakımı kolay ve izlenebilir bir yazılım mimarisi sunar.

---

## Kullanılan Teknolojiler

| Teknoloji / Kütüphane | Sürüm | Kullanım Amacı |
| :--- | :--- | :--- |
| **Java** | 17 | Temel programlama dili |
| **Spring Boot** | 3.3.5 | Uygulama çatısı ve bağımlılık enjeksiyonu (IoC) |
| **Spring AOP & AspectJ** | 3.3.5 | Performans ölçümü, hata yönetimi, loglama ve veri doğrulama kesitleri |
| **Apache Commons Math** | 3.6.1 | Matris işlemleri, Z-Score standardizasyonu, kovaryans ve özdeğer/özvektör ayrıştırması |
| **XChart** | 3.8.8 | 2B PCA dağılım grafiği (*Scatter Plot*) ve varyans açıklama grafiği (*Scree Plot*) üretimi |
| **SLF4J & Logback** | Spring Boot Varsayılan | Konsol ve dosya tabanlı (`logs/iris-pca-aop.log`) yapılandırılmış loglama |
| **Apache Maven** | 3.8+ | Proje derleme ve bağımlılık yönetimi |

---

## Proje Klasör Yapısı

```text
iris-pca-aop/
├── logs/
│   └── iris-pca-aop.log                         # Uygulama ve AOP katmanının ürettiği çalışma kayıtları
├── output/
│   ├── iris_pca_scatter.png                     # 2 boyutlu PCA tür dağılım grafiği (PC1 vs PC2)
│   ├── iris_pca_scree.png                       # Bileşen bazlı ve kümülatif açıklanan varyans grafiği
│   └── performance_report.txt                   # Metot bazlı çalışma süresi ve bellek tüketim raporu
├── src/
│   └── main/
│       ├── java/com/iris/pca/
│       │   ├── annotation/
│       │   │   └── ValidateData.java            # Veri doğrulama kesiti için özel anotasyon
│       │   ├── aspect/
│       │   │   ├── PerformanceAspect.java       # @Order(1) Süre ve JVM bellek değişimi ölçümü
│       │   │   ├── ErrorHandlingAspect.java     # @Order(2) Merkezi istisna yakalama ve raporlama
│       │   │   ├── LoggingAspect.java           # @Order(3) Metot giriş/çıkış izleme ve loglama
│       │   │   └── ValidationAspect.java        # @Order(4) Parametre ve veri bütünlüğü doğrulama
│       │   ├── exception/
│       │   │   └── InvalidDataException.java    # Veri doğrulama ihlallerinde fırlatılan özel istisna
│       │   ├── metrics/
│       │   │   └── PerformanceMetricsCollector.java # Performans metriklerini toplayan ve raporlayan bileşen
│       │   ├── model/
│       │   │   ├── IrisSample.java              # Tekil Iris gözlemini temsil eden veri modeli
│       │   │   ├── PcaResult.java               # Özdeğer, varyans ve projeksiyon sonuç modeli
│       │   │   └── PerformanceMetric.java       # Tekil metot çağrısına ait performans ölçüm modeli
│       │   ├── runner/
│       │   │   └── IrisPcaPipelineRunner.java   # PCA iş hattını ve AOP hata testlerini yürüten başlatıcı
│       │   ├── service/
│       │   │   ├── IrisDataService.java         # Veri yükleme, istatistiksel özet ve standardizasyon servisi
│       │   │   ├── PcaService.java              # Kovaryans matrisi, özdeğer ayrıştırması ve projeksiyon servisi
│       │   │   └── VisualizationService.java    # XChart tabanlı grafik oluşturma ve kaydetme servisi
│       │   └── IrisPcaApplication.java          # Spring Boot ana başlangıç sınıfı
│       └── resources/
│           ├── data/
│           │   └── iris.csv                     # 150 gözlemden oluşan ham Iris veri seti
│           ├── application.properties           # Veri seti ve çıktı dizini yapılandırmaları
│           └── logback-spring.xml               # Konsol ve dosya loglama yapılandırması
├── .gitignore
├── pom.xml
└── README.md
```

---

## Iris Veri Seti ve PCA Bulguları

### Veri Seti Özeti ve Ön İşleme
Analizde kullanılan **Iris** veri seti toplam **150 örnek**, **4 sayısal özellik** ve her birinden 50'şer örnek bulunan **3 dengeli sınıf** (`setosa`, `versicolor`, `virginica`) içermektedir:

| Özellik | Minimum | Maksimum | Ortalama | Standart Sapma |
| :--- | :---: | :---: | :---: | :---: |
| **Sepal Length (cm)** | 4,30 | 7,90 | 5,8433 | 0,8281 |
| **Sepal Width (cm)** | 2,00 | 4,40 | 3,0573 | 0,4359 |
| **Petal Length (cm)** | 1,00 | 6,90 | 3,7580 | 1,7653 |
| **Petal Width (cm)** | 0,10 | 2,50 | 1,1993 | 0,7622 |

Özellikler arasındaki ölçek ve varyans farklılıklarının (örneğin `Petal Length` standart sapmasının `Sepal Width` değerinin yaklaşık 4 katı olması) temel bileşenleri yanıltmasını önlemek amacıyla PCA öncesinde $150 \times 4$ boyutundaki veri matrisine **Z-Score standardizasyonu** ($\mu = 0$, $\sigma = 1$) uygulanmıştır.

### Özdeğer Ayrıştırması ve Açıklanan Varyans Oranları
Standardize edilmiş veri üzerinden $4 \times 4$ kovaryans matrisi hesaplanmış ve özdeğer/özvektör ayrıştırması sonucunda aşağıdaki bulgular elde edilmiştir:

| Temel Bileşen | Özdeğer (*Eigenvalue*) | Açıklanan Varyans (%) | Kümülatif Varyans (%) |
| :---: | :---: | :---: | :---: |
| **PC1** | 2,9185 | **%72,96** | %72,96 |
| **PC2** | 0,9140 | **%22,85** | **%95,81** |
| **PC3** | 0,1468 | %3,67 | %99,48 |
| **PC4** | 0,0207 | %0,52 | %100,00 |

- Birinci temel bileşen (**PC1**) tek başına veri setindeki toplam bilginin **%72,96**'sını, ikinci temel bileşen (**PC2**) ise **%22,85**'ini temsil etmektedir.
- Veri seti 4 boyuttan 2 boyuta (`PC1` ve `PC2`) indirgendiğinde toplam varyansın **%95,81**'i korunmakta; yalnızca %4,19'luk ihmal edilebilir bir bilgi kaybıyla tüm örnekler 2 boyutlu düzlemde görselleştirilebilmektedir.

---

## AOP Mimarisi ve Çalışma Sırası

Projede kesişen ilgiler, `@Order` anotasyonu ile deterministik bir yürütme zinciri oluşturacak şekilde dört ayrı Aspect sınıfında yapılandırılmıştır:

```text
İstemci Çağrısı (IrisPcaPipelineRunner)
  └──► @Order(1) PerformanceAspect    [@Around]         -> Süre ve JVM bellek ölçümünü başlatır/tamamlar
        └──► @Order(2) ErrorHandlingAspect  [@AfterThrowing]  -> Oluşan istisnaları yakalayıp detaylı loglar
              └──► @Order(3) LoggingAspect        [@Before / @AfterReturning] -> Giriş ve çıkışları kaydeder
                    └──► @Order(4) ValidationAspect     [@Before + @ValidateData]   -> Parametre/veri doğrulaması yapar
                          └──► Hedef Servis Metodu (IrisDataService / PcaService / VisualizationService)
```

1. **`PerformanceAspect` (`@Order(1)` — `@Around`):** En dış katmanda yer alarak doğrulama ve hata durumları dahil olmak üzere her servis çağrısının çalışma süresini (`System.nanoTime()`) ve JVM bellek değişimini ölçer; sonuçları `PerformanceMetricsCollector` üzerinde toplar.
2. **`ErrorHandlingAspect` (`@Order(2)` — `@AfterThrowing`):** Alt katmanlarda veya doğrulama aşamasında fırlatılan tüm istisnaları izler; metot adını, istisna tipini, hata mesajını ve özetlenmiş metot argümanlarını merkezi olarak `ERROR` seviyesinde loglar.
3. **`LoggingAspect` (`@Order(3)` — `@Before`, `@AfterReturning`):** Servis metotlarının çağrılma anını parametre sayısıyla birlikte, başarılı tamamlanma anını ise dönüş tipiyle birlikte hem konsola hem de `logs/iris-pca-aop.log` dosyasına yazar.
4. **`ValidationAspect` (`@Order(4)` — `@Before("@annotation(validateData)")`):** Özel `@ValidateData` anotasyonu ile işaretlenen metotlar çalışmadan hemen önce devreye girer. `null`/boş parametre kontrolü, CSV dosya varlığı kontrolü, matris ve listelerde `NaN`/`Infinite` değer denetimi ile PCA bileşen sayısının `[1, 4]` aralığında olup olmadığını doğrular.

### Doğrulama ve Hata Yönetimi Test Senaryoları
`IrisPcaPipelineRunner` içerisinde AOP katmanının hata izleme ve doğrulama kabiliyetini test etmek amacıyla **2 kasıtlı hata senaryosu** koşturulmaktadır:

- **Test 1 — Geçersiz PCA Bileşen Sayısı Testi:** `PcaService.projectData(..., 6)` çağrısı ile 4 özellikli veri seti için geçersiz olan `6` bileşen talep edilmiştir. `ValidationAspect` hedef metot çalışmadan çağrıyı durdurarak `InvalidDataException` (*"PCA bilesen sayisi 1 ile 4 arasinda olmalidir. Girilen deger: 6"*) fırlatmış; hata `ErrorHandlingAspect` tarafından loglanmış ve `PerformanceAspect` tarafından `HATA` durumuyla kaydedilmiştir.
- **Test 2 — Olmayan Veri Dosyası Yolu Testi:** `IrisDataService.loadDataset("src/main/resources/data/mevcut_olmayan.csv")` çağrısı ile mevcut olmayan bir dosya yolu verilmiştir. `ValidationAspect` dosya kontrolünde `InvalidDataException` (*"Iris veri seti dosyasi bulunamadi: ..."*) fırlatmış; istisna `ErrorHandlingAspect` (`@AfterThrowing`) tarafından merkezi olarak loglanmış ve akış `IrisPcaPipelineRunner` içerisindeki `try-catch` bloğuyla kontrollü şekilde sürdürülmüştür.

---

## Gerçek Performans Ölçüm Sonuçları

Uygulama çalıştırıldığında `PerformanceAspect` tarafından toplanan ve `output/performance_report.txt` dosyasına kaydedilen gerçek çalışma zamanı metrikleri aşağıda sunulmuştur:

| # | Metot Adı | Zaman | Süre (ms) | Bellek Değişimi (KB) | Durum |
| :---: | :--- | :---: | :---: | :---: | :---: |
| 1 | `IrisDataService.loadDataset` | 21:59:32.570 | 15,3767 | 812,87 | BAŞARILI |
| 2 | `IrisDataService.describeDataset` | 21:59:32.612 | 23,9157 | 422,20 | BAŞARILI |
| 3 | `IrisDataService.preprocessData` | 21:59:32.626 | 12,8611 | 819,64 | BAŞARILI |
| 4 | `PcaService.computeCovarianceMatrix` | 21:59:32.640 | 12,9414 | 0,00 | BAŞARILI |
| 5 | `PcaService.performEigenDecomposition` | 21:59:32.648 | 7,6796 | 0,00 | BAŞARILI |
| 6 | `PcaService.projectData` | 21:59:32.660 | 11,0303 | 828,86 | BAŞARILI |
| 7 | `VisualizationService.createScatterPlot` | 21:59:34.062 | 1400,0947 | 7663,56 | BAŞARILI |
| 8 | `VisualizationService.createScreePlot` | 21:59:34.542 | 478,3744 | 35641,27 | BAŞARILI |
| 9 | `PcaService.projectData` *(Test 1)* | 21:59:34.550 | 7,2762 | 813,02 | HATA |
| 10 | `IrisDataService.loadDataset` *(Test 2)* | 21:59:34.559 | 7,7965 | 409,80 | HATA |

> **Özet:** Toplam Çağrı: **10** | Başarılı: **8** | Hata Yakalanan: **2** | Toplam Süre: **1977,3466 ms**

Matematiksel PCA adımlarının tamamı (`preprocessData`, `computeCovarianceMatrix`, `performEigenDecomposition`, `projectData`) toplamda **~44,5 ms** gibi oldukça düşük bir sürede tamamlanırken, toplam çalışma süresinin büyük bölümü PNG grafiklerinin diske yazılması ve XChart/Swing grafik pencerelerinin başlatılması aşamasında gerçekleşmiştir. Bellek değişimi değerleri JVM çöp toplayıcısından (GC) etkilendiği için yaklaşık heap değişimi göstergesi olarak değerlendirilmelidir.

---

## Görselleştirme Çıktıları

### 1. 2B PCA Tür Dağılım Grafiği (Scatter Plot)
4 boyutlu özellik uzayından `PC1` (%72,96) ve `PC2` (%22,85) düzlemine izdüşürülen 150 Iris örneğinin türlere göre dağılımı aşağıda görülmektedir. `setosa` sınıfı diğer iki türden doğrusal olarak tamamen ayrışırken, `versicolor` ve `virginica` sınıfları `PC1` ekseni boyunca belirgin bir kümeleme sergilemektedir:

![PCA Scatter Plot](output/iris_pca_scatter.png)

### 2. Açıklanan Varyans Grafiği (Scree Plot)
Her bir temel bileşenin tekil olarak açıkladığı varyans oranı ve kümülatif varyans eğrisi aşağıda gösterilmiştir. İlk iki bileşende kümülatif varyansın **%95,81** seviyesine ulaşması, 2 boyutlu indirgemenin veri temsili açısından yeterliliğini doğrulamaktadır:

![PCA Scree Plot](output/iris_pca_scree.png)

---

## Kurulum ve Çalıştırma

Projeyi yerel ortamınızda derlemek ve çalıştırmak için **Java 17+** ve **Maven 3.8+** kurulu olmalıdır.

```bash
# 1. Depoyu yerel ortamınıza klonlayın
git clone [https://github.com/uzeyircanmutlu/iris-pca-aop.git](https://github.com/uzeyircanmutlu/iris-pca-aop.git)

# 2. Proje dizinine geçin
cd iris-pca-aop

# 3. Uygulamayı derleyin ve çalıştırın
mvn clean spring-boot:run
```

Uygulama çalıştığında:
- Tüm analiz adımları ve AOP izleme kayıtları konsola ve `logs/iris-pca-aop.log` dosyasına yazılır.
- Güncel PCA grafikleri (`iris_pca_scatter.png`, `iris_pca_scree.png`) ve performans raporu (`performance_report.txt`) `output/` klasörüne kaydedilir.

---

## Hazırlayan / Grup Üyeleri

- **Üzeyir Can Mutlu** — `1250505042`
- **Anıl Ak** — `1250505043`
- **Muhammed Bera Yüceyurt** — `1250505002`

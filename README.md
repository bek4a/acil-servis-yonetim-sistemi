# Hastane Acil Servis Yönetim Sistemi

BLM2005 Nesne Yönelimli Programlama dersi dönem projesi. Bir acil servise başvuran hastanın
kayıt, triyaj, bekleme, muayene, gözlem ve çıkış adımlarını izleyen bir masaüstü uygulamasıdır.

Uygulama Java ile yazılmıştır; arayüzü JavaFX (FXML ve CSS) ile, veri saklaması metin
dosyalarıyla yapılır.

## Durum

Proje geliştirme aşamasındadır. Şu an açılan ekran, projenin bilgisayarda doğru kurulduğunu
gösteren **kurulum denetimi** ekranıdır.

## Gereksinimler

- JDK 17 ya da daha yeni bir sürüm (`java -version` ile bakılır)
- IntelliJ IDEA (Community sürümü yeterlidir)

JavaFX'i ayrıca indirmek gerekmez; Maven gerekli kütüphaneleri ilk açılışta kendisi indirir.

## IntelliJ IDEA ile çalıştırma

1. **File → Open** ile bu klasörü (içinde `pom.xml` olan klasör) açın ve "Trust Project" deyin.
2. Sağ alttaki indirme çubuğunun bitmesini bekleyin; Maven kütüphaneleri indirir.
3. Sağ kenardaki **Maven** panelini açın: **acil-servis → Plugins → javafx → javafx:run**
   satırına çift tıklayın.

Pencere açılınca **Denetimi çalıştır** düğmesine basın. "Her şey yolunda" yazısını
görüyorsanız kurulum tamamdır.

## Komut satırından çalıştırma

Windows:

```bat
mvnw.cmd javafx:run
```

macOS ve Linux:

```bash
./mvnw javafx:run
```

## Tek dosyalık sürümü üretme

```bat
mvnw.cmd -Ptekdosya package
```

Komut `target` klasöründe `acil-servis-0.1.0-tek.jar` dosyasını üretir. Bu dosya Java kurulu
bir bilgisayarda çift tıklamayla ya da şu komutla açılır:

```bat
java -jar target\acil-servis-0.1.0-tek.jar
```

## Klasör yapısı

| Yol | İçerik |
| --- | --- |
| `pom.xml` | Maven proje tanımı ve kütüphaneler |
| `src/main/java/module-info.java` | Modül tanımı |
| `src/main/java/com/acilservis` | Uygulamanın başlangıç sınıfları |
| `src/main/java/com/acilservis/arayuz` | Ekranların denetleyici sınıfları |
| `src/main/resources/com/acilservis/arayuz` | FXML ekranları, CSS ve yazı tipleri |
| `veri` | Uygulamanın çalışırken oluşturduğu veri dosyaları (depoya girmez) |

## Yazı tipleri

Arayüz, bilgisayarda Frutiger kuruluysa onu kullanır. Kurulu değilse projeye gömülü olan
Hind yazı tipine geçer. Sayılar için Overpass Mono kullanılır. Hind ve Overpass Mono,
SIL Open Font License ile dağıtılır; lisans metinleri yazı tipi dosyalarının yanındadır.

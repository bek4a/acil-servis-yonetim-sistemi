# Hastane Acil Servis Yönetim Sistemi

BLM2005 Nesne Yönelimli Programlama dersi için üç öğrencinin dönem projesi. Acil servise
başvuran hastanın kayıt, triyaj, bekleme, muayene, gözlem ve çıkış adımlarını izleyen bir
Java masaüstü uygulamasıdır. Arayüzü JavaFX (FXML ve CSS), bekleme salonu panosu Swing ile
yazıldı; veriler metin dosyalarında tutulur. Java 17 ve JavaFX 21 kullanır.

Proje sitesi: <https://bek4a.github.io/acil-servis-yonetim-sistemi/> (tanıtım, indirme,
tarayıcıda çalışan canlı bekleme panosu).

![Özet ekranı: renk başına sırada bekleyenler, muayene sırası, süresi aşılan iki Kırmızı 2 hasta, gözlem yatakları](docs/gorseller/uygulama-ozet.png)

![Triyaj ekranı: nabız 155 için Kırmızı 2 önerisi ve uyan kurallar, Ek-4 ve proje varsayımı ayrı işaretli](docs/gorseller/uygulama-triyaj.png)

Ekranlardaki bütün hasta ve personel bilgileri uydurmadır.

## Ne yapar

### Kayıt görevlisi
- Hastayı T.C. numarasıyla ya da adının bir parçasıyla bulur; yeni başvuru açar, geliş şeklini
  (ayaktan ya da 112) işler.
- Alerji durumunu seçer (sorulmadı, bilinen alerji yok, alerjisi var, öğrenilemedi). Kayıttaki
  alerjiyle çelişen bir bildirim kaydı değiştirmez, UYARI olarak gösterilir.
- Kimliği bilinmeyen hastayı yaklaşık yaş, cinsiyet ve ayırt edici notla geçici numarayla
  (KB-0001) kaydeder; kimlik öğrenilince başvuruya bağlar.
- Yanlış açılmış başvuruyu nedenini yazarak "hatalı kayıt" diye kapatır.

### Hemşire
- Ateş, nabız, solunum, tansiyon ve SpO2 girer. Program dokuz kural nesnesiyle bir triyaj
  önerisi ve gerekçelerini gösterir; düzeyi hemşire seçer.
- Ek-4'e dayanan önerinin altında bir düzey seçerse en az 10 karakterlik gerekçe yazar.
- Muayene bekleyen hastayı değişiklik nedeniyle yeniden triyaj eder; her triyaj geçmişte kalır.
- Gözlem yatağı atar ve boşaltır.

### Doktor
- Sıradaki hastayı çağırır. Kartta alerji bandı, gelişten triyaja ve muayeneye geçen süre,
  hasta geçmişi görünür.
- Hastayı gözleme alır; taburcu, sevk ya da yatışla kapatır; tedavi reddini açıklamasıyla kaydeder.
- Yönetici doktor ayrıca personel ekler, iki yerel ayarı (uzun bekleme eşiği, saklanan yedek
  sayısı) değiştirir, yedek alır ve geri yükler, günlük raporu yazar.

### Bütün roller
- Özet, bekleme listesi (muayene sırası, süre hedefi aşılanlar, uzun bekleyenler, triyaj sırası,
  bütün açık başvurular) ve İstatistik ekranı.
- Nöbet devir raporu (metin, CSV ya da HTML), şifre değiştirme, "muayene olmadan ayrıldı" kaydı.

### Bekleme salonu panosu
- Muayene sırasını, renk başına bekleyen sayısını ve dolu gözlem yataklarını gösterir. Adlar baş
  harfleri dışında gizlenir; T.C. numarası ve şikâyet panoya konmaz. Beş saniyede bir yenilenir.

## Çalıştırma

Gereken tek şey **JDK 17 ya da daha yeni bir Java** (`java -version` ile bakılır). JavaFX'i ayrıca
indirmek gerekmez; Maven kitaplıkları ilk açılışta kendisi indirir.

### IntelliJ IDEA ile

1. **File → Open** ile bu klasörü (içinde `pom.xml` olan klasör) açın, "Trust Project" deyin.
2. Sağ alttaki ilerleme çubuğu bitene kadar bekleyin; Maven kitaplıkları indirir.
3. **File → Project Structure → Project** altında SDK'nın 17 ya da daha yeni olduğuna bakın.
4. Çalıştırmanın iki yolu var:
   - Sağ kenardaki **Maven** panelinde **acil-servis → Plugins → javafx → javafx:run** satırına
     çift tıklayın.
   - Ya da `src/main/java/com/acilservis/Baslatici.java` dosyasını açıp `main` metodunun yanındaki
     yeşil oka basın.
5. Sunum kipi için: yeşil okla oluşan çalıştırma ayarını açın (**Run → Edit Configurations**),
   **Program arguments** alanına `sunum` yazın. Aynı alana `konsol` yazılırsa konsol menüsü,
   `pano` yazılırsa bekleme panosu açılır.

### Komut satırından

Depo klasöründe (Windows'ta `mvnw.cmd`, macOS ve Linux'ta `./mvnw`; ikisi aynı işi yapar):

```bat
.\mvnw.cmd javafx:run
.\mvnw.cmd javafx:run "-Djavafx.args=sunum"
```

Bu yazım hem `cmd`'de hem PowerShell'de (Windows 11'in ve IntelliJ'in Terminal sekmesinin
varsayılanı) çalışır: PowerShell bulunduğu klasördeki komutu başında `.\` olmadan çalıştırmaz ve
`-D` ile başlayan argümanı tırnak içinde ister.

```bash
./mvnw javafx:run
./mvnw javafx:run -Djavafx.args=sunum
```

### İndirilen tek dosyadan

İndirme bağlantısı: <https://bek4a.github.io/acil-servis-yonetim-sistemi/indir/acil-servis.jar>
(11,6 MB). Aynı dosya depoda [`docs/indir/acil-servis.jar`](docs/indir/acil-servis.jar) yolundadır.
JavaFX'i içinde taşır; Java 17 ya da daha yenisi yeter. Çift tıklamak yeter; ya da:

```bat
java -jar acil-servis.jar
java -jar acil-servis.jar sunum
java -jar acil-servis.jar konsol
java -jar acil-servis.jar pano
java -jar acil-servis.jar pano tanitim
```

`pano tanitim` klasör verilmezse sistemin geçici klasöründeki `acil-servis-tanitim` klasörünü
kullanır; bu klasör silinmez, tanıtımın verileri sonraki açılışa kalır.

Dosya Windows, Linux ve Apple işlemcili Mac için JavaFX kitaplıklarını içerir. Intel işlemcili
Mac için `pom.xml`'deki `javafx.mac.siniflandirici` değeri `mac` yapılıp yeniden üretilmelidir.

Windows'ta çift tıklama açmazsa: dosyanın klasöründe adres çubuğuna `cmd` yazıp Enter'a basın ve
`java -jar acil-servis.jar` yazın. "java tanınmıyor" diyorsa Java kurulu değildir. Komutla açılıp
çift tıklamayla açılmıyorsa `.jar` uzantısı başka bir programa bağlıdır; sağ tık, **Birlikte aç**,
Java. Çift tıklayınca yalnızca "A Java Exception has occurred" penceresi çıkıyorsa ya da komut
satırında `UnsupportedClassVersionError` yazıyorsa `.jar` dosyalarını eski bir Java (8 ya da 11)
açıyordur: `java -version` ile bakın, Java 17 ya da daha yenisini kurun.

Program JAR'ın bulunduğu klasöre `veri` klasörü açar. JAR yazılamayan bir klasördeyse (ör.
`C:\Program Files`) giriş ekranı "Veri klasörüne yazılamıyor" der ve tam yolu gösterir; JAR'ı
Belgeler gibi yazılabilir bir klasöre taşıyın.

Komut satırında her açılışta görünen `WARNING: Unsupported JavaFX configuration: classes were loaded
from unnamed module` uyarısı zararsızdır: JavaFX'in modül olarak değil, JAR'ın içinden düz sınıf
olarak yüklendiğini söyler; program yine açılır.

Tek dosyayı kaynak koddan üretmek için:

```bat
araclar\tek-dosya-uret.bat
```

```bash
bash araclar/tek-dosya-uret.sh
```

Betik `mvnw -Ptekdosya package` çalıştırır; `target/acil-servis-0.1.0-tek.jar` dosyasını üretir ve
sitenin indirme bağlantısı için `docs/indir/acil-servis.jar` adıyla kopyalar.

## Sunum kipi, konsol menüsü, pano

**Sunum kipi** (`sunum` argümanı ya da `-Dsunum=true`): her açılışta sistemin geçici klasöründe
yeni bir klasör açılır ve sabit bir nöbetle doldurulur: son altı saate yayılmış 30 başvuru, her
triyaj düzeyi ve her durum, süresi aşılmış iki Kırmızı 2 hasta, kimliği bilinmeyen bir hasta, üç
dolu gözlem yatağı; ayrıca geri dönen bir hastanın dünkü başvurusu (konsolda "Sunum kipi: 31
başvuru" yazar). Altta "SUNUM KİPİ: geçici veri" yazar. Gerçek `veri` klasörüne dokunulmaz;
program kapanınca (pencereden, IntelliJ'in Stop düğmesiyle ya da Ctrl+C ile) geçici klasör silinir.
Program Görev Yöneticisi'nden zorla sonlandırılırsa klasör sistemin geçici klasöründe
`acil-servis-sunum-<sayı>` adıyla kalır; elle silinebilir.

**Konsol menüsü** (`konsol [klasör]`): açılışta kullanıcı adı ve şifre sorulur (üç deneme).

```
1 - Oturum aç / kullanıcı değiştir
2 - Hasta kaydı (kayıt görevlisi)
3 - Triyaj (hemşire)
4 - Bekleme listesi
5 - Sıradaki hastayı çağır (doktor)
6 - Taburcu, sevk ya da yatış (doktor)
7 - Yeniden triyaj (hemşire)
8 - Muayene olmadan ayrıldı
9 - Hatalı kayıt olarak kapat (kayıt görevlisi, yönetici)
10 - Süre hedefini aşan bekleyenler
11 - Nöbet devir raporu
12 - Şifre değiştir
0 - Çıkış
```

**Bekleme panosu** (`pano [klasör]`): normal kipte veri klasörünü beş saniyede bir yalnızca okur;
JavaFX uygulamasında kaydedilen hasta panoda görünür. `pano tanitim [klasör]` kendi klasörüyle
kendi çekirdeğini çalıştıran tanıtım kipidir; altında Hasta ekle, Örnek hasta ekle, Sıradakini
çağır (F2) ve Sıfırla düğmeleri vardır. Sitedeki canlı pano bu kiptir ve CheerpJ ile tarayıcıda
çalışır; onun JAR'ını `araclar/pano-jar-uret.sh` (Windows: `.bat`) üretir.

## Deneme hesapları

| Kullanıcı adı | Rol | İlk şifre |
| --- | --- | --- |
| `elif` | Doktor, yönetici | `1234` |
| `isil` | Hemşire | `1234` |
| `gokhan` | Kayıt görevlisi | `1234` |

Hesaplar veri klasörü ilk oluşturulurken kurulur. Şifre, menüdeki **Şifre değiştir** ile
değiştirilir; dosyada şifre değil, tuzlu SHA-256 özeti tutulur.

## Klavye kısayolları (JavaFX)

| Tuş | İş |
| --- | --- |
| `Ctrl + 1` … `Ctrl + 9` | Menüdeki ekranlar; sıra role göre değişir, ipucunda yazar |
| `F1` | Açık ekranın yardımı ve kısayol listesi |
| `F5` | Açık ekranı yenile |
| `Ctrl + D` | Nöbet devir raporu |
| `Ctrl + artı` / `eksi` / `0` | Yazı boyutu (%90, %100, %110, %125) |
| `Esc` | Formu temizler; açık pencereyi kapatır |
| `Enter` | Kayıt, personel ve ayar formunu kaydeder |

macOS'ta `Ctrl` yerine `Cmd`. Panoda: `F2` sıradakini çağırır, `Esc` seçimi bırakır, `F5` yeniler,
`F11` pencereyi büyütür.

## Veriler nerede

Program, çalıştırıldığı klasörde (çalışma klasörü) `veri` adlı bir klasör açar. IntelliJ'de ve
`mvnw` ile bu depo klasörüdür; çift tıklanan JAR'da genellikle JAR'ın bulunduğu klasördür. Tam yol
**Sistem bilgisi** ekranında yazar; bu ekran yalnızca yönetici hesabının (`elif`) menüsündedir. `veri` klasörü depoya girmez (`.gitignore`).

| Yol | İçerik |
| --- | --- |
| `veri/hastalar.txt`, `personel.txt`, `basvurular.txt`, `triyaj-gecmisi.txt`, `yataklar.txt`, `ayarlar.txt` | Veri dosyaları (UTF-8 metin, `;` ayraçlı) |
| `veri/islem-gunlugu.txt` | Kimin neyi ne zaman yaptığı, satır satır |
| `veri/veri.kilit` | Program açıkken; ikinci bir programın aynı klasöre yazmasını önler |
| `veri/yedekler/yedek-<tarih_saat>/` | Günün ilk kaydından önce ve "Yedek al" ile alınan yedekler; en yeni 10 tanesi kalır (ayarlanabilir) |
| `veri/korunan-yedekler/` | Okunamayan satır atlandığında ya da eski biçimli personel dosyası dönüştürüldüğünde alınan yedekler; program bunları silmez |
| `veri/raporlar/` | Günlük rapor ve nöbet devir raporu (`.txt`, `.csv`, `.html`) |

Her kayıt "ya hepsi ya hiçbiri" kuralıyla yapılır: dosyalar önce `.yeni` adıyla yazılır, bir onay
dosyası konur, sonra yerlerine taşınır. Yarıda kalan kayıt bir sonraki açılışta tamamlanır ya da
silinir.

## Sınamalar

Çekirdek sınıflar arayüz olmadan, `com.acilservis.test.TestCalistirici` ile sınanır.

IntelliJ'de: `src/main/java/com/acilservis/test/TestCalistirici.java` dosyasını açıp `main`
metodunun yanındaki yeşil oka basın.

Komut satırında (macOS, Linux):

```bash
./mvnw -q -B compile
java -Dstdout.encoding=UTF-8 -cp target/classes com.acilservis.test.TestCalistirici
```

Windows'ta (`cmd`); `chcp 65001` konsolu UTF-8'e çevirir, yoksa "GEÇTİ" gibi Türkçe harfler bozuk
görünür:

```bat
chcp 65001
.\mvnw.cmd -q -B compile
java "-Dstdout.encoding=UTF-8" -cp target\classes com.acilservis.test.TestCalistirici
```

Çıktı gruplar halindedir (`--- Triyaj kuralları: sınır değerleri ve kaynaklar (Ek-4) ---` gibi).
Her sınama için bir satır yazılır: `GEÇTİ` ya da `KALDI` ve sınanan kural. Dosyaya yazan sınamalar
sistemin geçici klasöründe her seferinde yeni bir klasör kullanır (`Geçici veri klasörü: ...`) ve
iş bitince onu siler; gerçek `veri` klasörüne dokunulmaz. Son satır toplamı verir; bugün:

```
TOPLAM: 688 geçti, 0 kaldı
```

Bir sınama kalırsa program 1 çıkış koduyla biter.

## Proje yapısı

| Paket / klasör | İçerik |
| --- | --- |
| `com.acilservis` | `Baslatici` (tek JAR'ın girişi; argümana göre JavaFX, konsol ya da pano) ve `AcilServisUygulamasi` (JavaFX `Application`) |
| `com.acilservis.model` | Kişiler, personel rolleri, başvuru, yatak, vital bulgu, triyaj kaydı; sabit sınıfları (`Triyaj`, `Durum`, `Islem`) |
| `com.acilservis.istisna` | `AcilServisHatasi` ve altı alt sınıfı |
| `com.acilservis.triyaj` | Soyut `TriyajKurali`, dokuz kural sınıfı, `TriyajDegerlendirici`, `TriyajOnerisi` |
| `com.acilservis.veri` | Dosya depoları, iki aşamalı kayıt, veri kilidi, işlem günlüğü, yedekler |
| `com.acilservis.yonetim` | Çekirdek `AcilServisYonetimi` ve yardımcıları; istatistik, raporlar, sunum verisi |
| `com.acilservis.arayuz` | JavaFX ekranlarının denetleyicileri |
| `com.acilservis.pano` | Swing bekleme salonu panosu ve tanıtım kipi |
| `com.acilservis.konsol` | Metin menülü sürüm (`KonsolMenu`) |
| `com.acilservis.site` | Sitedeki `duyuru.txt` dosyasını okuma ve siteyi gezen bağlantı denetleyicisi |
| `com.acilservis.test` | Konsol sınamaları (`TestCalistirici` ve yardımcı sınama sınıfları) |
| `src/main/resources/com/acilservis/arayuz` | 32 FXML ekran, `stil.css`, yazı tipleri |
| `docs/` | Proje sitesi (GitHub Pages): sayfalar, ekran görüntüleri, pano JAR'ı, indirilecek JAR |
| `araclar/` | `pano-jar-uret` ve `tek-dosya-uret` betikleri (`.sh` ve `.bat`) |
| `.github/workflows/surum.yml` | `v` ile başlayan bir etiket gönderilince tek dosyayı üretip Releases sayfasına ekler |

## Ders konuları nerede

| Konu | Sınıf |
| --- | --- |
| Kapsülleme, get/set | `Kisi` (private alanlar, denetleyen `setAd`/`setTcNo`), `Personel` (`isYonetici`; şifre yerine tuz ve özet), `TestCalistirici.getTestKlasoru` |
| Yapıcı (constructor) | `Kisi(tc, ad, soyad)` → `this(...)` ile dört parametreli yapıcıya; `Hasta(...)` → `super(...)`; `Doktor` → `Personel` → `Kisi` yapıcı zinciri |
| Aşırı yükleme (overload) | `AcilServisYonetimi.triyajYap` (3 ve 4 parametre), `hastaKaydet` (3 hali), `Basvuru.kapat` (2 ve 3 parametre), `YetkiDenetcisi.yetkiDenetle`, `Kisi` yapıcıları |
| Geçersiz kılma (override, `@Override`) | `Hasta.toString` (`super.toString()`), dokuz kuralın `uyarMi`'si, `equals`/`hashCode`, `AcilServisUygulamasi.init/start/stop`, her ekranın `yardimMetni` |
| Kalıtım, `super` | `Doktor → Personel → Kisi`, `KimligiBilinmeyenHasta → Hasta → Kisi`, kural sınıfları |
| Soyut sınıf (abstract) | `Kisi` (`rolAdi`), `Personel` (`yapabilirMi`, `gorevTanimi`), `TriyajKurali` (`uyarMi`), `DosyaDeposu`, `RaporYazici`, `EkranDenetleyici` (`yardimMetni`: her ekran F1 metnini yazmak zorunda) |
| Çok biçimlilik | `TriyajDegerlendirici` (kural listesi), `yapabilirMi`, `RaporYazici.olustur` |
| Arayüz (interface) | `Kaydedilebilir` (parametre türü olarak: `DosyaDeposu.satirEkle`), `Raporlanabilir` (`RaporBolumu` listesi; arayüze dönüşüm: `GirdiVeKayitSinamalari.arayuzSinamalari`), `VeriKaynagi`, `DegisiklikDinleyicisi` |
| `Comparable` / `Comparator` | `Basvuru.compareTo`, `GelisZamaniKarsilastirici` |
| `Cloneable` | `Basvuru.clone` (geri alma), `Ayarlar` |
| Özel istisnalar | `istisna` paketi (`AcilServisHatasi` ve altı alt sınıfı; adları "...Hatasi") |
| Hata ayıklama | `GecersizVeriHatasi` hatalı alanın adını taşır (ekran o alanı işaretler); `TestCalistirici` 688 sınamayı bir komutla çalıştırır, bozulan davranışı adıyla "KALDI" diye yazar; `veri/islem-gunlugu.txt` kimin neyi ne zaman yaptığını tutar. IntelliJ'de gösterim: `TriyajDegerlendirici.degerlendir` içine kesme noktası (breakpoint) koyup `TestCalistirici`'yi **Debug** ile çalıştırın, kuralların tek tek denendiğini adım adım izleyin |
| Dosya ile kalıcılık | `veri` paketi (`PrintWriter` ile yazma, `Scanner` ile okuma), `IkiAsamaliKayit` (`renameTo`, `delete`), `KurulumDenetimi` |
| `static`, `final`, değişmez sınıf | `Triyaj`, `Durum`, `Islem`, `VitalBulgu`, `TriyajKaydi` |
| Dizi, `ArrayList` | `Yatak[]`, `IstatistikHesaplayici` (`int[24]`), `Hasta` (`Arrays.asList`), `KimlikBaglayici` (`set`) |
| `printf` | `KonsolMenu.beklemeListesi` (`%2d`, `%s`, `%n`) |
| Olaylar, iç ve anonim sınıf | `BeklemePanosu`, `AnaPencereDenetleyici.DegisiklikGostergesi` |
| Kullanıcı arayüzü | JavaFX: `AcilServisUygulamasi`, `arayuz` paketi (32 FXML); Swing: `pano` paketi; konsol: `KonsolMenu` |
| Konsoldan girdi | `KonsolMenu` |
| Web'den okuma | `SiteDuyurusu`, `SiteTarayici` |

Her sınıfın başındaki açıklama, kullandığı kavramları ve neden öyle yazıldığını anlatır.

## Mevzuat kaynağı

Triyaj düzeyleri, süre hedefleri ve kurallar şu tebliğden alındı: Sağlık Bakanlığı, "Yataklı Sağlık
Tesislerinde Acil Servis Hizmetlerinin Uygulama Usul ve Esasları Hakkında Tebliğ", Resmî Gazete
13.09.2022, sayı 31952, madde 8 ve Ek-4 "Renk Kodlaması ve Triyaj Uygulaması".
Tebliğin sayı vermediği yerlerde seçilen eşikler kodda, ekranda ve gerekçe metninde
"proje varsayımı", tebliğin bir okuması seçildiğinde "proje yorumu" diye yazar.

## Bilinen sınırlar

- Tek bilgisayar için yazıldı: ağ, sunucu ya da veritabanı yok. Veri kilidi aynı klasöre aynı anda
  tek programın yazmasına izin verir.
- Hasta bilgileri düz metin dosyalarındadır; yalnızca personel şifreleri özet olarak tutulur.
- Triyaj önerisi yalnızca ölçülebilen değerlere bakar. Ek-4'ün ağrı skoru ölçütü yok; sayısal
  olmayan ölçütler personelin kararıdır. Sarı 2 eşikleri proje varsayımıdır.
- Süre hedefi hastanın gelişinden ölçülür (proje yorumu); sonradan Kırmızı 2'ye yükseltilen
  hastanın süresi hemen aşılmış görünebilir.
- Program pencereden, IntelliJ'in Stop düğmesiyle ya da Ctrl+C ile kapanınca veri kilidini
  bırakır (kapanış kancası). Zorla sonlandırılan ya da elektriği kesilen bir programın kilidi sekiz
  saat sonra (proje varsayımı) açık onayla devralınabilir; daha önce yalnızca `veri/veri.kilit`
  elle silinerek (giriş ekranı kilit dosyasının tam yolunu gösterir).
- Geri alma yalnızca program açıkken çalışır; kimlik bağlama geri alınamaz. Korunan yedekleri
  program silmez.
- 1280 × 800 pencerede bekleme listesindeki hasta kartının altı kaydırarak görülür. Muayene
  ekranında karar düğmeleri ve "Son değişikliği geri al" kaydırmadan görünür. Ekran 800 pikselden
  kısaysa (1366 × 768 dizüstü, projektör) pencere ekrana sığacak boyutta açılır; kalan kısım
  kaydırılarak görülür.
- Tarayıcıda yalnızca Swing panosu çalışır; JavaFX uygulaması çalışmaz.

## Yazı tipleri ve lisanslar

Arayüz bilgisayarda Frutiger kuruluysa onu kullanır; Frutiger ücretli olduğu için depoda yoktur.
Kurulu değilse projeye gömülü **Hind** yazı tipine geçer. Sayılar için **Overpass Mono** kullanılır.
İkisi de SIL Open Font License 1.1 ile dağıtılır; lisans metinleri yazı tipi dosyalarının
yanındadır (`src/main/resources/com/acilservis/arayuz/fontlar/` ve `docs/fontlar/`).

Sitedeki canlı pano, Java'yı tarayıcıda çalıştıran CheerpJ (Leaning Technologies) ile açılır; çalışma
ortamı onların sunucusundan yüklenir.

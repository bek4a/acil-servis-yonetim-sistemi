package com.acilservis.arayuz;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;

/*
 * DOSYA  : EkranDenetleyici.java
 * GÖREVİ : Bütün ekran denetleyicilerinin ortak üst sınıfıdır. Her ekranda aynı olan işleri
 *          bir kez yazar: yönetim nesnesine ulaşmak, ekranın altındaki "sonuc" etiketine
 *          başarı ya da hata mesajı yazmak, hatalı alanı kırmızı çerçeveyle işaretleyip imleci
 *          oraya götürmek, kayıt hatasını bütün ekranlarda aynı cümleyle bildirmek, onay ve
 *          gerekçe penceresini açmak, "SÜRE HEDEFİ AŞILDI" gibi işaret etiketlerini kurmak. Ana
 *          pencere F1'de ekranın yardım metnini, F5'te yenile()'yi, Esc'te escTusunaBasildi()'yı;
 *          ekran görüntüsü kipi ekranın örnek durumunu buradaki metotlarla ister.
 * KAVRAM : Soyut sınıf ve soyut metot -> nesnesi oluşturulamaz; ortak kod burada, ekrana özgü
 *          olan yardimMetni() soyut bırakılır: her ekran kendi F1 yardım metnini yazmak ZORUNDADIR,
 *          yazmayan ekran derlenmez                                      Slide04 s.4-10, NYP_4 s.10
 * KAVRAM : Kalıtım -> OzetDenetleyici, KayitDenetleyici ... bu sınıftan türer  Slide02 s.3
 * KAVRAM : Override ve dinamik bağlama -> yardimMetni() her ekranda; yenile(), escTusunaBasildi()
 *          ve ekranGoruntusuIcinHazirla() burada varsayılan gövdeyle yazılır, alt sınıf isterse
 *          yeniden yazar. Ana pencere hangi ekran açıksa onunkini çağırmış olur
 *                                                                         Slide02 s.21-23, s.30-33
 * KAVRAM : Aşırı yükleme -> ekranGoruntusuIcinHazirla() ve ekranGoruntusuIcinHazirla(String)
 *                                                                         Slide02 s.24-26
 * KAVRAM : protected -> yardımcı metotları alt sınıflar ve aynı paketteki (arayuz) sınıflar
 *          kullanır; başka paketteki sınıflar kullanamaz. Ör. BasvuruKartiDenetleyici bu sınıftan
 *          türemez ama aynı pakette olduğu için protected static gosterGizle'yi çağırabilir
 *                                                                         Slide02 s.49-53
 * KAVRAM : @FXML alanı -> üst sınıftaki alan da FXML'deki fx:id="sonuc" ile doldurulur
 *                                                                         NYP_JavaFx s.30-33
 * SLAYT DIŞI: Control; TextField, ComboBox ve DatePicker'ın ortak üst sınıfı (alanIsaretle'de).
 *          Tooltip; işaret etiketinin üstüne gelince açıklamasını gösteren küçük kutu.
 *          setManaged; gizlenen öğenin yer de kaplamaması için (gosterGizle'de). ScrollPane.setVvalue;
 *          içerik alanını kaydırmak için (icerigiKaydir'da).
 * SLAYT DIŞI: initialize(). Labdaki denetleyicide yalnızca @FXML alanları ve olay metodu var.
 *          Alt sınıfların çoğu "@FXML public void initialize()" yazar: FXMLLoader, FXML'deki
 *          öğeleri oluşturup @FXML alanlarına koyduktan SONRA bu adlı metodu kendiliğinden
 *          çağırır. Yapıcı çalışırken alanlar henüz null olduğundan ekranın ilk doldurulması
 *          (liste, seçenekler, dinleyiciler) yapıcıda değil burada yapılır.
 * İLİŞKİ : Oturum (yönetim nesnesi), stil.css (".sonuc", ".sonuc.hata", ".hatali", ".isaret"
 *          sınıfları), Bicim (kaydedilemediMetni), OnayPenceresiDenetleyici ve
 *          GerekcePenceresiDenetleyici (onayIste, gerekceIste), AnaPencereDenetleyici (ekranı
 *          açar; F5'te yenile, F1'de yardimMetni, Esc'te escTusunaBasildi çağırır), EkranGoruntusu
 *          (ekran görüntüsü kipinde ekranGoruntusuIcinHazirla(durum) çağırır).
 * NEDEN  : ekranGoruntusuIcinHazirla metotları yalnızca site ve rapor görüntülerini üreten
 *          belge aracına (EkranGoruntusu) hizmet eder; programın normal kullanımında çağrılmaz.
 *          Bu yüzden soyut değildir: varsayılan gövdesi boştur.
 * NEDEN  : Lab örneğindeki "sonuc" etiketi (NYP_JavaFx s.28, s.35) her ekranda var. Mesajın
 *          rengini ayarlayan kod her denetleyicide ayrı ayrı yazılsaydı biri unutulur,
 *          ekranlar birbirinden farklı davranırdı.
 * NEDEN  : Alt sınıflardaki çoklu catch'lerde genel "catch (AcilServisHatasi ex)" yalnızca
 *          çağrılan metot AcilServisHatasi'nın kendisini atabiliyorsa yazılır (ör. örnek veri
 *          üretimi). Metot yalnızca alt türleri atıyorsa ve hepsi yukarıda yakalanmışsa genel
 *          blok hiçbir zaman çalışmaz; derleyici onu "unreachable catch clause" diye uyarır.
 *
 * GERİ BİLDİRİM KURALI (bütün ekranlarda aynı):
 *   - Hata: formun altındaki sonuç etiketinde kırmızı (#C62828), alanın adıyla; alan
 *     alanHatasiGoster ile işaretlenir ve imleç İLK yanlış alana gider.
 *   - Başarı: aynı etikette mavi (basariGoster).
 *   - Kayıt hatası (VeriDosyasiHatasi): kayitHatasiGoster -> "Kaydedilemedi, işlem yapılmadı"
 *     ve liste yenilenir (yenile()).
 *   - Onay penceresi (onayIste) yalnızca geri alınamayan ya da başvuruyu kapatan işlemden önce.
 *   - Gerekçe gereken işlem (gerekceIste): en az uzunluk penceresinde denetlenir.
 *   - Boş liste ne olduğunu ve sıradaki adımı söyler (ör. "Triyaj bekleyen hasta yok. Yeni
 *     hasta Hasta kayıt ekranından açılır.").
 *   - Uyarı (alerji, aşılan süre hedefi, kimliği bilinmeyen hasta) triyaj rengiyle KARIŞMAZ:
 *     çerçeveli, açık sözcüklü işaret (isaretOlustur, ".isaret") ya da bant (".uyari-bandi").
 *
 * YENİ BİR EKRAN YAZARKEN:
 *   1) Denetleyici "extends EkranDenetleyici" olur.
 *   2) FXML'de fx:id="sonuc" olan bir Label bulunur (genellikle formun hemen altında).
 *   3) İşlemler getYonetim() üzerinden yapılır; yakalanan istisnanın mesajı hataGoster ile,
 *      başarı basariGoster ile yazılır.
 *   4) yardimMetni() yazılır (soyut; F1 yardım penceresinde görünür).
 *   5) İsteğe bağlı: ekranGoruntusuIcinHazirla() (belge görüntüsünün durumu); birden çok
 *      durum gerekiyorsa ekranGoruntusuIcinHazirla(String durum) da override edilir.
 *   6) Liste gösteren ekran yenile()'yi, formu olan ekran escTusunaBasildi()'yı override eder.
 */
public abstract class EkranDenetleyici {

    /** Ekranın altındaki sonuç etiketi; FXML'deki fx:id="sonuc" ile bağlanır. */
    @FXML
    private Label sonuc;

    /**
     * Rapordaki ekran görüntüsü alınmadan hemen önce çağrılır (yalnızca belge aracı EkranGoruntusu
     * çağırır). Ekran, kendisini anlamlı bir durumda göstermek için örnek bir seçim yapar ya da
     * alanları örnek değerlerle doldurur. Varsayılan gövde bir şey yapmaz; ekranlar override eder.
     */
    public void ekranGoruntusuIcinHazirla() {
    }

    /**
     * Ekran görüntüsü kipinde -Dekran.durum=... ile istenen durumu hazırlar (ör. "dolu",
     * "hatali", "pencere"). Varsayılan gövde durumun adına bakmaz ve parametresiz metodu
     * çağırır; birden çok durumu olan ekran bu metodu override eder, tanımadığı adlar için
     * super.ekranGoruntusuIcinHazirla(durum) çağırır.
     *
     * @param durum istenen durumun adı; durum verilmediyse boş metin
     */
    public void ekranGoruntusuIcinHazirla(String durum) {
        if (!durum.isEmpty()) {
            System.out.println("Ekran durumu tanınmadı, varsayılan durum hazırlanıyor: " + durum);
        }
        ekranGoruntusuIcinHazirla();
    }

    /**
     * Yardım penceresinde (F1) bu ekran için gösterilecek metin. Paragraflar boş satırla
     * ("\n\n") ayrılır. Soyut metot: bir ekranın ne işe yaradığını yalnızca ekranın kendisi
     * bilir; her alt sınıf gövdesini yazmak zorundadır. Ana pencere F1'de açık ekranın bu
     * metodunu çağırır; çalışan gövde ekranın gerçek sınıfınınkidir (dinamik bağlama).
     *
     * @return yardım metni
     */
    public abstract String yardimMetni();

    /**
     * Veri değiştiğinde ana pencere açık ekranı bununla yeniler (bkz. AnaPencereDenetleyici'nin
     * değişiklik dinleyicisi ve F5 tuşu). Varsayılan gövde boştur. Liste gösteren her ekran bunu
     * override eder; formu olan ekran yalnızca listesini yeniler, yazılmakta olan formu silmez
     * (ör. KayitDenetleyici açık başvuruları, MuayeneDenetleyici "Hastalarım" listesini yeniler,
     * tanı notu kalır).
     */
    public void yenile() {
    }

    /**
     * Ana pencere, kullanıcı Esc'e basınca açık ekranın bu metodunu çağırır. Formu olan ekran
     * formunu temizlemek için override eder; varsayılan gövde bir şey yapmaz. (Alt pencerelerde
     * Esc pencereyi kapatır; bu metot orada çağrılmaz.)
     */
    public void escTusunaBasildi() {
    }

    /**
     * @return uygulamanın tek yönetim nesnesi (Oturum sınıfından)
     */
    protected AcilServisYonetimi getYonetim() {
        return Oturum.getYonetim();
    }

    /**
     * Ekranın sonuç etiketine başarı mesajını mavi renkle yazar.
     *
     * @param mesaj kullanıcıya gösterilecek cümle
     */
    protected void basariGoster(String mesaj) {
        mesajYaz(sonuc, mesaj, false);
    }

    /**
     * Ekranın sonuç etiketine hata mesajını kırmızı renkle yazar.
     *
     * @param mesaj kullanıcıya gösterilecek cümle (istisnanın getMessage() değeri)
     */
    protected void hataGoster(String mesaj) {
        mesajYaz(sonuc, mesaj, true);
    }

    /** Ekranın sonuç etiketini boşaltır. */
    protected void mesajTemizle() {
        mesajYaz(sonuc, "", false);
    }

    /**
     * Hatayı alanın adıyla gösterir: alan kırmızı çerçeveyle işaretlenir, imleç alana gider,
     * mesaj sonuç etiketine kırmızıyla yazılır. Birden çok yanlış alan varsa İLK yanlış alan
     * için çağrılır (imleç oraya gitsin).
     *
     * @param alan  yanlış alan
     * @param mesaj alanın adını içeren cümle, ör. "Uzun bekleme eşiği 10 ile 1440 arasında olmalı."
     */
    protected void alanHatasiGoster(Control alan, String mesaj) {
        alanIsaretle(alan, true);
        alan.requestFocus();
        hataGoster(mesaj);
    }

    /**
     * Kayıt hatasını (VeriDosyasiHatasi) bütün ekranlarda aynı cümleyle gösterir ve ekranı
     * yeniler. Çekirdek böyle bir hatada işlemi bellekte ve diskte geri sarmıştır; ekrandaki
     * liste de işlemden önceki hali göstermelidir: yenile() ekranın listesini yeniden kurar,
     * yazılmakta olan form silinmez.
     *
     * @param ex çekirdeğin attığı istisna
     */
    protected void kayitHatasiGoster(VeriDosyasiHatasi ex) {
        yenile();
        hataGoster(Bicim.kaydedilemediMetni(ex.getMessage()));
    }

    /**
     * Onay penceresini açar ve kullanıcının cevabını bekler (bkz. OnayPenceresiDenetleyici).
     * Yalnızca geri alınamayan ya da bir başvuruyu kapatan işlemden önce kullanılır. Pencerede
     * Enter ve Esc vazgeçer; onay için düğmeye basılır (Alt + ilk harf).
     *
     * @param baslik      pencerenin başlığı, soru biçiminde, ör. "Yedek geri yüklensin mi?"
     * @param aciklama    ne olacağını anlatan cümleler
     * @param onayDugmesi onay düğmesinin yazısı (işin adı), ör. "Geri yükle"
     * @return kullanıcı onayladıysa true; vazgeçtiyse false
     */
    protected boolean onayIste(String baslik, String aciklama, String onayDugmesi) {
        return OnayPenceresiDenetleyici.sor(sahipOge(), baslik, aciklama, onayDugmesi);
    }

    /**
     * Gerekçe penceresini açar (bkz. GerekcePenceresiDenetleyici): metin en az uzunluğa
     * ulaşmadan pencere kapanmaz.
     *
     * @param baslik      pencerenin başlığı, ör. "Yeniden triyaj"
     * @param aciklama    ne olacağını anlatan cümleler
     * @param alanAdi     alanın adı, çekirdeğin hata mesajındakiyle aynı (ör. "Değişiklik nedeni")
     * @param enAzUzunluk en az karakter sayısı (ör. AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK);
     *                    0 ise alan isteğe bağlıdır
     * @param onayDugmesi onay düğmesinin yazısı, ör. "Kaydet"
     * @return yazılan metin (isteğe bağlı alanda boş olabilir); vazgeçildiyse null
     */
    protected String gerekceIste(String baslik, String aciklama, String alanAdi, int enAzUzunluk,
                                 String onayDugmesi) {
        return GerekcePenceresiDenetleyici.iste(sahipOge(), baslik, aciklama, alanAdi, enAzUzunluk, onayDugmesi);
    }

    /**
     * @return alt pencerelerin üstünde açılacağı öğe: ekranın sonuç etiketi (her ekranda var)
     */
    protected Node sahipOge() {
        return sonuc;
    }

    /**
     * Verilen etikete mesaj yazar. Bir ekranda birden çok form varsa (ör. hasta kaydı ve
     * hasta arama) her formun kendi sonuç etiketi bu metotla kullanılır.
     *
     * @param etiket mesajın yazılacağı etiket
     * @param mesaj  yazılacak cümle
     * @param hata   true ise kırmızı (hata), false ise mavi (başarı ya da bilgi)
     */
    protected static void mesajYaz(Label etiket, String mesaj, boolean hata) {
        // Aynı sınıf iki kez eklenmesin diye önce çıkarılır, gerekiyorsa yeniden eklenir.
        etiket.getStyleClass().remove("hata");
        if (hata) {
            etiket.getStyleClass().add("hata");
        }
        etiket.setText(mesaj);
    }

    /**
     * Düğmenin harf kısayolunu yazı olarak verir: düğme yazısının ilk harfi, başında "Alt + ". Onay ve
     * gerekçe pencereleri düğmenin yazısına "_" koyarak bu kısayolu kurar. Boşluklar bölünmez boşluktur
     * (\u00A0): satır sonunda "Alt +" ile harf ayrı satırlara düşmesin.
     *
     * @param dugmeYazisi düğmenin yazısı, ör. "Geri yükle"
     * @return ör. "Alt + G"
     */
    static String kisayolMetni(String dugmeYazisi) {
        return "Alt\u00A0+\u00A0" + dugmeYazisi.substring(0, 1);
    }

    /**
     * Uyarı işareti kurar: çerçeveli, büyük harfli kısa sözcük (ör. "SÜRE HEDEFİ AŞILDI",
     * "ALERJİ", "KİMLİĞİ BİLİNMİYOR", "öneriden az acil"). Triyaj rengi taşımaz; böylece
     * bir düzeyle karışmaz. Tabloya, karta ya da satıra eklenebilir.
     *
     * @param metin    işarette yazacak sözcük
     * @param aciklama fareyle üzerine gelince görünecek açıklama; gerekmiyorsa null
     * @return "isaret" stil sınıfını taşıyan etiket
     */
    protected static Label isaretOlustur(String metin, String aciklama) {
        Label isaret = new Label(metin);
        isaret.getStyleClass().add("isaret");
        isaret.setMinWidth(Control.USE_PREF_SIZE);
        if (aciklama != null) {
            isaret.setTooltip(new Tooltip(aciklama));
        }
        return isaret;
    }

    /**
     * Öğeyi gösterir ya da gizler. Gizlenen öğe yer de kaplamaz (managed false), böylece
     * altındaki öğeler yukarı kayar.
     *
     * @param oge    gösterilecek ya da gizlenecek öğe
     * @param goster true ise görünür
     */
    protected static void gosterGizle(Node oge, boolean goster) {
        oge.setVisible(goster);
        oge.setManaged(goster);
    }

    /**
     * Öğenin içinde bulunduğu kaydırma kutusunu (ana penceredeki içerik alanı) en alta kaydırır.
     * Uzun ekranın alt kısmının görüntüsünü almak ya da forma eklenen son satırı göstermek için.
     * Ekran yerleşmiş olmalıdır (ekran görüntüsü kipinde EkranGoruntusu bunu sağlar).
     *
     * @param oge ekrandaki herhangi bir öğe
     */
    protected static void icerigiEnAltaKaydir(Node oge) {
        icerigiKaydir(oge, 1.0);
    }

    /**
     * Öğenin içinde bulunduğu kaydırma kutusunu en üste kaydırır (ör. kayıttan sonra formun
     * üstündeki UYARI bandı görünsün diye).
     *
     * @param oge ekrandaki herhangi bir öğe
     */
    protected static void icerigiEnUsteKaydir(Node oge) {
        icerigiKaydir(oge, 0.0);
    }

    /**
     * Öğenin içinde bulunduğu ilk kaydırma kutusunu (ana penceredeki içerik alanı) verilen konuma
     * kaydırır. Öğe bir kaydırma kutusunda değilse bir şey yapmaz.
     *
     * @param oge   ekrandaki herhangi bir öğe
     * @param konum 0.0 en üst, 1.0 en alt
     */
    private static void icerigiKaydir(Node oge, double konum) {
        // Üst öğelere doğru yürünür; ilk ScrollPane içerik alanıdır (instanceof, Slide02 s.37).
        Parent ust = oge.getParent();
        while (ust != null && !(ust instanceof ScrollPane)) {
            ust = ust.getParent();
        }
        if (ust != null) {
            ((ScrollPane) ust).setVvalue(konum);
        }
    }

    /**
     * Alanı kırmızı çerçeveyle işaretler ya da işareti kaldırır.
     * Control, TextField, ComboBox ve DatePicker'ın ortak üst sınıfıdır; bu yüzden tek
     * metot hepsine yeter (çok biçimlilik, Slide02 s.29).
     *
     * @param alan   işaretlenecek alan
     * @param hatali true ise işaretlenir, false ise işaret kaldırılır
     */
    protected static void alanIsaretle(Control alan, boolean hatali) {
        alan.getStyleClass().remove("hatali");
        if (hatali) {
            alan.getStyleClass().add("hatali");
        }
    }
}

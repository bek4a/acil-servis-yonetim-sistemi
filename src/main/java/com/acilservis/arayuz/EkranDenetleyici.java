package com.acilservis.arayuz;

import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.fxml.FXML;
import javafx.scene.control.Control;
import javafx.scene.control.Label;

/*
 * DOSYA  : EkranDenetleyici.java
 * GÖREVİ : Bütün ekran denetleyicilerinin ortak üst sınıfıdır. Her ekranda aynı olan işleri
 *          bir kez yazar: yönetim nesnesine ulaşmak, ekranın altındaki "sonuc" etiketine
 *          başarı ya da hata mesajı yazmak, hatalı alanı kırmızı çerçeveyle işaretlemek.
 * KAVRAM : Soyut sınıf -> nesnesi oluşturulamaz; ortak kod burada, ekrana özgü olan
 *          ekranGoruntusuIcinHazirla() soyut bırakılır                   Slide04 s.4-10, NYP_4 s.10
 * KAVRAM : Kalıtım -> OzetDenetleyici, KayitDenetleyici ... bu sınıftan türer  Slide02 s.3
 * KAVRAM : protected -> metotları yalnızca alt sınıflar kullanır         Slide02 s.49-53
 * KAVRAM : @FXML alanı -> üst sınıftaki alan da FXML'deki fx:id="sonuc" ile doldurulur
 *                                                                         NYP_JavaFx s.30-33
 * SLAYT DIŞI: Control; TextField, ComboBox ve DatePicker'ın ortak üst sınıfı (alanIsaretle'de).
 * SLAYT DIŞI: initialize(). Labdaki denetleyicide yalnızca @FXML alanları ve olay metodu var.
 *          Alt sınıfların çoğu "@FXML public void initialize()" yazar: FXMLLoader, FXML'deki
 *          öğeleri oluşturup @FXML alanlarına koyduktan SONRA bu adlı metodu kendiliğinden
 *          çağırır. Yapıcı çalışırken alanlar henüz null olduğundan ekranın ilk doldurulması
 *          (liste, seçenekler, dinleyiciler) yapıcıda değil burada yapılır.
 * İLİŞKİ : Oturum (yönetim nesnesi), stil.css (".sonuc", ".sonuc.hata", ".hatali" sınıfları),
 *          AnaPencereDenetleyici (ekranı açar, rapor için ekranGoruntusuIcinHazirla'yı çağırır)
 * NEDEN  : Lab örneğindeki "sonuc" etiketi (NYP_JavaFx s.28, s.35) her ekranda var. Mesajın
 *          rengini ayarlayan kod her denetleyicide ayrı ayrı yazılsaydı biri unutulur,
 *          ekranlar birbirinden farklı davranırdı.
 * NEDEN  : Alt sınıflardaki çoklu catch'lerde genel "catch (AcilServisHatasi ex)" yalnızca
 *          çağrılan metot AcilServisHatasi'nın kendisini atabiliyorsa yazılır (ör. örnek veri
 *          üretimi). Metot yalnızca alt türleri atıyorsa ve hepsi yukarıda yakalanmışsa genel
 *          blok hiçbir zaman çalışmaz; derleyici onu "unreachable catch clause" diye uyarır.
 *
 * YENİ BİR EKRAN YAZARKEN:
 *   1) Denetleyici "extends EkranDenetleyici" olur.
 *   2) FXML'de fx:id="sonuc" olan bir Label bulunur (genellikle formun hemen altında).
 *   3) İşlemler getYonetim() üzerinden yapılır; yakalanan istisnanın mesajı hataGoster ile,
 *      başarı basariGoster ile yazılır.
 *   4) ekranGoruntusuIcinHazirla() yazılır (rapordaki ekran görüntüsünün durumu).
 */
public abstract class EkranDenetleyici {

    /** Ekranın altındaki sonuç etiketi; FXML'deki fx:id="sonuc" ile bağlanır. */
    @FXML
    private Label sonuc;

    /**
     * Rapordaki ekran görüntüsü alınmadan hemen önce çağrılır. Ekran, kendisini anlamlı bir
     * durumda göstermek için örnek bir seçim yapar ya da alanları örnek değerlerle doldurur.
     * Soyut metot: hangi durumun anlamlı olduğunu yalnızca ekranın kendisi bilir.
     */
    public abstract void ekranGoruntusuIcinHazirla();

    /**
     * Veri değiştiğinde ana pencere açık ekranı bununla yeniler (bkz. AnaPencereDenetleyici'nin
     * değişiklik dinleyicisi). Gövdesi boştur: formu olan ekranlar kendi işleminden sonra zaten
     * kendini yeniler ve yazılmakta olan formun silinmemesi gerekir. Yalnızca liste gösteren
     * ekranlar (Özet, Bekleme listesi) bunu override eder.
     */
    public void yenile() {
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

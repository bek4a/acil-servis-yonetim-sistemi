package com.acilservis.arayuz;

import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.yonetim.AcilServisYonetimi;
import javafx.application.HostServices;

import java.io.File;

/*
 * DOSYA  : Oturum.java
 * GÖREVİ : Bütün uygulamanın kullandığı TEK AcilServisYonetimi nesnesini saklar ve ekran
 *          denetleyicilerine verir. Bunun yanında açılıştan kalan ve ekranların bilmesi gereken
 *          birkaç bilgiyi tutar: verilerin okunamama nedeni, veri klasörünün kilidi başka bir
 *          programdaysa o istisna, giriş ekranında bir kez gösterilecek mesaj (ör. yedekten geri
 *          yüklendikten sonra), yükleme uyarılarının görülüp görülmediği, programın hangi kipte
 *          çalıştığı (sunum kipi, ekran görüntüsü kipi)
 *          ve açık olan ana pencere. Ayrıca bir klasörü bilgisayarın dosya yöneticisinde açma
 *          isteğini (rapor klasörü) JavaFX'in HostServices nesnesiyle gönderir.
 * KAVRAM : static alan ve static metot -> nesne oluşturmadan Oturum.getYonetim()
 *          diye çağrılır; alanın bütün uygulamada tek bir kopyası vardır  Slide01 s.41-43
 * KAVRAM : final sınıf -> bu sınıftan alt sınıf türetilemez             Slide02 s.55-56
 * KAVRAM : getter/setter ile kapsülleme                                 Slide01 s.47-54
 * SLAYT DIŞI: HostServices.showDocument; Application'ın verdiği, bir adresi (burada bir klasörün
 *          file: adresini) işletim sistemine açtıran nesne. Dış kütüphane gerekmez; java.awt.Desktop
 *          ise JavaFX iş parçacığından çağrılınca bazı sistemlerde takılabildiği için seçilmedi.
 * İLİŞKİ : AcilServisUygulamasi.init() nesneyi oluşturup setYonetim ile buraya koyar;
 *          EkranDenetleyici, GirisDenetleyici ve AnaPencereDenetleyici getYonetim ile alır.
 *          GirisDenetleyici yükleme hatasını, kilit istisnasını ve giriş mesajını gösterir;
 *          AnaPencereDenetleyici kendini setAnaPencere ile tanıtır (oturum kapatma ve kapanış).
 *          AcilServisUygulamasi.start setHostServices'i çağırır; NobetRaporuDenetleyici ve
 *          RaporlarDenetleyici klasoruAc'ı kullanır.
 * NEDEN  : Denetleyici nesnelerini biz değil FXMLLoader oluşturur ve bunu parametresiz
 *          yapıcıyla yapar; yapıcıya yönetim nesnesini geçiremeyiz. Her denetleyicinin
 *          load() sonrasında ayrıca bir setter ile doldurulması da her ekranda unutulabilecek
 *          bir adım olurdu. Bu yüzden tek nesne, static bir alanda tutulur; hangi ekran
 *          açılırsa açılsın aynı nesneye ulaşır. Böylece ekranlardan birinde açılan hasta
 *          kaydı öbür ekranda da görünür.
 */
public final class Oturum {

    /** Uygulamanın tek yönetim nesnesi; init() çalışana kadar null'dır. */
    private static AcilServisYonetimi yonetim;

    /** Açılışta veriler okunamadıysa nedeni; sorun yoksa null. */
    private static String yuklemeHatasi;

    /** Veri klasörü başka bir programda açıksa o istisna (sahibi, zamanı, eski mi); yoksa null. */
    private static VeriKilitliHatasi kilitHatasi;

    /** Giriş ekranında bir kez gösterilecek bilgi (ör. "yedek geri yüklendi"); yoksa null. */
    private static String girisMesaji;

    /**
     * Son yüklemenin uyarıları bir oturum açılarak görüldüyse true. Böylece her "Oturumu kapat"tan
     * sonra aynı eski uyarılar yeniden gösterilmez; yedekten geri yüklenince yeniden false olur.
     */
    private static boolean yuklemeUyarilariGoruldu;

    /** Program "sunum kipinde" (geçici klasör, sunum verisi) çalışıyorsa true. */
    private static boolean sunumKipi;

    /** Program ekran görüntüsü almak için çalışıyorsa true (alt pencereler beklemeden açılır). */
    private static boolean ekranGoruntusuKipi;

    /** Oturum açıkken ana pencerenin denetleyicisi; giriş ekranındayken null. */
    private static AnaPencereDenetleyici anaPencere;

    /** Uygulamanın HostServices nesnesi (klasör açmak için); start() çalışana kadar null. */
    private static HostServices hostServices;

    /** Yapıcı private: bu sınıftan nesne oluşturulmaz, yalnızca static üyeleri kullanılır. */
    private Oturum() {
    }

    /**
     * @return uygulamanın tek yönetim nesnesi
     */
    public static AcilServisYonetimi getYonetim() {
        return yonetim;
    }

    /**
     * Uygulama açılırken bir kez çağrılır.
     *
     * @param yeniYonetim init() içinde oluşturulan yönetim nesnesi
     */
    public static void setYonetim(AcilServisYonetimi yeniYonetim) {
        yonetim = yeniYonetim;
    }

    /**
     * @return açılışta verilerin okunamama nedeni; sorun yoksa null
     */
    public static String getYuklemeHatasi() {
        return yuklemeHatasi;
    }

    /**
     * @param mesaj verilerin neden okunamadığını anlatan cümle; sorun kalmadıysa null
     */
    public static void setYuklemeHatasi(String mesaj) {
        yuklemeHatasi = mesaj;
    }

    /** @return veri klasörünün kilidi başka bir programdaysa o istisna; değilse null */
    public static VeriKilitliHatasi getKilitHatasi() {
        return kilitHatasi;
    }

    /** @param hata yüklemede yakalanan kilit istisnası; kilit sorunu kalmadıysa null */
    public static void setKilitHatasi(VeriKilitliHatasi hata) {
        kilitHatasi = hata;
    }

    /**
     * Giriş ekranında bir kez gösterilecek mesajı verir ve siler (ikinci kez gösterilmesin).
     *
     * @return mesaj; yoksa null
     */
    public static String girisMesajiniAl() {
        String mesaj = girisMesaji;
        girisMesaji = null;
        return mesaj;
    }

    /** @param mesaj giriş ekranında bir kez gösterilecek cümle */
    public static void setGirisMesaji(String mesaj) {
        girisMesaji = mesaj;
    }

    /** @return son yüklemenin uyarıları bir oturum açılarak görüldüyse true */
    public static boolean isYuklemeUyarilariGoruldu() {
        return yuklemeUyarilariGoruldu;
    }

    /** @param goruldu uyarılar görüldüyse true; yeni bir yükleme olduysa false */
    public static void setYuklemeUyarilariGoruldu(boolean goruldu) {
        yuklemeUyarilariGoruldu = goruldu;
    }

    /** @return program sunum kipinde çalışıyorsa true */
    public static boolean isSunumKipi() {
        return sunumKipi;
    }

    /** @param kip sunum kipindeyse true */
    public static void setSunumKipi(boolean kip) {
        sunumKipi = kip;
    }

    /** @return program ekran görüntüsü kipinde çalışıyorsa true */
    public static boolean isEkranGoruntusuKipi() {
        return ekranGoruntusuKipi;
    }

    /** @param kip ekran görüntüsü kipindeyse true */
    public static void setEkranGoruntusuKipi(boolean kip) {
        ekranGoruntusuKipi = kip;
    }

    /** @return açık ana pencerenin denetleyicisi; oturum açık değilse null */
    public static AnaPencereDenetleyici getAnaPencere() {
        return anaPencere;
    }

    /** @param pencere açılan ana pencerenin denetleyicisi; oturum kapanınca null */
    public static void setAnaPencere(AnaPencereDenetleyici pencere) {
        anaPencere = pencere;
    }

    /** @param servisler Application.getHostServices() ile alınan nesne */
    public static void setHostServices(HostServices servisler) {
        hostServices = servisler;
    }

    /**
     * Klasörü bilgisayarın dosya yöneticisinde (Windows Gezgini, Finder ...) açması için işletim
     * sistemine gönderir. Gönderilip gönderilmediği bilinir, klasörün gerçekten açılıp açılmadığı
     * bilinemez; bu yüzden ekran yolu her zaman ayrıca yazar.
     *
     * @param klasor açılacak klasör
     * @return istek gönderildiyse true; klasör yoksa ya da HostServices hazır değilse false
     */
    public static boolean klasoruAc(File klasor) {
        if (hostServices == null || klasor == null || !klasor.isDirectory()) {
            return false;
        }
        // toURI: klasörün "file:/..." biçimindeki adresi; showDocument adresi sisteme açtırır.
        hostServices.showDocument(klasor.toURI().toString());
        return true;
    }
}

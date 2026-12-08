package com.acilservis.arayuz;

import com.acilservis.yonetim.AcilServisYonetimi;

/*
 * DOSYA  : Oturum.java
 * GÖREVİ : Bütün uygulamanın kullandığı TEK AcilServisYonetimi nesnesini saklar ve
 *          ekran denetleyicilerine verir. Veriler açılışta okunamadıysa hata mesajını da
 *          oturum açma ekranı gösterebilsin diye burada tutar.
 * KAVRAM : static alan ve static metot -> nesne oluşturmadan Oturum.getYonetim()
 *          diye çağrılır; alanın bütün uygulamada tek bir kopyası vardır  Slide01 s.41-43
 * KAVRAM : final sınıf -> bu sınıftan alt sınıf türetilemez             Slide02 s.55-56
 * KAVRAM : getter/setter ile kapsülleme                                 Slide01 s.47-54
 * İLİŞKİ : AcilServisUygulamasi.init() nesneyi oluşturup setYonetim ile buraya koyar;
 *          EkranDenetleyici, GirisDenetleyici ve AnaPencereDenetleyici getYonetim ile alır.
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
     * @param mesaj verilerin neden okunamadığını anlatan cümle
     */
    public static void setYuklemeHatasi(String mesaj) {
        yuklemeHatasi = mesaj;
    }
}

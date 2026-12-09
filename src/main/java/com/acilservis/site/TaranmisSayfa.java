package com.acilservis.site;

import java.util.ArrayList;

/*
 * DOSYA  : TaranmisSayfa.java
 * GÖREVİ : Tarayıcının (SiteTarayici) gezdiği tek bir sayfanın sonucunu tutar: adresi,
 *          açılıp açılmadığı, açıldıysa içindeki bağlantılar, açılamadıysa nedeni.
 * KAVRAM : Değişmez sınıf -> alanlar final ve private, setter yok; liste dışarıya
 *          kopyalanarak verilir                                         Slide01 s.57-59
 * KAVRAM : Aşırı yüklü yapıcılar -> açılan sayfa ve açılamayan sayfa için iki yapıcı  Slide02 s.24-26
 * KAVRAM : toString'i override etme                                     Slide02 s.27-28
 * İLİŞKİ : SiteTarayici bu nesneleri üretir; rapor ve sınama bunları okur.
 * NEDEN  : Açılamayan sayfa da bir sonuçtur (hatası saklanır): tarayıcı durmaz, raporda hangi
 *          sayfanın açılamadığı görünür.
 */
public final class TaranmisSayfa {

    private final String adres;
    private final boolean acildi;
    private final ArrayList<String> baglantilar;
    /** Açılamadıysa nedeni; açıldıysa boş metin. */
    private final String hata;

    /**
     * Açılan sayfa için.
     *
     * @param adres       sayfanın adresi
     * @param baglantilar sayfada bulunan bağlantılar (tam adres olarak)
     */
    public TaranmisSayfa(String adres, ArrayList<String> baglantilar) {
        this.adres = adres;
        this.acildi = true;
        this.baglantilar = new ArrayList<String>();
        for (int i = 0; i < baglantilar.size(); i++) {
            this.baglantilar.add(baglantilar.get(i));
        }
        this.hata = "";
    }

    /**
     * Açılamayan sayfa için.
     *
     * @param adres sayfanın adresi
     * @param hata  sayfanın neden açılamadığı
     */
    public TaranmisSayfa(String adres, String hata) {
        this.adres = adres;
        this.acildi = false;
        this.baglantilar = new ArrayList<String>();
        this.hata = hata;
    }

    /** @return sayfanın adresi */
    public String getAdres() {
        return adres;
    }

    /** @return sayfa açılıp okunduysa true */
    public boolean isAcildi() {
        return acildi;
    }

    /** @return sayfadaki bağlantıların kopyası; sayfa açılamadıysa boş liste */
    public ArrayList<String> getBaglantilar() {
        ArrayList<String> kopya = new ArrayList<String>();
        for (int i = 0; i < baglantilar.size(); i++) {
            kopya.add(baglantilar.get(i));
        }
        return kopya;
    }

    /** @return sayfanın neden açılamadığı; açıldıysa boş metin */
    public String getHata() {
        return hata;
    }

    /** @return ör. "file:/.../a.html (3 bağlantı)" ya da "file:/.../yok.html (AÇILAMADI: dosya yok)" */
    @Override
    public String toString() {
        if (acildi) {
            return adres + " (" + baglantilar.size() + " bağlantı)";
        }
        return adres + " (AÇILAMADI: " + hata + ")";
    }
}

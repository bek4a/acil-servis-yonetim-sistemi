package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : Hemsire.java
 * GÖREVİ : Acil servis hemşiresini temsil eder; triyaj yapar, gözlem yataklarını yönetir.
 *          Tebliğe göre triyajı, bu konuda eğitim almış sağlık personeli yapar (madde 8);
 *          bu yüzden her hemşirenin triyaj eğitimi alıp almadığı tutulur.
 * KAVRAM : Kalıtım ve soyut metotları override etme                     Slide02 s.21, Slide04 s.4
 * İLİŞKİ : Personel (üst sınıf)
 */
public class Hemsire extends Personel {

    /** Triyaj eğitimi aldı mı? Almadıysa triyaj yapamaz. */
    private boolean triyajYetkisi = true;

    public Hemsire() {
    }

    public Hemsire(String tcNo, String ad, String soyad, String sicilNo,
                   String kullaniciAdi, String sifre, boolean triyajYetkisi) throws GecersizVeriHatasi {
        super(tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre);
        this.triyajYetkisi = triyajYetkisi;
    }

    @Override
    public String rolAdi() {
        return "Hemşire";
    }

    @Override
    public String gorevTanimi() {
        return "Triyaj yapar, vital bulguları ölçer, gözlem yataklarını yönetir.";
    }

    /**
     * Hemşire, triyaj yetkisi varsa triyaj yapar; yatak yönetir ve ayrılan hastayı kaydedebilir;
     * yöneticiyse personel işlemlerini ve hatalı kayıt kapatmayı da yapar.
     *
     * @param islem Islem sınıfındaki sabitlerden biri
     * @return hemşire bu işlemi yapabiliyorsa true
     */
    @Override
    public boolean yapabilirMi(int islem) {
        if (islem == Islem.TRIYAJ) {
            return triyajYetkisi;
        }
        if (islem == Islem.YATAK_YONETIMI || islem == Islem.AYRILMA_KAYDI) {
            return true;
        }
        return (islem == Islem.PERSONEL_YONETIMI || islem == Islem.HATALI_KAYIT) && isYonetici();
    }

    @Override
    public String turKodu() {
        return "HEMSIRE";
    }

    @Override
    protected String ozelAlan() {
        // boolean değer metne çevrilerek dosyaya yazılır: "true" ya da "false"
        return String.valueOf(triyajYetkisi);
    }

    public boolean isTriyajYetkisi() {
        return triyajYetkisi;
    }

    public void setTriyajYetkisi(boolean triyajYetkisi) {
        this.triyajYetkisi = triyajYetkisi;
    }
}

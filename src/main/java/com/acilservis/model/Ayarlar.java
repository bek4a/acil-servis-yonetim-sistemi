package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : Ayarlar.java
 * GÖREVİ : Acil servisin kendi belirlediği yerel ayarları tutar. Bu değerler Tebliğ'den
 *          gelmez; her biri bir PROJE VARSAYIMI / YEREL AYARDIR ve yönetici değiştirebilir.
 *          Şimdilik tek ayar var: "uzun bekleme" uyarısının eşiği (dakika).
 * KAVRAM : Kapsülleme, denetimli setter                                 Slide01 s.47-54
 * KAVRAM : Cloneable -> AcilServisYonetimi işlemden önce kopya alır; alanlar yalnızca
 *          ilkel türde olduğu için sığ kopya yeterlidir                   Slide04 s.29-33
 * KAVRAM : Sabitler (static final)                                      Slide01 s.41-43
 * İLİŞKİ : veri.AyarDeposu (ayarlar.txt), AcilServisYonetimi (uzunBekleyenler).
 * NEDEN  : Klinik görünen hiçbir sayı Tebliğ'deymiş gibi koda gömülmez. Tebliğ'deki tek süre
 *          hedefleri Triyaj.hedefDakika'dadır (Kırmızı 1 ve 2); onun dışındaki her eşik burada,
 *          adıyla "yerel ayar" olarak durur.
 */
public class Ayarlar implements Cloneable {

    /**
     * Uzun bekleme eşiğinin varsayılanı, dakika. PROJE VARSAYIMI / YEREL AYAR: Tebliğ'de böyle
     * bir sayı yoktur; iki saat, "muayeneye alınmadan bu kadar bekleyen hasta gözden kaçmasın"
     * diye seçildi.
     */
    public static final int VARSAYILAN_UZUN_BEKLEME_DAKIKASI = 120;
    /** Eşiğin alabileceği en küçük değer, dakika (proje kararı). */
    public static final int UZUN_BEKLEME_EN_AZ = 10;
    /** Eşiğin alabileceği en büyük değer, dakika: bir gün (proje kararı). */
    public static final int UZUN_BEKLEME_EN_COK = 1440;

    /** Dosyadaki anahtar adı. */
    public static final String UZUN_BEKLEME_ANAHTARI = "uzunBeklemeEsigiDakika";

    private int uzunBeklemeEsigiDakika = VARSAYILAN_UZUN_BEKLEME_DAKIKASI;

    /** Varsayılan değerlerle ayarlar. */
    public Ayarlar() {
    }

    /** @return uzun bekleme eşiği, dakika (yerel ayar) */
    public int getUzunBeklemeEsigiDakika() {
        return uzunBeklemeEsigiDakika;
    }

    /**
     * @param dakika yeni eşik
     * @throws GecersizVeriHatasi değer UZUN_BEKLEME_EN_AZ ile UZUN_BEKLEME_EN_COK arasında değilse
     */
    public void setUzunBeklemeEsigiDakika(int dakika) throws GecersizVeriHatasi {
        if (dakika < UZUN_BEKLEME_EN_AZ || dakika > UZUN_BEKLEME_EN_COK) {
            throw new GecersizVeriHatasi("Uzun bekleme eşiği", String.valueOf(dakika),
                    UZUN_BEKLEME_EN_AZ + " ile " + UZUN_BEKLEME_EN_COK + " dakika arasında olmalı");
        }
        this.uzunBeklemeEsigiDakika = dakika;
    }

    /**
     * Ayarın kopyasını verir. Object.clone() alanları birebir kopyalar; burada yalnızca int
     * alan olduğu için bu kopya bağımsızdır.
     *
     * @return bağımsız kopya
     */
    @Override
    public Ayarlar clone() {
        try {
            return (Ayarlar) super.clone();
        }
        catch (CloneNotSupportedException ex) {
            // Sınıf Cloneable uyguladığı için buraya gelinmez; gelinirse program hatasıdır.
            throw new IllegalStateException("Ayarlar kopyalanamadı", ex);
        }
    }

    /** @return ör. "Uzun bekleme eşiği: 120 dk (yerel ayar, proje varsayımı)" */
    @Override
    public String toString() {
        return "Uzun bekleme eşiği: " + uzunBeklemeEsigiDakika + " dk (yerel ayar, proje varsayımı)";
    }
}

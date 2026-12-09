package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : Ayarlar.java
 * GÖREVİ : Acil servisin kendi belirlediği yerel ayarları tutar. Bu değerler Tebliğ'den
 *          gelmez; her biri bir PROJE VARSAYIMI / YEREL AYARDIR ve yönetici değiştirebilir.
 *          İki ayar var: "uzun bekleme" uyarısının eşiği (dakika) ve saklanacak en çok yedek sayısı.
 * KAVRAM : Kapsülleme, denetimli setter                                 Slide01 s.47-54
 * KAVRAM : Cloneable -> AcilServisYonetimi işlemden önce kopya alır; alanlar yalnızca
 *          ilkel türde olduğu için sığ kopya yeterlidir                   Slide04 s.29-33
 * KAVRAM : Sabitler (static final)                                      Slide01 s.41-43
 * İLİŞKİ : veri.AyarDeposu (ayarlar.txt), AcilServisYonetimi (uzunBekleyenler, yedek sayısı),
 *          yonetim.IslemOncesi (başarısız işlemde ayarları degerleriKopyala ile geri yükler).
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
    /** Eşiğin alabileceği en küçük değer, dakika (proje varsayımı). */
    public static final int UZUN_BEKLEME_EN_AZ = 10;
    /** Eşiğin alabileceği en büyük değer, dakika: bir gün (proje varsayımı). */
    public static final int UZUN_BEKLEME_EN_COK = 1440;

    /** Dosyadaki anahtar adı. */
    public static final String UZUN_BEKLEME_ANAHTARI = "uzunBeklemeEsigiDakika";

    /**
     * Saklanacak en çok yedek sayısının varsayılanı. PROJE VARSAYIMI / YEREL AYAR: Tebliğ'de
     * yoktur; günde bir otomatik yedekle yaklaşık on günü geriye dönük saklar.
     */
    public static final int VARSAYILAN_YEDEK_SAYISI = 10;
    /** En az iki: geri yüklemeden önce alınan güvenlik yedeği ile geri yüklenen yedek birlikte kalabilsin. */
    public static final int YEDEK_SAYISI_EN_AZ = 2;
    /** En çok yüz yedek (proje varsayımı; disk dolmasın). */
    public static final int YEDEK_SAYISI_EN_COK = 100;

    /** Dosyadaki anahtar adı. */
    public static final String YEDEK_SAYISI_ANAHTARI = "saklananYedekSayisi";

    private int uzunBeklemeEsigiDakika = VARSAYILAN_UZUN_BEKLEME_DAKIKASI;
    private int saklananYedekSayisi = VARSAYILAN_YEDEK_SAYISI;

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

    /** @return saklanacak en çok yedek sayısı (yerel ayar); fazlası en eskiden başlayarak silinir */
    public int getSaklananYedekSayisi() {
        return saklananYedekSayisi;
    }

    /**
     * @param sayi saklanacak en çok yedek sayısı
     * @throws GecersizVeriHatasi değer YEDEK_SAYISI_EN_AZ ile YEDEK_SAYISI_EN_COK arasında değilse
     */
    public void setSaklananYedekSayisi(int sayi) throws GecersizVeriHatasi {
        if (sayi < YEDEK_SAYISI_EN_AZ || sayi > YEDEK_SAYISI_EN_COK) {
            throw new GecersizVeriHatasi("Saklanan yedek sayısı", String.valueOf(sayi),
                    YEDEK_SAYISI_EN_AZ + " ile " + YEDEK_SAYISI_EN_COK + " arasında olmalı");
        }
        this.saklananYedekSayisi = sayi;
    }

    /**
     * Başka bir ayar nesnesinin bütün değerlerini bu nesneye kopyalar. Kaydı başarısız olan
     * işlem geri sarılırken kullanılır: nesnenin kendisi aynı kalır (ona başka yerlerden de
     * ulaşılır), yalnızca değerleri işlem öncesine döner. Kaynak zaten geçerli bir Ayarlar
     * nesnesi olduğu için değerler yeniden denetlenmez.
     *
     * @param kaynak değerleri alınacak ayarlar (ör. işlemden önce alınan clone() kopyası)
     */
    public void degerleriKopyala(Ayarlar kaynak) {
        this.uzunBeklemeEsigiDakika = kaynak.uzunBeklemeEsigiDakika;
        this.saklananYedekSayisi = kaynak.saklananYedekSayisi;
    }

    /**
     * Ayarın kopyasını verir. Object.clone() alanları birebir kopyalar; burada yalnızca int
     * alanlar olduğu için bu kopya bağımsızdır.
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

    /** @return ör. "Uzun bekleme eşiği: 120 dk, saklanan yedek: 10 (yerel ayar, proje varsayımı)" */
    @Override
    public String toString() {
        return "Uzun bekleme eşiği: " + uzunBeklemeEsigiDakika + " dk, saklanan yedek: " + saklananYedekSayisi
                + " (yerel ayar, proje varsayımı)";
    }
}

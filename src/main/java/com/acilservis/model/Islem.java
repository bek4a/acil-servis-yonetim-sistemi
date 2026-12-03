package com.acilservis.model;

/*
 * DOSYA  : Islem.java
 * GÖREVİ : Yetki denetiminde kullanılan işlem kodlarını tutar. Her personel alt sınıfı
 *          yapabilirMi(islem) metodunda bu kodlara bakarak "evet" ya da "hayır" der.
 * KAVRAM : Sabitler (static final)                                      Slide01 s.41-43
 * İLİŞKİ : Personel.yapabilirMi ve alt sınıflardaki override edilmiş halleri
 */
public final class Islem {

    /** Hasta kaydı açma. */
    public static final int HASTA_KAYDI = 1;
    /** Triyaj yapma. */
    public static final int TRIYAJ = 2;
    /** Muayene etme ve çıkış kararı verme. */
    public static final int MUAYENE = 3;
    /** Gözlem yatağı atama ve boşaltma. */
    public static final int YATAK_YONETIMI = 4;
    /** Personel ekleme ve düzenleme, rapor alma (yalnızca yönetici yetkisiyle). */
    public static final int PERSONEL_YONETIMI = 5;

    private Islem() {
    }

    /**
     * @param islem işlem kodu
     * @return hata mesajlarında kullanılacak ad
     */
    public static String adiniVer(int islem) {
        switch (islem) {
            case HASTA_KAYDI:
                return "hasta kaydı";
            case TRIYAJ:
                return "triyaj";
            case MUAYENE:
                return "muayene";
            case YATAK_YONETIMI:
                return "yatak yönetimi";
            case PERSONEL_YONETIMI:
                return "personel yönetimi";
            default:
                return "bilinmeyen işlem";
        }
    }
}

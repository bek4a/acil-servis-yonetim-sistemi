package com.acilservis.model;

/*
 * DOSYA  : Islem.java
 * GÖREVİ : Yetki denetiminde kullanılan işlem kodlarını tutar. Her personel alt sınıfı
 *          yapabilirMi(islem) metodunda bu kodlara bakarak "evet" ya da "hayır" der.
 * KAVRAM : Sabitler (static final)                                      Slide01 s.41-43
 * İLİŞKİ : Personel.yapabilirMi ve alt sınıflardaki override edilmiş halleri
 * NEDEN  : Kim neyi yapar (proje kararı, rollerin günlük işine göre):
 *          - "muayene olmadan ayrıldı" kaydını hastanın gittiğini fark eden herkes (kayıt
 *            görevlisi, hemşire, doktor) girebilir: AYRILMA_KAYDI,
 *          - "tedaviyi reddetti" kaydını hekim girer; hastayı bilgilendiren odur: MUAYENE,
 *          - "hatalı kayıt" kapanışını kaydı açan kayıt görevlisi ya da yönetici yapar: HATALI_KAYIT,
 *          - kimliği bilinmeyen hastaya gerçek kimliğin bağlanması kayıt işidir: HASTA_KAYDI.
 */
public final class Islem {

    /** Hasta kaydı açma (kimlik bağlama da bu yetkiyle yapılır). */
    public static final int HASTA_KAYDI = 1;
    /** Triyaj yapma ve yeniden triyaj. */
    public static final int TRIYAJ = 2;
    /** Muayene etme, çıkış kararı ve tedavi reddi kaydı. */
    public static final int MUAYENE = 3;
    /** Gözlem yatağı atama ve boşaltma. */
    public static final int YATAK_YONETIMI = 4;
    /** Personel ekleme ve düzenleme, rapor alma, yerel ayarlar (yalnızca yönetici yetkisiyle). */
    public static final int PERSONEL_YONETIMI = 5;
    /** Kayıtlı hastanın muayene olmadan ayrıldığını kaydetme. */
    public static final int AYRILMA_KAYDI = 6;
    /** Yanlışlıkla açılmış başvuruyu "hatalı kayıt" olarak kapatma. */
    public static final int HATALI_KAYIT = 7;

    /** Yalnızca sabit taşır; nesnesi oluşturulmasın diye yapıcı private. */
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
            case AYRILMA_KAYDI:
                return "muayene olmadan ayrılma kaydı";
            case HATALI_KAYIT:
                return "hatalı kayıt kapatma";
            default:
                return "bilinmeyen işlem";
        }
    }
}

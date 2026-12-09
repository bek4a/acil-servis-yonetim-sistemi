package com.acilservis.model;

/*
 * DOSYA  : Durum.java
 * GÖREVİ : Bir başvurunun acil servisteki aşamalarının kodlarını ve adlarını tutar.
 *          Hasta sırasıyla şu aşamalardan geçer:
 *          triyaj bekliyor -> muayene bekliyor -> muayenede -> (gözlemde) -> taburcu / sevk / yatış
 *          Gerçekte her başvuru bu yolu sonuna kadar yürümez; üç kapanış daha vardır:
 *          - muayene olmadan ayrıldı: kayıtlı hasta muayeneye çağrılmadan bekleme alanından gitti,
 *          - tedaviyi reddetti: hekim bilgilendirdikten sonra hasta tedaviyi kabul etmedi,
 *          - hatalı kayıt: başvuru yanlışlıkla açıldı (yanlış hasta, ikinci kez açılmış kayıt).
 *          Hiçbir başvuru silinmez; yanlış açılan da "hatalı kayıt" olarak, nedeniyle kapanır.
 * KAVRAM : Sabitler (static final) ve static metot                      Slide01 s.41-43
 * KAVRAM : switch-case ile ad seçme                                     NYP-hafta1 s.15-16
 * KAVRAM : final sınıf                                                  Slide02 s.56
 * İLİŞKİ : Basvuru (durum alanı ve geçiş kuralları), ekranlar ve konsol (Durum.adiniVer),
 *          BasvuruDeposu (dosyadaki durum kodu).
 * NEDEN  : Kodlar 0'dan başlayıp boşluksuz artar; ekranlar durum listesini "0'dan
 *          DURUM_SAYISI - 1'e kadar" diye kurar ve seçilen sıradan kodu bulur. Yeni kodlar bu
 *          yüzden sona eklendi; eski dosyalardaki 0-6 kodlarının anlamı değişmedi.
 */
public final class Durum {

    public static final int TRIYAJ_BEKLIYOR = 0;
    public static final int MUAYENE_BEKLIYOR = 1;
    public static final int MUAYENEDE = 2;
    public static final int GOZLEMDE = 3;
    public static final int TABURCU = 4;
    public static final int SEVK = 5;
    public static final int YATIS = 6;
    /** Kayıtlı hasta muayene edilmeden bekleme alanından ayrıldı. */
    public static final int AYRILDI = 7;
    /** Hasta, hekim bilgilendirdikten sonra tedaviyi reddetti. */
    public static final int TEDAVI_RET = 8;
    /** Başvuru yanlışlıkla açılmıştı; silinmez, nedeniyle birlikte bu durumda kapanır. */
    public static final int HATALI_KAYIT = 9;

    /** Tanımlı durum sayısı; kodlar 0 ile DURUM_SAYISI - 1 arasındadır. */
    public static final int DURUM_SAYISI = 10;

    /** Yalnızca sabit ve static metot taşıdığı için nesnesi oluşturulmaz. */
    private Durum() {
    }

    /**
     * @param durum durum kodu
     * @return kod tanımlı durumlardan biriyse true
     */
    public static boolean gecerliMi(int durum) {
        return durum >= TRIYAJ_BEKLIYOR && durum < DURUM_SAYISI;
    }

    /**
     * @param durum durum kodu
     * @return başvuru kapandıysa (taburcu, sevk, yatış, ayrıldı, tedavi reddi, hatalı kayıt) true
     */
    public static boolean kapaliMi(int durum) {
        return cikisKarariMi(durum) || durum == AYRILDI || durum == TEDAVI_RET || durum == HATALI_KAYIT;
    }

    /**
     * Hekimin muayene sonunda verdiği çıkış kararlarından biri mi? Basvuru.kapat yalnızca
     * bunları kabul eder; öbür kapanışların kendi metotları vardır.
     *
     * @param durum durum kodu
     * @return taburcu, sevk ya da yatışsa true
     */
    public static boolean cikisKarariMi(int durum) {
        return durum == TABURCU || durum == SEVK || durum == YATIS;
    }

    /**
     * Bu durumdaki başvuru bir hekim tarafından muayeneye alınmış mıdır? Dosyadan okurken
     * "doktor alanı dolu olmalı" denetimi buna bakar.
     *
     * @param durum durum kodu
     * @return muayenede, gözlemde, taburcu, sevk, yatış ya da tedavi reddiyse true
     */
    public static boolean muayeneEdildiMi(int durum) {
        return durum == MUAYENEDE || durum == GOZLEMDE || cikisKarariMi(durum) || durum == TEDAVI_RET;
    }

    /**
     * @param durum durum kodu
     * @return ekranda gösterilecek ad
     */
    public static String adiniVer(int durum) {
        switch (durum) {
            case TRIYAJ_BEKLIYOR:
                return "Triyaj bekliyor";
            case MUAYENE_BEKLIYOR:
                return "Muayene bekliyor";
            case MUAYENEDE:
                return "Muayenede";
            case GOZLEMDE:
                return "Gözlemde";
            case TABURCU:
                return "Taburcu edildi";
            case SEVK:
                return "Sevk edildi";
            case YATIS:
                return "Servise yatırıldı";
            case AYRILDI:
                return "Muayene olmadan ayrıldı";
            case TEDAVI_RET:
                return "Tedaviyi reddetti";
            case HATALI_KAYIT:
                return "Hatalı kayıt";
            default:
                return "Bilinmiyor";
        }
    }
}

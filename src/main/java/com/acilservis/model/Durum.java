package com.acilservis.model;

/*
 * DOSYA  : Durum.java
 * GÖREVİ : Bir başvurunun acil servisteki aşamalarının kodlarını ve adlarını tutar.
 *          Hasta sırasıyla şu aşamalardan geçer:
 *          triyaj bekliyor -> muayene bekliyor -> muayenede -> (gözlemde) -> taburcu / sevk / yatış
 * KAVRAM : Sabitler (static final) ve static metot                      Slide01 s.41-43
 * KAVRAM : final sınıf                                                  Slide02 s.56
 */
public final class Durum {

    public static final int TRIYAJ_BEKLIYOR = 0;
    public static final int MUAYENE_BEKLIYOR = 1;
    public static final int MUAYENEDE = 2;
    public static final int GOZLEMDE = 3;
    public static final int TABURCU = 4;
    public static final int SEVK = 5;
    public static final int YATIS = 6;

    /** Yalnızca sabit ve static metot taşıdığı için nesnesi oluşturulmaz. */
    private Durum() {
    }

    /**
     * @param durum durum kodu
     * @return başvuru kapandıysa (taburcu, sevk ya da yatış) true
     */
    public static boolean kapaliMi(int durum) {
        return durum == TABURCU || durum == SEVK || durum == YATIS;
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
            default:
                return "Bilinmiyor";
        }
    }
}

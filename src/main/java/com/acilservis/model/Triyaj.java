package com.acilservis.model;

/*
 * DOSYA  : Triyaj.java
 * GÖREVİ : Triyaj düzeylerinin kodlarını ve adlarını tek yerde tutar.
 * KAYNAK : Sağlık Bakanlığı, "Yataklı Sağlık Tesislerinde Acil Servis Hizmetlerinin Uygulama
 *          Usul ve Esasları Hakkında Tebliğ" (Resmî Gazete 13.09.2022, sayı 31952), Ek-4
 *          "Renk Kodlaması ve Triyaj Uygulaması": üç renk, beş düzey.
 * KAVRAM : Sabitler -> static final, adı BÜYÜK_HARF                     Slide01 s.41-43
 * KAVRAM : static metot -> nesne oluşturmadan Triyaj.adiniVer(kod)      Slide01 s.41-43
 * KAVRAM : final sınıf -> alt sınıfı türetilemez                        Slide02 s.56
 * NEDEN  : Kodlar küçükten büyüğe öncelik sırasındadır (1 en acil). Böylece bekleme
 *          sırası yalnızca iki sayıyı karşılaştırarak kurulabilir.
 */
public final class Triyaj {

    /** Triyaj henüz yapılmadı. */
    public static final int YAPILMADI = 0;
    /** Kırmızı, kategori 1: hayatı tehdit eden, hiç bekletilmeden kırmızı alana alınan durumlar. */
    public static final int KIRMIZI_1 = 1;
    /** Kırmızı, kategori 2: 10 dakika içinde değerlendirilip tedavi edilmesi gereken durumlar. */
    public static final int KIRMIZI_2 = 2;
    /** Sarı, kategori 1: hayatı tehdit etme olasılığı, uzuv kaybı riski olan durumlar. */
    public static final int SARI_1 = 3;
    /** Sarı, kategori 2: orta ve uzamış dönem belirtileri olan, ciddiyet potansiyeli taşıyan durumlar. */
    public static final int SARI_2 = 4;
    /** Yeşil: genel durumu stabil, beklemesi hayati tehdit oluşturmayacak basit sağlık sorunları. */
    public static final int YESIL = 5;

    /** Yapıcı private: bu sınıftan nesne oluşturmanın anlamı yok, yalnızca sabit ve static metot taşır. */
    private Triyaj() {
    }

    /**
     * @param kod denetlenecek triyaj kodu
     * @return kod beş düzeyden biriyse true (YAPILMADI geçerli bir düzey sayılmaz)
     */
    public static boolean gecerliMi(int kod) {
        return kod >= KIRMIZI_1 && kod <= YESIL;
    }

    /**
     * @param kod triyaj kodu
     * @return ekranda gösterilecek tam ad, ör. "Kırmızı (kategori 1)"
     */
    public static String adiniVer(int kod) {
        // Lab 1'deki switch-case yapısı (NYP-hafta1 s.15-16)
        switch (kod) {
            case KIRMIZI_1:
                return "Kırmızı (kategori 1)";
            case KIRMIZI_2:
                return "Kırmızı (kategori 2)";
            case SARI_1:
                return "Sarı (kategori 1)";
            case SARI_2:
                return "Sarı (kategori 2)";
            case YESIL:
                return "Yeşil";
            default:
                return "Triyaj bekliyor";
        }
    }

    /**
     * @param kod triyaj kodu
     * @return yalnızca rengin adı: "Kırmızı", "Sarı", "Yeşil"; triyaj yapılmadıysa "Belirsiz"
     */
    public static String renkAdi(int kod) {
        if (kod == KIRMIZI_1 || kod == KIRMIZI_2) {
            return "Kırmızı";
        }
        else if (kod == SARI_1 || kod == SARI_2) {
            return "Sarı";
        }
        else if (kod == YESIL) {
            return "Yeşil";
        }
        else {
            return "Belirsiz";
        }
    }
}

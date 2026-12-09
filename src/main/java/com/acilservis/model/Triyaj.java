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
 * İLİŞKİ : Basvuru (triyaj kodu), triyaj.TriyajKurali (önerilen düzey), ekranlar ve konsol
 *          (Triyaj.adiniVer, hedefMetni), pano (renk ve sıra).
 * NEDEN  : Kodlar küçükten büyüğe öncelik sırasındadır (1 en acil). Böylece bekleme
 *          sırası yalnızca iki sayıyı karşılaştırarak kurulabilir.
 * NEDEN  : Süre hedefi (hedefDakika) yalnızca Ek-4'te yazan sayıları verir: Kırmızı kategori 1
 *          "hiç bekletilmeden" kırmızı alana alınır, Kırmızı kategori 2 "10 dakika içerisinde"
 *          değerlendirilip tedavi edilmelidir. Sarı ve Yeşil için Ek-4 dakika vermez; bu düzeyler
 *          için HEDEF_YOK döner, program kendinden bir sayı uydurmaz. Sürenin neyden ölçüleceğini
 *          Ek-4 yazmaz; bu projede hastanın gelişinden ölçülür (proje yorumu, en temkinli okuma).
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

    /** hedefDakika'nın "Tebliğde bu düzey için süre hedefi yok" anlamındaki dönüş değeri. */
    public static final int HEDEF_YOK = -1;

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
     * Düzeyin Ek-4'teki süre hedefini (dakika) verir. Ek-4 sürenin hangi andan ölçüleceğini
     * yazmaz; sürenin gelişten muayeneye kadar ölçülmesi proje yorumudur (bkz. dosya başı NEDEN).
     * KAYNAK: Tebliğ Ek-4, Kırmızı kategori 1 "hiç bekletilmeden kırmızı alana alınır" -> 0;
     *         Tebliğ Ek-4, Kırmızı kategori 2 "10 dakika içerisinde değerlendirilip tedavi
     *         edilmesi gerekli durumlar" -> 10. Sarı ve Yeşil için Ek-4 dakika vermez.
     *
     * @param kod triyaj kodu
     * @return hedef dakika; Ek-4 bu düzey için sayı vermiyorsa (ya da triyaj yapılmadıysa) HEDEF_YOK
     */
    public static int hedefDakika(int kod) {
        switch (kod) {
            case KIRMIZI_1:
                return 0;
            case KIRMIZI_2:
                return 10;
            default:
                return HEDEF_YOK;
        }
    }

    /**
     * Süre hedefini ekranda gösterilecek cümleye çevirir.
     *
     * @param kod triyaj kodu
     * @return ör. "10 dakika içinde (Tebliğ Ek-4)"; hedef yoksa "Tebliğde süre hedefi yok"
     */
    public static String hedefMetni(int kod) {
        int hedef = hedefDakika(kod);
        if (hedef == HEDEF_YOK) {
            return "Tebliğde süre hedefi yok";
        }
        else if (hedef == 0) {
            return "Hiç bekletilmeden (Tebliğ Ek-4)";
        }
        else {
            return hedef + " dakika içinde (Tebliğ Ek-4)";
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

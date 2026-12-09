package com.acilservis.yonetim;

import java.util.Arrays;

/*
 * DOSYA  : SureIstatistigi.java
 * GÖREVİ : Bir grup sürenin (ör. Kırmızı 2 hastalarda gelişten muayeneye geçen dakikalar) kaç
 *          tane olduğunu, medyanını, ortalamasını, en kısasını ve en uzununu tutan küçük bir
 *          sonuç nesnesidir. Ekranlar ve raporlar bu sayıları yalnızca okur.
 * KAVRAM : Değişmez sınıf -> final alanlar, setter yok                     Slide01 s.57-59
 * KAVRAM : Arrays.sort ile sıralama (medyan için)                         Slide04 s.27
 * KAVRAM : static fabrika metodu -> nesne hesapla(...) ile kurulur        Slide01 s.41-43
 * KAVRAM : Math.sqrt -> standart sapma (varyansın karekökü)            JavaInterface s.8
 * İLİŞKİ : IstatistikHesaplayici (oluşturur), RaporHazirlayici (rapora yazar).
 * NEDEN  : Medyan, sıralanmış listenin ortasındaki değerdir; ortalamadan farkı, birkaç çok uzun
 *          bekleyişin onu büyütmemesidir. Ör. 5, 6, 7, 8, 120 dakikada ortalama 29,2 dakika
 *          "herkes yarım saat bekledi" gibi görünür; medyan 7 dakika ise hastaların yarısının
 *          7 dakikadan az beklediğini doğru söyler. Bu yüzden ikisi birlikte verilir.
 *          Adet çiftse ortadaki iki değerin ortalaması alınır (5, 6, 7, 8 -> 6,5).
 * NEDEN  : Standart sapma sürelerin ortalamadan ne kadar dağıldığını söyler: küçükse hastalar
 *          birbirine yakın sürelerde, büyükse kimi çok kısa kimi çok uzun beklemiştir. Nöbetin
 *          kendi hastaları anlatıldığı için n'ye bölünür (örneklem değil, hastaların tamamı).
 */
public final class SureIstatistigi {

    /** Hiç süre yoksa medyan, ortalama, en kısa ve en uzunun değeri. */
    public static final double VERI_YOK = -1;

    private final int adet;
    private final double medyan;
    private final double ortalama;
    private final long enKisa;
    private final long enUzun;
    private final double standartSapma;

    /**
     * private: nesne yalnızca hesapla() ile kurulur; hesaplanmamış değerlerle nesne olmaz.
     *
     * @param adet     süre sayısı
     * @param medyan   medyan, dakika
     * @param ortalama ortalama, dakika
     * @param enKisa   en kısa süre, dakika
     * @param enUzun   en uzun süre, dakika
     * @param standartSapma standart sapma, dakika
     */
    private SureIstatistigi(int adet, double medyan, double ortalama, long enKisa, long enUzun,
                            double standartSapma) {
        this.adet = adet;
        this.medyan = medyan;
        this.ortalama = ortalama;
        this.enKisa = enKisa;
        this.enUzun = enUzun;
        this.standartSapma = standartSapma;
    }

    /**
     * Sürelerden istatistiği hesaplar.
     * AKIŞ:
     *   1) süre yoksa "veri yok" nesnesi döner,
     *   2) dizinin ilk "adet" elemanı yeni bir diziye kopyalanır (verilen dizi değişmesin) ve
     *      Arrays.sort ile küçükten büyüğe sıralanır,
     *   3) medyan ortadan, en kısa ve en uzun iki uçtan okunur, ortalama toplamdan hesaplanır,
     *   4) standart sapma: farkların karelerinin ortalamasının karekökü (Math.sqrt).
     *
     * @param sureler süreler, dakika (dizi adet'ten uzun olabilir; fazlası kullanılmaz)
     * @param adet    dizideki geçerli süre sayısı
     * @return değişmez istatistik nesnesi
     */
    public static SureIstatistigi hesapla(long[] sureler, int adet) {
        if (adet == 0) {
            return new SureIstatistigi(0, VERI_YOK, VERI_YOK, (long) VERI_YOK, (long) VERI_YOK, VERI_YOK);
        }
        long[] sirali = new long[adet];
        long toplam = 0;
        for (int i = 0; i < adet; i++) {
            sirali[i] = sureler[i];
            toplam += sureler[i];
        }
        Arrays.sort(sirali);
        double medyan;
        if (adet % 2 == 1) {
            medyan = sirali[adet / 2];
        }
        else {
            // Çift adette ortadaki iki değer: (adet/2 - 1) ve (adet/2) indisleri.
            medyan = (sirali[adet / 2 - 1] + sirali[adet / 2]) / 2.0;
        }
        double ortalama = (double) toplam / adet;
        double kareToplami = 0;
        for (int i = 0; i < adet; i++) {
            kareToplami += (sirali[i] - ortalama) * (sirali[i] - ortalama);
        }
        return new SureIstatistigi(adet, medyan, ortalama, sirali[0], sirali[adet - 1],
                Math.sqrt(kareToplami / adet));
    }

    /** @return süre sayısı */
    public int getAdet() {
        return adet;
    }

    /** @return medyan, dakika; süre yoksa VERI_YOK */
    public double getMedyan() {
        return medyan;
    }

    /** @return ortalama, dakika; süre yoksa VERI_YOK */
    public double getOrtalama() {
        return ortalama;
    }

    /** @return en kısa süre, dakika; süre yoksa -1 */
    public long getEnKisa() {
        return enKisa;
    }

    /** @return en uzun süre, dakika; süre yoksa -1 */
    public long getEnUzun() {
        return enUzun;
    }

    /** @return standart sapma, dakika; süre yoksa VERI_YOK */
    public double getStandartSapma() {
        return standartSapma;
    }

    /** @return ör. "45,4 dk" ya da "veri yok" (raporun özetinde ayrı bir sayı olarak yazılır) */
    public String standartSapmaMetni() {
        if (adet == 0) {
            return "veri yok";
        }
        return birOndalik(standartSapma) + " dk";
    }

    /** @return süre varsa true */
    public boolean veriVarMi() {
        return adet > 0;
    }

    /** @return ör. "medyan 7 dk, ortalama 29,2 dk (5 hasta)" ya da "veri yok" */
    @Override
    public String toString() {
        if (adet == 0) {
            return "veri yok";
        }
        return "medyan " + birOndalik(medyan) + " dk, ortalama " + birOndalik(ortalama) + " dk (" + adet + " hasta)";
    }

    /**
     * Sayıyı bir ondalık haneyle, Türkçedeki gibi virgülle yazar; tam sayıysa ondalıksız.
     *
     * @param sayi yazılacak sayı
     * @return ör. 29.2 -> "29,2", 7.0 -> "7"
     */
    private static String birOndalik(double sayi) {
        long onda = Math.round(sayi * 10);
        if (onda % 10 == 0) {
            return String.valueOf(onda / 10);
        }
        return (onda / 10) + "," + (onda % 10);
    }
}

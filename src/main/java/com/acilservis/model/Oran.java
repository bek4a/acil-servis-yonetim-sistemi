package com.acilservis.model;

/*
 * DOSYA  : Oran.java
 * GÖREVİ : "12 yataktan 7'si dolu" gibi bir oranı pay ve payda olarak tutar; yatak
 *          doluluğunu ve triyaj renklerinin dağılımını göstermek için kullanılır.
 * KAVRAM : Slayttaki Rational sınıfının karşılığı: soyut Number sınıfından türer,
 *          Comparable uygular, değişmezdir                              Slide04 s.38, s.11
 * KAVRAM : Soyut sınıfın (Number) soyut metotlarını override etme: intValue, longValue,
 *          floatValue, doubleValue                                      Slide04 s.11
 * KAVRAM : Değişmez sınıf                                               Slide01 s.57-59
 * İLİŞKİ : Özet ekranı ve günlük rapor kullanır.
 */
public final class Oran extends Number implements Comparable<Oran> {

    private final int pay;
    private final int payda;

    /**
     * @param pay   sayılan miktar, ör. dolu yatak sayısı
     * @param payda toplam, ör. toplam yatak sayısı
     * @throws IllegalArgumentException payda sıfır ya da negatifse, pay negatifse (program hatası
     *                                  olduğu için kontrolsüz istisna, Slide03 s.12)
     */
    public Oran(int pay, int payda) {
        if (payda <= 0) {
            throw new IllegalArgumentException("Payda sıfırdan büyük olmalı: " + payda);
        }
        if (pay < 0) {
            throw new IllegalArgumentException("Pay negatif olamaz: " + pay);
        }
        this.pay = pay;
        this.payda = payda;
    }

    public int getPay() {
        return pay;
    }

    public int getPayda() {
        return payda;
    }

    /** @return oranın yüzde karşılığı, en yakın tam sayıya yuvarlanmış */
    public int yuzde() {
        return (int) Math.round(doubleValue() * 100);
    }

    // Number sınıfının dört soyut metodu:

    @Override
    public int intValue() {
        return (int) doubleValue();
    }

    @Override
    public long longValue() {
        return (long) doubleValue();
    }

    @Override
    public float floatValue() {
        return (float) doubleValue();
    }

    @Override
    public double doubleValue() {
        // Tam sayı bölmesi kesirli kısmı atar; bu yüzden pay önce double'a çevrilir.
        return (double) pay / payda;
    }

    /** İki oranı büyüklüklerine göre karşılaştırır (paydalar farklı olabilir). */
    @Override
    public int compareTo(Oran diger) {
        // a/b ile c/d karşılaştırması: a*d ile c*b karşılaştırılır; bölme hatası oluşmaz.
        long sol = (long) this.pay * diger.payda;
        long sag = (long) diger.pay * this.payda;
        return Long.compare(sol, sag);
    }

    @Override
    public boolean equals(Object diger) {
        if (diger instanceof Oran) {
            return compareTo((Oran) diger) == 0;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(doubleValue());
    }

    @Override
    public String toString() {
        return pay + "/" + payda + " (%" + yuzde() + ")";
    }
}

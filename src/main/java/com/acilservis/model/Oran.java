package com.acilservis.model;

/*
 * DOSYA  : Oran.java
 * GÖREVİ : "12 yataktan 7'si dolu" gibi bir oranı pay ve payda olarak tutar; gözlem yatağı
 *          doluluğunu ve Kırmızı 2 hastaların 10 dakika hedefini tutturma oranını göstermek için
 *          kullanılır.
 * KAVRAM : Slayttaki Rational sınıfının karşılığı: soyut Number sınıfından türer,
 *          Comparable uygular, değişmezdir                              Slide04 s.38, s.11
 * KAVRAM : Soyut sınıfın (Number) soyut metotlarını override etme: intValue, longValue,
 *          floatValue, doubleValue                                      Slide04 s.11
 * KAVRAM : Değişmez sınıf                                               Slide01 s.57-59
 * İLİŞKİ : AcilServisYonetimi (yatak doluluğu), IstatistikHesaplayici (Kırmızı 2 hedef oranı),
 *          RaporHazirlayici (nöbet devir raporu), pano (PanoVerisi, YatakPaneli), Özet, Yataklar ve
 *          İstatistik ekranları.
 * NEDEN  : Number'dan türemesi slayttaki Rational örneğini izler; ekranlar oranı yüzde olarak
 *          yazarken Number'dan gelen doubleValue() metodunu kullanır.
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

    /** @return pay */
    public int getPay() {
        return pay;
    }

    /** @return payda (sıfırdan büyük) */
    public int getPayda() {
        return payda;
    }

    /** @return oranın yüzde karşılığı, en yakın tam sayıya yuvarlanmış */
    public int yuzde() {
        return (int) Math.round(doubleValue() * 100);
    }

    // Number sınıfının dört soyut metodu:

    /** @return oranın tam sayı kısmı (Number sınıfının soyut metodu) */
    @Override
    public int intValue() {
        return (int) doubleValue();
    }

    /** @return oranın long olarak tam sayı kısmı (Number sınıfının soyut metodu) */
    @Override
    public long longValue() {
        return (long) doubleValue();
    }

    /** @return oranın float değeri (Number sınıfının soyut metodu) */
    @Override
    public float floatValue() {
        return (float) doubleValue();
    }

    /** @return pay / payda, kesirli (Number sınıfının soyut metodu) */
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
        if (sol < sag) {
            return -1;
        }
        if (sol > sag) {
            return 1;
        }
        return 0;
    }

    /**
     * @param diger karşılaştırılan nesne
     * @return diger de bir Oran ise ve değerleri eşitse (1/2 ile 2/4 gibi) true
     */
    @Override
    public boolean equals(Object diger) {
        if (diger instanceof Oran) {
            return compareTo((Oran) diger) == 0;
        }
        return false;
    }

    /**
     * equals değere baktığı için hashCode da değerden hesaplanır.
     * SLAYT DIŞI: equals ile uyumlu hashCode kuralı (eşit nesnelerin hashCode'u da eşit olmalı); Slide04 s.24 yalnızca sarmalayıcıların hashCode'u override ettiğini söyler.
     */
    @Override
    public int hashCode() {
        return Double.hashCode(doubleValue());
    }

    /** @return ör. "3/12 (%25)" */
    @Override
    public String toString() {
        return pay + "/" + payda + " (%" + yuzde() + ")";
    }
}

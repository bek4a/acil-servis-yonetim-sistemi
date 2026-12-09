package com.acilservis.yonetim;

import com.acilservis.model.Raporlanabilir;

/*
 * DOSYA  : RaporSatiri.java
 * GÖREVİ : Rapora girecek, sütunları önceden hesaplanmış tek bir satırdır (ör. nöbet devir
 *          raporunda "protokol, hasta, düzey, bekleme, alerji uyarısı"). Bir başvurunun kendi
 *          raporAlanlari'nda olmayan sütunlar gerektiğinde RaporHazirlayici bunu kullanır.
 * KAVRAM : Arayüzü uygulama -> "implements Raporlanabilir"; rapor yazıcı bu satırı da
 *          başvuru ve personel gibi Raporlanabilir türünden alır          Slide04 s.17-22
 * KAVRAM : Değişmez sınıf -> final alan, dizi yapıcıda kopyalanır, getter kopya verir
 *                                                                        Slide01 s.57-59
 * İLİŞKİ : RaporHazirlayici (oluşturur), RaporBolumu (tutar), RaporYazici (yazar).
 * NEDEN  : Nöbet devir raporundaki özet satırları (sayılar, süreler) bir başvuru ya da personel
 *          değildir; bu sınıf onları da Raporlanabilir yapar ve üç yazıcı aynı yoldan yazar.
 */
public final class RaporSatiri implements Raporlanabilir {

    /** Satırın sütunları; dışarıdan değiştirilemesin diye kopyası tutulur. */
    private final String[] alanlar;

    /**
     * @param alanlar satırın sütunları, bölümün sütun başlıklarıyla aynı sırada
     */
    public RaporSatiri(String[] alanlar) {
        // Dizi kopyalanmazsa çağıran kod diziyi sonradan değiştirip bu "değişmez" satırı
        // değiştirebilirdi (Slide01 s.57-59: değişmez sınıfın alanı dışarıya açık olmamalı).
        this.alanlar = new String[alanlar.length];
        for (int i = 0; i < alanlar.length; i++) {
            this.alanlar[i] = alanlar[i];
        }
    }

    /**
     * Raporlanabilir arayüzünden gelen metot: sütunlar " | " ile birleştirilir.
     *
     * @return tek satırlık metin
     */
    @Override
    public String raporSatiri() {
        String satir = "";
        for (int i = 0; i < alanlar.length; i++) {
            if (i > 0) {
                satir = satir + " | ";
            }
            satir = satir + alanlar[i];
        }
        return satir;
    }

    /**
     * Raporlanabilir arayüzünden gelen metot.
     *
     * @return sütunların kopyası
     */
    @Override
    public String[] raporAlanlari() {
        String[] kopya = new String[alanlar.length];
        for (int i = 0; i < alanlar.length; i++) {
            kopya[i] = alanlar[i];
        }
        return kopya;
    }

    /** @return raporSatiri() ile aynı */
    @Override
    public String toString() {
        return raporSatiri();
    }
}

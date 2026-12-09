package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : SolunumSayisiKurali.java
 * GÖREVİ : Ek-4'teki "Solunum sayısı < 10/dakika" ölçütü: Kırmızı kategori 1 önerir.
 * KAVRAM : Soyut sınıftan türetme, super(...) ile üst yapıcıyı çağırma ve soyut metodu
 *          override etme                                           Slide04 s.4-10, Slide02 s.4-17
 * İLİŞKİ : TriyajKurali (üst sınıf), TriyajDegerlendirici (kullanır)
 * KAYNAK : Tebliğ Ek-4, Kırmızı kategori 1 (eşik tebliğde yazılıdır).
 * NEDEN  : Her Ek-4 ölçütü ayrı bir sınıftır: yeni bir ölçüt eklemek için bir sınıf yazılır ve
 *          TriyajDegerlendirici'ye eklenir; mevcut kurallar değişmez.
 */
public class SolunumSayisiKurali extends TriyajKurali {

    /** Bu değerin ALTINDAKİ solunum sayısı ölçüte uyar (dakikada). */
    public static final int ESIK = 10;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public SolunumSayisiKurali() {
        super(Triyaj.KIRMIZI_1, "Solunum sayısı < 10/dakika", "Tebliğ Ek-4, Kırmızı kategori 1");
    }

    /**
     * @param vital ölçülen değerler
     * @return solunum sayısı 10'dan küçükse true (10 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getSolunum() < ESIK;
    }
}

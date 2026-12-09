package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : AnormalSaturasyonKurali.java
 * GÖREVİ : Oksijen saturasyonu anormal: %95'in altı (proje varsayımı).
 *          Sarı kategori 2 önerir.
 * KAVRAM : Soyut metodu ve üst sınıfın metodunu override etme       Slide04 s.4-10, Slide02 s.21-23
 * İLİŞKİ : TriyajKurali (üst sınıf), TriyajDegerlendirici (kullanır)
 * KAYNAK : Tebliğ Ek-4, Sarı kategori 2: "(Solunum sayısı, nabız, kan basıncı, oksijen
 *          saturasyonu, vücut sıcaklığı anormal olan hastalar ...)". Ek-4 "anormal"in sınırını
 *          sayıyla vermez.
 * NEDEN  : Aşağıdaki eşikler PROJE VARSAYIMIDIR (yetişkin için yaygın olağan aralık alındı);
 *          tebliğde yazmaz. Gerekçe ve kaynak metninde de "proje varsayımı" yazar; ekran bunu
 *          ayrıca belirtebilir: sınıf isProjeVarsayimi() metodunu true döndürecek biçimde
 *          override eder. Düzeyi her zaman personel seçer.
 */
public class AnormalSaturasyonKurali extends TriyajKurali {

    /** Bu değerin ALTI anormal sayılır, yüzde (proje varsayımı). */
    public static final int ESIK = 95;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public AnormalSaturasyonKurali() {
        super(Triyaj.SARI_2, "Oksijen saturasyonu anormal (proje varsayımı: %95 altı)",
                "Tebliğ Ek-4, Sarı kategori 2 (Ek-4 sayı vermez; eşik proje varsayımı)");
    }

    /**
     * @param vital ölçülen değerler
     * @return satürasyon 95'ten küçükse true (95 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getSpo2() < ESIK;
    }

    /** @return true: eşik Ek-4'te yazmaz, proje varsayımıdır (üst sınıfın false'unu override eder) */
    @Override
    public boolean isProjeVarsayimi() {
        return true;
    }
}

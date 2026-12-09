package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : AnormalSicaklikKurali.java
 * GÖREVİ : Vücut sıcaklığı anormal: 38,0 °C ve üstü ya da 35,0 °C'nin altı (proje varsayımı).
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
public class AnormalSicaklikKurali extends TriyajKurali {

    /** Bu değer ve ÜSTÜ ateş sayılır, °C (proje varsayımı). */
    public static final double ATES_ESIGI = 38.0;
    /** Bu değerin ALTI düşük sıcaklık sayılır, °C (proje varsayımı). */
    public static final double DUSUK_ESIK = 35.0;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public AnormalSicaklikKurali() {
        super(Triyaj.SARI_2, "Vücut sıcaklığı anormal (proje varsayımı: 38,0 °C ve üstü ya da 35,0 °C altı)",
                "Tebliğ Ek-4, Sarı kategori 2 (Ek-4 sayı vermez; eşik proje varsayımı)");
    }

    /**
     * @param vital ölçülen değerler
     * @return sıcaklık 38,0 ya da üstündeyse veya 35,0'ın altındaysa true (37,9 ve 35,0 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getAtes() >= ATES_ESIGI || vital.getAtes() < DUSUK_ESIK;
    }

    /** @return true: eşik Ek-4'te yazmaz, proje varsayımıdır (üst sınıfın false'unu override eder) */
    @Override
    public boolean isProjeVarsayimi() {
        return true;
    }
}

package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : AnormalSolunumKurali.java
 * GÖREVİ : Solunum sayısı anormal: dakikada 12'nin altı ya da 20'nin üstü (proje varsayımı).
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
public class AnormalSolunumKurali extends TriyajKurali {

    /** Bu değerin ALTI anormal sayılır (proje varsayımı). */
    public static final int ALT_ESIK = 12;
    /** Bu değerin ÜSTÜ anormal sayılır (proje varsayımı). */
    public static final int UST_ESIK = 20;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public AnormalSolunumKurali() {
        super(Triyaj.SARI_2, "Solunum sayısı anormal (proje varsayımı: dakikada 12 altı ya da 20 üstü)",
                "Tebliğ Ek-4, Sarı kategori 2 (Ek-4 sayı vermez; eşik proje varsayımı)");
    }

    /**
     * @param vital ölçülen değerler
     * @return solunum 12'den küçük ya da 20'den büyükse true (12 ve 20 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getSolunum() < ALT_ESIK || vital.getSolunum() > UST_ESIK;
    }

    /** @return true: eşik Ek-4'te yazmaz, proje varsayımıdır (üst sınıfın false'unu override eder) */
    @Override
    public boolean isProjeVarsayimi() {
        return true;
    }
}

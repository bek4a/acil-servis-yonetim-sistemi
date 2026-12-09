package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : AnormalNabizKurali.java
 * GÖREVİ : Nabız anormal: dakikada 60'ın altı ya da 100'ün üstü (proje varsayımı).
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
public class AnormalNabizKurali extends TriyajKurali {

    /** Bu değerin ALTI anormal sayılır (proje varsayımı). */
    public static final int ALT_ESIK = 60;
    /** Bu değerin ÜSTÜ anormal sayılır (proje varsayımı). */
    public static final int UST_ESIK = 100;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public AnormalNabizKurali() {
        super(Triyaj.SARI_2, "Nabız anormal (proje varsayımı: dakikada 60 altı ya da 100 üstü)",
                "Tebliğ Ek-4, Sarı kategori 2 (Ek-4 sayı vermez; eşik proje varsayımı)");
    }

    /**
     * @param vital ölçülen değerler
     * @return nabız 60'tan küçük ya da 100'den büyükse true (60 ve 100 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getNabiz() < ALT_ESIK || vital.getNabiz() > UST_ESIK;
    }

    /** @return true: eşik Ek-4'te yazmaz, proje varsayımıdır (üst sınıfın false'unu override eder) */
    @Override
    public boolean isProjeVarsayimi() {
        return true;
    }
}

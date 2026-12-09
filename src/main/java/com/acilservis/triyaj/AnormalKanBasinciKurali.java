package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : AnormalKanBasinciKurali.java
 * GÖREVİ : Kan basıncı anormal: büyük tansiyon 90'ın altı ya da 140'ın üstü, veya küçük tansiyon
 *          90'ın üstü (proje varsayımı).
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
public class AnormalKanBasinciKurali extends TriyajKurali {

    /** Bu değerin ALTINDAKİ büyük tansiyon anormal sayılır, mmHg (proje varsayımı). */
    public static final int SISTOLIK_ALT_ESIK = 90;
    /** Bu değerin ÜSTÜNDEKİ büyük tansiyon anormal sayılır, mmHg (proje varsayımı). */
    public static final int SISTOLIK_UST_ESIK = 140;
    /** Bu değerin ÜSTÜNDEKİ küçük tansiyon anormal sayılır, mmHg (proje varsayımı). */
    public static final int DIYASTOLIK_UST_ESIK = 90;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public AnormalKanBasinciKurali() {
        super(Triyaj.SARI_2, "Kan basıncı anormal (proje varsayımı: büyük tansiyon 90 altı ya da 140 üstü, "
                        + "küçük tansiyon 90 üstü)",
                "Tebliğ Ek-4, Sarı kategori 2 (Ek-4 sayı vermez; eşik proje varsayımı)");
    }

    /**
     * @param vital ölçülen değerler
     * @return büyük tansiyon 90'dan küçük ya da 140'tan büyükse, veya küçük tansiyon 90'dan
     *         büyükse true (90, 140 ve küçük tansiyonda 90 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getSistolik() < SISTOLIK_ALT_ESIK || vital.getSistolik() > SISTOLIK_UST_ESIK
                || vital.getDiyastolik() > DIYASTOLIK_UST_ESIK;
    }

    /** @return true: eşik Ek-4'te yazmaz, proje varsayımıdır (üst sınıfın false'unu override eder) */
    @Override
    public boolean isProjeVarsayimi() {
        return true;
    }
}

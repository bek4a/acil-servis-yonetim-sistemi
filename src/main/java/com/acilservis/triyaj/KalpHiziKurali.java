package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : KalpHiziKurali.java
 * GÖREVİ : Ek-4'te "Dolaşım bozukluğu" başlığı altındaki "Kalp hızı<50 veya >150 olması"
 *          ölçütü: Kırmızı kategori 2 önerir.
 * KAVRAM : Soyut metodu override etme                              Slide04 s.4-10, Slide02 s.21-23
 * İLİŞKİ : TriyajKurali (üst sınıf), TriyajDegerlendirici (kullanır)
 * KAYNAK : Tebliğ Ek-4, Kırmızı kategori 2 (iki eşik de tebliğde yazılıdır).
 */
public class KalpHiziKurali extends TriyajKurali {

    /** Bu değerin ALTINDAKİ nabız ölçüte uyar. */
    public static final int ALT_ESIK = 50;
    /** Bu değerin ÜSTÜNDEKİ nabız ölçüte uyar. */
    public static final int UST_ESIK = 150;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public KalpHiziKurali() {
        super(Triyaj.KIRMIZI_2, "Dolaşım bozukluğu: Kalp hızı<50 veya >150 olması",
                "Tebliğ Ek-4, Kırmızı kategori 2");
    }

    /**
     * @param vital ölçülen değerler
     * @return nabız 50'den küçük ya da 150'den büyükse true (50 ve 150 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getNabiz() < ALT_ESIK || vital.getNabiz() > UST_ESIK;
    }
}

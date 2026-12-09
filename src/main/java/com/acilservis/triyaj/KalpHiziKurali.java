package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : KalpHiziKurali.java
 * GÖREVİ : Ek-4'te "Dolaşım bozukluğu" başlığı altındaki "Kalp hızı<50 veya >150 olması"
 *          ölçütü: Kırmızı kategori 2 önerir.
 * KAVRAM : Soyut metodu ve üst sınıfın metodunu override etme       Slide04 s.4-10, Slide02 s.21-23
 * İLİŞKİ : TriyajKurali (üst sınıf), TriyajDegerlendirici (kullanır)
 * KAYNAK : Tebliğ Ek-4, Kırmızı kategori 2 (iki eşik de tebliğde yazılıdır).
 * NEDEN  : Ek-4'te bu satır "Dolaşım bozukluğu" başlığının alt maddesidir. Dolaşım bozukluğunu
 *          ölçüm değil personelin değerlendirmesi söyler; kural yalnızca ölçülebilen kısma
 *          (kalp hızı) bakar. Tek ölçümle uygulamak bir proje yorumudur: kaynak metni bunu
 *          söyler, isProjeYorumu() true döner. Gerekçe önce ölçüleni söyler, sonra alıntılar.
 */
public class KalpHiziKurali extends TriyajKurali {

    /** Bu değerin ALTINDAKİ nabız ölçüte uyar. */
    public static final int ALT_ESIK = 50;
    /** Bu değerin ÜSTÜNDEKİ nabız ölçüte uyar. */
    public static final int UST_ESIK = 150;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public KalpHiziKurali() {
        super(Triyaj.KIRMIZI_2, "Kalp hızı 50'nin altında ya da 150'nin üstünde (Ek-4, \"Dolaşım "
                + "bozukluğu\" başlığı altında: \"Kalp hızı<50 veya >150 olması\"; dolaşım bozukluğunu "
                + "personel değerlendirir)",
                "Tebliğ Ek-4, Kırmızı kategori 2 (ölçütün ölçülebilen kısmı; dolaşım bozukluğu kararı "
                + "personelindir: proje yorumu)");
    }

    /**
     * @param vital ölçülen değerler
     * @return nabız 50'den küçük ya da 150'den büyükse true (50 ve 150 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getNabiz() < ALT_ESIK || vital.getNabiz() > UST_ESIK;
    }

    /** @return true: eşik tebliğdendir ama ölçütün okunuşu proje yorumudur (bkz. dosya başı NEDEN) */
    @Override
    public boolean isProjeYorumu() {
        return true;
    }
}

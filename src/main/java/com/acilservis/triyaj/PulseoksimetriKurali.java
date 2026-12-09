package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : PulseoksimetriKurali.java
 * GÖREVİ : Ek-4'teki pulseoksimetri ölçütü: oksijen satürasyonu %90'ın altındaysa
 *          Kırmızı kategori 2 önerir.
 * KAVRAM : Soyut metodu ve üst sınıfın metodunu override etme       Slide04 s.4-10, Slide02 s.21-23
 * İLİŞKİ : TriyajKurali (üst sınıf), TriyajDegerlendirici (kullanır)
 * KAYNAK : Tebliğ Ek-4, Kırmızı kategori 2. Gerekçedeki alıntı tebliğdeki satırın aynısıdır.
 * NEDEN  : Ek-4 düşük satürasyonu "ciddi nefes darlığı" ile birlikte sayar. Nefes darlığını
 *          ölçüm değil personelin gözlemi söyler; bu kural yalnızca ölçülebilen kısma (%90'ın
 *          altı) bakar, nefes darlığına personel karar verir. Ölçütü tek ölçümle uygulamak bir
 *          proje yorumudur: kaynak metni bunu söyler, isProjeYorumu() true döner. Gerekçe önce
 *          ÖLÇÜLENİ söyler, sonra Ek-4 satırını aynen alıntılar; böylece ekrandaki metin hastada
 *          nefes darlığı saptandığını iddia etmez.
 */
public class PulseoksimetriKurali extends TriyajKurali {

    /** Bu değerin ALTINDAKİ satürasyon (yüzde) ölçüte uyar. */
    public static final int ESIK = 90;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public PulseoksimetriKurali() {
        super(Triyaj.KIRMIZI_2, "Pulseoksimetri %90'ın altında (Ek-4: \"Yardımcı solunum kaslarının "
                + "solunuma katıldığı veya bakılabiliyor ise pulseoksimetri değerinin<%90'nın altında olduğu "
                + "ciddi nefes darlığı olan hastalar\"; nefes darlığını personel değerlendirir)",
                "Tebliğ Ek-4, Kırmızı kategori 2 (ölçütün ölçülebilen kısmı; nefes darlığı kararı "
                + "personelindir: proje yorumu)");
    }

    /**
     * @param vital ölçülen değerler
     * @return satürasyon 90'dan küçükse true (90 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getSpo2() < ESIK;
    }

    /** @return true: eşik tebliğdendir ama ölçütün okunuşu proje yorumudur (bkz. dosya başı NEDEN) */
    @Override
    public boolean isProjeYorumu() {
        return true;
    }
}

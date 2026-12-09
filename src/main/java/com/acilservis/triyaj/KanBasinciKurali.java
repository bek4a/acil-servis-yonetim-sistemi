package com.acilservis.triyaj;

import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

/*
 * DOSYA  : KanBasinciKurali.java
 * GÖREVİ : Ek-4'teki "Diastolik>110 mmHg, Sistolik>180 mmHg olan kan basıncı yüksekliği"
 *          ölçütü: Sarı kategori 1 önerir.
 * KAVRAM : Soyut metodu ve üst sınıfın metodunu override etme       Slide04 s.4-10, Slide02 s.21-23
 * İLİŞKİ : TriyajKurali (üst sınıf), TriyajDegerlendirici (kullanır)
 * KAYNAK : Tebliğ Ek-4, Sarı kategori 1 (iki eşik de tebliğde yazılıdır).
 * NEDEN  : Tebliğ iki eşiği virgülle ayırır; "ve" mi "veya" mı olduğunu söylemez. Proje
 *          yorumu: ikisinden BİRİNİN aşılması yeterli sayılır. Öneri daha acil tarafta kalır,
 *          düzeyi yine personel seçer. Eşikler tebliğdendir, yalnızca bu okuma projenindir;
 *          isProjeYorumu() bu yüzden true döner.
 */
public class KanBasinciKurali extends TriyajKurali {

    /** Bu değerin ÜSTÜNDEKİ küçük (diyastolik) tansiyon ölçüte uyar, mmHg. */
    public static final int DIYASTOLIK_ESIK = 110;
    /** Bu değerin ÜSTÜNDEKİ büyük (sistolik) tansiyon ölçüte uyar, mmHg. */
    public static final int SISTOLIK_ESIK = 180;

    /** Düzeyi, gerekçeyi ve kaynağı üst sınıfa verir. */
    public KanBasinciKurali() {
        super(Triyaj.SARI_1, "Diastolik>110 mmHg, Sistolik>180 mmHg olan kan basıncı yüksekliği",
                "Tebliğ Ek-4, Sarı kategori 1 (eşiklerden birinin aşılması yeterli sayıldı: proje yorumu)");
    }

    /**
     * @param vital ölçülen değerler
     * @return küçük tansiyon 110'dan ya da büyük tansiyon 180'den büyükse true (110 ve 180 uymaz)
     */
    @Override
    public boolean uyarMi(VitalBulgu vital) {
        return vital.getDiyastolik() > DIYASTOLIK_ESIK || vital.getSistolik() > SISTOLIK_ESIK;
    }

    /** @return true: eşik tebliğdendir ama ölçütün okunuşu proje yorumudur (bkz. dosya başı NEDEN) */
    @Override
    public boolean isProjeYorumu() {
        return true;
    }
}

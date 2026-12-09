package com.acilservis.arayuz;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.yonetim.AcilServisYonetimi;

import java.util.ArrayList;

/*
 * DOSYA  : YatakEkranOrnekleri.java
 * GÖREVİ : Yataklar ekranının "alerji" ekran görüntüsü durumunu hazırlar: bilinen alerjisi olan bir
 *          hastayı ilk boş yatağa yatırır ve o yatağı seçer (dolu kartta "ALERJİ" işareti, sağda
 *          alerji bandı görünsün).
 * KAVRAM : static yardımcı metot, private yapıcı                         Slide01 s.41-43, s.47-54
 * KAVRAM : Nesneyi metoda geçirme -> yatak ekranının denetleyicisi parametre olarak gelir  Slide01 s.55-56
 * İLİŞKİ : YatakDenetleyici.ekranGoruntusuIcinHazirla(durum) çağırır; AcilServisYonetimi (listele,
 *          siradakiHastayiCagir, yatakAta), Bicim (alerji).
 * NEDEN  : Bu kod yalnızca ekran görüntüsü kipinde, geçici sunum klasöründe çalışır (gerçek veri
 *          değişmez); ekranın asıl işlerinden ayrı dursun diye ayrı sınıftadır. Muayenede alerjisi
 *          olan hasta yoksa sıradaki hastalar çağrılır; bu yüzden durum doktor oturumuyla çekilir
 *          (-Dekran.kullanici=elif).
 */
final class YatakEkranOrnekleri {

    /** Alerjisi olan hasta bulunana kadar en çok kaç hasta çağrılır (sonsuz döngü olmasın diye sınır). */
    private static final int EN_COK_CAGRI = 10;

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private YatakEkranOrnekleri() {
    }

    /**
     * AKIŞ:
     *   1) muayenedeki hastalarda bilinen alerjisi olan aranır; yoksa sıradaki hasta çağrılır
     *      (en çok EN_COK_CAGRI kez),
     *   2) bulunan hasta yatakAta ile ilk boş yatağa yatırılır,
     *   3) ekran yenilenir ve o yatak seçilir.
     *
     * @param ekran yatak ekranının denetleyicisi
     */
    static void alerjiliHastayiYatir(YatakDenetleyici ekran) {
        AcilServisYonetimi yonetim = ekran.getYonetim();
        try {
            Basvuru alerjili = null;
            for (int deneme = 0; deneme < EN_COK_CAGRI && alerjili == null; deneme++) {
                ArrayList<Basvuru> muayenedekiler = yonetim.listele(Durum.MUAYENEDE);
                for (int i = 0; i < muayenedekiler.size(); i++) {
                    if (Bicim.alerjiBandiGerekirMi(muayenedekiler.get(i).getHasta())) {
                        alerjili = muayenedekiler.get(i);
                    }
                }
                if (alerjili == null) {
                    yonetim.siradakiHastayiCagir();
                }
            }
            if (alerjili != null) {
                ekran.yenileVeSec(yonetim.yatakAta(alerjili.getProtokolNo()));
            }
        }
        catch (AcilServisHatasi ex) {
            // Yalnızca ekran görüntüsü kipinde çalışır; hangi türden olursa olsun mesaj yazılır.
            System.out.println("Ekran görüntüsü: " + ex.getMessage());
        }
    }
}

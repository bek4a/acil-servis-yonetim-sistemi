package com.acilservis.arayuz;

import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;

import java.util.ArrayList;

/*
 * DOSYA  : MuayeneEkranOrnekleri.java
 * GÖREVİ : Muayene ekranının ekran görüntüsü durumlarını (rapordaki görüntüler) hazırlar: bilinen
 *          alerjisi olan, daha önce de gelmiş ya da kimliği bilinmeyen bir hastayı doktorun
 *          listesinde seçmek ya da sıradan çağırmak.
 * KAVRAM : static yardımcı metotlar, private yapıcı                      Slide01 s.41-43, s.47-54
 * KAVRAM : Nesneyi metoda geçirme -> muayene ekranının denetleyicisi parametre olarak gelir  Slide01 s.55-56
 * KAVRAM : ArrayList ve for döngüsü                                       Slide01 s.81-88
 * İLİŞKİ : MuayeneDenetleyici.ekranGoruntusuIcinHazirla(durum) çağırır; EkranGoruntusu (kip),
 *          Bicim (alerji), AcilServisYonetimi (hastaGecmisi).
 * NEDEN  : Bu kod yalnızca ekran görüntüsü kipinde, geçici sunum verisinde çalışır; muayene
 *          ekranının asıl işlerinden ayrı dursun ve denetleyici kısa kalsın diye ayrı sınıftadır
 *          (KayitEkranOrnekleri ve TriyajEkranOrnekleri ile aynı yöntem). Muayene sırası öne
 *          alınamadığı için aranan hasta, sıradakiler sırayla çağrılarak bulunur.
 */
final class MuayeneEkranOrnekleri {

    /** Aranan hasta bulunana kadar en çok kaç hasta çağrılır (sonsuz döngü olmasın diye sınır). */
    private static final int EN_COK_CAGRI = 10;

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private MuayeneEkranOrnekleri() {
    }

    /**
     * "alerji" durumu: doktorun listesinde bilinen alerjisi olan hasta varsa o seçilir; yoksa
     * sıradaki hastalar çağrılır, alerjisi olan çağrılınca durulur.
     *
     * @param ekran muayene ekranının denetleyicisi
     */
    static void alerjisiOlaniCagir(MuayeneDenetleyici ekran) {
        ArrayList<Basvuru> hastalarim = ekran.getHastalarim();
        for (int i = 0; i < hastalarim.size(); i++) {
            if (Bicim.alerjiBandiGerekirMi(hastalarim.get(i).getHasta())) {
                ekran.hastayiSec(i);
                return;
            }
        }
        for (int deneme = 0; deneme < EN_COK_CAGRI; deneme++) {
            ekran.onSiradakiHastayiCagirClick();
            Basvuru secili = ekran.getSeciliBasvuru();
            if (secili == null || Bicim.alerjiBandiGerekirMi(secili.getHasta())) {
                return;
            }
        }
    }

    /**
     * "gecmis" durumu: daha önce de gelmiş bir hasta çağrılana kadar sıradaki hasta çağrılır.
     *
     * @param ekran muayene ekranının denetleyicisi
     */
    static void gecmisiOlaniCagir(MuayeneDenetleyici ekran) {
        try {
            for (int deneme = 0; deneme < EN_COK_CAGRI; deneme++) {
                ekran.onSiradakiHastayiCagirClick();
                Basvuru secili = ekran.getSeciliBasvuru();
                if (secili == null || ekran.getYonetim().hastaGecmisi(secili.getHasta()).size() > 1) {
                    return;
                }
            }
        }
        catch (YetkisizIslemHatasi ex) {
            System.out.println("Ekran görüntüsü: " + ex.getMessage());
        }
    }

    /**
     * "kb" durumu: doktorun listesindeki kimliği bilinmeyen hasta seçilir.
     *
     * @param ekran muayene ekranının denetleyicisi
     */
    static void kimligiBilinmeyeniSec(MuayeneDenetleyici ekran) {
        ArrayList<Basvuru> hastalarim = ekran.getHastalarim();
        for (int i = 0; i < hastalarim.size(); i++) {
            if (!hastalarim.get(i).getHasta().kimligiBiliniyorMu()) {
                ekran.hastayiSec(i);
                return;
            }
        }
    }
}

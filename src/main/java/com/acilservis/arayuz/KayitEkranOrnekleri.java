package com.acilservis.arayuz;

import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;

import java.util.ArrayList;

/*
 * DOSYA  : KayitEkranOrnekleri.java
 * GÖREVİ : Hasta kayıt ekranının ekran görüntüsü durumlarını (rapordaki görüntüler) hazırlar:
 *          kayıtlı alerjisi olan hastayı bulup forma aktarmak, onu çelişkili alerji bilgisiyle
 *          kaydedip UYARI bandını göstermek, geçmiş penceresini, kimlik bağlama penceresini ve
 *          açık başvurular listesini örnek bir durumda açmak.
 * KAVRAM : static yardımcı metotlar, private yapıcı                      Slide01 s.41-43, s.47-54
 * KAVRAM : Nesneyi metoda geçirme -> kayıt ekranının denetleyicisi parametre olarak gelir  Slide01 s.55-56
 * KAVRAM : ArrayList ve for döngüsü                                       Slide01 s.81-88
 * İLİŞKİ : KayitDenetleyici.ekranGoruntusuIcinHazirla(durum) çağırır; EkranGoruntusu (kip),
 *          AcikBasvurularDenetleyici, KimlikBaglaDenetleyici, AcilServisYonetimi (sunum verisi).
 * NEDEN  : Bu kod yalnızca ekran görüntüsü kipinde çalışır; kayıt ekranının asıl işlerinden
 *          ayrı dursun ve denetleyici kısa kalsın diye ayrı sınıfa alındı. Sunum verisi her
 *          seferinde aynıdır, bu yüzden aynı hasta bulunur.
 */
final class KayitEkranOrnekleri {

    /** Kimlik bağlama penceresine yazılan uydurma T.C. numarası (denetim haneleri tutar). */
    private static final String ORNEK_TC_NO = "10000000146";

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private KayitEkranOrnekleri() {
    }

    /**
     * "kayitli-hasta", "kayit-uyarisi" ve "gecmis" durumları.
     * AKIŞ:
     *   1) açık başvurusu olmayan, kayıtlı alerjisi olan bir hasta bulunur,
     *   2) T.C. numarasıyla aranır (forma ve gri kutuya gelir),
     *   3) "kayit-uyarisi": "Bilinen alerji yok" seçilip kaydedilir; çekirdek UYARI cümlesi verir,
     *      "gecmis": geçmiş penceresi açılır, "kayitli-hasta": yeni bir alerji notu yazılır.
     *
     * @param ekran kayıt ekranının denetleyicisi
     * @param durum durumun adı
     */
    static void kayitliHastaDurumu(KayitDenetleyici ekran, String durum) {
        Hasta hasta = alerjisiOlanHasta(ekran);
        if (hasta == null) {
            System.out.println("Ekran görüntüsü: açık başvurusu olmayan hasta bulunamadı");
            return;
        }
        ekran.ornekAra(hasta.getTcNo());
        if (durum.equals("kayit-uyarisi")) {
            ekran.ornekDoldur(Hasta.ALERJI_YOK, "", true);
        }
        else if (durum.equals("gecmis")) {
            ekran.onGecmisiGosterClick();
        }
        else {
            ekran.ornekDoldur(Hasta.ALERJI_VAR, "Aspirin", false);
        }
    }

    /**
     * "kimlik-bagla" ve "acik-basvurular" durumları: açık başvurularda kimliği bilinmeyen hasta
     * seçilir; "kimlik-bagla"da T.C. alanına geçici numarası yazılır ve kimlik bağlama penceresi
     * örnek bir kimlikle açılır, "acik-basvurular"da sayfa en alta kaydırılır.
     *
     * @param ekran kayıt ekranının denetleyicisi
     * @param liste açık başvurular kartının denetleyicisi
     * @param durum durumun adı
     */
    static void kimligiBilinmeyenDurumu(KayitDenetleyici ekran, AcikBasvurularDenetleyici liste, String durum) {
        Basvuru basvuru = liste.kimligiBilinmeyeniSec();
        if (basvuru == null) {
            System.out.println("Ekran görüntüsü: kimliği bilinmeyen hastanın açık başvurusu yok");
            return;
        }
        if (durum.equals("acik-basvurular")) {
            EkranDenetleyici.icerigiEnAltaKaydir(ekran.sahipOge());
            return;
        }
        ekran.ornekNumaraYaz(basvuru.getHasta().kimlikAnahtari());
        KimlikBaglaDenetleyici pencere = KimlikBaglaDenetleyici.ac(ekran.sahipOge(), basvuru);
        if (pencere != null) {
            pencere.ornekDoldur(ORNEK_TC_NO);
        }
    }

    /**
     * Açık başvurusu olmayan, kimliği bilinen bir hasta arar; kayıtlı alerjisi olan önce seçilir.
     *
     * @param ekran kayıt ekranının denetleyicisi (yönetim nesnesine ulaşmak için)
     * @return bulunan hasta; uygun hasta yoksa null
     */
    private static Hasta alerjisiOlanHasta(KayitDenetleyici ekran) {
        Hasta yedek = null;
        try {
            ArrayList<Hasta> hastalar = ekran.getYonetim().getHastaListesi();
            for (int i = 0; i < hastalar.size(); i++) {
                Hasta hasta = hastalar.get(i);
                if (!hasta.kimligiBiliniyorMu() || acikBasvurusuVar(ekran, hasta)) {
                    continue;
                }
                if (Bicim.alerjiBandiGerekirMi(hasta)) {
                    return hasta;
                }
                if (yedek == null) {
                    yedek = hasta;
                }
            }
        }
        catch (YetkisizIslemHatasi ex) {
            System.out.println("Ekran görüntüsü: " + ex.getMessage());
        }
        return yedek;
    }

    /**
     * @param ekran kayıt ekranının denetleyicisi
     * @param hasta bakılacak hasta
     * @return hastanın kapanmamış başvurusu varsa true
     * @throws YetkisizIslemHatasi oturum açılmamışsa
     */
    private static boolean acikBasvurusuVar(KayitDenetleyici ekran, Hasta hasta) throws YetkisizIslemHatasi {
        ArrayList<Basvuru> gecmis = ekran.getYonetim().hastaGecmisi(hasta);
        for (int i = 0; i < gecmis.size(); i++) {
            if (gecmis.get(i).acikMi()) {
                return true;
            }
        }
        return false;
    }
}

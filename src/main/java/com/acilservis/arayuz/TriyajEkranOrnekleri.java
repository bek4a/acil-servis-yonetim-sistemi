package com.acilservis.arayuz;

import com.acilservis.model.Triyaj;
import javafx.scene.Parent;

/*
 * DOSYA  : TriyajEkranOrnekleri.java
 * GÖREVİ : Triyaj ekranının ekran görüntüsü durumlarını (rapordaki görüntüler) hazırlar. Durumlar:
 *   oneri           ambulansla gelen hasta seçili; nabız 155 ve ateş 38,6: üç gerekçeli öneri
 *                   (Kırmızı 2 proje yorumu, iki Sarı 2 proje varsayımı); düzey seçilmemiş
 *   gerekce         aynı ölçüm, Sarı 1 seçili: Ek-4 önerisinden az acil, "Gerekçe" alanı açık
 *   gerekce-hatali  aynısı gerekçesiz kaydedilmeye çalışılmış: çekirdek reddetti, alan işaretli
 *   duzey-secilmedi aynı ölçüm, düzey seçilmeden kaydedilmeye çalışılmış: düğme satırı işaretli
 *   yeniden-triyaj  "Yeniden triyaj" sekmesi, iki kayıtlı geçmişi olan hasta, yeni ölçüm ve Sarı 2
 *                   seçili; kaydet'e basılmış: "Değişiklik nedeni" penceresi açık
 *   gecmis          "Yeniden triyaj" sekmesi, geçmiş kartı (form boş)
 *   kimligi-bilinmeyen  "Kimliği bilinmeyen hasta" penceresi doldurulmuş
 *   bos-form        ilk hasta seçili, form boş (öneri: "ölçüm girilmedi")
 * KAVRAM : static yardımcı metot, private yapıcı                         Slide01 s.41-43, s.47-54
 * KAVRAM : Dizi -> örnek ölçümler altı elemanlı String dizisi            NYP_Hafta3.1 s.6
 * KAVRAM : switch-case (String ile)                                      NYP-hafta1 s.15-16
 * İLİŞKİ : TriyajDenetleyici.ekranGoruntusuIcinHazirla(durum) çağırır; TriyajFormuDenetleyici
 *          (ornekDoldur), KimligiBilinmeyenDenetleyici, EkranDenetleyici.icerigiEnAltaKaydir.
 * NEDEN  : Bu kod yalnızca ekran görüntüsü kipinde çalışır; triyaj ekranının asıl işlerinden ayrı
 *          dursun diye ayrı sınıftadır. Kayıt yapan durum geçici sunum klasörüne yazar.
 */
final class TriyajEkranOrnekleri {

    /** Ateş 38,6, nabız 155, tansiyon 128/82, solunum 18, SpO2 96: KalpHizi (K2) + iki Sarı 2. */
    private static final String[] COK_GEREKCELI = {"38,6", "155", "128", "82", "18", "96"};

    /** Yeniden triyaj: SpO2 93, solunum 24, nabız 104: yalnızca proje varsayımı kuralları (Sarı 2). */
    private static final String[] DUZELEN = {"37,2", "104", "128", "82", "24", "93"};

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private TriyajEkranOrnekleri() {
    }

    /**
     * İstenen durumu hazırlar.
     *
     * @param ekran triyaj ekranının denetleyicisi
     * @param form  triyaj formunun denetleyicisi
     * @param durum durumun adı (dosya başındaki liste)
     * @return durum tanındıysa true; tanınmadıysa false (ekran varsayılanı hazırlar)
     */
    static boolean hazirla(TriyajDenetleyici ekran, TriyajFormuDenetleyici form, String durum) {
        switch (durum) {
            case "":
            case "oneri":
                ekran.ornekSec(false, true);
                form.ornekDoldur(COK_GEREKCELI, Triyaj.YAPILMADI);
                return true;
            case "gerekce":
            case "gerekce-hatali":
                ekran.ornekSec(false, true);
                form.ornekDoldur(COK_GEREKCELI, Triyaj.SARI_1);
                if (durum.equals("gerekce-hatali")) {
                    ekran.onKaydetClick();
                }
                enAltaKaydir(ekran);
                return true;
            case "duzey-secilmedi":
                ekran.ornekSec(false, true);
                form.ornekDoldur(COK_GEREKCELI, Triyaj.YAPILMADI);
                ekran.onKaydetClick();
                enAltaKaydir(ekran);
                return true;
            case "yeniden-triyaj":
                ekran.ornekSec(true, false);
                form.ornekDoldur(DUZELEN, Triyaj.SARI_2);
                ekran.onKaydetClick();
                return true;
            case "gecmis":
                ekran.ornekSec(true, false);
                return true;
            case "kimligi-bilinmeyen":
                KimligiBilinmeyenDenetleyici pencere = KimligiBilinmeyenDenetleyici.ac(ekran.sahipOge(), false);
                if (pencere != null) {
                    pencere.ornekDoldur(false);
                }
                return true;
            case "bos-form":
                ekran.ornekSec(false, false);
                return true;
            default:
                return false;
        }
    }

    /**
     * Sayfayı en alta kaydırır (düzey düğmeleri, gerekçe alanı ve sonuç mesajı görünsün).
     *
     * @param ekran triyaj ekranının denetleyicisi
     */
    private static void enAltaKaydir(TriyajDenetleyici ekran) {
        // Gerekçe alanı ya da mesaj yeni açıldı; kaydırmadan önce yerleşim hesaplatılır (SLAYT DIŞI:
        // applyCss ve layout, JavaFX'in bir sonraki çizimde yapacağını o anda yaptırır).
        Parent kok = ekran.sahipOge().getScene().getRoot();
        kok.applyCss();
        kok.layout();
        EkranDenetleyici.icerigiEnAltaKaydir(ekran.sahipOge());
    }
}

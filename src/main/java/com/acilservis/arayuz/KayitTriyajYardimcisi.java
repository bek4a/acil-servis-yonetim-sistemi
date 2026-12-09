package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.triyaj.TriyajKurali;
import com.acilservis.triyaj.TriyajOnerisi;
import com.acilservis.yonetim.AcilServisYonetimi;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : KayitTriyajYardimcisi.java
 * GÖREVİ : Hasta kayıt ve triyaj ekranlarının JavaFX'e bağlı OLMAYAN küçük işlerini toplar:
 *          ölçüm alanlarındaki metni sayıya çevirip VitalBulgu kurmak, triyaj kuralının
 *          "proje varsayımı / proje yorumu" işaretini seçmek, gerekçe alanının neden sorulduğunu
 *          anlatan cümleyi kurmak, hasta geçmişinin tek satırlık özetini yazmak, listelerdeki
 *          iki satırlık başvuru metnini hazırlamak, çekirdeğin "UYARI" cümlesini tanımak.
 * KAVRAM : static yardımcı metotlar, private yapıcı                      Slide01 s.41-43, s.47-54
 * KAVRAM : Integer.parseInt / Double.parseDouble ve NumberFormatException yakalama  NYP_4 s.5-8
 * KAVRAM : Java'nın istisnasını yakalayıp alan adını taşıyan kendi istisnamızı atma
 *                                                                         Slide03 s.16-17, s.40-41
 * KAVRAM : Dizi -> altı ölçüm alanının adı ve metni aynı sıradaki dizi gözlerinde  NYP_Hafta3.1 s.6
 * KAVRAM : ArrayList ve for döngüsü                                       Slide01 s.81-88
 * İLİŞKİ : TriyajFormuDenetleyici (ölçüm okuma, kural işareti, gerekçe nedeni), TriyajDenetleyici
 *          ve AcikBasvurularDenetleyici (liste satırları), KayitDenetleyici (geçmiş özeti, UYARI),
 *          Bicim (kimlik ve süre metinleri), çekirdekten TriyajKurali, TriyajOnerisi, VitalBulgu.
 *          KayitTriyajEkranSinamalari bu sınıfı pencere açmadan sınar.
 * NEDEN  : Bu işler pencere gerektirmez. JavaFX'li denetleyicilerin içinde kalsalardı konsol
 *          sınamaları onları çalıştıramazdı (sınamalar JavaFX olmadan çalışır). Ortak Bicim
 *          sınıfı öbür ekranların da kullandığı paylaşılan dosyadır; yalnızca bu iki ekrana özgü
 *          metinler oraya değil buraya yazıldı.
 */
public final class KayitTriyajYardimcisi {

    /**
     * Ölçüm alanlarının adları, ekrandaki sırayla: ateş, nabız, büyük tansiyon, küçük tansiyon,
     * solunum, SpO2. VitalBulgu'nun hata mesajlarındaki adların aynısıdır; böylece çekirdeğin
     * bildirdiği alan adıyla ekrandaki alan eşleşir.
     */
    public static final String[] VITAL_ADLARI = {
            "Ateş", "Nabız", "Büyük tansiyon", "Küçük tansiyon", "Solunum sayısı", "Oksijen satürasyonu"
    };

    /** Öneri kutusunun her zaman gösterdiği cümle: kararı personel verir. */
    public static final String YALNIZCA_ONERI = "Sistem yalnızca öneri verir; düzeyi hizmet içi eğitim "
            + "almış triyaj personeli hastayı görerek seçer (Tebliğ madde 8/2). Hiçbir düzey kendiliğinden "
            + "seçilmez.";

    /** Proje yorumu olan kuralın yanında yazan açıklama (çekirdek raporundaki ifade). */
    public static final String PROJE_YORUMU_ACIKLAMASI =
            "proje yorumu (ölçütün ölçülebilen kısmı; kararı personel verir)";

    /** Proje varsayımı olan kuralın yanında yazan açıklama. */
    public static final String PROJE_VARSAYIMI_ACIKLAMASI = "proje varsayımı (bu eşik tebliğde yazmaz)";

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private KayitTriyajYardimcisi() {
    }

    // ================================================================== ölçümler

    /**
     * Altı ölçüm alanının metninden VitalBulgu kurar.
     * AKIŞ:
     *   1) dolu alanlar sayılır; hiçbiri dolu değilse null döner (gözlemle triyaj, Tebliğ madde 8/4),
     *   2) bir kısmı doluysa boş olanların adları sıralanır; alan adı İLK boş alanınkidir,
     *   3) hepsi doluysa sayıya çevrilir (çevrilemeyen alan kendi adıyla bildirilir),
     *   4) VitalBulgu yapıcısı değerlerin sınırlarını denetler.
     *
     * @param metinler altı alanın metni, VITAL_ADLARI sırasıyla
     * @return ölçümler; altı alanın hepsi boşsa null
     * @throws GecersizVeriHatasi alanlar kısmen doluysa, bir alan sayı değilse ya da değer sınır
     *                            dışındaysa (getAlanAdi() yanlış alanın adını verir)
     */
    public static VitalBulgu vitalleriOku(String[] metinler) throws GecersizVeriHatasi {
        int bosSayisi = 0;
        String bosAlanlar = "";
        String ilkBosAlan = null;
        for (int i = 0; i < metinler.length; i++) {
            if (metinler[i].trim().isEmpty()) {
                bosSayisi++;
                if (ilkBosAlan == null) {
                    ilkBosAlan = VITAL_ADLARI[i];
                }
                else {
                    bosAlanlar = bosAlanlar + ", ";
                }
                bosAlanlar = bosAlanlar + VITAL_ADLARI[i];
            }
        }
        if (bosSayisi == metinler.length) {
            return null;
        }
        if (bosSayisi > 0) {
            throw new GecersizVeriHatasi(ilkBosAlan, "", "boş bırakıldı. Ölçüm girilecekse altı değerin hepsi "
                    + "yazılır (boş olanlar: " + bosAlanlar + "); gözlemle triyajda altısı da boş kalır");
        }
        // Sıra VITAL_ADLARI ile aynıdır: 0 ateş, 1 nabız, 2-3 tansiyon, 4 solunum, 5 SpO2.
        double ates = ondalikOku(VITAL_ADLARI[0], metinler[0]);
        int nabiz = tamSayiOku(VITAL_ADLARI[1], metinler[1]);
        int buyuk = tamSayiOku(VITAL_ADLARI[2], metinler[2]);
        int kucuk = tamSayiOku(VITAL_ADLARI[3], metinler[3]);
        int solunum = tamSayiOku(VITAL_ADLARI[4], metinler[4]);
        int spo2 = tamSayiOku(VITAL_ADLARI[5], metinler[5]);
        return new VitalBulgu(ates, nabiz, buyuk, kucuk, solunum, spo2);
    }

    /**
     * Metni tam sayıya çevirir.
     *
     * @param alanAdi hata mesajında yazacak alan adı
     * @param metin   kullanıcının yazdığı metin
     * @return okunan sayı
     * @throws GecersizVeriHatasi metin tam sayı değilse (alan adıyla)
     */
    public static int tamSayiOku(String alanAdi, String metin) throws GecersizVeriHatasi {
        String temiz = metin.trim();
        try {
            return Integer.parseInt(temiz);
        }
        catch (NumberFormatException ex) {
            // Java'nın istisnası, alan adını taşıyan kendi istisnamıza çevrilir (Slide03 s.16-17).
            throw new GecersizVeriHatasi(alanAdi, temiz, "tam sayı olmalı (ör. 82)");
        }
    }

    /**
     * Metni ondalıklı sayıya çevirir. Virgül de nokta da kabul edilir.
     * AKIŞ:
     *   1) her karakter for döngüsüyle denetlenir: yalnızca rakam ve en çok bir ayırıcı olabilir,
     *   2) virgül noktaya çevrilir ve Double.parseDouble ile sayıya çevrilir.
     *
     * @param alanAdi hata mesajında yazacak alan adı
     * @param metin   kullanıcının yazdığı metin, ör. "36,8"
     * @return okunan sayı
     * @throws GecersizVeriHatasi metin rakam ve tek ayırıcıdan oluşan bir sayı değilse (alan adıyla)
     */
    public static double ondalikOku(String alanAdi, String metin) throws GecersizVeriHatasi {
        String temiz = metin.trim();
        // Double.parseDouble Java'ya özgü yazımları da kabul eder ("36.8d", "3.68e1", "NaN");
        // yazım hatası sessizce bir değere dönüşmesin diye önce karakterler denetlenir.
        int ayiriciSayisi = 0;
        boolean gecerli = !temiz.isEmpty();
        for (int i = 0; i < temiz.length(); i++) {
            char karakter = temiz.charAt(i);
            if (karakter == ',' || karakter == '.') {
                ayiriciSayisi++;
            }
            else if (karakter < '0' || karakter > '9') {
                gecerli = false;
            }
        }
        if (!gecerli || ayiriciSayisi > 1) {
            throw new GecersizVeriHatasi(alanAdi, temiz, "sayı olmalı (ör. 36,8)");
        }
        try {
            // Türkçede ondalık ayırıcı virgüldür; Double.parseDouble yalnızca noktayı tanır.
            return Double.parseDouble(temiz.replace(',', '.'));
        }
        catch (NumberFormatException ex) {
            // Denetimden yalnızca tek başına "," ya da "." geçer; o da sayı değildir.
            throw new GecersizVeriHatasi(alanAdi, temiz, "sayı olmalı (ör. 36,8)");
        }
    }

    // ================================================================== öneri ve gerekçe

    /**
     * Kuralın yanında gösterilecek işaret sözcüğü. Bilgi çekirdekten gelir (isProjeVarsayimi,
     * isProjeYorumu); metne bakılmaz.
     *
     * @param kural eşleşen kural
     * @return "PROJE VARSAYIMI", "PROJE YORUMU" ya da eşik ve okunuş tebliğdense boş metin
     */
    public static String kuralIsareti(TriyajKurali kural) {
        if (kural.isProjeVarsayimi()) {
            return "PROJE VARSAYIMI";
        }
        if (kural.isProjeYorumu()) {
            return "PROJE YORUMU";
        }
        return "";
    }

    /**
     * @param kural eşleşen kural
     * @return işaretin açıklaması (PROJE_VARSAYIMI_ACIKLAMASI ya da PROJE_YORUMU_ACIKLAMASI);
     *         işaret yoksa boş metin
     */
    public static String kuralIsaretAciklamasi(TriyajKurali kural) {
        if (kural.isProjeVarsayimi()) {
            return PROJE_VARSAYIMI_ACIKLAMASI;
        }
        if (kural.isProjeYorumu()) {
            return PROJE_YORUMU_ACIKLAMASI;
        }
        return "";
    }

    /**
     * Öneri kartının altındaki işaret açıklaması: eşleşen kurallarda hangi işaretler varsa yalnızca
     * onların anlamı yazılır.
     *
     * @param kurallar eşleşen kurallar
     * @return ör. "PROJE YORUMU: proje yorumu (ölçütün ölçülebilen kısmı; kararı personel verir)."; hiçbir
     *         kural işaretli değilse boş metin
     */
    public static String isaretAciklamasi(ArrayList<TriyajKurali> kurallar) {
        boolean varsayim = false;
        boolean yorum = false;
        for (int i = 0; i < kurallar.size(); i++) {
            varsayim = varsayim || kurallar.get(i).isProjeVarsayimi();
            yorum = yorum || kurallar.get(i).isProjeYorumu();
        }
        String metin = "";
        if (yorum) {
            metin = "PROJE YORUMU: " + PROJE_YORUMU_ACIKLAMASI + ".";
        }
        if (varsayim) {
            if (!metin.isEmpty()) {
                metin = metin + " ";
            }
            metin = metin + "PROJE VARSAYIMI: " + PROJE_VARSAYIMI_ACIKLAMASI + ".";
        }
        return metin;
    }

    /**
     * Gerekçe alanının NEDEN sorulduğunu anlatan cümle. Gerekçenin gerekip gerekmediğine
     * çekirdek karar verir (TriyajOnerisi.gerekceGerekirMi); bu metot yalnızca cümleyi kurar.
     *
     * @param oneri ölçümden gelen öneri
     * @param kod   personelin seçtiği düzey
     * @return gerekçe gerekiyorsa açıklama cümlesi; gerekmiyorsa boş metin
     */
    public static String gerekceNedeni(TriyajOnerisi oneri, int kod) {
        if (!oneri.gerekceGerekirMi(kod)) {
            return "";
        }
        return "Seçtiğiniz düzey (" + Bicim.kisaDuzeyAdi(kod) + "), Tebliğ Ek-4 ölçütüne dayanan önerilen "
                + "düzeyden (" + Bicim.kisaDuzeyAdi(oneri.getEk4OnerilenDuzey()) + ") daha az acil. Bu seçim "
                + "yapılabilir, ama nedeni yazılmadan kaydedilmez (en az " + AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK
                + " karakter; en az uzunluk proje varsayımıdır).";
    }

    /**
     * Seçilen düzey öneriden az acil olduğu hâlde gerekçe istenmeyen durumun açıklaması: öneri
     * yalnızca proje varsayımı kurallarından geliyordur.
     *
     * @param oneri ölçümden gelen öneri
     * @param kod   personelin seçtiği düzey
     * @return açıklama; seçim öneriden az acil değilse ya da gerekçe gerekiyorsa boş metin
     */
    public static String gerekcesizAltSecimNotu(TriyajOnerisi oneri, int kod) {
        if (!oneri.oneriVarMi() || !Triyaj.gecerliMi(kod) || kod <= oneri.getOnerilenDuzey()
                || oneri.gerekceGerekirMi(kod)) {
            return "";
        }
        return "Seçtiğiniz düzey önerilenden (" + Bicim.kisaDuzeyAdi(oneri.getOnerilenDuzey()) + ") daha az acil. "
                + "Öneri yalnızca proje varsayımı eşiklerinden geldiği için gerekçe istenmez; kayıtta "
                + "\"öneriden az acil\" diye görünür.";
    }

    // ================================================================== hasta ve başvuru metinleri

    /**
     * Hasta geçmişinin tek satırlık özeti (kayıt ekranında bulunan hasta için).
     *
     * @param gecmis                hastanın başvuruları (AcilServisYonetimi.hastaGecmisi), en yeni önce
     * @param sonCikistanBeriDakika AcilServisYonetimi.sonCikistanBeriDakika; kapanmış başvuru
     *                              yoksa Basvuru.SURE_YOK
     * @return ör. "Daha önce 2 başvuru · son çıkış 08.12.2026 15:55 (22 sa 10 dk önce)"
     */
    public static String gecmisOzeti(ArrayList<Basvuru> gecmis, long sonCikistanBeriDakika) {
        if (gecmis.isEmpty()) {
            return "Bu hastanın daha önce açılmış başvurusu yok.";
        }
        Date sonCikis = null;
        Basvuru acik = null;
        for (int i = 0; i < gecmis.size(); i++) {
            Basvuru basvuru = gecmis.get(i);
            Date cikis = basvuru.getCikisZamani();
            if (cikis != null && (sonCikis == null || cikis.after(sonCikis))) {
                sonCikis = cikis;
            }
            if (basvuru.acikMi()) {
                acik = basvuru;
            }
        }
        String metin = "Daha önce " + gecmis.size() + " başvuru";
        if (sonCikis == null) {
            metin = metin + Bicim.AYRAC + "kapanmış başvurusu yok";
        }
        else {
            metin = metin + Bicim.AYRAC + "son çıkış " + Bicim.tarihSaatMetni(sonCikis) + " ("
                    + Bicim.dakikaMetni(sonCikistanBeriDakika) + " önce)";
        }
        if (acik != null) {
            metin = metin + Bicim.AYRAC + "açık başvurusu var: protokol " + acik.getProtokolNo() + " ("
                    + Durum.adiniVer(acik.getDurum()) + "), yeni başvuru açılamaz";
        }
        return metin;
    }

    /**
     * Listelerde hastanın kısa adı: kimliği bilinmeyen hastada geçici numarası.
     *
     * @param hasta yazılacak hasta
     * @return ör. "Ayşe Kaya" ya da "Kimliği bilinmiyor · KB-0001"
     */
    public static String kisaKimlik(Hasta hasta) {
        if (hasta instanceof KimligiBilinmeyenHasta) {
            return "Kimliği bilinmiyor" + Bicim.AYRAC + hasta.kimlikAnahtari();
        }
        return hasta.getAdSoyad();
    }

    /**
     * Listelerdeki iki satırlık başvuru metni. "\n" satır sonudur; liste hücresi iki satır gösterir.
     *
     * @param basvuru     yazılacak başvuru
     * @param tamKimlikle true ise üst satır Bicim.kimlikOzeti (T.C. ya da geçici numara ve notlar) ve alt
     *                    satırda geliş saati, düzey, durum; false ise (dar liste) kısa ad, geliş şekli ve süre
     * @return ör. "Ayşe Kaya · T.C. 41000000140\nProtokol 12 · geliş 14:05 (35 dk) · Ayaktan · Sarı 2 · Muayene
     *         bekliyor" ya da "Ayşe Kaya\nProtokol 12 · Ayaktan · 35 dk"
     */
    public static String basvuruSatiri(Basvuru basvuru, boolean tamKimlikle) {
        if (!tamKimlikle) {
            // Dar liste (triyaj ekranı): saat ve ayrıntılar seçilince hasta kartında görünür.
            return kisaKimlik(basvuru.getHasta()) + "\nProtokol " + basvuru.getProtokolNo() + Bicim.AYRAC
                    + Bicim.gelisSekliAdi(basvuru.getGelisSekli()) + Bicim.AYRAC
                    + Bicim.dakikaMetni(basvuru.beklemeDakikasi());
        }
        return Bicim.kimlikOzeti(basvuru.getHasta()) + "\nProtokol " + basvuru.getProtokolNo() + Bicim.AYRAC
                + "geliş " + Bicim.saatDakikaMetni(basvuru.getGelisZamani()) + " ("
                + Bicim.dakikaMetni(basvuru.beklemeDakikasi()) + ")" + Bicim.AYRAC
                + Bicim.gelisSekliAdi(basvuru.getGelisSekli()) + Bicim.AYRAC
                + Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu())
                + Bicim.AYRAC + Durum.adiniVer(basvuru.getDurum());
    }

    /**
     * Yeniden triyaj listesindeki (muayene bekleyenler) iki satırlık metin.
     *
     * @param basvuru muayene bekleyen başvuru
     * @return ör. "Ayşe Kaya\nProtokol 22 · Sarı 2 · 1 sa 5 dk" (süre gelişten bu yana)
     */
    public static String yenidenTriyajSatiri(Basvuru basvuru) {
        return kisaKimlik(basvuru.getHasta()) + "\nProtokol " + basvuru.getProtokolNo() + Bicim.AYRAC
                + Bicim.kisaDuzeyAdi(basvuru.getTriyajKodu()) + Bicim.AYRAC
                + Bicim.dakikaMetni(basvuru.beklemeDakikasi());
    }

    /**
     * Çekirdeğin kayıttan sonra verdiği cümle (getSonKayitUyarisi) bir UYARI mı? Kayıtta alerji
     * varken "yok" bildirilmesi gibi çelişkiler "UYARI" ile başlar ve gözden kaçmamalıdır.
     *
     * @param metin çekirdeğin cümlesi; null olabilir
     * @return metin "UYARI" ile başlıyorsa true
     */
    public static boolean uyariMi(String metin) {
        return metin != null && metin.startsWith("UYARI");
    }
}

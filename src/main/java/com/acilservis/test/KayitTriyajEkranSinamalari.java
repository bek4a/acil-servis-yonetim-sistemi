package com.acilservis.test;

import com.acilservis.arayuz.Bicim;
import com.acilservis.arayuz.KayitTriyajYardimcisi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.triyaj.AnormalNabizKurali;
import com.acilservis.triyaj.KalpHiziKurali;
import com.acilservis.triyaj.SolunumSayisiKurali;
import com.acilservis.triyaj.TriyajKurali;
import com.acilservis.triyaj.TriyajOnerisi;
import com.acilservis.yonetim.AcilServisYonetimi;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : KayitTriyajEkranSinamalari.java
 * GÖREVİ : Hasta kayıt ve triyaj ekranlarının pencere açmadan sınanabilen kısmını sınar:
 *          KayitTriyajYardimcisi'nin ölçüm okuması (boş, yarım, virgüllü, yanlış yazılmış ölçüm),
 *          kural işaretleri ve açıklaması, gerekçe alanının neden sorulduğu cümle, hasta geçmişi
 *          özeti, liste satırları ve çekirdeğin "UYARI" cümlesinin tanınması.
 *          TestCalistirici 21. grupta (Bicim'den sonra) çağırır; sayaçlar ve denetle onundur.
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama   Slide03 s.18-19
 * KAVRAM : static metot                                                    Slide01 s.41-43
 * İLİŞKİ : TestCalistirici (denetle, tcNo), arayuz.KayitTriyajYardimcisi, çekirdekten
 *          AcilServisYonetimi.triyajOnerisiVer, TriyajKurali alt sınıfları, Basvuru, Hasta.
 * NEDEN  : Başvurular protokol numarası verilerek kurulur (dosyadan okuma yapıcısı); böylece
 *          protokol sayacı ilerlemez ve sonraki grupların numaraları değişmez.
 */
final class KayitTriyajEkranSinamalari {

    /** Yalnızca static metot taşıdığı için nesnesi oluşturulmaz. */
    private KayitTriyajEkranSinamalari() {
    }

    /**
     * Bütün sınamaları sırayla çalıştırır.
     *
     * @throws GecersizVeriHatasi sınama verisi kurulamazsa (beklenmez)
     */
    static void sinamalar() throws GecersizVeriHatasi {
        olcumSinamalari();
        oneriSinamalari();
        metinSinamalari();
    }

    /**
     * Ölçüm alanlarının okunması: altısı boşsa gözlemle triyaj (null), yarım ölçümde ilk boş alanın
     * adı, virgül ve nokta, Java'ya özgü yazımların reddi, VitalBulgu'nun sınır denetimi.
     */
    private static void olcumSinamalari() {
        String[] bos = {"", " ", "", "", "", ""};
        String[] yarim = {"37", "", "", "", "", ""};
        String[] dolu = {"36,8", "82", "120", "80", "16", "98"};
        try {
            TestCalistirici.denetle("Ekran: altı ölçüm alanı boşsa ölçüm yok (gözlemle triyaj, null)",
                    KayitTriyajYardimcisi.vitalleriOku(bos) == null);
            VitalBulgu vital = KayitTriyajYardimcisi.vitalleriOku(dolu);
            TestCalistirici.denetle("Ekran: virgüllü ateş okunur (36,8 -> 36.8)", vital.getAtes() == 36.8);
        }
        catch (GecersizVeriHatasi ex) {
            TestCalistirici.denetle("Ekran: geçerli ölçüm okunamadı: " + ex.getMessage(), false);
        }
        try {
            KayitTriyajYardimcisi.vitalleriOku(yarim);
            TestCalistirici.denetle("Ekran: yarım ölçüm reddedilmeliydi", false);
        }
        catch (GecersizVeriHatasi ex) {
            TestCalistirici.denetle("Ekran: yarım ölçümde alan adı ilk boş alanınki (Nabız), girilen değer boş",
                    ex.getAlanAdi().equals("Nabız") && ex.getGirilenDeger().isEmpty());
        }
        String[] yanlislar = {"NaN", "3.68e1", "36,8,1", ","};
        int reddedilen = 0;
        for (int i = 0; i < yanlislar.length; i++) {
            try {
                KayitTriyajYardimcisi.ondalikOku("Ateş", yanlislar[i]);
            }
            catch (GecersizVeriHatasi ex) {
                reddedilen++;
            }
        }
        TestCalistirici.denetle("Ekran: \"NaN\", \"3.68e1\", \"36,8,1\" ve \",\" ateş olarak kabul edilmez",
                reddedilen == yanlislar.length);
        String[] sinirDisi = {"36,8", "82", "120", "80", "16", "150"};
        try {
            KayitTriyajYardimcisi.vitalleriOku(sinirDisi);
            TestCalistirici.denetle("Ekran: SpO2 150 reddedilmeliydi", false);
        }
        catch (GecersizVeriHatasi ex) {
            TestCalistirici.denetle("Ekran: sınır dışı değeri VitalBulgu kendi alan adıyla bildirir (Oksijen satürasyonu)",
                    ex.getAlanAdi().equals(KayitTriyajYardimcisi.VITAL_ADLARI[5]));
        }
    }

    /**
     * Öneri kartının işaretleri ve gerekçe alanının cümlesi: Ek-4 önerisinin altında gerekçe
     * cümlesi kurulur, yalnızca proje varsayımı önerisinin altında kurulmaz (not yazılır).
     *
     * @throws GecersizVeriHatasi ölçüm kurulamazsa (beklenmez)
     */
    private static void oneriSinamalari() throws GecersizVeriHatasi {
        TriyajKurali yorum = new KalpHiziKurali();
        TriyajKurali varsayim = new AnormalNabizKurali();
        TriyajKurali ek4 = new SolunumSayisiKurali();
        TestCalistirici.denetle("Ekran: kural işaretleri çekirdekten (PROJE YORUMU, PROJE VARSAYIMI, işaretsiz)",
                KayitTriyajYardimcisi.kuralIsareti(yorum).equals("PROJE YORUMU")
                        && KayitTriyajYardimcisi.kuralIsareti(varsayim).equals("PROJE VARSAYIMI")
                        && KayitTriyajYardimcisi.kuralIsareti(ek4).isEmpty());
        ArrayList<TriyajKurali> kurallar = new ArrayList<TriyajKurali>();
        kurallar.add(ek4);
        TestCalistirici.denetle("Ekran: işaretsiz kurallarda işaret açıklaması yazılmaz",
                KayitTriyajYardimcisi.isaretAciklamasi(kurallar).isEmpty());
        kurallar.add(yorum);
        kurallar.add(varsayim);
        String aciklama = KayitTriyajYardimcisi.isaretAciklamasi(kurallar);
        TestCalistirici.denetle("Ekran: işaret açıklaması iki işareti de anlatır (ölçülebilen kısım; kararı personel verir)",
                aciklama.contains(KayitTriyajYardimcisi.PROJE_YORUMU_ACIKLAMASI) && aciklama.contains("PROJE VARSAYIMI"));

        TriyajOnerisi kirmizi2 = AcilServisYonetimi.triyajOnerisiVer(new VitalBulgu(36.8, 155, 120, 80, 16, 98));
        String neden = KayitTriyajYardimcisi.gerekceNedeni(kirmizi2, Triyaj.SARI_1);
        TestCalistirici.denetle("Ekran: Ek-4 önerisinin (Kırmızı 2) altında Sarı 1 seçilince gerekçe cümlesi kurulur",
                neden.contains("Sarı 1") && neden.contains("Kırmızı 2")
                        && neden.contains(String.valueOf(AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK)));
        TestCalistirici.denetle("Ekran: önerilen ya da daha acil düzeyde gerekçe cümlesi yok",
                KayitTriyajYardimcisi.gerekceNedeni(kirmizi2, Triyaj.KIRMIZI_2).isEmpty()
                        && KayitTriyajYardimcisi.gerekceNedeni(kirmizi2, Triyaj.KIRMIZI_1).isEmpty());
        TriyajOnerisi sari2 = AcilServisYonetimi.triyajOnerisiVer(new VitalBulgu(38.4, 92, 126, 80, 18, 97));
        TestCalistirici.denetle("Ekran: yalnızca proje varsayımı önerisinin (Sarı 2) altında gerekçe istenmez, not yazılır",
                KayitTriyajYardimcisi.gerekceNedeni(sari2, Triyaj.YESIL).isEmpty()
                        && KayitTriyajYardimcisi.gerekcesizAltSecimNotu(sari2, Triyaj.YESIL).contains("gerekçe istenmez"));
        TestCalistirici.denetle("Ekran: öneriyle aynı düzeyde not da yazılmaz",
                KayitTriyajYardimcisi.gerekcesizAltSecimNotu(sari2, Triyaj.SARI_2).isEmpty());
    }

    /**
     * Hasta geçmişi özeti, liste satırları ve UYARI cümlesinin tanınması.
     *
     * @throws GecersizVeriHatasi sınama verisi kurulamazsa (beklenmez)
     */
    private static void metinSinamalari() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TestCalistirici.tcNo(9201), "Sena", "Doğan");
        ArrayList<Basvuru> gecmis = new ArrayList<Basvuru>();
        TestCalistirici.denetle("Ekran: başvurusu olmayan hastanın geçmiş özeti bunu söyler",
                KayitTriyajYardimcisi.gecmisOzeti(gecmis, Basvuru.SURE_YOK).startsWith("Bu hastanın daha önce"));
        Date dun = new Date(System.currentTimeMillis() - 26 * 60 * 60000L);
        Basvuru eski = new Basvuru(9201, hasta, dun, "Karın ağrısı", Basvuru.AYAKTAN);
        eski.muayeneOlmadanAyrildi("Sınama", new Date(dun.getTime() + 30 * 60000L));
        gecmis.add(eski);
        String ozet = KayitTriyajYardimcisi.gecmisOzeti(gecmis, 25 * 60 + 30);
        TestCalistirici.denetle("Ekran: geçmiş özeti başvuru sayısını ve son çıkışı yazar: " + ozet,
                ozet.startsWith("Daha önce 1 başvuru") && ozet.contains("son çıkış") && ozet.contains("25 sa 30 dk önce"));
        Basvuru acik = new Basvuru(9202, hasta, new Date(), "Baş ağrısı", Basvuru.AYAKTAN);
        gecmis.add(0, acik);
        TestCalistirici.denetle("Ekran: açık başvuru geçmiş özetinde yazar (yeni başvuru açılamaz)",
                KayitTriyajYardimcisi.gecmisOzeti(gecmis, 25 * 60 + 30).contains("açık başvurusu var: protokol 9202"));

        KimligiBilinmeyenHasta kb = new KimligiBilinmeyenHasta("KB-0042", 50, "Erkek", "Gri mont");
        TestCalistirici.denetle("Ekran: kimliği bilinmeyen hastanın kısa adı geçici numarasıdır (Bicim.kisaKimlik)",
                Bicim.kisaKimlik(kb).equals("KB-0042 · kimliği bilinmiyor")
                        && Bicim.kisaKimlik(hasta).equals("Sena Doğan"));
        Basvuru kbBasvuru = new Basvuru(9203, kb, new Date(), "Bilinç bulanıklığı", Basvuru.AMBULANS);
        String satir = KayitTriyajYardimcisi.basvuruSatiri(kbBasvuru, true);
        TestCalistirici.denetle("Ekran: açık başvuru satırında KB hastası \"T.C. null\" olmadan, notlarıyla yazılır",
                satir.contains("KB-0042") && satir.contains("Gri mont") && !satir.contains("null") && satir.contains("\n"));
        TestCalistirici.denetle("Ekran: çekirdeğin UYARI cümlesi tanınır, bilgi cümlesi ve null tanınmaz",
                KayitTriyajYardimcisi.uyariMi("UYARI: kayıtta alerji var (Penisilin)")
                        && !KayitTriyajYardimcisi.uyariMi("Alerji notuna eklendi: Aspirin")
                        && !KayitTriyajYardimcisi.uyariMi(null));
    }
}

package com.acilservis.test;

import com.acilservis.arayuz.Bicim;
import com.acilservis.arayuz.TakipMetinleri;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;

import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : TakipEkranSinamalari.java
 * GÖREVİ : Hastayı takip eden ekranların (Bekleme listesi, Muayene, Özet, Yataklar) ortak
 *          metinlerini kuran arayuz.TakipMetinleri sınıfını pencere açmadan sınar: süre hedefinin
 *          kaç dakika aşıldığı (milisaniyeyle, Basvuru.hedefAsildiMi ile aynı kural), süre hedefi
 *          durumunun cümlesi, bir günden uzun süreler, uzun bekleme eşiğinin "yerel ayar / proje
 *          varsayımı" etiketi, kimliği bilinmeyen hastanın tablo adı ve geçmiş özeti.
 *          TestCalistirici 21. grupta (arayüz biçimlendirme) bicimSinamalari'ndan sonra çağırır.
 * KAVRAM : Date ve getTime() -> zamanlar sabit bir andan milisaniyeyle kurulur  Slide01 s.36-37
 * KAVRAM : static metot -> sınamalar nesne oluşturmadan çağrılır        Slide01 s.41-43
 * İLİŞKİ : TestCalistirici (denetle, tcNo), TakipMetinleri, Basvuru, Triyaj, KimligiBilinmeyenHasta.
 * NEDEN  : Ekranlar Tebliğ'in süre hedefini bu metinlerle gösterir; "10 dakika 30 saniye" gibi
 *          sınırdaki bir değerin yanlış yazılması ekran açmadan yakalanmalıdır. Zamanlar "şimdi"den
 *          değil sabit bir andan kurulur; böylece sonuç saate göre değişmez.
 */
public class TakipEkranSinamalari {

    /** Sınamaların başlangıç anı (8 Aralık 2026 civarı; değerin kendisinin anlamı yok). */
    private static final long T0 = 1796700000000L;

    /** Bir dakikanın milisaniyesi. */
    private static final long DK = 60000L;

    /** Yalnızca static metot taşır; nesnesi oluşturulmaz. */
    private TakipEkranSinamalari() {
    }

    /**
     * Bütün sınamaları sırayla çalıştırır.
     *
     * @throws GecersizVeriHatasi örnek hasta ya da başvuru kurulamazsa (sınama kalır)
     */
    static void sinamalariCalistir() throws GecersizVeriHatasi {
        hedefAsimiSinamalari();
        sureHedefiDurumuSinamalari();
        metinSinamalari();
        gecmisSinamalari();
    }

    /**
     * @param dakikaOnce T0'dan kaç dakika önce geldiği
     * @param kod        verilecek triyaj düzeyi; YAPILMADI ise triyaj yapılmaz
     * @return T0'dan önce gelmiş, ayaktan, verilen düzeyde (gelişten 1 dk sonra triyajı yapılmış) başvuru
     * @throws GecersizVeriHatasi başvuru kurulamazsa
     */
    private static Basvuru basvuru(long dakikaOnce, int kod) throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TestCalistirici.tcNo(4100 + (int) dakikaOnce), "Deniz", "Kaya");
        Date gelis = new Date(T0 - dakikaOnce * DK);
        Basvuru b = new Basvuru(hasta, "Göğüs ağrısı", Basvuru.AYAKTAN, gelis);
        if (kod != Triyaj.YAPILMADI) {
            // Triyaj gelişten bir dakika sonra (zaman "şimdi"ye bağlı kalmasın diye kayıtla verilir).
            b.triyajUygula(new TriyajKaydi(b.getProtokolNo(), new Date(gelis.getTime() + DK), kod,
                    Triyaj.YAPILMADI, null, "", "", ""));
        }
        return b;
    }

    /**
     * Süre hedefinin aşımı: Kırmızı 2 (10 dk) ve Kırmızı 1 (0 dk) hedefi; sınırda milisaniye.
     *
     * @throws GecersizVeriHatasi örnek başvuru kurulamazsa
     */
    private static void hedefAsimiSinamalari() throws GecersizVeriHatasi {
        Date simdi = new Date(T0);
        Basvuru k2 = basvuru(41, Triyaj.KIRMIZI_2);
        TestCalistirici.denetle("Takip: Kırmızı 2, gelişten 41 dk -> hedef 31 dk aşıldı",
                TakipMetinleri.hedefAsimDakikasi(k2, simdi) == 31);
        TestCalistirici.denetle("Takip: tam 10 dk bekleyen Kırmızı 2 -> hedef aşılmadı (-1)",
                TakipMetinleri.hedefAsimDakikasi(basvuru(10, Triyaj.KIRMIZI_2), simdi) == -1);
        Basvuru sinirda = basvuru(10, Triyaj.KIRMIZI_2);
        Date otuzSaniyeSonra = new Date(T0 + 30000L);
        TestCalistirici.denetle("Takip: 10 dk 30 sn -> aşıldı, aşım 0 dk ('1 dk'dan az')",
                TakipMetinleri.hedefAsimDakikasi(sinirda, otuzSaniyeSonra) == 0
                        && TakipMetinleri.asimKisaMetni(0).equals("1 dk'dan az aşıldı"));
        TestCalistirici.denetle("Takip: Kırmızı 1 hedefi 0 dk -> 5 dk bekleyende aşım 5 dk",
                TakipMetinleri.hedefAsimDakikasi(basvuru(5, Triyaj.KIRMIZI_1), simdi) == 5);
        TestCalistirici.denetle("Takip: Yeşil ve Sarı için Tebliğ hedefi yok -> aşım hiç yok",
                TakipMetinleri.hedefAsimDakikasi(basvuru(300, Triyaj.YESIL), simdi) == -1
                        && TakipMetinleri.hedefAsimDakikasi(basvuru(300, Triyaj.SARI_1), simdi) == -1);
        TestCalistirici.denetle("Takip: kısa aşım metinleri (+31 dk, +1 sa 15 dk, boş)",
                TakipMetinleri.asimArtiMetni(31).equals("+31 dk")
                        && TakipMetinleri.asimArtiMetni(75).equals("+1 sa 15 dk")
                        && TakipMetinleri.asimArtiMetni(-1).isEmpty());
        TestCalistirici.denetle("Takip: bant metni Triyaj.hedefMetni'ni ve aşımı içerir",
                TakipMetinleri.hedefAsimMetni(k2, simdi).contains(Triyaj.hedefMetni(Triyaj.KIRMIZI_2))
                        && TakipMetinleri.hedefAsimMetni(k2, simdi).contains("31 dk aşıldı"));
    }

    /**
     * Süre hedefi durumunun cümlesi: triyajsız, hedefsiz, bekleyen, hedef içinde ve dışında muayene.
     *
     * @throws GecersizVeriHatasi örnek başvuru kurulamazsa
     */
    private static void sureHedefiDurumuSinamalari() throws GecersizVeriHatasi {
        Date simdi = new Date(T0);
        Doktor doktor = new Doktor(TestCalistirici.tcNo(4999), "Elif", "Aydın", "D-1", "elif.t", "1234", "Acil");
        TestCalistirici.denetle("Takip: triyajsız başvuruda süre hedefi 'Triyaj yapılınca belli olur'",
                TakipMetinleri.sureHedefiDurumu(basvuru(5, Triyaj.YAPILMADI), simdi).equals("Triyaj yapılınca belli olur"));
        TestCalistirici.denetle("Takip: Yeşilde çekirdeğin cümlesi (Tebliğde süre hedefi yok)",
                TakipMetinleri.sureHedefiDurumu(basvuru(60, Triyaj.YESIL), simdi).equals(Triyaj.hedefMetni(Triyaj.YESIL)));
        TestCalistirici.denetle("Takip: 5 dk bekleyen Kırmızı 2 -> 'henüz aşılmadı (gelişten 5 dk)'",
                TakipMetinleri.sureHedefiDurumu(basvuru(5, Triyaj.KIRMIZI_2), simdi).endsWith("henüz aşılmadı (gelişten 5 dk)"));
        Basvuru gec = basvuru(60, Triyaj.KIRMIZI_2);
        gec.muayeneyeAl(doktor, new Date(T0 - 34 * DK));
        TestCalistirici.denetle("Takip: 26. dakikada muayeneye alınan Kırmızı 2 -> 'hedef aşıldı: gelişten 26 dk ...'",
                TakipMetinleri.sureHedefiDurumu(gec, simdi).contains("hedef aşıldı: gelişten 26 dk sonra muayeneye alındı"));
        Basvuru zamaninda = basvuru(60, Triyaj.KIRMIZI_2);
        zamaninda.muayeneyeAl(doktor, new Date(T0 - 52 * DK));
        TestCalistirici.denetle("Takip: 8. dakikada muayeneye alınan Kırmızı 2 -> 'hedef içinde'",
                TakipMetinleri.sureHedefiDurumu(zamaninda, simdi).contains("hedef içinde: gelişten 8 dk"));
        TestCalistirici.denetle("Takip: muayeneye alınmış hastada aşım muayene anında durur (16 dk)",
                TakipMetinleri.hedefAsimDakikasi(gec, simdi) == 16);
    }

    /**
     * Süre metinleri, uzun bekleme eşiğinin etiketi, kimliği bilinmeyen hastanın tablo adı.
     *
     * @throws GecersizVeriHatasi örnek hasta kurulamazsa
     */
    private static void metinSinamalari() throws GecersizVeriHatasi {
        TestCalistirici.denetle("Takip: gün-saat metni (45 dk, 1 gün 1 sa, 2 gün, bilinmiyor)",
                TakipMetinleri.gunSaatMetni(45).equals("45 dk") && TakipMetinleri.gunSaatMetni(1500).equals("1 gün 1 sa")
                        && TakipMetinleri.gunSaatMetni(2880).equals("2 gün")
                        && TakipMetinleri.gunSaatMetni(Basvuru.SURE_YOK).equals("bilinmiyor"));
        String esik = TakipMetinleri.uzunBeklemeEsigiMetni(120);
        TestCalistirici.denetle("Takip: uzun bekleme eşiği 'yerel ayar / proje varsayımı' diye etiketlenir",
                esik.startsWith("Eşik 2 sa (120 dk)") && esik.contains("yerel ayar / proje varsayımı")
                        && TakipMetinleri.uzunBeklemeEsigiMetni(45).startsWith("Eşik 45 dk:"));
        Hasta kb = new KimligiBilinmeyenHasta("KB-0042", 45, "Erkek", "Mavi mont");
        Hasta bilinen = new Hasta(TestCalistirici.tcNo(4321), "Ayşe", "Kaya");
        TestCalistirici.denetle("Takip: kimliği bilinmeyen hastanın tablo adı geçici numarayla, null yazmaz",
                Bicim.kisaKimlik(kb).equals("KB-0042 · kimliği bilinmiyor")
                        && Bicim.kisaKimlik(bilinen).equals("Ayşe Kaya"));
    }

    /**
     * Hasta geçmişinin özeti: açık başvuru sayılmaz; son çıkış gün ve saatle yazılır.
     *
     * @throws GecersizVeriHatasi örnek başvuru kurulamazsa
     */
    private static void gecmisSinamalari() throws GecersizVeriHatasi {
        Basvuru acik = basvuru(30, Triyaj.SARI_2);
        Basvuru eski = basvuru(1600, Triyaj.YESIL);
        ArrayList<Basvuru> gecmis = new ArrayList<Basvuru>();
        gecmis.add(acik);
        gecmis.add(eski);
        TestCalistirici.denetle("Takip: geçmişte gösterilen başvuru sayılmaz (2 başvuru -> 1 başka)",
                TakipMetinleri.oncekiBasvuruSayisi(gecmis, acik) == 1);
        TestCalistirici.denetle("Takip: geçmiş özeti ('İlk başvurusu'; '2 başka başvuru · son çıkış 1 gün 1 sa önce')",
                TakipMetinleri.gecmisOzeti(0, Basvuru.SURE_YOK).equals("İlk başvurusu")
                        && TakipMetinleri.gecmisOzeti(2, 1500).equals("2 başka başvuru · son çıkış 1 gün 1 sa önce"));
    }
}

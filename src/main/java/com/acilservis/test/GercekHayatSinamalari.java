package com.acilservis.test;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.GelisZamaniKarsilastirici;
import com.acilservis.model.Hasta;
import com.acilservis.model.Hemsire;
import com.acilservis.model.Islem;
import com.acilservis.model.KayitGorevlisi;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;
import com.acilservis.model.Yatak;
import com.acilservis.pano.PanoVerisi;
import com.acilservis.veri.IkiAsamaliKayit;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.IstatistikHesaplayici;
import com.acilservis.yonetim.OrnekVeriUretici;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Scanner;

/*
 * DOSYA  : GercekHayatSinamalari.java
 * GÖREVİ : Gerçek bir acil serviste gereken işlerin sınamaları: zaman damgaları ve Ek-4 süre
 *          hedefleri, yerel ayar olan uzun bekleme eşiği, muayene olmadan ayrılma, tedavi reddi,
 *          hatalı kayıt, yeniden triyaj ve kalıcı triyaj geçmişi, hasta geçmişi, alerji durumu,
 *          kimliği bilinmeyen hasta, triyaj sırası ile muayene sırasının ayrılması, örnek veri ve
 *          bu değişiklikten önce yazılmış (eski biçimli) dosyaların okunması.
 *          TestCalistirici 30-38. gruplar olarak çağırır; sayaçlar ve yardımcılar onundur.
 * KAVRAM : Anonim iç sınıf -> sınanacak işlem Deneme arayüzünün yerinde yazılan bir
 *          gerçekleştirmesidir; sonuc() onu çalıştırıp ne olduğunu söyler   Slide05 s.23-24
 * KAVRAM : Arayüz (iç arayüz)                                            Slide04 s.17-22
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama   Slide03 s.18-19
 * KAVRAM : File, PrintWriter ve Scanner ile dosya hazırlama ve okuma       Slide03 s.43-46, s.48-50
 * İLİŞKİ : TestCalistirici (denetle, yeniSistem, tcNo, dosyayaYaz, satirVarMi, getTestKlasoru),
 *          DayaniklilikSinamalari (engelKoy, engelKaldir), AcilServisYonetimi ve model sınıfları. * NEDEN  : TestCalistirici tek dosyada çok uzamasın diye konu başına ayrı sınıf; sayaçlar ve
 *          yardımcılar tek yerde (TestCalistirici) kalır, toplam tek satırda yazılır.
 */
public class GercekHayatSinamalari {

    /** Varsayılan personelin şifresi. */
    private static final String SIFRE = TestCalistirici.SIFRE;

    /** Olağan aralıkta ölçüm: hiçbir triyaj kuralına uymaz (öneri yok). */
    private static final double ATES = 36.8;

    /** Yalnızca static metot taşır; nesnesi oluşturulmaz. */
    private GercekHayatSinamalari() {
    }

    /*
     * İÇ ARAYÜZ: Sınanacak tek bir işlem. Sınamalar bunu anonim iç sınıfla yerinde yazar;
     * böylece "bu işlem hangi hatayı atıyor" sorusu tek bir yardımcıyla (sonuc) cevaplanır.
     */
    private interface Deneme {
        /**
         * Sınanan işlemi yapar.
         *
         * @throws AcilServisHatasi işlem reddedilirse
         */
        void yap() throws AcilServisHatasi;
    }

    /**
     * İşlemi dener ve ne olduğunu kısa bir metinle söyler.
     *
     * @param deneme sınanacak işlem
     * @return "izin" (işlem yapıldı), GecersizVeriHatasi'nın alan adı, "yetkisiz", "bulunamadı"
     *         ya da başka bir hatanın mesajı
     */
    private static String sonuc(Deneme deneme) {
        try {
            deneme.yap();
            return "izin";
        }
        catch (GecersizVeriHatasi ex) {
            return ex.getAlanAdi();
        }
        catch (YetkisizIslemHatasi ex) {
            return "yetkisiz";
        }
        catch (KayitBulunamadiHatasi ex) {
            return "bulunamadı";
        }
        catch (AcilServisHatasi ex) {
            return "hata: " + ex.getMessage();
        }
    }

    /**
     * Sayaca sonuç yazar (kısa yazım için).
     *
     * @param aciklama sınamanın açıklaması
     * @param kosul    sınama geçtiyse true
     */
    private static void denetle(String aciklama, boolean kosul) {
        TestCalistirici.denetle(aciklama, kosul);
    }

    /**
     * @param zaman  başlangıç anı
     * @param dakika eklenecek (eksi olabilir) dakika
     * @return zamandan dakika kadar sonraki an
     */
    private static Date dk(Date zaman, int dakika) {
        return new Date(zaman.getTime() + dakika * 60000L);
    }

    /** @return olağan değerlerde, hiçbir kurala uymayan ölçüm */
    private static VitalBulgu olaganOlcum() throws GecersizVeriHatasi {
        return new VitalBulgu(ATES, 80, 120, 80, 16, 98);
    }

    /** @return oksijen satürasyonu yüzde 85 olan ölçüm (öneri: Kırmızı kategori 2) */
    private static VitalBulgu dusukSaturasyon() throws GecersizVeriHatasi {
        return new VitalBulgu(37.0, 100, 125, 80, 22, 85);
    }

    /** @return varsayılan yönetici doktorla aynı sicilli doktor nesnesi (dosyadaki doktora bağlanır) */
    private static Doktor sinamaDoktoru() throws GecersizVeriHatasi {
        return new Doktor(TestCalistirici.TC_2, "Elif", "Aydın", "D-901", "drsinama", SIFRE, "Acil Tıp");
    }

    /**
     * Geçmiş bir saatte gelmiş (isteğe bağlı triyajı yapılmış) uydurma başvuru kurar; sisteme
     * ornekBasvuruEkle ile eklenir.
     *
     * @param tc            hastanın T.C. numarası
     * @param ad            hastanın adı
     * @param dakikaOnce    kaç dakika önce geldiği
     * @param triyajKodu    verilecek düzey; 0 ise triyaj yapılmaz
     * @param triyajDakika  gelişten kaç dakika sonra triyaj yapıldığı
     * @return başvuru
     * @throws GecersizVeriHatasi değerlerden biri reddedilirse
     */
    private static Basvuru gecmisBasvuru(String tc, String ad, int dakikaOnce, int triyajKodu, int triyajDakika)
            throws GecersizVeriHatasi {
        Date gelis = dk(new Date(), -dakikaOnce);
        Basvuru basvuru = new Basvuru(new Hasta(tc, ad, "Sınama"), "Sınama şikâyeti", Basvuru.AYAKTAN, gelis);
        if (triyajKodu != Triyaj.YAPILMADI) {
            basvuru.triyajUygula(new TriyajKaydi(basvuru.getProtokolNo(), dk(gelis, triyajDakika), triyajKodu,
                    Triyaj.YAPILMADI, null, "", "", ""));
        }
        return basvuru;
    }

    /**
     * Günlük satırlarından birinde aranan metin geçiyor mu bakar.
     *
     * @param gunluk  işlem günlüğünün satırları
     * @param aranan  aranan metin
     * @return geçiyorsa true
     */
    private static boolean gunlukteVar(ArrayList<String> gunluk, String aranan) {
        for (int i = 0; i < gunluk.size(); i++) {
            if (gunluk.get(i).contains(aranan)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param dosya okunacak UTF-8 dosya
     * @return bütün satırlar (başlık dahil)
     * @throws IOException dosya açılamazsa
     */
    private static ArrayList<String> dosyaSatirlari(File dosya) throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                satirlar.add(okuyucu.nextLine());
            }
        }
        return satirlar;
    }

    /**
     * Dosyada verilen metinle başlayan satırın bir alanını değiştirir (elle bozulmuş dosya için).
     *
     * @param dosya     değiştirilecek dosya
     * @param satirBasi değiştirilecek satırın başı
     * @param alanNo    değiştirilecek alanın sırası (0'dan)
     * @param yeniDeger alanın yeni değeri
     * @throws IOException dosya okunamaz ya da yazılamazsa
     */
    private static void alanDegistir(File dosya, String satirBasi, int alanNo, String yeniDeger) throws IOException {
        ArrayList<String> satirlar = dosyaSatirlari(dosya);
        String[] yeni = new String[satirlar.size()];
        for (int i = 0; i < satirlar.size(); i++) {
            yeni[i] = satirlar.get(i);
            if (yeni[i].startsWith(satirBasi)) {
                String[] alan = yeni[i].split(";", -1);
                alan[alanNo] = yeniDeger;
                String birlesik = alan[0];
                for (int j = 1; j < alan.length; j++) {
                    birlesik = birlesik + ";" + alan[j];
                }
                yeni[i] = birlesik;
            }
        }
        TestCalistirici.dosyayaYaz(dosya, yeni);
    }

    /**
     * Klasördeki verileri yeni bir sistem nesnesiyle yükler ("programı kapatıp açmak").
     *
     * @param klasor veri klasörü
     * @param kim    oturum açacak kullanıcı adı
     * @return yüklenmiş, oturumu açık sistem
     * @throws AcilServisHatasi yükleme ya da oturum açma reddedilirse
     */
    private static AcilServisYonetimi yenidenAc(File klasor, String kim) throws AcilServisHatasi {
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap(kim, SIFRE);
        return yonetim;
    }

    // ================================================================== 30: zaman ve süre hedefi

    /**
     * 30. grup: Ek-4 süre hedefleri, zaman damgaları, hedefi aşanlar ve uzun bekleyenler listesi,
     * yerel ayar ve zamanların kaydedilip okunması.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanamazsa
     */
    static void zamanSinamalari() throws AcilServisHatasi, IOException {
        hedefSinamalari();
        saniyeSinirSinamalari();
        zamanDamgasiSinamalari();
        bekleyenListeSinamalari();
    }

    /**
     * Triyaj.hedefDakika değerlerini ve Basvuru.hedefAsildiMi sınırlarını sınar.
     *
     * @throws GecersizVeriHatasi sınama başvurusu kurulamazsa
     */
    private static void hedefSinamalari() throws GecersizVeriHatasi {
        denetle("Ek-4: Kırmızı 1 hedefi 0 dk (hiç bekletilmeden), Kırmızı 2 hedefi 10 dk",
                Triyaj.hedefDakika(Triyaj.KIRMIZI_1) == 0 && Triyaj.hedefDakika(Triyaj.KIRMIZI_2) == 10);
        denetle("Sarı, Yeşil ve triyajsız için hedef yok (Tebliğ dakika vermez)",
                Triyaj.hedefDakika(Triyaj.SARI_1) == Triyaj.HEDEF_YOK && Triyaj.hedefDakika(Triyaj.SARI_2) == Triyaj.HEDEF_YOK
                        && Triyaj.hedefDakika(Triyaj.YESIL) == Triyaj.HEDEF_YOK
                        && Triyaj.hedefDakika(Triyaj.YAPILMADI) == Triyaj.HEDEF_YOK);
        denetle("Hedef metni kaynağını söyler, hedefi olmayanda bunu açıkça yazar",
                Triyaj.hedefMetni(Triyaj.KIRMIZI_2).equals("10 dakika içinde (Tebliğ Ek-4)")
                        && Triyaj.hedefMetni(Triyaj.YESIL).equals("Tebliğde süre hedefi yok"));
        Date gelis = new GregorianCalendar(2026, 11, 1, 10, 0).getTime();
        Hasta hasta = new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz");
        Basvuru k2 = new Basvuru(9101, hasta, gelis, "Nefes darlığı", Basvuru.AYAKTAN);
        k2.triyajUygula(new TriyajKaydi(9101, dk(gelis, 2), Triyaj.KIRMIZI_2, 0, null, "", "", ""));
        denetle("Kırmızı 2: gelişten 10. dakikada hedef aşılmamış, 11. dakikada aşılmış",
                !k2.hedefAsildiMi(dk(gelis, 10)) && k2.hedefAsildiMi(dk(gelis, 11)));
        Basvuru k1 = new Basvuru(9102, hasta, gelis, "Bilinç kaybı", Basvuru.AMBULANS);
        k1.triyajUygula(new TriyajKaydi(9102, gelis, Triyaj.KIRMIZI_1, 0, null, "", "", ""));
        denetle("Kırmızı 1: aynı dakikada aşılmamış, bir dakika bekleyince aşılmış",
                !k1.hedefAsildiMi(gelis) && k1.hedefAsildiMi(dk(gelis, 1)));
        Basvuru sari = new Basvuru(9103, hasta, gelis, "Karın ağrısı", Basvuru.AYAKTAN);
        sari.triyajUygula(new TriyajKaydi(9103, gelis, Triyaj.SARI_1, 0, null, "", "", ""));
        denetle("Sarı 1: 500 dakika beklese de hedef aşımı denmez (Ek-4 süre vermiyor)",
                !sari.hedefAsildiMi(dk(gelis, 500)));
        Doktor doktor = sinamaDoktoru();
        k2.muayeneyeAl(doktor, dk(gelis, 8));
        k1.muayeneyeAl(doktor, dk(gelis, 15));
        denetle("8. dakikada muayeneye alınan Kırmızı 2 sonradan da aşılmış sayılmaz; 15. dakikada alınan Kırmızı 1 aşılmış kalır",
                !k2.hedefAsildiMi(dk(gelis, 300)) && k2.muayeneyeKadarDakika() == 8 && k1.hedefAsildiMi(dk(gelis, 300)));
        Basvuru eski = new Basvuru(9104, hasta, gelis, "Göğüs ağrısı", Basvuru.AYAKTAN);
        eski.kayitliDurumuYukle(Triyaj.KIRMIZI_2, Durum.MUAYENEDE, null, doktor, 0, "", null);
        denetle("Eski kayıt (muayene zamanı yazılmamış): süre bilinmediği için aşım denmez",
                !eski.hedefAsildiMi(dk(gelis, 300)) && eski.muayeneyeKadarDakika() == Basvuru.SURE_YOK);
    }

    /**
     * Süre hedefinin tam dakikaya kesilmeden, milisaniyeyle karşılaştırıldığını sınar
     * (10 dk 59 sn bekleyen Kırmızı 2 hedefi aşmıştır); istatistikteki Kırmızı 2 oranının da
     * aynı sınırı kullandığını ve "Hatalı kayıt" olarak kapatılan başvuruyu saymadığını sınar.
     *
     * @throws GecersizVeriHatasi sınama başvurusu kurulamazsa
     */
    private static void saniyeSinirSinamalari() throws GecersizVeriHatasi {
        Date gelis = new GregorianCalendar(2026, 11, 2, 10, 0).getTime();
        Hasta hasta = new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz");
        Basvuru k2 = new Basvuru(9111, hasta, gelis, "Nefes darlığı", Basvuru.AYAKTAN);
        k2.triyajUygula(new TriyajKaydi(9111, dk(gelis, 1), Triyaj.KIRMIZI_2, 0, null, "", "", ""));
        long t = gelis.getTime();
        denetle("Kırmızı 2: 10:00 aşılmamış; 10:01 ve 10:59 aşılmış (tam dakikaya kesilmez)",
                !k2.hedefAsildiMi(new Date(t + 600000L)) && k2.hedefAsildiMi(new Date(t + 601000L))
                        && k2.hedefAsildiMi(new Date(t + 659000L)));
        Basvuru k1 = new Basvuru(9112, hasta, gelis, "Bilinç kaybı", Basvuru.AMBULANS);
        k1.triyajUygula(new TriyajKaydi(9112, gelis, Triyaj.KIRMIZI_1, 0, null, "", "", ""));
        denetle("Kırmızı 1: 59 saniye bekleme \"hiç bekletilmeden\" sayılmaz",
                k1.hedefAsildiMi(new Date(t + 59000L)));
        Doktor doktor = sinamaDoktoru();
        Basvuru tam = new Basvuru(9113, hasta, gelis, "Nefes darlığı", Basvuru.AYAKTAN);
        tam.triyajUygula(new TriyajKaydi(9113, dk(gelis, 1), Triyaj.KIRMIZI_2, 0, null, "", "", ""));
        tam.muayeneyeAl(doktor, new Date(t + 600000L));
        Basvuru gec = new Basvuru(9114, hasta, gelis, "Nefes darlığı", Basvuru.AYAKTAN);
        gec.triyajUygula(new TriyajKaydi(9114, dk(gelis, 1), Triyaj.KIRMIZI_2, 0, null, "", "", ""));
        gec.muayeneyeAl(doktor, new Date(t + 659000L));
        Basvuru hatali = new Basvuru(9115, hasta, gelis, "Yanlış açıldı", Basvuru.AYAKTAN);
        hatali.triyajUygula(new TriyajKaydi(9115, dk(gelis, 1), Triyaj.KIRMIZI_2, 0, null, "", "", ""));
        hatali.hataliKayitOlarakKapat("Yanlış hastaya açıldı", dk(gelis, 30));
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        liste.add(tam);
        liste.add(gec);
        liste.add(hatali);
        IstatistikHesaplayici ist = new IstatistikHesaplayici(liste, new Yatak[0], gelis, dk(gelis, 60));
        Oran oran = ist.kirmizi2HedefOrani();
        denetle("İstatistik: 10:00'da muayene içeride, 10:59'da dışarıda (oran 1/2); hatalı kayıt gelişe ve "
                        + "orana girmez, sonuçlarda görünür",
                tam.hedefIcindeMuayeneEdildiMi() && !gec.hedefIcindeMuayeneEdildiMi() && oran != null
                        && oran.getPay() == 1 && oran.getPayda() == 2 && ist.getGelisSayisi() == 2
                        && ist.getHataliKayitSayisi() == 1 && ist.sonucaGoreSayilar()[Durum.HATALI_KAYIT] == 1
                        && ist.duzeyeGoreSayilar()[Triyaj.KIRMIZI_2] == 2);
    }

    /**
     * Geçişlerin zaman damgalarını, derin kopyayı ve geriYukle'yi sınar.
     *
     * @throws GecersizVeriHatasi sınama başvurusu kurulamazsa
     */
    private static void zamanDamgasiSinamalari() throws GecersizVeriHatasi {
        final Date gelis = new GregorianCalendar(2026, 11, 1, 12, 0).getTime();
        final Basvuru b = new Basvuru(9201, new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz"), gelis, "Karın ağrısı",
                Basvuru.AYAKTAN);
        denetle("Triyajdan önce süreler SURE_YOK, zamanlar boş",
                b.triyajaKadarDakika() == Basvuru.SURE_YOK && b.muayeneyeKadarDakika() == Basvuru.SURE_YOK
                        && b.getTriyajZamani() == null);
        b.triyajUygula(new TriyajKaydi(9201, dk(gelis, 4), Triyaj.SARI_2, 0, null, "", "", ""));
        b.triyajUygula(new TriyajKaydi(9201, dk(gelis, 30), Triyaj.SARI_1, 0, null, "", "", ""));
        denetle("Triyaj zamanı yazılır (gelişten 4 dk); yeniden triyaj ilk triyaj zamanını değiştirmez",
                b.triyajaKadarDakika() == 4 && b.getTriyajKodu() == Triyaj.SARI_1);
        Basvuru kopya = b.clone();
        final Doktor doktor = sinamaDoktoru();
        b.muayeneyeAl(doktor, dk(gelis, 40));
        b.gozlemeAl(2, dk(gelis, 55));
        denetle("Muayene ve gözlem zamanları yazılır",
                b.muayeneyeKadarDakika() == 40 && b.getGozlemZamani().getTime() == dk(gelis, 55).getTime());
        denetle("Kopya derindir: asılda sonradan yazılan zamanlar kopyada yok, geçmiş iki kayıt",
                kopya.getMuayeneZamani() == null && kopya.getGozlemZamani() == null && kopya.getTriyajGecmisi().size() == 2);
        b.geriYukle(kopya);
        denetle("geriYukle zamanları ve durumu geri getirir",
                b.getMuayeneZamani() == null && b.getGozlemZamani() == null && b.getDurum() == Durum.MUAYENE_BEKLIYOR
                        && b.triyajaKadarDakika() == 4);
        String alan = sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                b.muayeneyeAl(doktor, dk(gelis, -5));
            }
        });
        denetle("Gelişten önceki bir zaman reddedilir", alan.equals("Muayene zamanı"));
        b.getTriyajZamani().setTime(0);
        denetle("Zaman getter'ı kopya verir (dışarıdan değiştirilemez)", b.triyajaKadarDakika() == 4);
    }

    /**
     * Yönetim sınıfının hedefi aşanlar ve uzun bekleyenler listelerini, yerel ayarı ve
     * zamanların dosyaya yazılıp okunmasını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      ayar dosyası hazırlanamazsa
     */
    private static void bekleyenListeSinamalari() throws AcilServisHatasi, IOException {
        final AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-zaman");
        File klasor = y.getVeriKlasoru();
        y.girisYap("elif", SIFRE);
        Basvuru hedefli = gecmisBasvuru(TestCalistirici.tcNo(301), "Hedef", 25, Triyaj.KIRMIZI_2, 2);
        Basvuru sariUzun = gecmisBasvuru(TestCalistirici.tcNo(302), "Uzun", 200, Triyaj.SARI_1, 5);
        Basvuru triyajsiz = gecmisBasvuru(TestCalistirici.tcNo(303), "Bekleyen", 130, Triyaj.YAPILMADI, 0);
        Basvuru yeniK2 = gecmisBasvuru(TestCalistirici.tcNo(304), "Yeni", 5, Triyaj.KIRMIZI_2, 1);
        Basvuru[] hepsi = {hedefli, sariUzun, triyajsiz, yeniK2};
        for (int i = 0; i < hepsi.length; i++) {
            y.ornekBasvuruEkle(hepsi[i]);
        }
        ArrayList<Basvuru> asan = y.hedefiAsanBekleyenler();
        denetle("Hedefi aşanlar: yalnızca 25 dk bekleyen Kırmızı 2 (5 dk bekleyen ve Sarı 1 değil)",
                asan.size() == 1 && asan.get(0) == hedefli);
        ArrayList<Basvuru> uzun = y.uzunBekleyenler();
        denetle("Uzun bekleyenler (yerel ayar, varsayılan 120 dk): 200 ve 130 dk bekleyen, en uzun önce",
                y.getUzunBeklemeEsigiDakika() == 120 && uzun.size() == 2 && uzun.get(0) == sariUzun && uzun.get(1) == triyajsiz);
        y.uzunBeklemeEsiginiDegistir(150);
        denetle("Eşik 150 dk olunca yalnızca 200 dk bekleyen kalır", y.uzunBekleyenler().size() == 1);
        denetle("Sınır dışı eşik (5 dk) reddedilir", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.uzunBeklemeEsiginiDegistir(5);
            }
        }).equals("Uzun bekleme eşiği"));
        y.girisYap("isil", SIFRE);
        denetle("Eşiği yönetici olmayan değiştiremez", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.uzunBeklemeEsiginiDegistir(200);
            }
        }).equals("yetkisiz"));
        y.kapat();
        ayarKayitSinamalari(klasor, sariUzun);
    }

    /**
     * Eşiğin ve zaman damgalarının kaydedilip okunmasını, tanınmayan ayar satırını sınar.
     *
     * @param klasor   veri klasörü (eşik 150 dk olarak kaydedilmiş)
     * @param sariUzun zaman damgası karşılaştırılacak başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      ayar dosyası yazılamazsa
     */
    private static void ayarKayitSinamalari(File klasor, Basvuru sariUzun) throws AcilServisHatasi, IOException {
        AcilServisYonetimi ikinci = yenidenAc(klasor, "elif");
        Basvuru okunan = ikinci.basvuruBul(sariUzun.getProtokolNo());
        denetle("Eşik ayarlar.txt'ye yazılır ve yeniden okunur",
                ikinci.getUzunBeklemeEsigiDakika() == 150
                        && TestCalistirici.satirVarMi(new File(klasor, "ayarlar.txt"), "uzunBeklemeEsigiDakika;150"));
        denetle("Zaman damgaları kaydedilip aynen okunur; yeniden açılan sistemde de hedef aşımı görünür",
                okunan.getTriyajZamani().getTime() == sariUzun.getTriyajZamani().getTime()
                        && okunan.getMuayeneZamani() == null && ikinci.hedefiAsanBekleyenler().size() == 1);
        ikinci.kapat();
        String[] ayarlar = {"# anahtar;deger", "uzunBeklemeEsigiDakika;90", "bilinmeyenAyar;5"};
        TestCalistirici.dosyayaYaz(new File(klasor, "ayarlar.txt"), ayarlar);
        AcilServisYonetimi ucuncu = yenidenAc(klasor, "elif");
        denetle("Tanınmayan ayar satırı atlanır ve sayılır, bilinen ayar okunur",
                ucuncu.getAtlananSatirSayisi() == 1 && ucuncu.getUzunBeklemeEsigiDakika() == 90);
        ucuncu.kapat();
    }

    // ================================================================== 31: yeni kapanışlar

    /**
     * 31. grup: muayene olmadan ayrılma, tedavi reddi ve hatalı kayıt.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanamazsa
     */
    static void kapanisSinamalari() throws AcilServisHatasi, IOException {
        kapanisModelSinamalari();
        kapanisYetkiSinamalari();
        kapanisYonetimSinamalari();
    }

    /**
     * Durum sabitlerini ve Basvuru'daki yeni kapanış geçişlerini sınar.
     *
     * @throws GecersizVeriHatasi sınama başvurusu kurulamazsa
     */
    private static void kapanisModelSinamalari() throws GecersizVeriHatasi {
        denetle("Yeni durumların adları tanımlı, üçü de kapalı sayılır, durum sayısı 10",
                Durum.adiniVer(Durum.AYRILDI).equals("Muayene olmadan ayrıldı")
                        && Durum.adiniVer(Durum.TEDAVI_RET).equals("Tedaviyi reddetti")
                        && Durum.adiniVer(Durum.HATALI_KAYIT).equals("Hatalı kayıt") && Durum.kapaliMi(Durum.AYRILDI)
                        && Durum.kapaliMi(Durum.TEDAVI_RET) && Durum.kapaliMi(Durum.HATALI_KAYIT) && Durum.DURUM_SAYISI == 10);
        denetle("Çıkış kararı yalnızca taburcu, sevk, yatış; yeni kapanışlar çıkış kararı değil",
                Durum.cikisKarariMi(Durum.TABURCU) && !Durum.cikisKarariMi(Durum.AYRILDI)
                        && !Durum.cikisKarariMi(Durum.HATALI_KAYIT) && !Durum.kapaliMi(Durum.GOZLEMDE));
        final Basvuru muayenede = new Basvuru(new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz"), "Baş ağrısı", Basvuru.AYAKTAN);
        muayenede.triyajUygula(Triyaj.SARI_2, null);
        muayenede.muayeneyeAl(sinamaDoktoru());
        denetle("kapat() yeni kapanış kodlarını kabul etmez", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                muayenede.kapat(Durum.AYRILDI, "Tanı");
            }
        }).equals("Çıkış kararı"));
        denetle("Muayenedeki hasta için 'muayene olmadan ayrıldı' kaydedilemez", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                muayenede.muayeneOlmadanAyrildi("");
            }
        }).equals("Durum"));
        denetle("Tedavi reddi açıklamasız kaydedilmez", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                muayenede.tedaviyiReddetti("  ");
            }
        }).equals("Açıklama"));
        muayenede.gozlemeAl(3);
        muayenede.tedaviyiReddetti("Bilgilendirildi, ret belgesi imzalandı");
        denetle("Gözlemdeki hasta tedaviyi reddedince başvuru kapanır, yatak numarası sıfırlanır",
                muayenede.getDurum() == Durum.TEDAVI_RET && muayenede.getYatakNo() == 0 && muayenede.getCikisZamani() != null);
        kapanisSinirSinamalari(muayenede);
    }

    /**
     * Bekleyen hastada tedavi reddini, boş hatalı kayıt nedenini ve kapanmış başvurunun yeniden
     * kapatılmasını sınar.
     *
     * @param kapanmis tedavi reddiyle kapanmış başvuru
     * @throws GecersizVeriHatasi sınama başvurusu kurulamazsa
     */
    private static void kapanisSinirSinamalari(final Basvuru kapanmis) throws GecersizVeriHatasi {
        final Basvuru bekleyen = new Basvuru(new Hasta(TestCalistirici.TC_2, "Burak", "Demir"), "Kesik", Basvuru.AYAKTAN);
        denetle("Bekleyen hasta için tedavi reddi kaydedilmez (önce hekim bilgilendirir)", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                bekleyen.tedaviyiReddetti("Beklemek istemedi, reddetti");
            }
        }).equals("Durum"));
        denetle("Hatalı kayıt nedeni boş olamaz; kapanmış başvuru yeniden kapatılamaz", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                bekleyen.hataliKayitOlarakKapat("");
            }
        }).equals("Neden") && sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                kapanmis.hataliKayitOlarakKapat("Yanlış hastaya açılmış");
            }
        }).equals("Durum"));
    }

    /**
     * Yeni işlem kodlarının rollere göre yetkilerini sınar.
     *
     * @throws GecersizVeriHatasi personel nesnesi kurulamazsa
     */
    private static void kapanisYetkiSinamalari() throws GecersizVeriHatasi {
        KayitGorevlisi gorevli = new KayitGorevlisi(TestCalistirici.tcNo(380), "Gökhan", "Yıldız", "K-380", "kg380", SIFRE, 2);
        Hemsire hemsire = new Hemsire(TestCalistirici.tcNo(381), "Işıl", "Şimşek", "H-381", "hm381", SIFRE, true);
        Doktor doktor = new Doktor(TestCalistirici.tcNo(382), "Elif", "Aydın", "D-382", "dr382", SIFRE, "Acil Tıp");
        denetle("Yetki: kayıt görevlisi ayrılma kaydı ve hatalı kayıt yapar, muayene (tedavi reddi) yapamaz",
                gorevli.yapabilirMi(Islem.AYRILMA_KAYDI) && gorevli.yapabilirMi(Islem.HATALI_KAYIT)
                        && !gorevli.yapabilirMi(Islem.MUAYENE));
        boolean hemsireOnce = hemsire.yapabilirMi(Islem.AYRILMA_KAYDI) && !hemsire.yapabilirMi(Islem.HATALI_KAYIT);
        hemsire.setYonetici(true);
        denetle("Yetki: hemşire ayrılma kaydı yapar; hatalı kaydı yalnızca yöneticiyse kapatır",
                hemsireOnce && hemsire.yapabilirMi(Islem.HATALI_KAYIT));
        boolean doktorOnce = doktor.yapabilirMi(Islem.AYRILMA_KAYDI) && doktor.yapabilirMi(Islem.MUAYENE)
                && !doktor.yapabilirMi(Islem.HATALI_KAYIT);
        doktor.setYonetici(true);
        denetle("Yetki: doktor ayrılma kaydı ve tedavi reddi (muayene) yapar; yönetici doktor hatalı kayıt kapatır",
                doktorOnce && doktor.yapabilirMi(Islem.HATALI_KAYIT));
    }

    /**
     * Yönetim sınıfı üzerinden üç kapanışı, geri almayı, günlüğü, kaydı ve tutarsız satırı sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanamazsa
     */
    private static void kapanisYonetimSinamalari() throws AcilServisHatasi, IOException {
        final AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-kapanis");
        File klasor = y.getVeriKlasoru();
        y.girisYap("gokhan", SIFRE);
        final Basvuru ayrilan = y.hastaKaydet(TestCalistirici.tcNo(311), "Ali", "Kaya", "Baş ağrısı", Basvuru.AYAKTAN);
        final Basvuru hatali = y.hastaKaydet(TestCalistirici.tcNo(312), "Can", "Koç", "Öksürük", Basvuru.AYAKTAN);
        final Basvuru reddeden = y.hastaKaydet(TestCalistirici.tcNo(313), "Ece", "Ünal", "Karın ağrısı", Basvuru.AYAKTAN);
        y.muayeneOlmadanAyrildi(ayrilan.getProtokolNo(), "Üç kez çağrıldı, yoktu");
        denetle("Kayıt görevlisi 'muayene olmadan ayrıldı' kaydını girer; başvuru açık listeden çıkar",
                ayrilan.getDurum() == Durum.AYRILDI && !y.listele().contains(ayrilan)
                        && ayrilan.getTaniNotu().equals("Üç kez çağrıldı, yoktu"));
        y.geriAl(ayrilan.getProtokolNo());
        denetle("Hasta geri dönerse ayrılma geri alınır (triyaj sırasına döner)",
                ayrilan.getDurum() == Durum.TRIYAJ_BEKLIYOR && ayrilan.getCikisZamani() == null);
        y.muayeneOlmadanAyrildi(ayrilan.getProtokolNo(), "");
        denetle("Hatalı kayıt nedeni kısa olamaz", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.hataliKayitKapat(hatali.getProtokolNo(), "yanlış");
            }
        }).equals("Neden"));
        y.hataliKayitKapat(hatali.getProtokolNo(), "Aynı hasta için ikinci kez açıldı");
        denetle("Hatalı kayıt silinmez: başvuru ve hasta kayıtta kalır, açık listede görünmez",
                hatali.getDurum() == Durum.HATALI_KAYIT && y.basvuruBul(hatali.getProtokolNo()) == hatali
                        && y.hastaAra(TestCalistirici.tcNo(312)) != null && !y.listele().contains(hatali));
        tedaviReddiYonetimSinamalari(y, reddeden);
        ArrayList<String> gunluk = y.islemGunluguOku();
        denetle("Üç kapanış da işlem günlüğüne yazılır",
                gunlukteVar(gunluk, "Muayene olmadan ayrıldı: protokol " + ayrilan.getProtokolNo())
                        && gunlukteVar(gunluk, "Hatalı kayıt: protokol " + hatali.getProtokolNo())
                        && gunlukteVar(gunluk, "Tedaviyi reddetti: protokol " + reddeden.getProtokolNo()));
        y.kapat();
        kapanisKayitSinamalari(klasor, ayrilan.getProtokolNo(), hatali.getProtokolNo(), reddeden.getProtokolNo());
    }

    /**
     * Tedavi reddinin yetkisini, açıklama kuralını ve yatağın boşalmasını sınar.
     *
     * @param y        sistem
     * @param reddeden triyaj bekleyen başvuru (sonunda tedavi reddiyle kapanır)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void tedaviReddiYonetimSinamalari(final AcilServisYonetimi y, final Basvuru reddeden)
            throws AcilServisHatasi {
        y.girisYap("isil", SIFRE);
        denetle("Hemşire (yönetici değil) hatalı kayıt kapatamaz ve tedavi reddi kaydedemez", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.hataliKayitKapat(reddeden.getProtokolNo(), "Yanlış hasta seçilmiş");
            }
        }).equals("yetkisiz") && sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.tedaviReddiKaydet(reddeden.getProtokolNo(), "Bilgilendirildi ve reddetti");
            }
        }).equals("yetkisiz"));
        y.triyajYap(reddeden.getProtokolNo(), Triyaj.SARI_2, null);
        y.girisYap("elif", SIFRE);
        y.siradakiHastayiCagir();
        y.yatakAta(reddeden.getProtokolNo(), 2);
        denetle("Tedavi reddi açıklaması kısa olamaz", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.tedaviReddiKaydet(reddeden.getProtokolNo(), "ret");
            }
        }).equals("Açıklama"));
        y.tedaviReddiKaydet(reddeden.getProtokolNo(), "Bilgilendirildi, ret belgesi imzalandı");
        denetle("Doktor tedavi reddini kaydeder; gözlem yatağı boşalır",
                reddeden.getDurum() == Durum.TEDAVI_RET && !y.getYataklar()[1].isDolu());
    }

    /**
     * Yeni kapanışların dosyaya yazılıp okunmasını ve tutarsız satırın atlanmasını sınar.
     *
     * @param klasor    veri klasörü
     * @param ayrilan   ayrılan başvurunun protokol numarası
     * @param hatali    hatalı kaydın protokol numarası
     * @param reddeden  tedaviyi reddedenin protokol numarası
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya değiştirilemezse
     */
    private static void kapanisKayitSinamalari(File klasor, final int ayrilan, int hatali, int reddeden)
            throws AcilServisHatasi, IOException {
        AcilServisYonetimi ikinci = yenidenAc(klasor, "elif");
        Basvuru a = ikinci.basvuruBul(ayrilan);
        Basvuru h = ikinci.basvuruBul(hatali);
        Basvuru r = ikinci.basvuruBul(reddeden);
        denetle("Yeni kapanışlar kaydedilip aynen okunur (durum, not, doktor)",
                a.getDurum() == Durum.AYRILDI && a.getDoktor() == null && h.getDurum() == Durum.HATALI_KAYIT
                        && h.getTaniNotu().equals("Aynı hasta için ikinci kez açıldı") && r.getDurum() == Durum.TEDAVI_RET
                        && r.getDoktor() != null && ikinci.getAtlananSatirSayisi() == 0);
        ikinci.kapat();
        // Elle bozulmuş satır: muayene olmadan ayrılan başvuruya doktor yazılmış.
        alanDegistir(new File(klasor, "basvurular.txt"), ayrilan + ";", 7, "D-001");
        final AcilServisYonetimi ucuncu = yenidenAc(klasor, "elif");
        denetle("Doktoru yazılmış 'ayrıldı' satırı tutarsızdır: atlanır ve sayılır",
                ucuncu.getAtlananSatirSayisi() == 1 && sonuc(new Deneme() {
                    /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
                    @Override
                    public void yap() throws AcilServisHatasi {
                        ucuncu.basvuruBul(ayrilan);
                    }
                }).equals("bulunamadı"));
        ucuncu.kapat();
    }

    // ================================================================== 32: yeniden triyaj ve geçmiş

    /**
     * 32. grup: triyaj kaydı, yeniden triyaj, öneri altı işareti, değişmezlik, geri alma,
     * kayıt ve okuma, çelişen ve eksik geçmiş dosyası.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanamazsa
     */
    static void gecmisSinamalari() throws AcilServisHatasi, IOException {
        final AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-gecmis");
        File klasor = y.getVeriKlasoru();
        y.girisYap("gokhan", SIFRE);
        final Basvuru b = y.hastaKaydet(TestCalistirici.tcNo(321), "Deniz", "Kaplan", "Nefes darlığı", Basvuru.AYAKTAN);
        final int no = b.getProtokolNo();
        y.girisYap("isil", SIFRE);
        VitalBulgu olagan = olaganOlcum();
        y.triyajYap(no, Triyaj.SARI_2, olagan);
        TriyajKaydi ilk = b.getSonTriyajKaydi();
        denetle("İlk triyaj kalıcı kayıt olur: düzey, yapan (sicil ve ad), öneri, ölçüm, zaman",
                b.getTriyajGecmisi().size() == 1 && ilk.getDuzey() == Triyaj.SARI_2 && ilk.getYapanSicilNo().equals("H-001")
                        && ilk.getYapanAdSoyad().equals("Işıl Şimşek") && ilk.getOnerilenDuzey() == Triyaj.YAPILMADI
                        && ilk.getVital() == olagan && ilk.getZaman() != null);
        ikinciTriyajReddiSinamasi(y, no);
        VitalBulgu dusuk = dusukSaturasyon();
        y.yenidenTriyajYap(no, Triyaj.SARI_1, dusuk, "Satürasyon düştü, hekim yolda");
        TriyajKaydi ikinci = b.getSonTriyajKaydi();
        denetle("Yeniden triyaj geçmişe eklenir; şimdiki düzey son kayıttır, ilk kayıt değişmez",
                b.getTriyajGecmisi().size() == 2 && b.getTriyajKodu() == Triyaj.SARI_1
                        && b.getTriyajGecmisi().get(0) == ilk && ilk.getDuzey() == Triyaj.SARI_2);
        denetle("Öneriden az acil seçildiği kayıtta görünür (öneri Kırmızı 2, seçilen Sarı 1), neden saklanır",
                ikinci.getOnerilenDuzey() == Triyaj.KIRMIZI_2 && ikinci.isOnerininAltinda() && !ilk.isOnerininAltinda()
                        && ikinci.getGerekce().equals("Satürasyon düştü, hekim yolda"));
        b.getTriyajGecmisi().clear();
        ilk.getZaman().setTime(0);
        denetle("Geçmiş dışarıdan değiştirilemez (liste kopyası, zaman kopyası)",
                b.getTriyajGecmisi().size() == 2 && ilk.getZaman().getTime() > 0);
        y.geriAl(no);
        denetle("Yeniden triyaj geri alınır: önceki düzey ve tek kayıtlık geçmiş",
                b.getTriyajKodu() == Triyaj.SARI_2 && b.getTriyajGecmisi().size() == 1);
        y.yenidenTriyajYap(no, Triyaj.KIRMIZI_2, dusuk, "Satürasyon yüzde 85'e düştü");
        y.girisYap("elif", SIFRE);
        denetle("Günlükte eski ve yeni düzey ile neden yazar", gunlukteVar(y.islemGunluguOku(),
                "Yeniden triyaj: protokol " + no + ", Sarı (kategori 2) -> Kırmızı (kategori 2)"));
        y.kapat();
        gecmisKayitSinamalari(klasor, no, ilk, dusuk);
    }

    /**
     * Triyajı yapılmış hastaya ikinci kez triyajYap'ın ve nedensiz yeniden triyajın reddini sınar.
     *
     * @param y  hemşire oturumu açık yönetim nesnesi
     * @param no triyajı yapılmış başvurunun protokol numarası
     */
    private static void ikinciTriyajReddiSinamasi(final AcilServisYonetimi y, final int no) {
        denetle("Triyajı yapılmış hastaya ikinci kez triyajYap reddedilir; yeniden triyaj nedensiz yapılamaz",
                sonuc(new Deneme() {
                    /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
                    @Override
                    public void yap() throws AcilServisHatasi {
                        y.triyajYap(no, Triyaj.KIRMIZI_2, null);
                    }
                }).equals("Durum") && sonuc(new Deneme() {
                    /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
                    @Override
                    public void yap() throws AcilServisHatasi {
                        y.yenidenTriyajYap(no, Triyaj.KIRMIZI_2, null, "kötü");
                    }
                }).equals("Değişiklik nedeni"));
    }

    /**
     * Geçmişin dosyaya yazılıp okunmasını, çelişen ve sahipsiz satırı, eksik dosyayı sınar.
     *
     * @param klasor veri klasörü
     * @param no     iki triyaj kaydı olan başvurunun protokol numarası
     * @param ilk    ilk triyaj kaydı (karşılaştırma için)
     * @param dusuk  ikinci triyajın ölçümü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya değiştirilemezse
     */
    private static void gecmisKayitSinamalari(File klasor, int no, TriyajKaydi ilk, VitalBulgu dusuk)
            throws AcilServisHatasi, IOException {
        AcilServisYonetimi ikinci = yenidenAc(klasor, "elif");
        Basvuru okunan = ikinci.basvuruBul(no);
        ArrayList<TriyajKaydi> g = okunan.getTriyajGecmisi();
        denetle("Geçmiş triyaj-gecmisi.txt'ye yazılır ve aynen okunur",
                g.size() == 2 && g.get(0).getZaman().getTime() == ilk.getZaman().getTime()
                        && g.get(1).getDuzey() == Triyaj.KIRMIZI_2 && g.get(1).getVital().dosyaMetni().equals(dusuk.dosyaMetni())
                        && g.get(1).getYapanSicilNo().equals("H-001") && g.get(1).getGerekce().equals("Satürasyon yüzde 85'e düştü")
                        && okunan.getTriyajKodu() == Triyaj.KIRMIZI_2 && ikinci.getAtlananSatirSayisi() == 0);
        ikinci.kapat();
        File gecmisDosyasi = new File(klasor, "triyaj-gecmisi.txt");
        ArrayList<String> satirlar = dosyaSatirlari(gecmisDosyasi);
        String kayit = satirlar.get(1);
        // Yalnızca ilk kayıt kalır (son kayıt Sarı 2, başvuru Kırmızı 2: çelişki) ve sahipsiz bir satır eklenir.
        String[] bozuk = {satirlar.get(0), kayit, "99999" + kayit.substring(kayit.indexOf(';'))};
        TestCalistirici.dosyayaYaz(gecmisDosyasi, bozuk);
        AcilServisYonetimi ucuncu = yenidenAc(klasor, "elif");
        Basvuru celisen = ucuncu.basvuruBul(no);
        denetle("Son kaydı başvurunun düzeyiyle çelişen geçmiş ve sahipsiz satır atlanıp sayılır; düzey korunur",
                ucuncu.getAtlananSatirSayisi() == 2 && celisen.getTriyajGecmisi().isEmpty()
                        && celisen.getTriyajKodu() == Triyaj.KIRMIZI_2);
        ucuncu.kapat();
        gecmisDosyasi.delete();
        AcilServisYonetimi dorduncu = yenidenAc(klasor, "elif");
        denetle("Geçmiş dosyası hiç yoksa (eski veri klasörü) hatasız açılır, geçmiş boş okunur",
                dorduncu.getAtlananSatirSayisi() == 0 && dorduncu.basvuruBul(no).getTriyajGecmisi().isEmpty());
        dorduncu.kapat();
    }

    // ================================================================== 33: hasta geçmişi

    /**
     * Kayıtlı hastaya kayıt, triyaj, muayene ve taburcu yaptırır (kapanmış başvuru üretir).
     *
     * @param y    sistem
     * @param tc   hastanın T.C. numarası
     * @param kod  triyaj düzeyi
     * @return taburcu edilmiş başvuru
     * @throws AcilServisHatasi adımlardan biri reddedilirse
     */
    private static Basvuru kapanmisBasvuru(AcilServisYonetimi y, String tc, int kod) throws AcilServisHatasi {
        y.girisYap("gokhan", SIFRE);
        Basvuru basvuru = y.hastaKaydet(tc, "Selin", "Tuna", "Baş dönmesi", Basvuru.AYAKTAN);
        y.girisYap("isil", SIFRE);
        y.triyajYap(basvuru.getProtokolNo(), kod, null);
        y.girisYap("elif", SIFRE);
        y.siradakiHastayiCagir();
        y.basvuruKapat(basvuru.getProtokolNo(), Durum.TABURCU, "Tanı");
        return basvuru;
    }

    /**
     * 33. grup: hasta geçmişinin tarih sırası (doğal sıradan farkı), iki aşırı yüklenmiş hali,
     * son çıkıştan bu yana geçen süre ve geliş zamanı karşılaştırıcısı.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    static void hastaGecmisiSinamalari() throws AcilServisHatasi {
        final AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-hasta-gecmisi");
        final String tc = TestCalistirici.tcNo(331);
        Basvuru v1 = kapanmisBasvuru(y, tc, Triyaj.KIRMIZI_1);
        Basvuru v2 = kapanmisBasvuru(y, tc, Triyaj.YESIL);
        y.girisYap("gokhan", SIFRE);
        Basvuru v3 = y.hastaKaydet(tc, "Selin", "Tuna", "Baş dönmesi", Basvuru.AYAKTAN);
        ArrayList<Basvuru> gecmis = y.hastaGecmisi(tc);
        denetle("Hasta geçmişi en yeni önce: açık başvuru, sonra Yeşil, sonra Kırmızı 1",
                gecmis.size() == 3 && gecmis.get(0) == v3 && gecmis.get(1) == v2 && gecmis.get(2) == v1);
        ArrayList<Basvuru> dogal = new ArrayList<Basvuru>();
        for (int i = 0; i < gecmis.size(); i++) {
            dogal.add(gecmis.get(i));
        }
        Collections.sort(dogal);
        denetle("Aynı başvurular doğal sırayla (compareTo) dizilince öncelik çıkar: Kırmızı 1, Yeşil, triyajsız",
                dogal.get(0) == v1 && dogal.get(1) == v2 && dogal.get(2) == v3);
        denetle("hastaGecmisi(Hasta) ile hastaGecmisi(String) aynı sonucu verir",
                y.hastaGecmisi(v1.getHasta()).equals(gecmis));
        denetle("Son çıkıştan bu yana geçen süre hesaplanır (az önce taburcu edildi)",
                y.sonCikistanBeriDakika(v1.getHasta()) >= 0 && y.sonCikistanBeriDakika(v1.getHasta()) <= 1);
        Basvuru yeni = y.hastaKaydet(TestCalistirici.tcNo(332), "Ozan", "Er", "Sırt ağrısı", Basvuru.AYAKTAN);
        denetle("Hiç kapanmış başvurusu olmayan hastada SURE_YOK; kayıtsız numarada KayitBulunamadiHatasi",
                y.sonCikistanBeriDakika(yeni.getHasta()) == Basvuru.SURE_YOK && sonuc(new Deneme() {
                    /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
                    @Override
                    public void yap() throws AcilServisHatasi {
                        y.hastaGecmisi(TestCalistirici.tcNo(339));
                    }
                }).equals("bulunamadı"));
        y.cikisYap();
        denetle("Oturum açılmadan geçmiş istenemez", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.hastaGecmisi(tc);
            }
        }).equals("yetkisiz"));
        y.kapat();
        karsilastiriciSinamasi();
    }

    /**
     * GelisZamaniKarsilastirici'nin iki yönünü ve aynı anda gelenlerde protokol numarasına
     * bakmasını sınar.
     *
     * @throws GecersizVeriHatasi sınama başvurusu kurulamazsa
     */
    private static void karsilastiriciSinamasi() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz");
        Date dokuz = new GregorianCalendar(2026, 11, 2, 9, 0).getTime();
        Basvuru erken = new Basvuru(9301, hasta, dokuz, "Baş ağrısı", Basvuru.AYAKTAN);
        Basvuru gec = new Basvuru(9302, hasta, dk(dokuz, 30), "Baş ağrısı", Basvuru.AYAKTAN);
        Basvuru ayniAn = new Basvuru(9303, hasta, dokuz, "Baş ağrısı", Basvuru.AYAKTAN);
        GelisZamaniKarsilastirici yeniOnce = new GelisZamaniKarsilastirici(true);
        GelisZamaniKarsilastirici eskiOnce = new GelisZamaniKarsilastirici(false);
        denetle("Karşılaştırıcı iki yönde çalışır; aynı anda gelenlerde protokol numarasına bakar",
                yeniOnce.compare(erken, gec) > 0 && eskiOnce.compare(erken, gec) < 0 && eskiOnce.compare(erken, ayniAn) < 0
                        && yeniOnce.isEnYeniOnce());
    }

    // ================================================================== 34: alerji

    /**
     * 34. grup: alerji durumu, birleştirme kuralları, yeniden gelen hastada ekleme, geri sarma,
     * uyarı metni, kayıt ve okuma.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel konamazsa
     */
    static void alerjiSinamalari() throws AcilServisHatasi, IOException {
        alerjiModelSinamalari();
        alerjiYonetimSinamalari();
    }

    /**
     * Hasta sınıfındaki alerji durumu, denetim ve birleştirme kurallarını sınar.
     *
     * @throws GecersizVeriHatasi hasta kurulamazsa
     */
    private static void alerjiModelSinamalari() throws GecersizVeriHatasi {
        final Hasta h = new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz");
        denetle("Yeni hastanın alerji durumu 'sorulmadı'; boş not 'alerji yok' sayılmaz",
                h.getAlerjiDurumu() == Hasta.ALERJI_SORULMADI && h.alerjiUyarisi().startsWith("Alerji durumu sorulmadı"));
        denetle("'Alerjisi var' notsuz kabul edilmez; tanımsız durum reddedilir", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                h.setAlerji(Hasta.ALERJI_VAR, " ");
            }
        }).equals("Alerji notu") && sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                h.setAlerji(7, "");
            }
        }).equals("Alerji durumu"));
        h.setAlerji(Hasta.ALERJI_YOK, "");
        String eklendi = h.alerjiBilgisiEkle(Hasta.ALERJI_VAR, "Penisilin");
        denetle("Kayıtta 'yok' iken gelen 'var' bilgisi eklenir, önceki durum cümlede yazar",
                h.getAlerjiDurumu() == Hasta.ALERJI_VAR && h.getAlerjiNotu().equals("Penisilin")
                        && eklendi.contains("Bilinen alerji yok") && h.alerjiUyarisi().equals("ALERJİ: Penisilin"));
        String ikinci = h.alerjiBilgisiEkle(Hasta.ALERJI_VAR, "Aspirin");
        String ayni = h.alerjiBilgisiEkle(Hasta.ALERJI_VAR, "PENİSİLİN");
        denetle("İkinci alerji eskisinin üzerine yazılmaz, sonuna eklenir; aynısı (Türkçe büyük harfle de) "
                        + "ikinci kez eklenmez ama \"zaten kayıtlı\" cümlesi döner",
                ikinci != null && h.getAlerjiNotu().equals("Penisilin / Aspirin")
                        && ayni != null && ayni.startsWith("Alerji notu zaten kayıtlı")
                        && h.getAlerjiNotu().equals("Penisilin / Aspirin"));
        alerjiParcaSinamasi();
        alerjiCeliskiSinamasi(h);
    }

    /**
     * Alerji notunun parça parça karşılaştırıldığını sınar: içinde geçen ama farklı olan alerji
     * kaybolmaz, kayıttaki notun tamamı yeniden gönderilince yalnızca yeni parça eklenir.
     *
     * @throws GecersizVeriHatasi hasta kurulamazsa
     */
    private static void alerjiParcaSinamasi() throws GecersizVeriHatasi {
        Hasta kedi = new Hasta(TestCalistirici.TC_3, "Can", "Er");
        kedi.setAlerji(Hasta.ALERJI_VAR, "Kediotu");
        String kediSonuc = kedi.alerjiBilgisiEkle(Hasta.ALERJI_VAR, "Kedi");
        String tumNot = kedi.alerjiBilgisiEkle(Hasta.ALERJI_VAR, "kediotu / KEDİ / Lateks");
        denetle("Notun içinde geçen ama farklı olan alerji (\"Kediotu\" varken \"Kedi\") kaybolmaz, eklenir; "
                        + "kayıttaki not yeniden gönderilince yalnızca yeni parça eklenir",
                kediSonuc != null && tumNot.equals("Alerji notuna eklendi: Lateks (önceki not korundu)")
                        && kedi.getAlerjiNotu().equals("Kediotu / Kedi / Lateks"));
    }

    /**
     * Kayıtta alerji varken gelen "yok" beyanının kaydı değiştirmediğini ve "öğrenilemedi"
     * kuralını sınar.
     *
     * @param h kaydında "Penisilin / Aspirin" alerjisi olan hasta
     * @throws GecersizVeriHatasi hasta kurulamazsa
     */
    private static void alerjiCeliskiSinamasi(Hasta h) throws GecersizVeriHatasi {
        String celiski = h.alerjiBilgisiEkle(Hasta.ALERJI_YOK, "");
        denetle("Kayıtta alerji varken 'yok' beyanı kaydı değiştirmez, uyarı döner; 'sorulmadı' bir şey değiştirmez",
                celiski.startsWith("UYARI") && h.getAlerjiNotu().equals("Penisilin / Aspirin")
                        && h.alerjiBilgisiEkle(Hasta.ALERJI_SORULMADI, "") == null);
        Hasta h2 = new Hasta(TestCalistirici.TC_2, "Burak", "Demir");
        h2.alerjiBilgisiEkle(Hasta.ALERJI_OGRENILEMEDI, "");
        boolean ogrenilemedi = h2.getAlerjiDurumu() == Hasta.ALERJI_OGRENILEMEDI;
        h2.setAlerji(Hasta.ALERJI_YOK, "");
        denetle("'Sorulmadı' kaydı 'öğrenilemedi' olur; 'yok' kaydı 'öğrenilemedi' bilgisiyle bozulmaz",
                ogrenilemedi && h2.alerjiBilgisiEkle(Hasta.ALERJI_OGRENILEMEDI, "") == null
                        && h2.getAlerjiDurumu() == Hasta.ALERJI_YOK);
    }

    /**
     * Kayıtlı hastanın yeniden gelişinde alerji eklemeyi, geri sarmayı ve kaydı sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel konamazsa
     */
    private static void alerjiYonetimSinamalari() throws AcilServisHatasi, IOException {
        final AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-alerji");
        File klasor = y.getVeriKlasoru();
        final String tc = TestCalistirici.tcNo(341);
        y.girisYap("gokhan", SIFRE);
        Basvuru b1 = y.hastaKaydet(tc, "Mert", "Aksoy", null, "A Rh+", Hasta.ALERJI_YOK, "", "Bilek ağrısı", Basvuru.AYAKTAN);
        denetle("'Var' notsuz kayıt reddedilir ve başvuru açılmaz; yeni hasta durumuyla kaydedilir", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.hastaKaydet(TestCalistirici.tcNo(342), "Nil", "Su", null, "A Rh+", Hasta.ALERJI_VAR, "", "Ateş",
                        Basvuru.AYAKTAN);
            }
        }).equals("Alerji notu") && y.listele().size() == 1 && b1.getHasta().getAlerjiDurumu() == Hasta.ALERJI_YOK);
        y.muayeneOlmadanAyrildi(b1.getProtokolNo(), "");
        Basvuru b2 = y.hastaKaydet(tc, "Mert", "Aksoy", null, "A Rh+", Hasta.ALERJI_VAR, "Aspirin", "Bulantı", Basvuru.AYAKTAN);
        Hasta hasta = b2.getHasta();
        denetle("Kayıtlı hasta yeniden gelince yeni alerji kayda eklenir ve kayıt ekranına bildirilir",
                hasta.getAlerjiDurumu() == Hasta.ALERJI_VAR && hasta.getAlerjiNotu().equals("Aspirin")
                        && y.getSonKayitUyarisi() != null && y.getSonKayitUyarisi().contains("Aspirin"));
        denetle("Ekranlar için uyarı metni başvurudan alınır", y.alerjiUyarisiVer(b2.getProtokolNo()).equals("ALERJİ: Aspirin"));
        y.muayeneOlmadanAyrildi(b2.getProtokolNo(), "");
        File engel = DayaniklilikSinamalari.engelKoy(new File(klasor, "basvurular.txt" + IkiAsamaliKayit.YENI_EKI));
        boolean kayitHatasi = false;
        try {
            y.hastaKaydet(tc, "Mert", "Aksoy", null, "A Rh+", Hasta.ALERJI_VAR, "Lateks", "Kaşıntı", Basvuru.AYAKTAN);
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasi = true;
        }
        denetle("Kayıt yazılamazsa eklenen alerji de geri alınır", kayitHatasi && hasta.getAlerjiNotu().equals("Aspirin"));
        DayaniklilikSinamalari.engelKaldir(engel);
        y.hastaKaydet(tc, "Mert", "Aksoy", null, "A Rh+", Hasta.ALERJI_YOK, "", "Baş ağrısı", Basvuru.AYAKTAN);
        boolean korundu = hasta.getAlerjiDurumu() == Hasta.ALERJI_VAR && y.getSonKayitUyarisi().startsWith("UYARI");
        y.girisYap("elif", SIFRE);
        denetle("Alerjisi kayıtlı hastaya 'yok' denince kayıt korunur, uyarı verilir ve günlüğe yazılır",
                korundu && gunlukteVar(y.islemGunluguOku(), "UYARI: kayıtta alerji var (Aspirin)"));
        y.kapat();
        AcilServisYonetimi ikinci = yenidenAc(klasor, "elif");
        Hasta okunan = ikinci.hastaAra(tc);
        denetle("Alerji durumu ve notu hastalar.txt'ye yazılır (tür işaretiyle) ve okunur",
                okunan.getAlerjiDurumu() == Hasta.ALERJI_VAR && okunan.getAlerjiNotu().equals("Aspirin")
                        && TestCalistirici.satirVarMi(new File(klasor, "hastalar.txt"), "HASTA;" + tc + ";Mert;Aksoy;;A Rh+;2;Aspirin;"));
        ikinci.kapat();
    }

    // ================================================================== 35: kimliği bilinmeyen hasta

    /**
     * 35. grup: kimliği bilinmeyen hastanın numarası, eşitliği, kaydı, triyajı, aranması, panodaki
     * adı, kaydedilip okunması ve kimlik bağlama.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel konamazsa
     */
    static void kimligiBilinmeyenSinamalari() throws AcilServisHatasi, IOException {
        kbModelSinamalari();
        File klasor = kbKayitSinamalari();
        kbBaglamaSinamalari(klasor);
    }

    /**
     * Geçici numara, sayaç, eşitlik, hashCode ve dosya satırını sınar.
     *
     * @throws GecersizVeriHatasi hasta kurulamazsa
     */
    private static void kbModelSinamalari() throws GecersizVeriHatasi {
        int once = KimligiBilinmeyenHasta.getSonrakiNo();
        KimligiBilinmeyenHasta kb = new KimligiBilinmeyenHasta(40, "Erkek", "Mavi mont");
        denetle("Geçici numara sayaçtan verilir: KB- ve dört hane (7 -> KB-0007)",
                kb.getGeciciNo().equals(KimligiBilinmeyenHasta.numaraUret(once))
                        && KimligiBilinmeyenHasta.getSonrakiNo() == once + 1
                        && KimligiBilinmeyenHasta.numaraUret(7).equals("KB-0007"));
        denetle("Numara biçimi okunur; yanlış biçim -1 verir",
                KimligiBilinmeyenHasta.numaraSirasi("KB-0007") == 7 && KimligiBilinmeyenHasta.numaraSirasi("KB-") == -1
                        && KimligiBilinmeyenHasta.numaraSirasi("KB-12a") == -1
                        && KimligiBilinmeyenHasta.numaraSirasi("AB-0001") == -1 && KimligiBilinmeyenHasta.numaraSirasi(null) == -1);
        denetle("Yaş sınır dışıysa kayıt reddedilir ve numara harcanmaz", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                new KimligiBilinmeyenHasta(130, "", "");
            }
        }).equals("Yaklaşık yaş") && KimligiBilinmeyenHasta.getSonrakiNo() == once + 1);
        denetle("T.C. numarası yok; kimlik anahtarı geçici numaradır; ekrandaki ad, yaş ve alerji durumu",
                kb.getTcNo() == null && kb.kimlikAnahtari().equals(kb.getGeciciNo()) && !kb.kimligiBiliniyorMu()
                        && kb.getAdSoyad().equals("Kimliği bilinmeyen (" + kb.getGeciciNo() + ")") && kb.yasHesapla() == 40
                        && kb.getAlerjiDurumu() == Hasta.ALERJI_OGRENILEMEDI);
        KimligiBilinmeyenHasta ayni = new KimligiBilinmeyenHasta(kb.getGeciciNo(), 41, "", "");
        KimligiBilinmeyenHasta baska = new KimligiBilinmeyenHasta(25, "Kadın", "");
        Hasta bilinen = new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz");
        denetle("equals ve hashCode geçici numaraya bakar",
                kb.equals(ayni) && kb.hashCode() == ayni.hashCode() && !kb.equals(baska) && kb.equals(kb));
        denetle("Kimliği bilinen hastaya iki yönde de eşit değildir (simetrik)", !kb.equals(bilinen) && !bilinen.equals(kb));
        ArrayList<Hasta> liste = new ArrayList<Hasta>();
        liste.add(bilinen);
        liste.add(kb);
        denetle("Listede contains, indexOf ve remove geçici numarayla çalışır",
                liste.contains(ayni) && liste.indexOf(ayni) == 1 && liste.remove(ayni) && liste.size() == 1);
        denetle("Dosya satırı 'KB' işaretiyle başlar ve 11 alandır",
                kb.dosyaSatirinaCevir().startsWith("KB;" + kb.getGeciciNo() + ";")
                        && kb.dosyaSatirinaCevir().split(";", -1).length == 11);
    }

    /**
     * Kimliği bilinmeyen hastanın kaydını, yetkisini, triyajını, aranmasını, panodaki adını ve
     * kaydedilip okunmasını sınar.
     *
     * @return kullanılan veri klasörü (bağlama sınamaları devam eder)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static File kbKayitSinamalari() throws AcilServisHatasi {
        final AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-kb");
        File klasor = y.getVeriKlasoru();
        y.girisYap("elif", SIFRE);
        denetle("Doktor (kayıt ya da triyaj yetkisi yok) kimliği bilinmeyen kaydı açamaz", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.kimligiBilinmeyenKaydet(45, "Erkek", "", "Bilinci kapalı", Basvuru.AMBULANS);
            }
        }).equals("yetkisiz"));
        y.girisYap("isil", SIFRE);
        Basvuru kbBasvuru = y.kimligiBilinmeyenKaydet(45, "Erkek", "Gri mont, sol bilekte dövme", "Bilinci kapalı getirildi",
                Basvuru.AMBULANS);
        y.triyajYap(kbBasvuru.getProtokolNo(), Triyaj.KIRMIZI_1, null);
        KimligiBilinmeyenHasta kbHasta = (KimligiBilinmeyenHasta) kbBasvuru.getHasta();
        y.girisYap("gokhan", SIFRE);
        Basvuru normal = y.hastaKaydet(TestCalistirici.tcNo(351), "Gül", "Taş", "Kesik", Basvuru.AYAKTAN);
        y.girisYap("isil", SIFRE);
        y.triyajYap(normal.getProtokolNo(), Triyaj.SARI_2, null);
        ArrayList<Basvuru> sira = y.muayeneSirasi();
        denetle("Triyaj yetkili hemşire T.C. numarasız kaydı açar ve hemen triyaj eder; muayene sırasında düzeyiyle yer alır",
                sira.size() == 2 && sira.get(0) == kbBasvuru && kbBasvuru.getDurum() == Durum.MUAYENE_BEKLIYOR);
        denetle("Geçici numarayla arama hastayı bulur", y.hastaAra(kbHasta.getGeciciNo()) == kbHasta);
        PanoVerisi pano = new PanoVerisi(y.listele(), y.getYataklar(), new Date());
        denetle("Panoda geçici numara görünür; ad parçası ('Kimliği') görünmez",
                pano.protokolIleBul(kbBasvuru.getProtokolNo()).getMaskeliAd().equals(kbHasta.getGeciciNo()));
        kbNormalKayitSinamasi(y, kbHasta);
        y.kapat();
        AcilServisYonetimi ikinci = yenidenAc(klasor, "isil");
        Hasta okunan = ikinci.hastaAra(kbHasta.getGeciciNo());
        denetle("Kimliği bilinmeyen hasta kaydedilip doğru alt sınıfla okunur, başvurusuna bağlanır",
                okunan instanceof KimligiBilinmeyenHasta
                        && ((KimligiBilinmeyenHasta) okunan).getAyirtEdiciNot().equals("Gri mont, sol bilekte dövme")
                        && ((KimligiBilinmeyenHasta) okunan).getYaklasikYas() == 45
                        && ikinci.basvuruBul(kbBasvuru.getProtokolNo()).getHasta() == okunan);
        ikinci.kapat();
        return klasor;
    }

    /**
     * Geçici numarayla normal hasta kaydı açılamadığını sınar (açılsaydı aynı kişi iki kayda
     * bölünürdü).
     *
     * @param y      oturum açılabilir yönetim nesnesi
     * @param kbHasta kayıtlı kimliği bilinmeyen hasta
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void kbNormalKayitSinamasi(AcilServisYonetimi y, KimligiBilinmeyenHasta kbHasta)
            throws AcilServisHatasi {
        y.girisYap("gokhan", SIFRE);
        int basvuruSayisi = y.listele().size();
        String mesaj = "";
        try {
            y.hastaKaydet(kbHasta.getGeciciNo(), "Kimliği", "Bilinmeyen", "Tekrar geldi", Basvuru.AYAKTAN);
        }
        catch (GecersizVeriHatasi ex) {
            mesaj = ex.getAlanAdi() + ": " + ex.getMessage();
        }
        denetle("Geçici numarayla (KB-...) normal hasta kaydı reddedilir, başvuru açılmaz",
                mesaj.startsWith("T.C. kimlik no") && mesaj.contains("geçici numarayla")
                        && y.listele().size() == basvuruSayisi);
    }

    /**
     * Kimlik bağlamayı sınar: yeni hasta, kayıtlı hasta, reddedilen durumlar, geri sarma,
     * günlük, kaydedip okuma ve sayaç.
     *
     * @param klasor kbKayitSinamalari'nın klasörü (bir geçici kayıtlı ve bir normal başvuru var)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel konamazsa
     */
    private static void kbBaglamaSinamalari(File klasor) throws AcilServisHatasi, IOException {
        final AcilServisYonetimi y = yenidenAc(klasor, "isil");
        final Basvuru kbBasvuru = y.muayeneSirasi().get(0);
        final Basvuru normal = y.muayeneSirasi().get(1);
        final String eskiNo = kbBasvuru.getHasta().kimlikAnahtari();
        final Basvuru yeniKb = y.kimligiBilinmeyenKaydet(30, "Kadın", "", "Trafik kazası", Basvuru.AMBULANS);
        denetle("Yeniden açılışta sayaç ilerler: yeni geçici numara eskisinden büyük",
                KimligiBilinmeyenHasta.numaraSirasi(yeniKb.getHasta().kimlikAnahtari()) > KimligiBilinmeyenHasta.numaraSirasi(eskiNo));
        y.girisYap("gokhan", SIFRE);
        denetle("Kimliği bilinen başvuruya ve geçersiz T.C. numarasıyla kimlik bağlanamaz", sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.kimlikBagla(normal.getProtokolNo(), TestCalistirici.tcNo(352), "Can", "Er", null, null);
            }
        }).equals("Protokol no") && sonuc(new Deneme() {
            /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
            @Override
            public void yap() throws AcilServisHatasi {
                y.kimlikBagla(kbBasvuru.getProtokolNo(), "12345678901", "Hakan", "Er", null, null);
            }
        }).equals("T.C. kimlik no"));
        int hastaSayisi = y.getHastaListesi().size();
        kbBaglamaGeriSarmaSinamasi(y, klasor, kbBasvuru);
        Hasta gercek = y.kimlikBagla(kbBasvuru.getProtokolNo(), TestCalistirici.tcNo(353), "Hakan", "Er", null, "0 Rh+");
        denetle("Kimlik bağlanır: başvuru yeni hastaya geçer, geçici numara başvuruda kalır, alerji durumu taşınır",
                kbBasvuru.getHasta() == gercek && gercek.kimligiBiliniyorMu() && kbBasvuru.getGeciciKimlikNo().equals(eskiNo)
                        && gercek.getKanGrubu().equals("0 Rh+") && gercek.getAlerjiDurumu() == Hasta.ALERJI_OGRENILEMEDI);
        denetle("Geçici kayıt hasta listesinden çıkar; geçici numarayla arama artık gerçek hastayı bulur",
                y.getHastaListesi().size() == hastaSayisi && y.hastaAra(eskiNo) == gercek && y.hastaGecmisi(gercek).size() == 1);
        y.girisYap("elif", SIFRE);
        ArrayList<String> gunluk = y.islemGunluguOku();
        denetle("Geçici kaydın bütün bilgileri günlükte kalır (sessizce silinmez)",
                gunlukteVar(gunluk, "Kimlik bağlandı: protokol " + kbBasvuru.getProtokolNo())
                        && gunlukteVar(gunluk, "Gri mont, sol bilekte dövme"));
        kbKayitliHastayaBaglama(y, normal, yeniKb);
        y.kapat();
        kbBaglamaKayitSinamalari(klasor, kbBasvuru.getProtokolNo(), eskiNo, yeniKb);
    }

    /**
     * Kaydı yazılamayan kimlik bağlamanın tamamen geri sarıldığını sınar.
     *
     * @param y         sistem (kayıt görevlisi oturumu açık)
     * @param klasor    veri klasörü
     * @param kbBasvuru geçici kayıtla açılmış başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel konamazsa
     */
    private static void kbBaglamaGeriSarmaSinamasi(AcilServisYonetimi y, File klasor, Basvuru kbBasvuru)
            throws AcilServisHatasi, IOException {
        int hastaSayisi = y.getHastaListesi().size();
        File engel = DayaniklilikSinamalari.engelKoy(new File(klasor, "basvurular.txt" + IkiAsamaliKayit.YENI_EKI));
        boolean kayitHatasi = false;
        try {
            y.kimlikBagla(kbBasvuru.getProtokolNo(), TestCalistirici.tcNo(353), "Hakan", "Er", null, "0 Rh+");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasi = true;
        }
        denetle("Kimlik bağlama kaydedilemezse başvuru geçici kayıtta kalır, hasta listesi değişmez",
                kayitHatasi && kbBasvuru.getHasta() instanceof KimligiBilinmeyenHasta && kbBasvuru.getGeciciKimlikNo().isEmpty()
                        && y.getHastaListesi().size() == hastaSayisi);
        DayaniklilikSinamalari.engelKaldir(engel);
    }

    /**
     * Bağlanmış kimliğin kaydedilip okunmasını ve geçici numara sayacını sınar.
     *
     * @param klasor     veri klasörü
     * @param kbNo       kimliği bağlanmış (yeni hastaya) başvurunun protokol numarası
     * @param eskiNo     o başvurunun geçici numarası
     * @param yeniKb     kayıtlı hastaya bağlanmış ikinci geçici başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      hasta dosyası okunamazsa
     */
    private static void kbBaglamaKayitSinamalari(File klasor, int kbNo, String eskiNo, Basvuru yeniKb)
            throws AcilServisHatasi, IOException {
        // Sayaç bilerek en başa alınır: yeniden açılış onu dosyalardaki numaraların ötesine getirmeli.
        KimligiBilinmeyenHasta.sayaciGeriAl(1);
        AcilServisYonetimi ucuncu = yenidenAc(klasor, "elif");
        Basvuru okunan = ucuncu.basvuruBul(kbNo);
        denetle("Bağlanmış kimlik kaydedilip okunur; geçici kayıt hastalar.txt'de yok, numarası başvuruda",
                okunan.getHasta().getTcNo().equals(TestCalistirici.tcNo(353)) && okunan.getGeciciKimlikNo().equals(eskiNo)
                        && ucuncu.getAtlananSatirSayisi() == 0
                        && !TestCalistirici.satirVarMi(new File(klasor, "hastalar.txt"), "KB;" + eskiNo));
        denetle("Silinen geçici kayıtların numarası yeniden verilmez (sayaç başvurudaki numaraları da sayar)",
                KimligiBilinmeyenHasta.getSonrakiNo() > KimligiBilinmeyenHasta.numaraSirasi(yeniKb.getGeciciKimlikNo()));
        ucuncu.kapat();
    }

    /**
     * Geçici kaydı, kimliği zaten kayıtlı bir hastaya bağlamayı sınar.
     *
     * @param y      sistem (yönetici doktor oturumu açık)
     * @param normal kayıtlı hastanın açık (muayene bekleyen) başvurusu
     * @param yeniKb geçici kayıtla açılmış ikinci başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void kbKayitliHastayaBaglama(final AcilServisYonetimi y, Basvuru normal, final Basvuru yeniKb)
            throws AcilServisHatasi {
        y.girisYap("gokhan", SIFRE);
        final String tc = normal.getHasta().getTcNo();
        denetle("Ad-soyadı tutmayan ya da açık başvurusu olan kayıtlı hastaya açık geçici başvuru bağlanamaz",
                sonuc(new Deneme() {
                    /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
                    @Override
                    public void yap() throws AcilServisHatasi {
                        y.kimlikBagla(yeniKb.getProtokolNo(), tc, "Başka", "Ad", null, null);
                    }
                }).equals("Ad soyad") && sonuc(new Deneme() {
                    /** Sınanan işlemi çalıştırır; reddedilirse istisnası sonuc() içinde yakalanır. */
                    @Override
                    public void yap() throws AcilServisHatasi {
                        y.kimlikBagla(yeniKb.getProtokolNo(), tc, "Gül", "Taş", null, null);
                    }
                }).equals("T.C. kimlik no"));
        y.muayeneOlmadanAyrildi(normal.getProtokolNo(), "");
        int hastaSayisi = y.getHastaListesi().size();
        Hasta bagli = y.kimlikBagla(yeniKb.getProtokolNo(), tc, "Gül", "Taş", null, null);
        denetle("Kayıtlı hastaya bağlanınca başvuru o hastanın geçmişine eklenir, yeni hasta oluşmaz",
                bagli == normal.getHasta() && y.hastaGecmisi(bagli).size() == 2 && y.getHastaListesi().size() == hastaSayisi - 1);
    }

    // ================================================================== 36: triyaj ve muayene sırası

    /**
     * 36. grup: triyajsız başvurunun muayene sırasında olmaması, iki sıranın ayrılması.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    static void siraSinamalari() throws AcilServisHatasi {
        Date erken = new GregorianCalendar(2026, 11, 3, 9, 0).getTime();
        Basvuru triyajsizErken = new Basvuru(9401, new Hasta(TestCalistirici.TC_1, "Ayşe", "Yılmaz"), erken, "Ateş",
                Basvuru.AYAKTAN);
        Basvuru yesilGec = new Basvuru(9402, new Hasta(TestCalistirici.TC_2, "Burak", "Demir"), dk(erken, 30), "Öksürük",
                Basvuru.AYAKTAN);
        yesilGec.triyajUygula(Triyaj.YESIL, null);
        denetle("compareTo: triyajlı (Yeşil bile olsa) triyajsızdan önce gelir, triyajsız daha önce gelmiş olsa da",
                yesilGec.compareTo(triyajsizErken) < 0 && triyajsizErken.compareTo(yesilGec) > 0);
        AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-sira");
        y.girisYap("gokhan", SIFRE);
        Basvuru a = y.hastaKaydet(TestCalistirici.tcNo(361), "Aslı", "Kurt", "Göğüs ağrısı", Basvuru.AYAKTAN);
        Basvuru b = y.hastaKaydet(TestCalistirici.tcNo(362), "Berk", "Aslan", "Baş ağrısı", Basvuru.AYAKTAN);
        Basvuru c = y.hastaKaydet(TestCalistirici.tcNo(363), "Cem", "Çetin", "Boğaz ağrısı", Basvuru.AYAKTAN);
        Basvuru d = y.hastaKaydet(TestCalistirici.tcNo(364), "Duru", "Işık", "İshal", Basvuru.AYAKTAN);
        y.girisYap("isil", SIFRE);
        y.triyajYap(c.getProtokolNo(), Triyaj.YESIL, null);
        y.triyajYap(a.getProtokolNo(), Triyaj.KIRMIZI_2, null);
        ArrayList<Basvuru> muayene = y.muayeneSirasi();
        ArrayList<Basvuru> triyaj = y.triyajSirasi();
        ArrayList<Basvuru> acik = y.listele();
        denetle("Muayene sırası yalnızca triyajlıları içerir: önce düzey (Kırmızı 2, Yeşil)",
                muayene.size() == 2 && muayene.get(0) == a && muayene.get(1) == c);
        denetle("Triyaj sırası triyajsızları geliş sırasıyla verir",
                triyaj.size() == 2 && triyaj.get(0) == b && triyaj.get(1) == d);
        denetle("Bütün açıklar listesinde triyajsızlar en sonda",
                acik.size() == 4 && acik.get(0) == a && acik.get(1) == c && acik.get(2) == b && acik.get(3) == d);
        y.girisYap("elif", SIFRE);
        denetle("Doktorun sıradaki hastası muayene sırasının başıdır", y.siradakiHastayiCagir() == a);
        y.kapat();
    }

    // ================================================================== 37: örnek veri

    /** Örnek veri sınamasının tohumu ve başvuru sayısı. */
    private static final long ORNEK_TOHUM = 77;
    private static final int ORNEK_ADET = 30;

    /**
     * 37. grup: örnek verinin zamanları, aşama karışımı, hedef aşımları, kimliği bilinmeyen hasta,
     * alerji durumları ve aynı tohumla aynı sonucu vermesi.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    static void ornekVeriSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi y = TestCalistirici.yeniSistem("gercek-ornek-1");
        y.girisYap("elif", SIFRE);
        int eklenen = new OrnekVeriUretici(ORNEK_TOHUM).sistemiDoldur(y, ORNEK_ADET);
        ArrayList<Basvuru> hepsi = butunBasvurular(y);
        int sifirBekleyen = 0;
        long enUzun = 0;
        int yeniKapanis = 0;
        int kimligiBilinmeyen = 0;
        int yenidenTriyajli = 0;
        boolean[] alerjiGorulen = new boolean[4];
        boolean sirali = true;
        for (int i = 0; i < hepsi.size(); i++) {
            Basvuru b = hepsi.get(i);
            if (b.acikMi() && b.beklemeDakikasi() < 1) {
                sifirBekleyen++;
            }
            enUzun = Math.max(enUzun, b.beklemeDakikasi());
            if (b.getDurum() == Durum.AYRILDI || b.getDurum() == Durum.TEDAVI_RET || b.getDurum() == Durum.HATALI_KAYIT) {
                yeniKapanis++;
            }
            if (b.getHasta() instanceof KimligiBilinmeyenHasta && b.getDurum() == Durum.GOZLEMDE) {
                kimligiBilinmeyen++;
            }
            if (b.getTriyajGecmisi().size() == 2) {
                yenidenTriyajli++;
            }
            alerjiGorulen[b.getHasta().getAlerjiDurumu()] = true;
            if (i > 0 && b.getProtokolNo() < hepsi.get(i - 1).getProtokolNo()) {
                sirali = false;
            }
        }
        denetle("Örnek veri: bütün başvurular eklenir; açık olanların hiçbiri 0 dk beklemiyor, en uzunu saatlerce",
                eklenen == ORNEK_ADET && hepsi.size() == ORNEK_ADET && sifirBekleyen == 0 && enUzun >= 120);
        denetle("Örnek veri: yeni kapanışlardan en az biri, gözlemde bir kimliği bilinmeyen hasta, bir yeniden triyaj",
                yeniKapanis >= 1 && kimligiBilinmeyen == 1 && yenidenTriyajli >= 1);
        denetle("Örnek veri: en az iki başvuruda Ek-4 süre hedefi aşılmış; dört alerji durumundan en az üçü görülür",
                y.hedefiAsanBekleyenler().size() >= 2 && sayiDogru(alerjiGorulen) >= 3);
        denetle("Örnek veri: protokol numaraları geliş sırasıyla artar", sirali);
        String birinci = ornekOzeti(hepsi);
        y.kapat();
        ornekVeriTohumSinamasi(birinci);
    }

    /**
     * Aynı tohumun ikinci bir klasörde aynı örnek veriyi ürettiğini sınar.
     *
     * @param birinci ilk klasördeki örnek verinin özeti (ornekOzeti)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void ornekVeriTohumSinamasi(String birinci) throws AcilServisHatasi {
        AcilServisYonetimi y2 = TestCalistirici.yeniSistem("gercek-ornek-2");
        y2.girisYap("elif", SIFRE);
        new OrnekVeriUretici(ORNEK_TOHUM).sistemiDoldur(y2, ORNEK_ADET);
        denetle("Örnek veri: aynı tohum aynı hastaları, aşamaları ve geliş aralıklarını üretir",
                birinci.equals(ornekOzeti(butunBasvurular(y2))));
        y2.kapat();
    }

    /**
     * @param dizi mantıksal dizi
     * @return true olan göz sayısı
     */
    private static int sayiDogru(boolean[] dizi) {
        int adet = 0;
        for (int i = 0; i < dizi.length; i++) {
            if (dizi[i]) {
                adet++;
            }
        }
        return adet;
    }

    /**
     * Sistemdeki bütün başvuruları (açık ve kapalı) geliş sırasıyla toplar.
     *
     * @param y sistem (oturum açık)
     * @return bütün başvurular, en eski geliş önce
     * @throws YetkisizIslemHatasi oturum yoksa
     */
    private static ArrayList<Basvuru> butunBasvurular(AcilServisYonetimi y) throws YetkisizIslemHatasi {
        ArrayList<Basvuru> hepsi = new ArrayList<Basvuru>();
        ArrayList<Hasta> hastalar = y.getHastaListesi();
        for (int i = 0; i < hastalar.size(); i++) {
            ArrayList<Basvuru> gecmis = y.hastaGecmisi(hastalar.get(i));
            for (int j = 0; j < gecmis.size(); j++) {
                hepsi.add(gecmis.get(j));
            }
        }
        Collections.sort(hepsi, new GelisZamaniKarsilastirici(false));
        return hepsi;
    }

    /**
     * Örnek verinin tohuma bağlı kısmını tek metinde toplar: her başvurunun durumu, düzeyi,
     * şikâyeti, hasta kimliği (geçici numara hariç), alerji durumu ve bir öncekinden kaç
     * dakika sonra geldiği. Protokol ve geçici numaralar sayaca bağlı olduğu için katılmaz.
     *
     * @param hepsi geliş sırasıyla başvurular
     * @return karşılaştırılabilir özet
     */
    private static String ornekOzeti(ArrayList<Basvuru> hepsi) {
        String ozet = "";
        for (int i = 0; i < hepsi.size(); i++) {
            Basvuru b = hepsi.get(i);
            long aralik = 0;
            if (i > 0) {
                aralik = (b.getGelisZamani().getTime() - hepsi.get(i - 1).getGelisZamani().getTime()) / 60000;
            }
            String kimlik = b.getHasta().getTcNo();
            if (kimlik == null) {
                kimlik = "KB";
            }
            ozet = ozet + b.getDurum() + "," + b.getTriyajKodu() + "," + b.getSikayet() + "," + kimlik + ","
                    + b.getHasta().getAlerjiDurumu() + "," + aralik + "\n";
        }
        return ozet;
    }

    // ================================================================== 38: eski biçimli dosyalar

    /**
     * 38. grup: bu değişiklikten önceki programın yazdığı dosyaların okunması ve yeni biçimde
     * yeniden yazılması. Örnek satırlar eski biçimdedir: hastalar.txt 6 alan, basvurular.txt
     * 12 alan; triyaj-gecmisi.txt ve ayarlar.txt yoktur.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosyalar hazırlanamazsa
     */
    static void eskiBicimSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(TestCalistirici.getTestKlasoru(), "gercek-eski-bicim");
        long dogum = new GregorianCalendar(1980, 4, 17).getTimeInMillis();
        eskiDosyalariHazirla(klasor, dogum);
        eskiDosyalariOku(klasor, dogum);
    }

    /**
     * Klasörü bir kez açıp kapatarak (personel, yataklar oluşur) hasta ve başvuru dosyalarını
     * bu değişiklikten önceki biçimle yeniden yazar; geçmiş ve ayar dosyalarını siler.
     *
     * @param klasor veri klasörü
     * @param dogum  ikinci hastanın doğum tarihi (milisaniye)
     * @throws AcilServisHatasi klasör açılamazsa
     * @throws IOException      dosyalar yazılamazsa
     */
    private static void eskiDosyalariHazirla(File klasor, long dogum) throws AcilServisHatasi, IOException {
        AcilServisYonetimi ilk = new AcilServisYonetimi(klasor);
        ilk.veriyiYukle();
        ilk.kapat();
        long gelis = new Date().getTime() - 90 * 60000L;
        String[] hastaSatirlari = {
                "# tcNo;ad;soyad;dogumTarihi;kanGrubu;alerjiNotu",
                TestCalistirici.TC_1 + ";Ayşe;Yılmaz;;A Rh+;Penisilin",
                TestCalistirici.TC_2 + ";Burak;Demir;" + dogum + ";0 Rh-;"
        };
        String[] basvuruSatirlari = {
                "# protokolNo;hastaTcNo;gelisZamani;sikayet;gelisSekli;triyajKodu;durum;doktorSicilNo;yatakNo;taniNotu;"
                        + "vitalBulgular;cikisZamani",
                "701;" + TestCalistirici.TC_1 + ";" + gelis + ";Karın ağrısı;0;3;1;;0;;;",
                "702;" + TestCalistirici.TC_2 + ";" + gelis + ";Kesik;0;5;4;D-001;0;Yara dikildi;36.8|80|120|80|16|98;"
                        + (gelis + 3600000L)
        };
        TestCalistirici.dosyayaYaz(new File(klasor, "hastalar.txt"), hastaSatirlari);
        TestCalistirici.dosyayaYaz(new File(klasor, "basvurular.txt"), basvuruSatirlari);
        new File(klasor, "triyaj-gecmisi.txt").delete();
        new File(klasor, "ayarlar.txt").delete();
    }

    /**
     * Eski biçimli dosyaların okunmasını, yeni biçimle yazılmasını ve yeniden okunmasını sınar.
     *
     * @param klasor eski dosyaların hazırlandığı klasör
     * @param dogum  Burak Demir'in dosyadaki doğum tarihi (milisaniye)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosyalar okunamazsa
     */
    private static void eskiDosyalariOku(File klasor, long dogum) throws AcilServisHatasi, IOException {
        AcilServisYonetimi eski = yenidenAc(klasor, "elif");
        Hasta ayse = eski.hastaAra(TestCalistirici.TC_1);
        Hasta burak = eski.hastaAra(TestCalistirici.TC_2);
        denetle("Eski hasta satırları okunur: notu olan 'alerjisi var', notu boş olan 'sorulmadı' sayılır",
                eski.getAtlananSatirSayisi() == 0 && ayse.getAlerjiDurumu() == Hasta.ALERJI_VAR
                        && ayse.getAlerjiNotu().equals("Penisilin") && burak.getAlerjiDurumu() == Hasta.ALERJI_SORULMADI
                        && burak.getDogumTarihi().getTime() == dogum);
        Basvuru b701 = eski.basvuruBul(701);
        Basvuru b702 = eski.basvuruBul(702);
        denetle("Eski başvuru satırları okunur: zamanlar boş, geçmiş boş, ayarlar varsayılan",
                b701.getTriyajKodu() == Triyaj.SARI_1 && b701.getDurum() == Durum.MUAYENE_BEKLIYOR
                        && b701.getTriyajZamani() == null && b701.getTriyajGecmisi().isEmpty()
                        && b702.getDurum() == Durum.TABURCU && eski.getUzunBeklemeEsigiDakika() == 120);
        denetle("Eski kayıtta muayene zamanı yoksa süre 'bilinmiyor' (SURE_YOK) ve hedef aşımı denmez",
                b702.muayeneyeKadarDakika() == Basvuru.SURE_YOK && !b702.hedefAsildiMi());
        eski.veriyiKaydet();
        eski.kapat();
        ArrayList<String> basvurular = dosyaSatirlari(new File(klasor, "basvurular.txt"));
        denetle("Kaydedince dosyalar yeni biçimde yazılır (tür işareti, 16 alan, ayar ve geçmiş dosyası)",
                TestCalistirici.satirVarMi(new File(klasor, "hastalar.txt"), "HASTA;" + TestCalistirici.TC_1 + ";Ayşe;Yılmaz;;A Rh+;2;Penisilin;")
                        && basvurular.get(1).split(";", -1).length == 16 && new File(klasor, "ayarlar.txt").exists()
                        && new File(klasor, "triyaj-gecmisi.txt").exists());
        AcilServisYonetimi yeni = yenidenAc(klasor, "elif");
        denetle("Yeni biçimle yeniden okununca veriler aynıdır",
                yeni.getAtlananSatirSayisi() == 0 && yeni.hastaAra(TestCalistirici.TC_1).getAlerjiNotu().equals("Penisilin")
                        && yeni.basvuruBul(702).getDurum() == Durum.TABURCU
                        && yeni.basvuruBul(702).getTaniNotu().equals("Yara dikildi"));
        yeni.kapat();
    }
}

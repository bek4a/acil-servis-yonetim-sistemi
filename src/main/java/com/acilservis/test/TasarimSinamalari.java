package com.acilservis.test;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.KimligiBilinmeyenHasta;
import com.acilservis.model.Oran;
import com.acilservis.model.Raporlanabilir;
import com.acilservis.model.Triyaj;
import com.acilservis.model.TriyajKaydi;
import com.acilservis.model.VitalBulgu;
import com.acilservis.model.Yatak;
import com.acilservis.veri.IkiAsamaliKayit;
import com.acilservis.veri.VeriYedekleyici;
import com.acilservis.veri.YedekBilgisi;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.CsvRaporYazici;
import com.acilservis.yonetim.DegisiklikDinleyicisi;
import com.acilservis.yonetim.HtmlRaporYazici;
import com.acilservis.yonetim.IstatistikHesaplayici;
import com.acilservis.yonetim.RaporSatiri;
import com.acilservis.yonetim.RaporYazici;
import com.acilservis.yonetim.SureIstatistigi;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Scanner;

/*
 * DOSYA  : TasarimSinamalari.java
 * GÖREVİ : Tasarım geliştirmelerinin sınamaları: çekirdeğin değişiklik dinleyicisi, yönetim
 *          sınıfından ayrılan sınıfların davranışı (geri sarma, yetki), tek tasarımdan üç biçimde
 *          rapor (metin, CSV, HTML) ve nöbet devir raporu, istatistik (medyan, Kırmızı 2 hedef
 *          oranı), yedeklerin listelenmesi, günlük otomatik yedek, eski yedeklerin silinmesi ve
 *          geri yükleme, her seferinde aynı görünen sunum verisi.
 *          TestCalistirici 39-44. gruplar olarak çağırır; sayaçlar ve yardımcılar onundur.
 * KAVRAM : Anonim iç sınıf -> hata atan dinleyici DegisiklikDinleyicisi'nin yerinde yazılan
 *          bir gerçekleştirmesidir                                       Slide05 s.23-24
 * KAVRAM : İsimli sınıf -> SayanDinleyici, saydığı değeri alanında tutar. static iç içe
 *          sınıftır: dış sınıfın nesnesine ihtiyaç duymaz (yalnızca static metotlardan
 *          kurulur); slayttaki iç sınıftan farkı budur                  Slide05 s.18-22
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama   Slide03 s.18-19
 * KAVRAM : File ve Scanner ile yazılan dosyayı okuyup denetleme          Slide03 s.43-46, s.50
 * İLİŞKİ : TestCalistirici (denetle, yeniSistem, tcNo, dosyayaYaz, klasoruSil, getTestKlasoru),
 *          DayaniklilikSinamalari (engelKoy, engelKaldir), yonetim ve veri paketlerinin yeni sınıfları. * NEDEN  : TestCalistirici tek dosyada çok uzamasın diye konu başına ayrı sınıf; sayaçlar ve
 *          yardımcılar tek yerde (TestCalistirici) kalır, toplam tek satırda yazılır.
 */
public class TasarimSinamalari {

    /** Varsayılan personelin şifresi. */
    private static final String SIFRE = TestCalistirici.SIFRE;

    /** Yalnızca static metot taşır; nesnesi oluşturulmaz. */
    private TasarimSinamalari() {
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

    /*
     * STATIC İÇ İÇE SINIF: Kaç kez çağrıldığını ve son açıklamayı tutan dinleyici. İsimli sınıftır
     * çünkü sınama, sayılan değeri dışarıdan okur (getSayi). static'tir: sınama metotları da
     * static olduğu için dış sınıfın bir nesnesi yoktur.
     */
    private static class SayanDinleyici implements DegisiklikDinleyicisi {

        private int sayi;
        private String sonAciklama = "";

        /** @param aciklama değişikliği anlatan cümle */
        @Override
        public void veriDegisti(String aciklama) {
            sayi++;
            sonAciklama = aciklama;
        }

        /** @return çağrılma sayısı */
        int getSayi() {
            return sayi;
        }

        /** @return son çağrıdaki açıklama */
        String getSonAciklama() {
            return sonAciklama;
        }
    }

    // ------------------------------------------------------------------ 39: dinleyici

    /**
     * 39. grup: çekirdeğin değişiklik dinleyicisi; başarılı ve kaydedilmiş her değişiklikte her
     * dinleyici bir kez çağrılır, başarısız ya da geri sarılan işlemde hiç çağrılmaz, istisna atan
     * dinleyici işlemi ve öbür dinleyicileri bozmaz.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel klasörü yazılamazsa
     */
    static void dinleyiciSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("dinleyici");
        SayanDinleyici sayan = new SayanDinleyici();
        yonetim.dinleyiciEkle(sayan);
        yonetim.dinleyiciEkle(sayan);
        denetle("Dinleyici: aynı dinleyici iki kez eklenmez", yonetim.getDinleyiciSayisi() == 1);
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru b = yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        denetle("Dinleyici: başarılı kayıttan sonra bir kez çağrılır, açıklama günlükteki cümledir",
                sayan.getSayi() == 1 && sayan.getSonAciklama().startsWith("Başvuru açıldı: protokol " + b.getProtokolNo()));
        boolean reddedildi = false;
        try {
            yonetim.triyajYap(b.getProtokolNo(), Triyaj.SARI_2, null);
        }
        catch (YetkisizIslemHatasi ex) {
            reddedildi = true;
        }
        denetle("Dinleyici: yetkisiz (reddedilen) işlemde çağrılmaz", reddedildi && sayan.getSayi() == 1);
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(b.getProtokolNo(), Triyaj.SARI_2, null);
        denetle("Dinleyici: triyajdan sonra ikinci kez çağrılır", sayan.getSayi() == 2
                && sayan.getSonAciklama().startsWith("Triyaj yapıldı"));
        geriSarilanIslemSinamasi(yonetim, sayan, b);
        hataAtanDinleyiciSinamasi(yonetim, sayan, b);
        yonetim.kapat();
    }

    /**
     * Kaydı yapılamayan (geri sarılan) işlemde dinleyicinin çağrılmadığını sınar.
     *
     * @param yonetim hemşire oturumu açık sistem
     * @param sayan   ekli sayan dinleyici
     * @param b       muayene bekleyen başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel klasörü yazılamazsa
     */
    private static void geriSarilanIslemSinamasi(AcilServisYonetimi yonetim, SayanDinleyici sayan, Basvuru b)
            throws AcilServisHatasi, IOException {
        File engel = DayaniklilikSinamalari.engelKoy(new File(yonetim.getVeriKlasoru(),
                "basvurular.txt" + IkiAsamaliKayit.YENI_EKI));
        boolean kayitHatasi = false;
        try {
            yonetim.yenidenTriyajYap(b.getProtokolNo(), Triyaj.KIRMIZI_2, null, "Bekleme alanında kötüleşti");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasi = true;
        }
        DayaniklilikSinamalari.engelKaldir(engel);
        denetle("Dinleyici: kaydı yapılamayan, geri sarılan işlemde çağrılmaz",
                kayitHatasi && sayan.getSayi() == 2 && b.getTriyajKodu() == Triyaj.SARI_2);
    }

    /**
     * İstisna atan dinleyicinin işlemi bozmadığını, öbür dinleyicinin yine çağrıldığını ve
     * çıkarılan dinleyicinin artık çağrılmadığını sınar.
     *
     * @param yonetim hemşire oturumu açık sistem
     * @param sayan   ekli sayan dinleyici
     * @param b       muayene bekleyen başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void hataAtanDinleyiciSinamasi(AcilServisYonetimi yonetim, SayanDinleyici sayan, Basvuru b)
            throws AcilServisHatasi {
        // Anonim iç sınıf: arayüzün yerinde yazılmış, her çağrıda istisna atan gerçekleştirmesi.
        DegisiklikDinleyicisi bozuk = new DegisiklikDinleyicisi() {
            /** Her çağrıda istisna atar (bozuk dinleyici taklidi). */
            @Override
            public void veriDegisti(String aciklama) {
                throw new IllegalStateException("sınama: dinleyici bozuk");
            }
        };
        yonetim.dinleyiciCikar(sayan);
        yonetim.dinleyiciEkle(bozuk);
        yonetim.dinleyiciEkle(sayan);
        yonetim.yenidenTriyajYap(b.getProtokolNo(), Triyaj.KIRMIZI_2, null, "Bekleme alanında kötüleşti");
        denetle("Dinleyici: istisna atan dinleyici işlemi geri almaz, sonraki dinleyici yine çağrılır",
                b.getTriyajKodu() == Triyaj.KIRMIZI_2 && sayan.getSayi() == 3);
        yonetim.dinleyiciCikar(sayan);
        yonetim.dinleyiciCikar(bozuk);
        yonetim.geriAl(b.getProtokolNo());
        denetle("Dinleyici: çıkarılan dinleyici artık çağrılmaz (geri alma da bir değişikliktir)",
                sayan.getSayi() == 3 && yonetim.getDinleyiciSayisi() == 0 && b.getTriyajKodu() == Triyaj.SARI_2);
    }

    // ------------------------------------------------------------------ 40: ayrılan sınıflar

    /**
     * 40. grup: yönetim sınıfından ayrılan sınıfların davranışı yönetim sınıfı üzerinden: yerel
     * ayar değişikliği kaydedilemezse eski değer aynı nesnede geri gelir (IslemOncesi), yetki
     * mesajı rolü ve işlemi söyler (YetkiDenetcisi), geri alma geçmişi yeniden yüklemede silinir.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel klasörü yazılamazsa
     */
    static void ayrilanSiniflarSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("ayrilan-siniflar");
        yonetim.girisYap("elif", SIFRE);
        yonetim.saklananYedekSayisiniDegistir(5);
        File engel = DayaniklilikSinamalari.engelKoy(new File(yonetim.getVeriKlasoru(),
                "ayarlar.txt" + IkiAsamaliKayit.YENI_EKI));
        boolean kayitHatasi = false;
        try {
            yonetim.saklananYedekSayisiniDegistir(7);
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasi = true;
        }
        DayaniklilikSinamalari.engelKaldir(engel);
        denetle("Ayrılan sınıflar: ayar kaydedilemezse eski değer geri gelir (IslemOncesi.geriSar)",
                kayitHatasi && yonetim.getSaklananYedekSayisi() == 5);
        boolean sinirDisi = false;
        try {
            yonetim.saklananYedekSayisiniDegistir(1);
        }
        catch (GecersizVeriHatasi ex) {
            sinirDisi = "Saklanan yedek sayısı".equals(ex.getAlanAdi());
        }
        denetle("Ayrılan sınıflar: yedek sayısı 2'den az olamaz (alan adı \"Saklanan yedek sayısı\")", sinirDisi);
        yonetim.girisYap("gokhan", SIFRE);
        String mesaj = "";
        try {
            yonetim.yedekAl();
        }
        catch (YetkisizIslemHatasi ex) {
            mesaj = ex.getMessage();
        }
        denetle("Ayrılan sınıflar: yetki mesajı rolü ve işlemi söyler (YetkiDenetcisi)",
                mesaj.contains("Kayıt görevlisi") && mesaj.contains("işlemini yapamaz"));
        geriAlmaGecmisiSinamasi(yonetim);
    }

    /**
     * İki başvurunun kayıtları karışıkken geri almanın başvurunun EN SON kaydını bulduğunu
     * (GeriAlmaGecmisi.sonKayitYeri, lastIndexOf) ve yeniden yüklemede geri alma geçmişinin
     * silindiğini sınar (eski nesnelere ait kayıtlar).
     *
     * @param yonetim kayıt görevlisi oturumu açık sistem (sınamanın sonunda kapatılır)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void geriAlmaGecmisiSinamasi(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        Basvuru b = yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        Basvuru b2 = yonetim.hastaKaydet(TestCalistirici.TC_2, "Mehmet", "Demir", "Öksürük", Basvuru.AYAKTAN);
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(b.getProtokolNo(), Triyaj.YESIL, null);
        yonetim.triyajYap(b2.getProtokolNo(), Triyaj.SARI_2, null);
        yonetim.yenidenTriyajYap(b.getProtokolNo(), Triyaj.KIRMIZI_2, new VitalBulgu(37.0, 125, 95, 60, 26, 91),
                "Bekleme alanında nefes darlığı arttı");
        yonetim.geriAl(b.getProtokolNo());
        denetle("Geri alma: kayıtlar karışıkken başvurunun en son kaydı geri alınır (lastIndexOf); öbürü değişmez",
                b.getTriyajKodu() == Triyaj.YESIL && b2.getTriyajKodu() == Triyaj.SARI_2);
        yonetim.kapat();
        yonetim.veriyiYukle();
        yonetim.girisYap("isil", SIFRE);
        boolean gecmisYok = false;
        try {
            yonetim.geriAl(b.getProtokolNo());
        }
        catch (AcilServisHatasi ex) {
            gecmisYok = ex.getMessage().contains("geri alınacak değişiklik yok");
        }
        denetle("Ayrılan sınıflar: yeniden yüklemede geri alma geçmişi silinir (GeriAlmaGecmisi.temizle)", gecmisYok);
        yonetim.kapat();
    }

    // ------------------------------------------------------------------ 41: raporlar

    /**
     * 41. grup: tek tasarımdan üç biçimde rapor. Önce dosya yazmadan CSV tırnaklama ve HTML
     * kaçışlama kuralları, sonra günlük rapor üç biçimde, sonra nöbet devir raporu.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      rapor dosyası okunamazsa
     */
    static void raporSinamalari() throws AcilServisHatasi, IOException {
        denetle("CSV: ayraç, çift tırnak ya da satır sonu olan alan tırnaklanır, içteki tırnak ikilenir",
                CsvRaporYazici.alanHazirla("a;b").equals("\"a;b\"") && CsvRaporYazici.alanHazirla("a\"b").equals("\"a\"\"b\"")
                        && CsvRaporYazici.alanHazirla("a\nb").equals("\"a\nb\"") && CsvRaporYazici.alanHazirla("ab").equals("ab"));
        denetle("CSV: \"=\", \"-\" ya da sekmeyle başlayan alanın başına tek tırnak konur (Excel formül sanmasın); yalnız \"-\" kalır",
                CsvRaporYazici.alanHazirla("=1+1").equals("'=1+1") && CsvRaporYazici.alanHazirla(null).equals("")
                        && CsvRaporYazici.alanHazirla("-2+3").equals("'-2+3")
                        && CsvRaporYazici.alanHazirla("\tcmd").equals("'\tcmd")
                        && CsvRaporYazici.alanHazirla("-").equals("-"));
        denetle("HTML: < > & \" kaçışlanır, & önce değiştirilir",
                HtmlRaporYazici.kacisla("<b>a & \"c\"</b>").equals("&lt;b&gt;a &amp; &quot;c&quot;&lt;/b&gt;")
                        && HtmlRaporYazici.kacisla("&lt;").equals("&amp;lt;"));
        String[] alanlar = {"1", "Ayşe"};
        RaporSatiri satir = new RaporSatiri(alanlar);
        alanlar[1] = "Değişti";
        denetle("RaporSatiri değişmezdir: verilen dizi sonradan değişse de satır değişmez",
                satir.raporSatiri().equals("1 | Ayşe") && satir.raporAlanlari()[1].equals("Ayşe"));
        // Anonim sınıf yalnızca raporAlanlari'nı yazar; raporSatiri arayüzün default gövdesinden gelir.
        Raporlanabilir yalnizAlanlar = new Raporlanabilir() {
            @Override
            public String[] raporAlanlari() {
                String[] alanlar = {"A", "B", "C"};
                return alanlar;
            }
        };
        denetle("Raporlanabilir.raporSatiri default metottur: yazmayan sınıf sütunları \" | \" ile birleşik alır",
                yalnizAlanlar.raporSatiri().equals("A | B | C"));
        boolean bicimHatasi = false;
        try {
            RaporYazici.olustur(9);
        }
        catch (GecersizVeriHatasi ex) {
            bicimHatasi = "Rapor biçimi".equals(ex.getAlanAdi());
        }
        denetle("Rapor: tanımsız biçim kodu reddedilir", bicimHatasi);
        AcilServisYonetimi yonetim = raporSistemi();
        gunlukRaporBicimSinamalari(yonetim);
        nobetDevirSinamalari(yonetim);
        yonetim.kapat();
    }

    /**
     * Rapor sınamaları için sistem: alerjisi olan, Kırmızı 2 olarak muayene bekleyen bir hasta;
     * şikâyetinde ";", "\"" ve "<" olan, triyaj bekleyen bir hasta; kimliği bilinmeyen bir hasta.
     * Yönetici doktorun oturumu açık kalır.
     *
     * @return hazır sistem
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static AcilServisYonetimi raporSistemi() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("raporlar");
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru b1 = yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", null, "Bilinmiyor", "Penisilin",
                "Göğüs ağrısı", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik; \"derin\" <el>", Basvuru.AYAKTAN);
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(b1.getProtokolNo(), Triyaj.KIRMIZI_2, null);
        yonetim.kimligiBilinmeyenKaydet(40, "Kadın", "Kırmızı atkı", "Bilinci bulanık", Basvuru.AMBULANS);
        yonetim.girisYap("elif", SIFRE);
        return yonetim;
    }

    /**
     * Günlük raporu üç biçimde yazar: dosyalar raporlar klasöründe tarihli adla, doğru uzantıyla;
     * CSV UTF-8 BOM ile başlar ve ";" kullanır; HTML kendi içinde tamdır ve metni kaçışlar.
     *
     * @param yonetim yönetici oturumu açık sistem
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya okunamazsa
     */
    private static void gunlukRaporBicimSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi, IOException {
        File metin = yonetim.gunlukRaporYaz(RaporYazici.METIN);
        File csv = yonetim.gunlukRaporYaz(RaporYazici.CSV);
        File html = yonetim.gunlukRaporYaz(RaporYazici.HTML);
        File ikinciMetin = yonetim.gunlukRaporYaz(RaporYazici.METIN);
        denetle("Rapor: üç biçim raporlar klasörüne tarihli adla yazılır (gunluk-rapor-yyyy-aa-gg_ss-dd-sn.uzantı)",
                metin.getParentFile().equals(yonetim.getRaporKlasoru()) && metin.getName().startsWith("gunluk-rapor-20")
                        && metin.getName().endsWith(".txt") && csv.getName().endsWith(".csv") && html.getName().endsWith(".html")
                        && metin.exists() && csv.exists() && html.exists());
        denetle("Rapor: aynı saniyede yazılan ikinci rapor öncekinin üzerine yazmaz", !ikinciMetin.equals(metin)
                && ikinciMetin.exists());
        String metinIcerik = icerik(metin);
        denetle("Metin raporu: ilk satır başlık, kayıtlar \"- \" ile, sonda ÖZET ve rapor sonu",
                metinIcerik.startsWith("ACİL SERVİS GÜNLÜK RAPORU - ") && metinIcerik.contains("\n- Doktor Elif Aydın")
                        && metinIcerik.contains("\n- Protokol ")
                        && metinIcerik.contains("\nÖZET\n") && metinIcerik.contains("Rapor sonu ("));
        String csvIcerik = icerik(csv);
        denetle("CSV raporu: UTF-8 BOM (EF BB BF) ile başlar, Türkçe harfler UTF-8 yazılır",
                ilkBaytlarBomMu(csv) && csvIcerik.contains("Hazırlayan;"));
        denetle("CSV raporu: her bölümde sütun başlığı satırı, özet satırları; ayraç noktalı virgül",
                csvIcerik.contains("Bölüm;Protokol;Hasta;Triyaj;Durum;Bekleme (dk)")
                        && csvIcerik.contains("Özet;Yatak doluluğu;"));
        String htmlIcerik = icerik(html);
        denetle("HTML raporu: tek dosyalık sayfa (doctype, UTF-8, iç stil; dış dosya ya da betik yok)",
                htmlIcerik.startsWith("<!DOCTYPE html>") && htmlIcerik.contains("<meta charset=\"UTF-8\">")
                        && htmlIcerik.contains("<style>") && !htmlIcerik.contains("<script") && !htmlIcerik.contains("<link")
                        && !htmlIcerik.contains("http") && htmlIcerik.contains("#1B365D"));
        denetle("HTML raporu: tablo başlıkları ve özet tablosu var, sayfa kapanır",
                htmlIcerik.contains("<th>Protokol</th>") && htmlIcerik.contains("<h2>Özet</h2>")
                        && htmlIcerik.trim().endsWith("</body></html>"));
    }

    /**
     * Nöbet devir raporunu sınar: bölümler, hedefi aşan, alerji ve kimliği bilinmeyen satırları,
     * özet sayılar; kayıt görevlisi de yazabilir; nöbet süresi sınırı.
     *
     * @param yonetim yönetici oturumu açık sistem
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya okunamazsa
     */
    private static void nobetDevirSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi, IOException {
        yonetim.girisYap("gokhan", SIFRE);
        File devir = yonetim.nobetDevirRaporuYaz(RaporYazici.HTML);
        String html = icerik(devir);
        denetle("Nöbet devri: kayıt görevlisi de yazabilir; dosya adı nobet-devir- ile başlar",
                devir.getName().startsWith("nobet-devir-") && devir.getName().endsWith(".html"));
        denetle("Nöbet devri: yedi bölüm başlığı (triyaj bekleyen, muayene bekleyen, muayenede, gözlemde, "
                        + "hedef aşan, alerji, kimliği bilinmeyen)",
                html.contains("Triyaj bekleyenler (") && html.contains("Muayene bekleyenler (triyaj düzeyine göre) (1)")
                        && html.contains("Muayenedekiler (0)") && html.contains("Gözlemdekiler (dolu yataklar) (0)")
                        && html.contains("Ek-4 süre hedefi aşılan bekleyenler (") && html.contains("Alerji uyarısı olan hastalar (")
                        && html.contains("Kimliği bilinmeyen hastalar (1)"));
        denetle("Nöbet devri: alerji uyarısı ve kimliği bilinmeyenin geçici numarası satırda; şikâyet kaçışlanmış",
                html.contains("ALERJİ: Penisilin") && html.contains("<td>KB-") && html.contains("Kesik, &quot;derin&quot; &lt;el&gt;")
                        && !html.contains("<el>"));
        denetle("Nöbet devri: özet; gelen başvuru, Kırmızı 2 hedef oranı (Tebliğ Ek-4), nöbet süresi proje varsayımı",
                html.contains("<td>Gelen başvuru</td><td>3 (ambulansla 1, ayaktan 2; hatalı kayıtlar hariç)</td>")
                        && html.contains("gelişten 10 dakika içinde muayene (hedef Tebliğ Ek-4; gelişten ölçmek proje yorumu)")
                        && html.contains("8 saat (proje varsayımı)")
                        && html.contains("<td>Gelişten triyaja, standart sapma</td>"));
        String csv = icerik(yonetim.nobetDevirRaporuYaz(RaporYazici.CSV));
        // Kayıtta ";" virgüle çevrilir (dosya ayracı); tırnak kalır ve CSV'de alan tırnaklanır.
        denetle("Nöbet devri (CSV): şikâyetteki tırnak, tırnaklı alanda ikilenerek bozulmadan saklanır",
                csv.contains(";\"Kesik, \"\"derin\"\" <el>\"") && csv.contains("Bölüm;Protokol;Hasta;Geliş;Bekleme (dk)"));
        File metin = yonetim.nobetDevirRaporuYaz(RaporYazici.METIN, 12);
        denetle("Nöbet devri: metin biçiminde ve 12 saatlik nöbetle de yazılır",
                icerik(metin).startsWith("NÖBET DEVİR RAPORU - ") && icerik(metin).contains("Nöbet süresi 12 saat"));
        boolean sureHatasi = false;
        try {
            yonetim.nobetDevirRaporuYaz(RaporYazici.CSV, 0);
        }
        catch (GecersizVeriHatasi ex) {
            sureHatasi = "Nöbet süresi".equals(ex.getAlanAdi());
        }
        boolean yetkisiz = false;
        try {
            yonetim.gunlukRaporYaz(RaporYazici.CSV);
        }
        catch (YetkisizIslemHatasi ex) {
            yetkisiz = true;
        }
        denetle("Nöbet devri: 0 saatlik nöbet reddedilir; günlük rapor yine yalnızca yöneticinindir",
                sureHatasi && yetkisiz);
    }

    // ------------------------------------------------------------------ 42: istatistik

    /**
     * 42. grup: istatistik. Medyan ve ortalama (tek ve çift adet, boş), sonra elle kurulmuş, saati
     * belli başvurularla saatlik gelişler, düzey ve sonuç sayıları, süreler ve Kırmızı 2 oranı.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    static void istatistikSinamalari() throws AcilServisHatasi {
        long[] tek = {120, 5, 8, 6, 7};
        SureIstatistigi s1 = SureIstatistigi.hesapla(tek, 5);
        denetle("Medyan (tek adet): 5, 6, 7, 8, 120 -> medyan 7, ortalama 29,2; en kısa 5, en uzun 120",
                s1.getMedyan() == 7 && Math.abs(s1.getOrtalama() - 29.2) < 0.001 && s1.getEnKisa() == 5
                        && s1.getEnUzun() == 120 && s1.toString().equals("medyan 7 dk, ortalama 29,2 dk (5 hasta)"));
        long[] cift = {8, 5, 7, 6, 99};
        SureIstatistigi s2 = SureIstatistigi.hesapla(cift, 4);
        denetle("Medyan (çift adet, dizinin ilk 4 gözü): 5, 6, 7, 8 -> 6,5; verilen dizi değişmez",
                s2.getMedyan() == 6.5 && s2.getAdet() == 4 && cift[0] == 8 && cift[4] == 99);
        long[] dagilim = {2, 4, 4, 4, 5, 5, 7, 9};
        SureIstatistigi s3 = SureIstatistigi.hesapla(dagilim, 8);
        denetle("Standart sapma (Math.sqrt): 2, 4, 4, 4, 5, 5, 7, 9 -> ortalama 5, sapma 2; rapor metni \"2 dk\"",
                s3.getOrtalama() == 5 && Math.abs(s3.getStandartSapma() - 2) < 0.001
                        && s3.standartSapmaMetni().equals("2 dk"));
        SureIstatistigi bos = SureIstatistigi.hesapla(new long[0], 0);
        denetle("Medyan: süre yoksa \"veri yok\"", !bos.veriVarMi() && bos.getMedyan() == SureIstatistigi.VERI_YOK
                && bos.toString().equals("veri yok"));
        Date gun = new GregorianCalendar(2026, GregorianCalendar.DECEMBER, 1, 0, 0, 0).getTime();
        IstatistikHesaplayici ist = new IstatistikHesaplayici(ornekBasvurular(gun), ornekYataklar(),
                gun, new Date(gun.getTime() + 24 * 3600000L));
        int[] saatlik = ist.saatlikGelisler();
        denetle("İstatistik: aralık dışındaki başvuru sayılmaz; saatlik gelişler (08:00 iki, 09:00 bir, 23:00 bir)",
                ist.getGelisSayisi() == 4 && saatlik.length == 24 && saatlik[8] == 2 && saatlik[9] == 1 && saatlik[23] == 1);
        int[] duzey = ist.duzeyeGoreSayilar();
        int[] sonuc = ist.sonucaGoreSayilar();
        denetle("İstatistik: düzeye ve sonuca göre sayılar, ambulans ve ayaktan",
                duzey[Triyaj.KIRMIZI_2] == 2 && duzey[Triyaj.SARI_2] == 1 && duzey[Triyaj.YAPILMADI] == 1
                        && sonuc[Durum.TABURCU] == 1 && sonuc[Durum.MUAYENEDE] == 1 && sonuc[Durum.TRIYAJ_BEKLIYOR] == 1
                        && ist.ambulansSayisi() == 1 && ist.ayaktanSayisi() == 3);
        SureIstatistigi triyaj = ist.triyajaKadarSure(IstatistikHesaplayici.TUM_DUZEYLER);
        SureIstatistigi k2 = ist.muayeneyeKadarSure(Triyaj.KIRMIZI_2);
        denetle("İstatistik: gelişten triyaja (2, 4, 6 dk -> medyan 4) ve Kırmızı 2 muayeneye (8, 25 dk -> 16,5)",
                triyaj.getAdet() == 3 && triyaj.getMedyan() == 4 && k2.getAdet() == 2 && k2.getMedyan() == 16.5);
        Oran oran = ist.kirmizi2HedefOrani();
        denetle("İstatistik: Kırmızı 2'nin 10 dakika içinde muayene oranı 1/2; yatak doluluğu 1/3",
                oran != null && oran.getPay() == 1 && oran.getPayda() == 2 && ist.yatakDolulugu().getPay() == 1
                        && ist.yatakDolulugu().getPayda() == 3);
        istatistikSinirSinamalari(gun);
    }

    /**
     * Ters aralığın reddedildiğini, Kırmızı 2 yoksa oranın null olduğunu ve yönetim sınıfının
     * istatistik metotlarını sınar.
     *
     * @param gun ornekBasvurular'ın günü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void istatistikSinirSinamalari(Date gun) throws AcilServisHatasi {
        boolean tersAralik = false;
        try {
            new IstatistikHesaplayici(new ArrayList<Basvuru>(), ornekYataklar(), gun, new Date(gun.getTime() - 1));
        }
        catch (GecersizVeriHatasi ex) {
            tersAralik = true;
        }
        IstatistikHesaplayici bos = new IstatistikHesaplayici(new ArrayList<Basvuru>(), ornekYataklar(), gun, gun);
        denetle("İstatistik: bitişi başlangıçtan önce olan aralık reddedilir; Kırmızı 2 yoksa oran null",
                tersAralik && bos.kirmizi2HedefOrani() == null && bos.getGelisSayisi() == 0);
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("istatistik");
        boolean oturumsuz = false;
        try {
            yonetim.sonSaatlerinIstatistigi(24);
        }
        catch (YetkisizIslemHatasi ex) {
            oturumsuz = true;
        }
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AMBULANS);
        IstatistikHesaplayici son = yonetim.sonSaatlerinIstatistigi(24);
        Date simdi = new Date();
        denetle("İstatistik (yönetim): oturum ister; son 24 saatte az önce açılan başvuru sayılır",
                oturumsuz && son.getGelisSayisi() == 1 && son.ambulansSayisi() == 1
                        && yonetim.gelenBasvurular(new Date(simdi.getTime() - 3600000L), new Date(simdi.getTime() + 60000L)).size() == 1);
        yonetim.kapat();
    }

    /**
     * Saati belli dört başvuru (1 Aralık 2026) ve aralık dışında bir başvuru kurar:
     * 08:00 Kırmızı 2, triyaj 2 dk, muayene 8 dk (hedef içinde), taburcu;
     * 08:30 Kırmızı 2 ambulansla, triyaj 4 dk, muayene 25 dk (hedef aşıldı), muayenede;
     * 09:10 Sarı 2, triyaj 6 dk, muayene bekliyor; 23:50 triyaj bekliyor; ertesi gün 00:10 (dışarıda).
     *
     * @param gun günün başlangıcı (00:00)
     * @return başvurular
     * @throws GecersizVeriHatasi kurulamazsa (beklenmez)
     */
    private static ArrayList<Basvuru> ornekBasvurular(Date gun) throws GecersizVeriHatasi {
        Doktor doktor = new Doktor(TestCalistirici.TC_2, "Elif", "Aydın", "D-701", "dristatistik", SIFRE, "Acil Tıp");
        ArrayList<Basvuru> liste = new ArrayList<Basvuru>();
        Basvuru b1 = new Basvuru(new Hasta(TestCalistirici.tcNo(701), "Ayşe", "Yılmaz"), "Göğüs ağrısı", Basvuru.AYAKTAN, dk(gun, 480));
        b1.triyajUygula(kayit(b1, Triyaj.KIRMIZI_2, dk(gun, 482)));
        b1.muayeneyeAl(doktor, dk(gun, 488));
        b1.kapat(Durum.TABURCU, "Sınama", dk(gun, 540));
        Basvuru b2 = new Basvuru(new Hasta(TestCalistirici.tcNo(702), "Can", "Kaya"), "Nefes darlığı", Basvuru.AMBULANS, dk(gun, 510));
        b2.triyajUygula(kayit(b2, Triyaj.KIRMIZI_2, dk(gun, 514)));
        b2.muayeneyeAl(doktor, dk(gun, 535));
        Basvuru b3 = new Basvuru(new Hasta(TestCalistirici.tcNo(703), "Elif", "Demir"), "Ateş", Basvuru.AYAKTAN, dk(gun, 550));
        b3.triyajUygula(kayit(b3, Triyaj.SARI_2, dk(gun, 556)));
        Basvuru b4 = new Basvuru(new Hasta(TestCalistirici.tcNo(704), "Oğuz", "Şahin"), "Baş ağrısı", Basvuru.AYAKTAN, dk(gun, 1430));
        Basvuru disarida = new Basvuru(new Hasta(TestCalistirici.tcNo(705), "Ceren", "Koç"), "İshal", Basvuru.AYAKTAN, dk(gun, 1450));
        liste.add(b1);
        liste.add(b2);
        liste.add(b3);
        liste.add(b4);
        liste.add(disarida);
        return liste;
    }

    /**
     * @param b     başvuru
     * @param duzey düzey
     * @param zaman triyaj zamanı
     * @return ölçümsüz triyaj kaydı
     * @throws GecersizVeriHatasi düzey geçersizse (beklenmez)
     */
    private static TriyajKaydi kayit(Basvuru b, int duzey, Date zaman) throws GecersizVeriHatasi {
        return new TriyajKaydi(b.getProtokolNo(), zaman, duzey, Triyaj.YAPILMADI, null, "", "Sınama", "");
    }

    /**
     * @return üç yataklı dizi; birincisi dolu
     * @throws GecersizVeriHatasi başvuru kurulamazsa (beklenmez)
     */
    private static Yatak[] ornekYataklar() throws GecersizVeriHatasi {
        Yatak[] yataklar = {new Yatak(1), new Yatak(2), new Yatak(3)};
        try {
            yataklar[0].ata(new Basvuru(new Hasta(TestCalistirici.tcNo(706), "Barış", "Kurt"), "Gözlem", Basvuru.AYAKTAN));
        }
        catch (YatakDoluHatasi ex) {
            // Yatak yeni kuruldu, boştur; buraya gelinmez.
        }
        return yataklar;
    }

    /**
     * @param zaman  başlangıç anı
     * @param dakika eklenecek dakika
     * @return zamandan dakika kadar sonraki an
     */
    private static Date dk(Date zaman, int dakika) {
        return new Date(zaman.getTime() + dakika * 60000L);
    }

    // ------------------------------------------------------------------ 43: yedekler

    /**
     * 43. grup: yedekler. Klasör adından zaman, en yeni önce sıralama, günün ilk kaydında otomatik
     * yedek, başarısız kayıtta o yedeğin silinmesi, en yeni N yedeğin saklanması, geri yükleme.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    static void yedekSinamalari() throws AcilServisHatasi, IOException {
        Date ad = VeriYedekleyici.addanZamanOku("yedek-2026-12-08_14-05-09-2");
        GregorianCalendar beklenen = new GregorianCalendar(2026, GregorianCalendar.DECEMBER, 8, 14, 5, 9);
        denetle("Yedek adı: zaman klasör adından okunur; biçim dışı ad null verir",
                ad != null && ad.getTime() == beklenen.getTimeInMillis() && VeriYedekleyici.addanZamanOku("yedek-elle") == null
                        && VeriYedekleyici.zamanEtiketi(beklenen.getTime()).equals("2026-12-08_14-05-09"));
        denetle("Yedek adı: aynı saniyedeki sıra sayı olarak okunur (eksiz 1, \"-10\" 10)",
                VeriYedekleyici.addanSiraOku("yedek-2026-12-08_14-05-09") == 1
                        && VeriYedekleyici.addanSiraOku("yedek-2026-12-08_14-05-09-10") == 10
                        && VeriYedekleyici.addanSiraOku("yedek-elle") == 0);
        otomatikYedekSinamalari();
        geriYuklemeSinamalari();
        basarisizGeriYuklemeSinamasi();
        korunanYedekSinamasi();
    }

    /**
     * İlk açılışta yedek alınmadığını, ikinci kayıtta (günün ilk kaydı) bir kez alındığını,
     * başarısız kayıtta o yedeğin silindiğini ve en yeni N yedeğin saklandığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel klasörü yazılamazsa
     */
    private static void otomatikYedekSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("yedek-otomatik");
        File yedekler = new File(yonetim.getVeriKlasoru(), VeriYedekleyici.YEDEK_KLASORU_ADI);
        boolean ilkAcilistaYok = !yedekler.exists();
        yonetim.girisYap("gokhan", SIFRE);
        File engel = DayaniklilikSinamalari.engelKoy(new File(yonetim.getVeriKlasoru(), "hastalar.txt" + IkiAsamaliKayit.YENI_EKI));
        try {
            yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        }
        catch (VeriDosyasiHatasi ex) {
            // Beklenen: kayıt yapılamadı.
        }
        DayaniklilikSinamalari.engelKaldir(engel);
        String[] basarisizdan = yedekler.list();
        denetle("Otomatik yedek: ilk açılışta yok; kaydı yapılamayan işlemin yedeği ve boş yedekler klasörü "
                        + "de silinir", ilkAcilistaYok && basarisizdan == null && !yedekler.exists());
        yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik", Basvuru.AYAKTAN);
        yonetim.girisYap("elif", SIFRE);
        ArrayList<YedekBilgisi> liste = yonetim.yedekleriListele();
        denetle("Otomatik yedek: günün ilk kaydından önce bir kez alınır (ikinci kayıtta yeniden alınmaz)",
                liste.size() == 1 && liste.get(0).getDosyaSayisi() >= 6 && liste.get(0).getBoyut() > 0);
        yonetim.saklananYedekSayisiniDegistir(2);
        yonetim.yedekAl();
        yonetim.yedekAl();
        yonetim.yedekAl();
        liste = yonetim.yedekleriListele();
        boolean sirali = liste.size() == 2 && liste.get(0).compareTo(liste.get(1)) < 0
                && liste.get(0).getKlasor().equals(yonetim.getSonYedekKlasoru());
        denetle("Yedek sayısı: en yeni 2 yedek kalır, liste en yeni önce sıralıdır (Comparable)", sirali);
        denetle("Yedek sayısı: ayarlar.txt'ye yazılır", TestCalistirici.satirVarMi(
                new File(yonetim.getVeriKlasoru(), "ayarlar.txt"), "saklananYedekSayisi;2"));
        yonetim.kapat();
    }

    /**
     * Geri yüklemeyi sınar: yetki, personelsiz yedeğin reddi (diske dokunulmaz), geri yükleme
     * sonrası verinin eski hali, oturumun kapanması, güvenlik yedeği, günlüğün korunması, dinleyici.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    private static void geriYuklemeSinamalari() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("yedek-geri");
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("elif", SIFRE);
        yonetim.yedekAl();
        YedekBilgisi birHastali = yonetim.yedekleriListele().get(0);
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru burak = yonetim.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik", Basvuru.AYAKTAN);
        boolean yetkisiz = false;
        try {
            yonetim.yedektenGeriYukle(birHastali);
        }
        catch (YetkisizIslemHatasi ex) {
            yetkisiz = true;
        }
        yonetim.girisYap("elif", SIFRE);
        File bozukYedek = personelsizYedekKur(yonetim);
        boolean reddedildi = false;
        try {
            yonetim.yedektenGeriYukle(new YedekBilgisi(bozukYedek));
        }
        catch (VeriDosyasiHatasi ex) {
            reddedildi = ex.getMessage().contains("personel");
        }
        denetle("Geri yükleme: yalnızca yönetici; personel dosyası olmayan yedek reddedilir, veri değişmez",
                yetkisiz && reddedildi && yonetim.getHastaListesi().size() == 2);
        SayanDinleyici sayan = new SayanDinleyici();
        yonetim.dinleyiciEkle(sayan);
        int yedekSayisi = yonetim.yedekleriListele().size();
        yonetim.yedektenGeriYukle(birHastali);
        denetle("Geri yükleme: oturum kapanır (personel değişmiş olabilir), dinleyici bir kez çağrılır",
                yonetim.getAktifPersonel() == null && sayan.getSayi() == 1 && sayan.getSonAciklama().contains(birHastali.getAd()));
        yonetim.girisYap("elif", SIFRE);
        ArrayList<String> gunluk = yonetim.islemGunluguOku();
        denetle("Geri yükleme: bir hasta kalır; önce güvenlik yedeği alınır; işlem günlüğü geri yüklenmez (iz kalır)",
                yonetim.getHastaListesi().size() == 1 && yonetim.yedekleriListele().size() == yedekSayisi + 1
                        && gunlukteVarMi(gunluk, "Yedek geri yüklendi")
                        && gunlukteVarMi(gunluk, "Başvuru açıldı: protokol " + burak.getProtokolNo()));
        TestCalistirici.klasoruSil(bozukYedek);
        yonetim.kapat();
        geriYuklenenDiskSinamasi(yonetim.getVeriKlasoru());
    }

    /**
     * Geri yüklemeden sonra klasör yeniden açılınca diskte de yedekteki halin (bir hasta)
     * bulunduğunu sınar.
     *
     * @param klasor geri yükleme yapılmış veri klasörü
     * @throws AcilServisHatasi yükleme başarısız olursa
     */
    private static void geriYuklenenDiskSinamasi(File klasor) throws AcilServisHatasi {
        AcilServisYonetimi yeniden = new AcilServisYonetimi(klasor);
        yeniden.veriyiYukle();
        yeniden.girisYap("elif", SIFRE);
        denetle("Geri yükleme: diskte de yedekteki hal vardır (yeniden açılınca bir hasta)",
                yeniden.getHastaListesi().size() == 1 && yeniden.getAtlananSatirSayisi() == 0);
        yeniden.kapat();
    }

    /**
     * Geri yükleme kayıt aşamasında başarısız olursa güvenlik yedeğinin de silindiğini, bellek
     * ve yedek sayısının değişmediğini, dinleyicinin çağrılmadığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      engel klasörü yazılamazsa
     */
    private static void basarisizGeriYuklemeSinamasi() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("yedek-geri-basarisiz");
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TestCalistirici.TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("elif", SIFRE);
        yonetim.yedekAl();
        YedekBilgisi ilk = yonetim.yedekleriListele().get(0);
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TestCalistirici.TC_2, "Burak", "Demir", "Kesik", Basvuru.AYAKTAN);
        yonetim.girisYap("elif", SIFRE);
        int yedekSayisi = yonetim.yedekleriListele().size();
        SayanDinleyici sayan = new SayanDinleyici();
        yonetim.dinleyiciEkle(sayan);
        File engel = DayaniklilikSinamalari.engelKoy(new File(yonetim.getVeriKlasoru(), "hastalar.txt" + IkiAsamaliKayit.YENI_EKI));
        boolean basarisiz = false;
        try {
            yonetim.yedektenGeriYukle(ilk);
        }
        catch (VeriDosyasiHatasi ex) {
            basarisiz = true;
        }
        DayaniklilikSinamalari.engelKaldir(engel);
        denetle("Başarısız geri yükleme: güvenlik yedeği silinir (yedek sayısı aynı), bellek ve oturum aynı, "
                        + "dinleyici çağrılmaz",
                basarisiz && yonetim.yedekleriListele().size() == yedekSayisi && yonetim.getAktifPersonel() != null
                        && yonetim.getHastaListesi().size() == 2 && sayan.getSayi() == 0);
        yonetim.kapat();
    }

    /**
     * Okumada bozuk satır bulununca alınan yedeğin "korunan-yedekler" klasörüne yazıldığını ve
     * "en yeni N" saklama kuralının onu silmediğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    private static void korunanYedekSinamasi() throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("yedek-korunan");
        File klasor = yonetim.getVeriKlasoru();
        yonetim.kapat();
        String[] bozuk = {"# başlık", "bu satır bozuk"};
        TestCalistirici.dosyayaYaz(new File(klasor, "hastalar.txt"), bozuk);
        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        File korunan = ikinci.getSonYedekKlasoru();
        ikinci.girisYap("elif", SIFRE);
        ikinci.saklananYedekSayisiniDegistir(2);
        ikinci.yedekAl();
        ikinci.yedekAl();
        ikinci.yedekAl();
        denetle("Korunan yedek: bozuk satırın kopyası korunan-yedekler'dedir; en yeni 2 kuralı onu silmez, listede yer almaz",
                korunan != null && korunan.getParentFile().getName().equals(VeriYedekleyici.KORUNAN_KLASOR_ADI)
                        && korunan.isDirectory() && TestCalistirici.satirVarMi(new File(korunan, "hastalar.txt"), "bu satır bozuk")
                        && ikinci.yedekleriListele().size() == 2);
        ikinci.kapat();
    }

    /**
     * Yedekler klasörüne, içinde yalnızca hastalar.txt olan (personel dosyası olmayan) elle
     * açılmış bir yedek klasörü kurar.
     *
     * @param yonetim sistem
     * @return kurulan klasör
     * @throws IOException dosya yazılamazsa
     */
    private static File personelsizYedekKur(AcilServisYonetimi yonetim) throws IOException {
        File klasor = new File(new File(yonetim.getVeriKlasoru(), VeriYedekleyici.YEDEK_KLASORU_ADI), "yedek-elle-bozuk");
        klasor.mkdirs();
        String[] satir = {"# başlık", "HASTA;10000000146;Ayşe;Yılmaz;;Bilinmiyor;0;;;;"};
        TestCalistirici.dosyayaYaz(new File(klasor, "hastalar.txt"), satir);
        return klasor;
    }

    /**
     * @param gunluk  günlük satırları
     * @param aranan  aranan metin
     * @return bir satır aranan metni içeriyorsa true
     */
    private static boolean gunlukteVarMi(ArrayList<String> gunluk, String aranan) {
        for (int i = 0; i < gunluk.size(); i++) {
            if (gunluk.get(i).contains(aranan)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ 44: sunum verisi

    /**
     * 44. grup: sunum verisi. Dolu klasör reddedilir; boş klasöre senaryodaki nöbet yazılır; iki
     * ayrı klasör aynı tabloyu verir.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      sınama dosyası yazılamazsa
     */
    static void sunumVerisiSinamalari() throws AcilServisHatasi, IOException {
        File dolu = new File(TestCalistirici.getTestKlasoru(), "sunum-dolu");
        dolu.mkdirs();
        String[] satir = {"başka bir dosya"};
        TestCalistirici.dosyayaYaz(new File(dolu, "not.txt"), satir);
        boolean reddedildi = false;
        try {
            AcilServisYonetimi.sunumVerisiOlustur(dolu);
        }
        catch (GecersizVeriHatasi ex) {
            reddedildi = "Klasör".equals(ex.getAlanAdi());
        }
        denetle("Sunum verisi: dolu klasör reddedilir, içindeki dosyaya dokunulmaz",
                reddedildi && dolu.list().length == 1);
        File birinci = new File(TestCalistirici.getTestKlasoru(), "sunum-1");
        File ikinci = new File(TestCalistirici.getTestKlasoru(), "sunum-2");
        int eklenen = AcilServisYonetimi.sunumVerisiOlustur(birinci);
        AcilServisYonetimi.sunumVerisiOlustur(ikinci);
        AcilServisYonetimi yonetim = new AcilServisYonetimi(birinci);
        yonetim.veriyiYukle();
        yonetim.girisYap("elif", SIFRE);
        sunumIcerikSinamalari(yonetim, eklenen);
        String imza1 = sunumImzasi(yonetim);
        yonetim.kapat();
        AcilServisYonetimi ikinciYonetim = new AcilServisYonetimi(ikinci);
        ikinciYonetim.veriyiYukle();
        ikinciYonetim.girisYap("elif", SIFRE);
        denetle("Sunum verisi: iki ayrı klasörde aynı tablo (hasta, aşama, düzey, bekleme süresi)",
                imza1.equals(sunumImzasi(ikinciYonetim)) && imza1.length() > 300);
        ikinciYonetim.kapat();
    }

    /**
     * Senaryonun içeriğini sınar: başvuru sayısı, son altı saat, her düzey ve aşama, yatak,
     * hedefi aşan, kimliği bilinmeyen, geçmişi olan hasta, üç hesap.
     *
     * @param yonetim sunum klasörüyle açılmış, yönetici oturumu açık sistem
     * @param eklenen sunumVerisiOlustur'un döndürdüğü sayı
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void sunumIcerikSinamalari(AcilServisYonetimi yonetim, int eklenen) throws AcilServisHatasi {
        Date simdi = new Date();
        ArrayList<Basvuru> altiSaat = yonetim.gelenBasvurular(new Date(simdi.getTime() - 6 * 3600000L),
                new Date(simdi.getTime() + 60000L));
        boolean[] duzeyVar = new boolean[Triyaj.YESIL + 1];
        boolean[] durumVar = new boolean[Durum.DURUM_SAYISI];
        int kb = 0;
        for (int i = 0; i < altiSaat.size(); i++) {
            duzeyVar[altiSaat.get(i).getTriyajKodu()] = true;
            durumVar[altiSaat.get(i).getDurum()] = true;
            if (altiSaat.get(i).getHasta() instanceof KimligiBilinmeyenHasta) {
                kb++;
            }
        }
        boolean hepsi = true;
        for (int i = 0; i < duzeyVar.length; i++) {
            hepsi = hepsi && duzeyVar[i];
        }
        for (int i = 0; i < durumVar.length; i++) {
            hepsi = hepsi && durumVar[i];
        }
        denetle("Sunum verisi: 31 başvuru (30'u son altı saatte, biri dün); her düzey ve her aşama var",
                eklenen == 31 && altiSaat.size() == 30 && hepsi);
        denetle("Sunum verisi: üç dolu yatak, Ek-4 hedefini aşmış tam iki bekleyen, bir kimliği bilinmeyen",
                yonetim.yatakDolulugu().getPay() == 3 && yonetim.hedefiAsanBekleyenler().size() == 2 && kb == 1);
        boolean yaslarVar = true;
        for (int i = 0; i < altiSaat.size(); i++) {
            Hasta hasta = altiSaat.get(i).getHasta();
            if (!(hasta instanceof KimligiBilinmeyenHasta)) {
                yaslarVar = yaslarVar && hasta.getDogumTarihi() != null
                        && hasta.yasHesapla() >= 18 && hasta.yasHesapla() <= 90;
            }
        }
        denetle("Sunum verisi: kimliği bilinen her hastanın doğum tarihi var (yaş 18-90 arası)", yaslarVar);
        Basvuru geriDonen = altiSaat.get(20);
        denetle("Sunum verisi: geri dönen hastanın geçmişinde dünkü taburcu başvurusu var; üç hesap çalışır",
                yonetim.hastaGecmisi(geriDonen.getHasta()).size() == 2 && yonetim.getPersonelListesi().size() == 3
                        && yonetim.girisYap("isil", SIFRE) != null && yonetim.girisYap("gokhan", SIFRE) != null);
        yonetim.girisYap("elif", SIFRE);
    }

    /**
     * Sunum tablosunu, protokol numarasından ve geçici numaradan bağımsız bir metinde toplar
     * (ikisi de programın ortak sayacından gelir).
     *
     * @param yonetim oturumu açık sistem
     * @return karşılaştırılabilir metin
     * @throws AcilServisHatasi liste alınamazsa
     */
    private static String sunumImzasi(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        Date simdi = new Date();
        ArrayList<Basvuru> liste = yonetim.gelenBasvurular(new Date(simdi.getTime() - 30 * 3600000L),
                new Date(simdi.getTime() + 60000L));
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < liste.size(); i++) {
            Basvuru b = liste.get(i);
            String ad = b.getHasta().getAd() + " " + b.getHasta().getSoyad();
            // Geliş, oluşturma anından tam dakika öncedir; en yakın dakikaya yuvarlanınca iki klasörde aynıdır.
            long dakika = Math.round((simdi.getTime() - b.getGelisZamani().getTime()) / 60000.0);
            satirlar.add(ad + "|" + b.getHasta().yasHesapla() + "|" + b.getDurum() + "|" + b.getTriyajKodu()
                    + "|" + dakika);
        }
        Collections.sort(satirlar);
        String imza = "";
        for (int i = 0; i < satirlar.size(); i++) {
            imza = imza + satirlar.get(i) + "\n";
        }
        return imza;
    }

    // ------------------------------------------------------------------ yardımcılar

    /**
     * @param dosya okunacak metin dosyası (UTF-8)
     * @return dosyanın bütün içeriği, satırlar "\n" ile; baştaki BOM silinmiş
     * @throws IOException dosya okunamazsa
     */
    private static String icerik(File dosya) throws IOException {
        String metin = "";
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                metin = metin + okuyucu.nextLine() + "\n";
            }
        }
        if (metin.startsWith("﻿")) {
            metin = metin.substring(1);
        }
        return metin;
    }

    /**
     * Dosyanın ilk üç baytının UTF-8 BOM (EF BB BF) olup olmadığına bakar.
     * SLAYT DIŞI: FileInputStream; bayt düzeyinde okumak için (Scanner metin okur, BOM'u gizler).
     *
     * @param dosya bakılacak dosya
     * @return ilk üç bayt EF BB BF ise true
     * @throws IOException dosya okunamazsa
     */
    private static boolean ilkBaytlarBomMu(File dosya) throws IOException {
        try (FileInputStream giris = new FileInputStream(dosya)) {
            return giris.read() == 0xEF && giris.read() == 0xBB && giris.read() == 0xBF;
        }
    }
}

package com.acilservis.test;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Hemsire;
import com.acilservis.model.Islem;
import com.acilservis.model.KayitGorevlisi;
import com.acilservis.model.Kisi;
import com.acilservis.model.Oran;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;
import com.acilservis.model.Yatak;
import com.acilservis.veri.BasvuruDeposu;
import com.acilservis.veri.DosyaDeposu;
import com.acilservis.veri.HastaDeposu;
import com.acilservis.veri.PersonelDeposu;
import com.acilservis.veri.VeriYedekleyici;
import com.acilservis.veri.YatakDeposu;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.OrnekVeriUretici;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Scanner;

/*
 * DOSYA  : TestCalistirici.java
 * GÖREVİ : Çekirdek sınıfları arayüz olmadan, konsolda sınar. Her sınama için "GEÇTİ" ya da
 *          "KALDI" yazar, sonunda toplamı verir. Rapordaki test senaryolarının kanıtıdır.
 * KAVRAM : main metodu olan Test... sınıfı -> ders slaytlarındaki TestCircle1,
 *          TestArrayList gibi sınıflarla aynı yöntem                    Slide01 s.12, s.86
 * KAVRAM : Çok biçimlilik, dinamik bağlama, instanceof ve casting       Slide02 s.29-40
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama Slide03 s.18
 * KAVRAM : finally -> bir grup beklenmedik bir hatayla dursa bile geçici klasör silinir  Slide03 s.24
 * KAVRAM : ArrayList; Comparable ile sıralama (slayttaki Arrays.sort'un ArrayList için
 *          olanı Collections.sort)                                       Slide01 s.81-88, Slide04 s.27
 * KAVRAM : File, PrintWriter ve Scanner ile dosya hazırlama ve denetleme Slide03 s.43-50
 *
 * 9-16. GRUPLAR: AcilServisYonetimi ve dosya depoları sınanır. Her çalıştırmada sistemin
 *          geçici klasöründe (java.io.tmpdir) yeni bir klasör açılır, her grup onun içinde
 *          kendi alt klasörünü kullanır; sınamalar bitince klasör silinir. Grup başlığındaki
 *          T01..T19 numaraları rapordaki test senaryolarıdır.
 *
 * ÇALIŞTIRMA: IntelliJ'de bu dosyada main'in yanındaki yeşil oka basın.
 */
public class TestCalistirici {

    /** Geçen ve kalan sınama sayıları; bütün sınamalar paylaştığı için static. */
    private static int gecen = 0;
    private static int kalan = 0;

    /** Sınamalarda kullanılan, denetim haneleri doğru üç T.C. kimlik numarası (uydurma). */
    private static final String TC_1 = "10000000146";
    private static final String TC_2 = "20000000046";
    private static final String TC_3 = "30000000014";

    /** Varsayılan personelin ilk açılıştaki şifresi. */
    private static final String SIFRE = "1234";

    /** Dosyaya yazan sınamaların kullandığı geçici klasör; main içinde oluşturulur. */
    private static File testKlasoru;

    /**
     * Bütün sınama gruplarını sırayla çalıştırır ve toplamı yazar.
     *
     * @param args kullanılmaz
     */
    public static void main(String[] args) {
        System.out.println("=== Acil Servis Yönetim Sistemi: çekirdek sınamaları ===");

        // Her grup kendi metodunda; beklenmeyen bir istisna bir grubu durdursa bile
        // diğer gruplar çalışmaya devam eder.
        grubuCalistir("Kimlik numarası denetimi", 1);
        grubuCalistir("Hasta ve doğrulama", 2);
        grubuCalistir("Personel, kalıtım ve çok biçimlilik", 3);
        grubuCalistir("Vital bulgular (değişmez sınıf)", 4);
        grubuCalistir("Başvuru ve durum geçişleri", 5);
        grubuCalistir("Bekleme sırası (Comparable)", 6);
        grubuCalistir("Yatak ve oran", 7);
        grubuCalistir("Kopyalama (Cloneable)", 8);

        // Dosyaya yazan sınamalar için her çalıştırmada yeni, boş bir klasör.
        // SLAYT DIŞI: System.getProperty("java.io.tmpdir") sistemin geçici klasörünü verir;
        // görev sınamaların orada çalışmasını istiyor.
        testKlasoru = new File(System.getProperty("java.io.tmpdir"),
                "acilservis-sinama-" + System.currentTimeMillis());
        System.out.println();
        System.out.println("Geçici veri klasörü: " + testKlasoru.getAbsolutePath());

        try {
            grubuCalistir("Dosyaya kayıt ve yeniden yükleme [T03, T13, T18]", 9);
            grubuCalistir("Bozuk ve eksik dosyalar [T19]", 10);
            grubuCalistir("Oturum ve yetki [T01, T02, T12]", 11);
            grubuCalistir("Hasta kaydı ve arama [T04, T05, T06, T07, T16, T17]", 12);
            grubuCalistir("Triyaj ve bekleme sırası [T08, T09, T10, T11]", 13);
            grubuCalistir("Yataklar ve başvuru kapatma [T13, T14, T15]", 14);
            grubuCalistir("Geri alma", 15);
            grubuCalistir("Personel, rapor, yedek ve örnek veri", 16);
        }
        finally {
            // finally: bir grup beklenmedik bir hatayla dursa bile klasör silinir (Slide03 s.24).
            klasoruSil(testKlasoru);
            System.out.println();
            System.out.println("Geçici veri klasörü silindi: " + !testKlasoru.exists());
        }

        System.out.println();
        System.out.println("TOPLAM: " + gecen + " geçti, " + kalan + " kaldı");
        // Komut satırından çalıştırıldığında kalan sınama varsa çıkış kodu 1 olur.
        if (kalan > 0) {
            System.exit(1);
        }
    }

    /**
     * Verilen numaralı sınama grubunu çalıştırır ve beklenmeyen istisnaları yakalar.
     *
     * @param baslik ekrana yazılacak grup başlığı
     * @param grupNo çalıştırılacak grubun numarası (1-16)
     */
    private static void grubuCalistir(String baslik, int grupNo) {
        System.out.println();
        System.out.println("--- " + baslik + " ---");
        try {
            switch (grupNo) {
                case 1:
                    kimlikNoSinamalari();
                    break;
                case 2:
                    hastaSinamalari();
                    break;
                case 3:
                    personelSinamalari();
                    break;
                case 4:
                    vitalBulguSinamalari();
                    break;
                case 5:
                    basvuruSinamalari();
                    break;
                case 6:
                    siralamaSinamalari();
                    break;
                case 7:
                    yatakVeOranSinamalari();
                    break;
                case 8:
                    kopyalamaSinamalari();
                    break;
                case 9:
                    kayitVeYuklemeSinamalari();
                    break;
                case 10:
                    bozukDosyaSinamalari();
                    break;
                case 11:
                    oturumVeYetkiSinamalari();
                    break;
                case 12:
                    hastaKaydiVeAramaSinamalari();
                    break;
                case 13:
                    triyajVeSiraSinamalari();
                    break;
                case 14:
                    yatakVeKapatmaSinamalari();
                    break;
                case 15:
                    geriAlmaSinamalari();
                    break;
                case 16:
                    yoneticiSinamalari();
                    break;
                default:
                    System.out.println("Tanımsız grup: " + grupNo);
            }
        }
        // Üst sınıf yakalanınca beş alt sınıfın hepsi yakalanmış olur (Slide02 s.29).
        catch (AcilServisHatasi ex) {
            denetle("Beklenmeyen istisna: " + ex.getMessage(), false);
        }
        // Sınama kodunun kendisi dosya hazırlarken Java'nın dosya istisnası çıkabilir.
        catch (IOException ex) {
            denetle("Beklenmeyen dosya hatası: " + ex.getMessage(), false);
        }
        // Program hatası (NullPointerException, ClassCastException ...) bu grubu durdurur ama
        // öbür gruplar çalışır; kontrolsüz istisnalar da yakalanabilir (Slide03 s.11-13).
        catch (RuntimeException ex) {
            denetle("Beklenmeyen program hatası: " + ex, false);
        }
    }

    /**
     * Tek bir sınamanın sonucunu yazar ve sayaçları günceller.
     *
     * @param aciklama sınamanın açıklaması
     * @param kosul    sınama geçtiyse true
     */
    private static void denetle(String aciklama, boolean kosul) {
        if (kosul) {
            gecen++;
            System.out.println("  GEÇTİ  " + aciklama);
        }
        else {
            kalan++;
            System.out.println("  KALDI  " + aciklama);
        }
    }

    // ------------------------------------------------------------------ 1

    /** 1. grup: T.C. kimlik numarasının uzunluk, ilk hane ve denetim hanesi kurallarını sınar. */
    private static void kimlikNoSinamalari() {
        denetle("Geçerli numara kabul edilir", Kisi.tcNoGecerliMi(TC_1));
        denetle("10 haneli numara reddedilir", !Kisi.tcNoGecerliMi("1000000014"));
        denetle("Sıfırla başlayan numara reddedilir", !Kisi.tcNoGecerliMi("01234567890"));
        denetle("Denetim hanesi tutmayan numara reddedilir", !Kisi.tcNoGecerliMi("10000000147"));
        denetle("Harf içeren numara reddedilir", !Kisi.tcNoGecerliMi("1000000014a"));
        denetle("null değer reddedilir", !Kisi.tcNoGecerliMi(null));
    }

    // ------------------------------------------------------------------ 2

    /**
     * 2. grup: Hasta nesnesinin oluşturulmasını, yaş hesabını, equals ile == farkını ve setter denetimlerini sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void hastaSinamalari() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        denetle("Hasta oluşturulur, ad ve soyad okunur", hasta.getAdSoyad().equals("Çağrı Öztürk"));
        denetle("Soyut rolAdi() Hasta sınıfında 'Hasta' döndürür", hasta.rolAdi().equals("Hasta"));
        denetle("Doğum tarihi bilinmiyorsa yaş -1 döner", hasta.yasHesapla() == -1);

        // GregorianCalendar'da ay 0'dan başlar: 0 = Ocak
        Date dogum = new GregorianCalendar(2000, 0, 1).getTime();
        hasta.setDogumTarihi(dogum);
        denetle("Doğum tarihinden yaş hesaplanır", hasta.yasHesapla() >= 26);

        // Aynı kimlik numarasıyla ayrı bir nesne: == farklı der, equals eşit der.
        Hasta ayniKisi = new Hasta(TC_1, "Çağrı", "Öztürk");
        denetle("== iki ayrı nesne için false verir", hasta != ayniKisi);
        denetle("equals aynı T.C. numarası için true verir", hasta.equals(ayniKisi));

        denetle("Boş ad GecersizVeriHatasi atar", hataAtarMi(1));
        denetle("Rakamlı soyad GecersizVeriHatasi atar", hataAtarMi(2));
        denetle("Hatalı T.C. numarası GecersizVeriHatasi atar", hataAtarMi(3));
        denetle("Gelecekteki doğum tarihi GecersizVeriHatasi atar", hataAtarMi(4));
        denetle("Listede olmayan kan grubu GecersizVeriHatasi atar", hataAtarMi(5));

        // İstisna nesnesi hatalı alanın adını ve girilen değeri taşır.
        try {
            new Hasta("123", "Ali", "Kaya");
            denetle("İstisna bekleniyordu", false);
        }
        catch (GecersizVeriHatasi ex) {
            denetle("İstisna alan adını taşır", ex.getAlanAdi().equals("T.C. kimlik no"));
            denetle("İstisna girilen değeri taşır", "123".equals(ex.getGirilenDeger()));
        }

        hasta.setAlerjiNotu("Penisilin; toz");
        denetle("Serbest metindeki ayraç temizlenir", !hasta.getAlerjiNotu().contains(";"));
        denetle("Dosya satırı altı alan içerir", hasta.dosyaSatirinaCevir().split(";", -1).length == 6);
    }

    /**
     * Verilen numaralı hatalı işlemi dener; GecersizVeriHatasi atılırsa true döner.
     * Sınama kodunda aynı try-catch'i beş kez yazmamak için tek metotta toplandı.
     *
     * @param islemNo denenecek hatalı işlemin numarası (1-5)
     * @return istisna atıldıysa true
     */
    private static boolean hataAtarMi(int islemNo) {
        try {
            switch (islemNo) {
                case 1:
                    new Hasta(TC_1, "", "Öztürk");
                    break;
                case 2:
                    new Hasta(TC_1, "Çağrı", "Öztürk2");
                    break;
                case 3:
                    new Hasta("12345678901", "Çağrı", "Öztürk");
                    break;
                case 4:
                    Hasta h = new Hasta(TC_1, "Çağrı", "Öztürk");
                    h.setDogumTarihi(new Date(System.currentTimeMillis() + 86400000L));
                    break;
                case 5:
                    Hasta k = new Hasta(TC_1, "Çağrı", "Öztürk");
                    k.setKanGrubu("C Rh+");
                    break;
                default:
                    return false;
            }
            // Buraya gelindiyse istisna atılmadı.
            return false;
        }
        catch (GecersizVeriHatasi ex) {
            return true;
        }
    }

    // ------------------------------------------------------------------ 3

    /**
     * 3. grup: personel alt sınıflarını, çok biçimliliği, yetkileri ve şifre kurallarını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void personelSinamalari() throws GecersizVeriHatasi {
        Doktor doktor = new Doktor(TC_1, "Elif", "Aydın", "D-101", "elif", "1234", "Acil Tıp");
        Hemsire hemsire = new Hemsire(TC_2, "Işıl", "Şimşek", "H-201", "isil", "1234", true);
        KayitGorevlisi gorevli = new KayitGorevlisi(TC_3, "Gökhan", "Yıldız", "K-301", "gokhan", "1234", 2);

        // Üst sınıf türünden bir liste, üç farklı alt sınıfın nesnesini tutar (çok biçimlilik).
        ArrayList<Personel> personelListesi = new ArrayList<Personel>();
        personelListesi.add(doktor);
        personelListesi.add(hemsire);
        personelListesi.add(gorevli);

        // Aynı çağrı, nesnenin gerçek türüne göre farklı gövdeyi çalıştırır (dinamik bağlama).
        String roller = "";
        for (int i = 0; i < personelListesi.size(); i++) {
            Personel p = personelListesi.get(i);
            roller = roller + p.rolAdi() + ",";
            System.out.println("         " + p.raporSatiri());
        }
        denetle("Tek döngüde üç farklı rolAdi() çalışır", roller.equals("Doktor,Hemşire,Kayıt görevlisi,"));

        // instanceof ile türü sına, sonra alt sınıfa dönüştür ve ona özgü metodu çağır.
        Personel ilk = personelListesi.get(0);
        boolean uzmanlikOkundu = false;
        if (ilk instanceof Doktor) {
            Doktor d = (Doktor) ilk;
            uzmanlikOkundu = d.getUzmanlik().equals("Acil Tıp");
        }
        denetle("instanceof ve casting ile Doktor'a özgü alan okunur", uzmanlikOkundu);

        denetle("Doktor muayene yapabilir", doktor.yapabilirMi(Islem.MUAYENE));
        denetle("Doktor hasta kaydı açamaz", !doktor.yapabilirMi(Islem.HASTA_KAYDI));
        denetle("Hemşire triyaj yapabilir", hemsire.yapabilirMi(Islem.TRIYAJ));
        denetle("Kayıt görevlisi triyaj yapamaz", !gorevli.yapabilirMi(Islem.TRIYAJ));
        denetle("Yönetici olmayan doktor personel yönetemez", !doktor.yapabilirMi(Islem.PERSONEL_YONETIMI));
        doktor.setYonetici(true);
        denetle("Yönetici doktor personel yönetebilir", doktor.yapabilirMi(Islem.PERSONEL_YONETIMI));

        denetle("Doğru şifre kabul edilir", doktor.sifreDogruMu("1234"));
        denetle("Yanlış şifre reddedilir", !doktor.sifreDogruMu("12345"));
        denetle("Personel satırı tür koduyla başlar", hemsire.dosyaSatirinaCevir().startsWith("HEMSIRE;"));
        denetle("';' içeren şifre sessizce değiştirilmez, reddedilir", sifreReddedilirMi(doktor, "ab;cd"));
        denetle("Baştaki ya da sondaki boşluklu şifre reddedilir", sifreReddedilirMi(doktor, " pass1 "));
        denetle("Reddedilen şifre eski şifreyi değiştirmez", doktor.sifreDogruMu("1234"));
        boolean adReddedildi = false;
        try {
            doktor.setKullaniciAdi("elif;2");
        }
        catch (GecersizVeriHatasi ex) {
            adReddedildi = true;
        }
        denetle("';' içeren kullanıcı adı reddedilir", adReddedildi && doktor.getKullaniciAdi().equals("elif"));

        // Kontrolsüz istisna: throws ile bildirilmemiştir ama yine de yakalanabilir.
        boolean atildi = false;
        try {
            gorevli.setBankoNo(0);
        }
        catch (IllegalArgumentException ex) {
            atildi = true;
        }
        denetle("Geçersiz banko numarası IllegalArgumentException atar", atildi);
    }

    /**
     * Şifreyi değiştirmeyi dener.
     *
     * @param personel şifresi değiştirilecek personel
     * @param sifre    denenecek şifre
     * @return GecersizVeriHatasi atıldıysa true
     */
    private static boolean sifreReddedilirMi(Personel personel, String sifre) {
        try {
            personel.setSifre(sifre);
            return false;
        }
        catch (GecersizVeriHatasi ex) {
            return true;
        }
    }

    // ------------------------------------------------------------------ 4

    /**
     * 4. grup: değişmez VitalBulgu sınıfının sınırlarını ve dosya metnine çevrilmesini sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void vitalBulguSinamalari() throws GecersizVeriHatasi {
        VitalBulgu vital = new VitalBulgu(38.5, 96, 120, 80, 18, 97);
        denetle("Geçerli değerlerle nesne oluşur", vital.getNabiz() == 96);

        VitalBulgu geriOkunan = VitalBulgu.metindenOlustur(vital.dosyaMetni());
        denetle("Dosya metninden aynı değerler geri okunur",
                geriOkunan.getAtes() == 38.5 && geriOkunan.getSpo2() == 97);
        denetle("Boş metin null döndürür", VitalBulgu.metindenOlustur("") == null);

        boolean atesHatasi = false;
        try {
            new VitalBulgu(385, 96, 120, 80, 18, 97);
        }
        catch (GecersizVeriHatasi ex) {
            atesHatasi = ex.getAlanAdi().equals("Ateş");
        }
        denetle("Sınır dışı ateş değeri reddedilir", atesHatasi);

        boolean tansiyonHatasi = false;
        try {
            new VitalBulgu(36.5, 80, 80, 120, 16, 98);
        }
        catch (GecersizVeriHatasi ex) {
            tansiyonHatasi = true;
        }
        denetle("Küçük tansiyon büyükten büyük olamaz", tansiyonHatasi);

        boolean bicimHatasi = false;
        try {
            VitalBulgu.metindenOlustur("otuzaltı|80|120|80|16|98");
        }
        catch (GecersizVeriHatasi ex) {
            bicimHatasi = true;
        }
        denetle("Sayıya çevrilemeyen metin GecersizVeriHatasi'na çevrilir", bicimHatasi);
    }

    // ------------------------------------------------------------------ 5

    /**
     * 5. grup: başvurunun durum geçişlerini ve ambulans + yeşil kuralını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void basvuruSinamalari() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        Doktor doktor = new Doktor(TC_2, "Elif", "Aydın", "D-101", "elif", "1234", "Acil Tıp");

        Basvuru basvuru = new Basvuru(hasta, "Göğüs ağrısı", Basvuru.AYAKTAN);
        Basvuru sonraki = new Basvuru(hasta, "Kontrol", Basvuru.AYAKTAN);
        denetle("static sayaç protokol numarasını birer artırır",
                sonraki.getProtokolNo() == basvuru.getProtokolNo() + 1);
        denetle("Yeni başvuru triyaj bekler", basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR);
        denetle("Doktor atanmadan önce alan null'dır", basvuru.getDoktor() == null);

        boolean erkenMuayene = false;
        try {
            basvuru.muayeneyeAl(doktor);
        }
        catch (GecersizVeriHatasi ex) {
            erkenMuayene = true;
        }
        denetle("Triyaj yapılmadan muayeneye alınamaz", erkenMuayene);

        basvuru.triyajUygula(Triyaj.KIRMIZI_2, new VitalBulgu(36.8, 110, 150, 95, 22, 94));
        denetle("Triyajdan sonra muayene bekler", basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR);

        boolean erkenTaburcu = false;
        try {
            basvuru.kapat(Durum.TABURCU, "Tanı");
        }
        catch (GecersizVeriHatasi ex) {
            erkenTaburcu = true;
        }
        denetle("Muayene edilmeden taburcu edilemez", erkenTaburcu);

        basvuru.muayeneyeAl(doktor);
        denetle("Muayeneye alınınca doktor atanır", basvuru.getDoktor() == doktor);
        basvuru.gozlemeAl(3);
        denetle("Gözleme alınınca yatak numarası kaydedilir", basvuru.getYatakNo() == 3);
        basvuru.kapat(Durum.TABURCU, "Kas ağrısı; istirahat önerildi");
        denetle("Taburcu edilince başvuru kapanır", !basvuru.acikMi());
        denetle("Kapanınca yatak numarası sıfırlanır", basvuru.getYatakNo() == 0);
        denetle("Dosya satırı on iki alan içerir", basvuru.dosyaSatirinaCevir().split(";", -1).length == 12);

        // Tebliğ madde 8/5: ambulansla gelen hasta yeşil alana alınmaz.
        Basvuru ambulansla = new Basvuru(hasta, "Trafik kazası", Basvuru.AMBULANS);
        boolean yesilReddedildi = false;
        try {
            ambulansla.triyajUygula(Triyaj.YESIL, null);
        }
        catch (GecersizVeriHatasi ex) {
            yesilReddedildi = true;
        }
        denetle("Ambulansla gelen hastaya yeşil verilemez", yesilReddedildi);
        ambulansla.triyajUygula(Triyaj.SARI_1, null);
        denetle("Ambulansla gelen hasta ölçüm yapılmadan sarı alana alınabilir",
                ambulansla.getTriyajKodu() == Triyaj.SARI_1 && ambulansla.getVitalBulgu() == null);
    }

    // ------------------------------------------------------------------ 6

    /**
     * 6. grup: Comparable ile kurulan bekleme sırasını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void siralamaSinamalari() throws GecersizVeriHatasi {
        Hasta h1 = new Hasta(TC_1, "Ayşe", "Yılmaz");
        Hasta h2 = new Hasta(TC_2, "Burak", "Demir");
        Hasta h3 = new Hasta(TC_3, "Cemile", "Kara");

        // Geliş zamanları elle verilir: 09:00, 09:05, 09:10 (aynı gün).
        long dokuz = new GregorianCalendar(2026, 11, 3, 9, 0).getTimeInMillis();
        Basvuru sari = new Basvuru(901, h1, new Date(dokuz), "Karın ağrısı", Basvuru.AYAKTAN);
        Basvuru kirmizi = new Basvuru(902, h2, new Date(dokuz + 5 * 60000), "Nefes darlığı", Basvuru.AYAKTAN);
        Basvuru yesil = new Basvuru(903, h3, new Date(dokuz + 10 * 60000), "Boğaz ağrısı", Basvuru.AYAKTAN);
        Basvuru sariGec = new Basvuru(904, h3, new Date(dokuz + 15 * 60000), "Baş dönmesi", Basvuru.AYAKTAN);
        sari.triyajUygula(Triyaj.SARI_1, null);
        kirmizi.triyajUygula(Triyaj.KIRMIZI_1, null);
        yesil.triyajUygula(Triyaj.YESIL, null);
        sariGec.triyajUygula(Triyaj.SARI_1, null);

        // Listeye geliş sırasıyla eklenir; sort, compareTo'ya göre yeniden dizer.
        ArrayList<Basvuru> sira = new ArrayList<Basvuru>();
        sira.add(sari);
        sira.add(kirmizi);
        sira.add(yesil);
        sira.add(sariGec);
        Collections.sort(sira);

        denetle("En önce kırmızı gelir", sira.get(0) == kirmizi);
        denetle("Aynı düzeyde önce gelen önce sıralanır", sira.get(1) == sari && sira.get(2) == sariGec);
        denetle("Yeşil en sona kalır", sira.get(3) == yesil);
        denetle("compareTo kırmızı için negatif döner", kirmizi.compareTo(yesil) < 0);
    }

    // ------------------------------------------------------------------ 7

    /**
     * 7. grup: Yatak dizisini, YatakDoluHatasi'nı ve Oran sınıfını sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void yatakVeOranSinamalari() throws GecersizVeriHatasi {
        // Nesne dizisi: önce dizi oluşur (içi null), sonra her göze nesne konur (Slide01 s.71).
        Yatak[] yataklar = new Yatak[4];
        for (int i = 0; i < yataklar.length; i++) {
            yataklar[i] = new Yatak(i + 1);
        }

        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        Basvuru basvuru = new Basvuru(hasta, "Baş dönmesi", Basvuru.AYAKTAN);

        boolean doluHatasi = false;
        int hataliYatak = 0;
        try {
            yataklar[2].ata(basvuru);
            yataklar[2].ata(basvuru);
        }
        catch (YatakDoluHatasi ex) {
            doluHatasi = true;
            hataliYatak = ex.getYatakNo();
        }
        denetle("Dolu yatağa atama YatakDoluHatasi atar", doluHatasi);
        denetle("İstisna yatak numarasını taşır", hataliYatak == 3);

        int dolu = 0;
        for (int i = 0; i < yataklar.length; i++) {
            if (yataklar[i].isDolu()) {
                dolu++;
            }
        }
        Oran doluluk = new Oran(dolu, yataklar.length);
        denetle("Doluluk oranı 1/4 ve yüzde 25", doluluk.yuzde() == 25);
        denetle("Oran bir Number'dır, doubleValue 0.25 verir", doluluk.doubleValue() == 0.25);
        denetle("1/4 ile 2/8 eşittir", doluluk.equals(new Oran(2, 8)));
        denetle("1/4, 1/2'den küçüktür", doluluk.compareTo(new Oran(1, 2)) < 0);

        yataklar[2].bosalt();
        denetle("Boşaltılan yatak başvuruyu artık göstermez", yataklar[2].getBasvuru() == null);

        // Dizi sınırının dışına erişim: kontrolsüz istisna (NYP_4 s.5-6).
        boolean sinirHatasi = false;
        try {
            yataklar[4].bosalt();
        }
        catch (ArrayIndexOutOfBoundsException ex) {
            sinirHatasi = true;
        }
        denetle("Dizi sınırı dışına erişim ArrayIndexOutOfBoundsException atar", sinirHatasi);
    }

    // ------------------------------------------------------------------ 8

    /**
     * 8. grup: clone() ile derin kopyayı ve geriYukle'yi sınar.
     *
     * @throws GecersizVeriHatasi geçerli sanılan bir değer reddedilirse (sınama kalır)
     */
    private static void kopyalamaSinamalari() throws GecersizVeriHatasi {
        Hasta hasta = new Hasta(TC_1, "Çağrı", "Öztürk");
        Basvuru asil = new Basvuru(hasta, "Bilek burkulması", Basvuru.AYAKTAN);
        asil.triyajUygula(Triyaj.YESIL, null);

        Basvuru yedek = asil.clone();
        denetle("Kopya ayrı bir nesnedir", yedek != asil);
        denetle("Kopya aynı içeriği taşır", yedek.equals(asil) && yedek.getTriyajKodu() == Triyaj.YESIL);
        denetle("Derin kopya: geliş zamanı ayrı bir Date nesnesidir",
                yedek.getGelisZamani() != asil.getGelisZamani()
                        && yedek.getGelisZamani().equals(asil.getGelisZamani()));
        denetle("Hasta bilerek paylaşılır", yedek.getHasta() == asil.getHasta());

        // Asıl değiştirilir, sonra yedekten geri yüklenir.
        asil.triyajUygula(Triyaj.SARI_2, null);
        denetle("Asıl değişince kopya etkilenmez", yedek.getTriyajKodu() == Triyaj.YESIL);
        asil.geriYukle(yedek);
        denetle("Geri al, eski triyaj düzeyini getirir", asil.getTriyajKodu() == Triyaj.YESIL);
    }


    // ================================================================== yardımcılar (9-16)

    /**
     * Geçici klasörün içinde verilen adla yeni bir sistem kurar ve verileri yükler.
     * Klasör boş olduğu için üç varsayılan personel oluşur.
     *
     * @param altKlasor grubun kullanacağı alt klasörün adı
     * @return yüklenmiş, oturumu açık olmayan sistem
     * @throws AcilServisHatasi yükleme başarısız olursa (sınama kalır)
     */
    private static AcilServisYonetimi yeniSistem(String altKlasor) throws AcilServisHatasi {
        AcilServisYonetimi yonetim = new AcilServisYonetimi(new File(testKlasoru, altKlasor));
        yonetim.veriyiYukle();
        return yonetim;
    }

    /**
     * Sınamalarda kullanılacak, denetim haneleri doğru, uydurma bir T.C. numarası üretir.
     *
     * @param sira 1 ile 99999999 arasında sıra numarası
     * @return "5" ile başlayan 11 haneli numara
     */
    private static String tcNo(int sira) {
        // 500000000 + sira her zaman dokuz hanelidir ve 5 ile başlar.
        return OrnekVeriUretici.tcNoTamamla(String.valueOf(500000000 + sira));
    }

    /**
     * Kayıt görevlisiyle hasta kaydı açar, hemşireyle triyaj yapar, doktorla muayeneye çağırır.
     * Sonunda doktorun oturumu açık kalır. Sırada başka hasta beklemediği varsayılır.
     *
     * @param yonetim    kullanılan sistem
     * @param tcNo       yeni hastanın T.C. numarası
     * @param triyajKodu verilecek triyaj düzeyi
     * @return muayenedeki başvuru
     * @throws AcilServisHatasi adımlardan biri reddedilirse (sınama kalır)
     */
    private static Basvuru muayeneyeHazirla(AcilServisYonetimi yonetim, String tcNo, int triyajKodu)
            throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru basvuru = yonetim.hastaKaydet(tcNo, "Deniz", "Kaplan", "Karın ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(basvuru.getProtokolNo(), triyajKodu, null);
        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        return basvuru;
    }

    /**
     * Dosyada verilen metinle başlayan bir satır var mı bakar.
     *
     * @param dosya     okunacak dosya (UTF-8)
     * @param baslangic aranan satır başı
     * @return varsa true
     * @throws IOException dosya açılamazsa
     */
    private static boolean satirVarMi(File dosya, String baslangic) throws IOException {
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                if (okuyucu.nextLine().startsWith(baslangic)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Dosyayı verilen satırlarla baştan yazar (elle düzenlenmiş dosya hazırlamak için).
     *
     * @param dosya    yazılacak dosya
     * @param satirlar dosyaya yazılacak satırlar
     * @throws IOException dosya açılamazsa
     */
    private static void dosyayaYaz(File dosya, String[] satirlar) throws IOException {
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            for (int i = 0; i < satirlar.length; i++) {
                yazici.println(satirlar[i]);
            }
        }
    }

    /**
     * Dosyanın sonuna elle satır ekler (bozuk satır sınaması için). Dosya önce okunur,
     * sonra eski satırlar ve yeniler birlikte yeniden yazılır.
     *
     * @param dosya        değiştirilecek dosya
     * @param yeniSatirlar sona eklenecek satırlar
     * @throws IOException dosya açılamazsa
     */
    private static void satirlarEkle(File dosya, String[] yeniSatirlar) throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                satirlar.add(okuyucu.nextLine());
            }
        }
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            for (int i = 0; i < satirlar.size(); i++) {
                yazici.println(satirlar.get(i));
            }
            for (int i = 0; i < yeniSatirlar.length; i++) {
                yazici.println(yeniSatirlar[i]);
            }
        }
    }

    /**
     * UTF-8 dosyayı okur ve başka bir kodlamayla ya da başına bir işaret koyarak yeniden yazar.
     * Not Defteri'nde "ANSI" olarak ya da BOM ile kaydedilmiş dosyayı taklit etmek için.
     *
     * @param dosya    değiştirilecek dosya
     * @param kodlama  yeni kodlama, ör. "ISO-8859-9" (Türkçe ANSI) ya da "UTF-8"
     * @param onEk     dosyanın en başına yazılacak metin (ör. BOM); yoksa boş metin
     * @param baslikla false ise "#" ile başlayan başlık satırı yazılmaz
     * @throws IOException dosya açılamazsa
     */
    private static void dosyayiYenidenYaz(File dosya, String kodlama, String onEk, boolean baslikla)
            throws IOException {
        ArrayList<String> satirlar = new ArrayList<String>();
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                if (baslikla || !satir.startsWith("#")) {
                    satirlar.add(satir);
                }
            }
        }
        try (PrintWriter yazici = new PrintWriter(dosya, kodlama)) {
            yazici.print(onEk);
            for (int i = 0; i < satirlar.size(); i++) {
                yazici.println(satirlar.get(i));
            }
        }
    }

    /**
     * Alan dizisini ";" ile birleştirip dosya satırı yapar (elle satır hazırlamak için).
     *
     * @param alan satırın alanları
     * @return alanları ";" ile ayrılmış satır
     */
    private static String satirKur(String[] alan) {
        String satir = alan[0];
        for (int i = 1; i < alan.length; i++) {
            satir = satir + ";" + alan[i];
        }
        return satir;
    }

    /**
     * Klasörü içindekilerle birlikte siler. Klasör boş değilse delete() çalışmaz; bu yüzden
     * önce içindekiler silinir (alt klasörler için metot kendini yeniden çağırır).
     *
     * @param klasor silinecek klasör
     */
    private static void klasoruSil(File klasor) {
        File[] icindekiler = klasor.listFiles();
        if (icindekiler != null) {
            for (int i = 0; i < icindekiler.length; i++) {
                if (icindekiler[i].isDirectory()) {
                    klasoruSil(icindekiler[i]);
                }
                else {
                    icindekiler[i].delete();
                }
            }
        }
        klasor.delete();
    }

    /**
     * Verilen numaralı işlemi dener; YetkisizIslemHatasi atılırsa true döner.
     * Başka bir istisna atılırsa ya da işlem yapılırsa false döner.
     *
     * @param yonetim    kullanılan sistem (oturumu açık olan kişiyle)
     * @param islemNo    denenecek işlemin numarası (1-8)
     * @param protokolNo işlemin uygulanacağı başvuru
     * @return işlem yetki yüzünden reddedildiyse true
     */
    private static boolean yetkisizMi(AcilServisYonetimi yonetim, int islemNo, int protokolNo) {
        try {
            switch (islemNo) {
                case 1:
                    yonetim.hastaKaydet(TC_3, "Selin", "Tuna", "Öksürük", Basvuru.AYAKTAN);
                    break;
                case 2:
                    yonetim.triyajYap(protokolNo, Triyaj.SARI_2, null);
                    break;
                case 3:
                    yonetim.siradakiHastayiCagir();
                    break;
                case 4:
                    yonetim.basvuruKapat(protokolNo, Durum.TABURCU, "Tanı");
                    break;
                case 5:
                    yonetim.yatakAta(protokolNo, 1);
                    break;
                case 6:
                    yonetim.personelEkle(new KayitGorevlisi(tcNo(90), "Deniz", "Kara", "K-090",
                            "deniz", SIFRE, 3));
                    break;
                case 7:
                    yonetim.gunlukRaporYaz(new File(testKlasoru, "yetkisiz-rapor.txt"));
                    break;
                case 8:
                    yonetim.geriAl(protokolNo);
                    break;
                default:
                    return false;
            }
            return false;
        }
        catch (YetkisizIslemHatasi ex) {
            return true;
        }
        catch (AcilServisHatasi ex) {
            // Yetki dışında bir nedenle reddedildi: sınamanın beklediği bu değil.
            System.out.println("         beklenmeyen hata: " + ex.getMessage());
            return false;
        }
    }

    // ------------------------------------------------------------------ 9

    /**
     * 9. grup (T03, T13, T18): verileri kaydedip aynı klasörle YENİ bir sistem nesnesi
     * kurar ("programı kapatıp açmak") ve her şeyin aynen geri geldiğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static void kayitVeYuklemeSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "kayit");
        Basvuru[] kaydedilen = kayitSinamalari(klasor);

        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        ikinci.girisYap("elif", SIFRE);
        hastaYuklemeSinamalari(ikinci, kaydedilen[0]);
        basvuruYuklemeSinamalari(ikinci, kaydedilen);
        yatakVePersonelYuklemeSinamalari(ikinci, kaydedilen[0]);

        protokolSayaciSinamasi(klasor);
        eksikYatakSatiriSinamasi(klasor, kaydedilen[0].getProtokolNo());
    }

    /**
     * T03, T13: üç başvuru açar, farklı aşamalara getirir ve kayıtların dosyaya yazıldığını sınar.
     *
     * @param klasor kullanılacak veri klasörü
     * @return {gözlemde, sevk edilmiş, muayene bekleyen} başvurular
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static Basvuru[] kayitSinamalari(File klasor) throws AcilServisHatasi, IOException {
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("elif", SIFRE);
        denetle("Boş klasörde üç varsayılan personel oluşur", yonetim.getPersonelListesi().size() == 3);

        yonetim.girisYap("gokhan", SIFRE);
        Date dogum = new GregorianCalendar(1990, 4, 19).getTime();
        Basvuru b1 = yonetim.hastaKaydet(TC_1, "Çağrı", "Öztürk", dogum, "A Rh+", "Penisilin, İyot",
                "Göğüs ağrısı; sol kolda uyuşma", Basvuru.AYAKTAN);
        ArrayList<Hasta> dosyadakiHastalar = new HastaDeposu(klasor).yukle();
        denetle("T03 Geçerli hasta kaydı dosyaya yazılır",
                dosyadakiHastalar.size() == 1 && dosyadakiHastalar.get(0).getTcNo().equals(TC_1));
        Basvuru b2 = yonetim.hastaKaydet(TC_2, "Işıl", "Ünlü", "Baş dönmesi", Basvuru.AMBULANS);
        Basvuru b3 = yonetim.hastaKaydet(TC_3, "Gülşen", "İnce", "Bilek burkulması", Basvuru.AYAKTAN);

        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(b1.getProtokolNo(), Triyaj.KIRMIZI_2, new VitalBulgu(38.4, 118, 165, 95, 24, 92));
        yonetim.triyajYap(b2.getProtokolNo(), Triyaj.SARI_1, null);
        yonetim.triyajYap(b3.getProtokolNo(), Triyaj.YESIL, new VitalBulgu(36.6, 78, 120, 80, 16, 99));

        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        yonetim.yatakAta(b1.getProtokolNo(), 5);
        denetle("T13 Boş yatağa atama dosyaya yazılır",
                satirVarMi(new File(klasor, "yataklar.txt"), "5;" + b1.getProtokolNo()));
        yonetim.siradakiHastayiCagir();
        yonetim.basvuruKapat(b2.getProtokolNo(), Durum.SEVK, "İleri tetkik için sevk; göğüs cerrahisi");
        yonetim.personelEkle(new Hemsire(tcNo(1), "Ömer", "Çakır", "H-002", "omer", "abcd", false));

        Basvuru[] kaydedilen = {b1, b2, b3};
        return kaydedilen;
    }

    /**
     * T18: yeniden yüklenen hastaların Türkçe harfleri ve bütün alanlarıyla geri geldiğini sınar.
     *
     * @param ikinci yeniden yüklenmiş, oturumu açık sistem
     * @param b1     ilk sistemde açılmış, bütün hasta bilgileri dolu başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void hastaYuklemeSinamalari(AcilServisYonetimi ikinci, Basvuru b1) throws AcilServisHatasi {
        denetle("T18 Yeniden açınca bozuk satır yok", ikinci.getAtlananSatirSayisi() == 0);
        denetle("T18 Hasta sayısı aynı", ikinci.getHastaListesi().size() == 3);
        Hasta h1 = ikinci.hastaAra(TC_1);
        Hasta eski = b1.getHasta();
        denetle("T18 Türkçe harfli ad ve soyad korunur", h1.getAdSoyad().equals("Çağrı Öztürk"));
        denetle("T18 Doğum tarihi, kan grubu ve alerji notu korunur",
                eski.getDogumTarihi().equals(h1.getDogumTarihi()) && h1.getKanGrubu().equals("A Rh+")
                        && h1.getAlerjiNotu().equals("Penisilin, İyot"));
        denetle("T18 'Işıl Ünlü' bozulmadan okunur", ikinci.hastaAra(TC_2).getAdSoyad().equals("Işıl Ünlü"));
    }

    /**
     * T18: yeniden yüklenen başvuruların durum, triyaj, vital bulgu, doktor ve çıkış
     * bilgileriyle geri geldiğini sınar.
     *
     * @param ikinci     yeniden yüklenmiş, oturumu açık sistem
     * @param kaydedilen kayitSinamalari'nın döndürdüğü üç başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void basvuruYuklemeSinamalari(AcilServisYonetimi ikinci, Basvuru[] kaydedilen)
            throws AcilServisHatasi {
        Basvuru b1 = kaydedilen[0];
        Basvuru c1 = ikinci.basvuruBul(b1.getProtokolNo());
        denetle("T18 Şikâyet korunur (ayraç virgüle çevrilmiş)",
                c1.getSikayet().equals("Göğüs ağrısı, sol kolda uyuşma"));
        denetle("T18 Durum, triyaj ve geliş zamanı korunur",
                c1.getDurum() == Durum.GOZLEMDE && c1.getTriyajKodu() == Triyaj.KIRMIZI_2
                        && c1.getGelisZamani().equals(b1.getGelisZamani()));
        denetle("T18 Vital bulgular korunur", c1.getVitalBulgu() != null
                && c1.getVitalBulgu().dosyaMetni().equals(b1.getVitalBulgu().dosyaMetni()));
        denetle("T18 Doktor sicil numarasıyla bağlanır",
                c1.getDoktor() != null && c1.getDoktor().getSicilNo().equals("D-001"));
        denetle("T18 Başvuru aynı Hasta nesnesine bağlanır", c1.getHasta() == ikinci.hastaAra(TC_1));

        Basvuru b2 = kaydedilen[1];
        Basvuru c2 = ikinci.basvuruBul(b2.getProtokolNo());
        denetle("T18 Kapalı başvurunun sonucu, notu ve çıkış zamanı korunur",
                c2.getDurum() == Durum.SEVK && c2.getTaniNotu().equals("İleri tetkik için sevk, göğüs cerrahisi")
                        && c2.getCikisZamani() != null && c2.getCikisZamani().equals(b2.getCikisZamani())
                        && c2.getGelisSekli() == Basvuru.AMBULANS);
        Basvuru c3 = ikinci.basvuruBul(kaydedilen[2].getProtokolNo());
        denetle("T18 Muayene bekleyen başvuru korunur",
                c3.getDurum() == Durum.MUAYENE_BEKLIYOR && c3.getTriyajKodu() == Triyaj.YESIL);
    }

    /**
     * T18: yatak doluluğunun ve personelin doğru alt sınıflardan geri geldiğini sınar.
     *
     * @param ikinci yeniden yüklenmiş, "elif" oturumu açık sistem
     * @param b1     5 numaralı yatağa yatırılmış başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakVePersonelYuklemeSinamalari(AcilServisYonetimi ikinci, Basvuru b1)
            throws AcilServisHatasi {
        Yatak[] yataklar = ikinci.getYataklar();
        denetle("T18 Yatak doluluğu korunur: 5 numaralı yatakta aynı başvuru",
                yataklar[4].getBasvuru() == ikinci.basvuruBul(b1.getProtokolNo())
                        && ikinci.yatakDolulugu().getPay() == 1);

        ArrayList<Personel> personel = ikinci.getPersonelListesi();
        int doktor = 0;
        int hemsire = 0;
        int gorevli = 0;
        boolean omerTriyajYapamaz = false;
        for (int i = 0; i < personel.size(); i++) {
            Personel p = personel.get(i);
            if (p instanceof Doktor) {
                doktor++;
            }
            else if (p instanceof Hemsire) {
                hemsire++;
                // Dönüşümden önce tür instanceof ile sınandı; ClassCastException olamaz.
                if (p.getKullaniciAdi().equals("omer")) {
                    omerTriyajYapamaz = !((Hemsire) p).isTriyajYetkisi();
                }
            }
            else if (p instanceof KayitGorevlisi) {
                gorevli++;
            }
        }
        denetle("T18 Personel türleri doğru alt sınıftan oluşur (1 doktor, 2 hemşire, 1 görevli)",
                doktor == 1 && hemsire == 2 && gorevli == 1);
        denetle("T18 Yönetici yetkisi ve hemşirenin triyaj yetkisi korunur",
                ikinci.getAktifPersonel().isYonetici() && omerTriyajYapamaz);
    }

    /**
     * Dosyadan okunan en büyük protokol numarasının sayacı ilerlettiğini sınar. Sayaç
     * static olduğu için, bu JVM'de sayacın ulaşamayacağı büyük bir numara elle yazılır;
     * yeni başvuru tam onun bir fazlasını almalıdır.
     *
     * @param klasor veri klasörü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void protokolSayaciSinamasi(File klasor) throws AcilServisHatasi, IOException {
        // Hasta TC_2'nin kapanmış (taburcu) ikinci başvurusu; doktoru D-001, çıkış zamanı dolu.
        String[] elleYazilan = {"900000;" + TC_2 + ";1700000000000;Kontrol;0;3;4;D-001;0;Kontrol muayenesi;;1700000600000"};
        satirlarEkle(new File(klasor, "basvurular.txt"), elleYazilan);

        AcilServisYonetimi ucuncu = new AcilServisYonetimi(klasor);
        ucuncu.veriyiYukle();
        ucuncu.girisYap("gokhan", SIFRE);
        denetle("Elle yazılan tutarlı satır bozuk sayılmaz",
                ucuncu.getAtlananSatirSayisi() == 0 && !ucuncu.basvuruBul(900000).acikMi());
        Basvuru yeni = ucuncu.hastaKaydet(tcNo(2), "Ali", "Kaya", "Öksürük", Basvuru.AYAKTAN);
        denetle("Yüklemeden sonra yeni protokol numarası dosyadaki en büyük numaranın bir fazlası (900001)",
                yeni.getProtokolNo() == 900001);
    }

    /**
     * yataklar.txt eksik kalsa da (ör. program dosyalar yazılırken kapandı) gözlemdeki
     * başvurunun kendi kaydından yatağına konduğunu ve o yatağa ikinci hasta atanamadığını sınar.
     *
     * @param klasor           veri klasörü
     * @param gozlemdekiNo     5 numaralı yatakta yatan başvurunun protokol numarası
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void eksikYatakSatiriSinamasi(File klasor, int gozlemdekiNo)
            throws AcilServisHatasi, IOException {
        String[] yalnizcaBaslik = {new YatakDeposu(klasor).baslikSatiri()};
        dosyayaYaz(new File(klasor, "yataklar.txt"), yalnizcaBaslik);

        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("elif", SIFRE);
        Basvuru gozlemdeki = yonetim.basvuruBul(gozlemdekiNo);
        denetle("yataklar.txt eksikken gözlemdeki hasta kendi kaydındaki yatağa konur",
                yonetim.getAtlananSatirSayisi() == 0 && gozlemdeki.getDurum() == Durum.GOZLEMDE
                        && yonetim.getYataklar()[4].getBasvuru() == gozlemdeki);

        Basvuru cagrilan = yonetim.siradakiHastayiCagir();
        int doluYatak = 0;
        try {
            yonetim.yatakAta(cagrilan.getProtokolNo(), 5);
        }
        catch (YatakDoluHatasi ex) {
            doluYatak = ex.getYatakNo();
        }
        denetle("Aynı yatağa ikinci hasta atanamaz", doluYatak == 5);
    }

    // ------------------------------------------------------------------ 10

    /**
     * 10. grup (T19): eksik, bozuk, yanlış kodlanmış ve BOM'lu dosyaları sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bozukDosyaSinamalari() throws AcilServisHatasi, IOException {
        eksikDosyaSinamalari();
        bozukSatirSinamalari();
        kodlamaHatasiSinamalari();
        bozukPersonelDosyasiSinamasi();
        bomSinamasi();
    }

    /**
     * Hiç oluşturulmamış bir klasörden okumanın hata değil boş liste verdiğini sınar.
     *
     * @throws AcilServisHatasi okuma istisna atarsa (sınama kalır)
     */
    private static void eksikDosyaSinamalari() throws AcilServisHatasi {
        File olmayan = new File(testKlasoru, "olmayan-klasor");
        ArrayList<Hasta> hastalar = new HastaDeposu(olmayan).yukle();
        ArrayList<Basvuru> basvurular = new BasvuruDeposu(olmayan).yukle(hastalar, new ArrayList<Personel>());
        Yatak[] yataklar = new YatakDeposu(olmayan).yukle(AcilServisYonetimi.YATAK_SAYISI, basvurular);
        denetle("Olmayan dosyalar boş liste olarak okunur", hastalar.isEmpty() && basvurular.isEmpty());
        denetle("Yatak dosyası yoksa bütün yataklar boş oluşur",
                yataklar.length == 12 && !yataklar[0].isDolu() && yataklar[11].getYatakNo() == 12);
        denetle("Okuma klasör oluşturmaz", !olmayan.exists());
    }

    /**
     * T19: elle bozulmuş ve birbiriyle çelişen satırların atlandığını, sayıldığını, geri
     * kalanın yüklendiğini ve dosyaların üzerine yazılmadan önce yedeklendiğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bozukSatirSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "bozuk");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru saglam = yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_2, "Burak", "Demir", "Kesik yarası", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_3, "Cemile", "Kara", "Ateş", Basvuru.AYAKTAN);

        // Sağlam satırın alanları kopyalanıp bozulur.
        String satir = saglam.dosyaSatirinaCevir();
        String[] alan = satir.split(";", -1);
        String sayiDegil = "x9" + satir.substring(alan[0].length());
        String hastaYok = "777;" + tcNo(3) + satir.substring(alan[0].length() + 12);
        alan[0] = "778";
        alan[6] = String.valueOf(Durum.MUAYENE_BEKLIYOR);
        String triyajsizBekliyor = satirKur(alan);
        alan[0] = "779";
        alan[4] = String.valueOf(Basvuru.AMBULANS);
        alan[5] = String.valueOf(Triyaj.YESIL);
        String ambulansYesil = satirKur(alan);
        String[] bozukBasvurular = {"bu satır bozuk", sayiDegil, hastaYok, triyajsizBekliyor, ambulansYesil};
        satirlarEkle(new File(klasor, "basvurular.txt"), bozukBasvurular);
        String[] bozukHastalar = {"12345678901;Ali;Veli;;0 Rh+;"};
        satirlarEkle(new File(klasor, "hastalar.txt"), bozukHastalar);
        String[] bozukYataklar = {"99;1"};
        satirlarEkle(new File(klasor, "yataklar.txt"), bozukYataklar);

        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        ikinci.girisYap("elif", SIFRE);
        denetle("T19 Bozuk ve çelişen satırlar atlanır ve sayılır (5 başvuru + 1 hasta + 1 yatak)",
                ikinci.getAtlananSatirSayisi() == 7);
        denetle("T19 Bozuk satırlara rağmen sağlam kayıtlar yüklenir",
                ikinci.listele().size() == 3 && ikinci.getHastaListesi().size() == 3);
        denetle("T19 Yatak dizisi yine 12 boş yatakla kurulur",
                ikinci.getYataklar().length == 12 && ikinci.yatakDolulugu().getPay() == 0);
        File yedek = ikinci.getSonYedekKlasoru();
        denetle("T19 Bozuk satırlar silinmeden önce dosyaların yedeği alınır",
                yedek != null && satirVarMi(new File(yedek, "basvurular.txt"), "bu satır bozuk"));
    }

    /**
     * UTF-8 olmayan (Not Defteri'nde ANSI olarak kaydedilmiş) dosyanın sessizce yarım
     * okunmadığını, yüklemenin durduğunu ve dosyanın üzerine yazılmadığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void kodlamaHatasiSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "kodlama");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_2, "Burak", "Demir", "Göğüs ağrısı", Basvuru.AYAKTAN);

        // ISO-8859-9 (Türkçe ANSI) ile "ş", "ğ" gibi harfler UTF-8'de geçersiz baytlara dönüşür.
        File basvuruDosyasi = new File(klasor, "basvurular.txt");
        dosyayiYenidenYaz(basvuruDosyasi, "ISO-8859-9", "", true);
        long uzunluk = basvuruDosyasi.length();

        boolean durdu = false;
        try {
            new AcilServisYonetimi(klasor).veriyiYukle();
        }
        catch (VeriDosyasiHatasi ex) {
            durdu = ex.getDosyaAdi().equals("basvurular.txt");
        }
        denetle("UTF-8 olmayan dosya yarım okunmaz, yükleme VeriDosyasiHatasi ile durur", durdu);
        denetle("Okunamayan dosyanın üzerine yazılmaz", basvuruDosyasi.length() == uzunluk);

        boolean yedekDurdu = false;
        try {
            DosyaDeposu[] depolar = {new BasvuruDeposu(klasor)};
            new VeriYedekleyici(klasor).yedekle(depolar);
        }
        catch (VeriDosyasiHatasi ex) {
            yedekDurdu = true;
        }
        denetle("Okunamayan dosyanın yarım yedeği 'kopyalandı' sayılmaz", yedekDurdu);
    }

    /**
     * personel.txt var ama hiçbir satırı okunamıyorsa varsayılan personelin (herkesin
     * bildiği şifreyle) yeniden OLUŞTURULMADIĞINI ve hiçbir dosyanın silinmediğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bozukPersonelDosyasiSinamasi() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "bozuk-personel");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        muayeneyeHazirla(yonetim, TC_1, Triyaj.SARI_2);

        File personelDosyasi = new File(klasor, "personel.txt");
        String[] bozukPersonel = {new PersonelDeposu(klasor).baslikSatiri(), "DOKTOR;bozuk satır"};
        dosyayaYaz(personelDosyasi, bozukPersonel);
        File basvuruDosyasi = new File(klasor, "basvurular.txt");
        long uzunluk = basvuruDosyasi.length();

        boolean durdu = false;
        try {
            new AcilServisYonetimi(klasor).veriyiYukle();
        }
        catch (VeriDosyasiHatasi ex) {
            durdu = true;
        }
        denetle("Personel dosyası okunamazsa yükleme durur", durdu);
        denetle("Varsayılan personel bozuk dosyanın üzerine yazılmaz",
                satirVarMi(personelDosyasi, "DOKTOR;bozuk") && !satirVarMi(personelDosyasi, "DOKTOR;41000000140"));
        denetle("Doktoru okunamayan başvuru dosyadan silinmez", basvuruDosyasi.length() == uzunluk);
    }

    /**
     * Başında BOM işareti olan, başlıksız personel dosyasında ilk kaydın (yönetici)
     * atlanmadığını sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya hazırlanırken açılamazsa
     */
    private static void bomSinamasi() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "bom");
        new AcilServisYonetimi(klasor).veriyiYukle();
        dosyayiYenidenYaz(new File(klasor, "personel.txt"), "UTF-8", DosyaDeposu.BOM, false);

        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        boolean girdi = false;
        try {
            girdi = yonetim.girisYap("elif", SIFRE) != null;
        }
        catch (KayitBulunamadiHatasi ex) {
            girdi = false;
        }
        denetle("BOM'lu, başlıksız dosyada ilk kayıt okunur (yönetici oturum açar)",
                yonetim.getAtlananSatirSayisi() == 0 && girdi);
    }

    // ------------------------------------------------------------------ 11

    /**
     * 11. grup (T01, T02, T12): oturum açma ve her rolün yapamayacağı işlemlerin reddini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void oturumVeYetkiSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = yeniSistem("yetki");
        girisSinamalari(yonetim);
        int no = rolYetkiSinamalari(yonetim);
        muayeneSonucuYetkiSinamalari(yonetim, no);
        oturumKapatmaSinamalari(yonetim);
    }

    /**
     * T01, T02: doğru girişin kabul edildiğini, yanlış ad ya da şifrede aynı mesajın verildiğini sınar.
     *
     * @param yonetim boş sistem
     * @throws AcilServisHatasi doğru giriş reddedilirse
     */
    private static void girisSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        Personel giren = yonetim.girisYap("elif", SIFRE);
        denetle("T01 Doğru kullanıcı adı ve şifreyle oturum açılır",
                giren instanceof Doktor && yonetim.getAktifPersonel() == giren);

        String yanlisSifreMesaji = "";
        try {
            yonetim.girisYap("elif", "4321");
        }
        catch (KayitBulunamadiHatasi ex) {
            yanlisSifreMesaji = ex.getMessage();
        }
        denetle("T02 Yanlış şifre reddedilir", yanlisSifreMesaji.equals("Kullanıcı adı ya da şifre hatalı"));
        denetle("T02 Başarısız denemeden sonra açık oturum kalmaz", yonetim.getAktifPersonel() == null);

        String yanlisAdMesaji = "";
        try {
            yonetim.girisYap("olmayan", SIFRE);
        }
        catch (KayitBulunamadiHatasi ex) {
            yanlisAdMesaji = ex.getMessage();
        }
        denetle("Yanlış kullanıcı adında da aynı mesaj verilir (hangisi olduğu söylenmez)",
                yanlisAdMesaji.equals(yanlisSifreMesaji));
        denetle("Oturum yokken hasta kaydı reddedilir", yetkisizMi(yonetim, 1, 0));
    }

    /**
     * Kayıt görevlisi, hemşire ve doktorun kendi rollerine ait olmayan işlemlerinin reddedildiğini sınar.
     *
     * @param yonetim oturumu kapalı sistem
     * @return sınamalar sonunda muayenede olan başvurunun protokol numarası
     * @throws AcilServisHatasi rolün yapabileceği bir işlem reddedilirse
     */
    private static int rolYetkiSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        int no = yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Baş ağrısı", Basvuru.AYAKTAN).getProtokolNo();
        denetle("Kayıt görevlisi triyaj yapamaz", yetkisizMi(yonetim, 2, no));
        denetle("Kayıt görevlisi hasta çağıramaz", yetkisizMi(yonetim, 3, no));
        denetle("Kayıt görevlisi yatak atayamaz", yetkisizMi(yonetim, 5, no));
        denetle("Kayıt görevlisi personel ekleyemez", yetkisizMi(yonetim, 6, no));

        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(no, Triyaj.SARI_1, null);
        denetle("Hemşire hasta kaydı açamaz", yetkisizMi(yonetim, 1, no));
        denetle("Hemşire hastayı muayeneye çağıramaz", yetkisizMi(yonetim, 3, no));
        denetle("Hemşire başvuru kapatamaz", yetkisizMi(yonetim, 4, no));
        denetle("Yönetici olmayan hemşire rapor alamaz", yetkisizMi(yonetim, 7, no));

        yonetim.girisYap("elif", SIFRE);
        denetle("Doktor hasta kaydı açamaz", yetkisizMi(yonetim, 1, no));
        denetle("Doktor triyaj yapamaz", yetkisizMi(yonetim, 2, no));
        yonetim.siradakiHastayiCagir();
        return no;
    }

    /**
     * T12: kayıt görevlisinin muayene sonucu giremediğini ve doktorun değişikliğini geri alamadığını sınar.
     *
     * @param yonetim sistem
     * @param no      muayenedeki başvurunun protokol numarası
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void muayeneSonucuYetkiSinamalari(AcilServisYonetimi yonetim, int no) throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        String mesaj = "";
        try {
            yonetim.basvuruKapat(no, Durum.TABURCU, "Tanı");
        }
        catch (YetkisizIslemHatasi ex) {
            mesaj = ex.getMessage();
        }
        denetle("T12 Kayıt görevlisi muayene sonucu giremez", mesaj.equals("Kayıt görevlisi rolü muayene işlemini yapamaz"));
        denetle("Kayıt görevlisi doktorun değişikliğini geri alamaz", yetkisizMi(yonetim, 8, no));
        denetle("Reddedilen işlem başvuruyu değiştirmez", yonetim.basvuruBul(no).getDurum() == Durum.MUAYENEDE);
    }

    /**
     * Oturum kapatıldıktan sonra okuma işlemlerinin de, geçersiz değer verilse bile önce
     * oturum yüzünden reddedildiğini sınar.
     *
     * @param yonetim oturumu açık sistem
     */
    private static void oturumKapatmaSinamalari(AcilServisYonetimi yonetim) {
        yonetim.cikisYap();
        denetle("Çıkıştan sonra aktif personel yok", yonetim.getAktifPersonel() == null);
        boolean listeReddedildi = false;
        try {
            yonetim.listele();
        }
        catch (YetkisizIslemHatasi ex) {
            listeReddedildi = true;
        }
        denetle("Oturum yokken liste bile görülemez", listeReddedildi);
        boolean renkReddedildi = false;
        try {
            yonetim.renkleListele("Mor");
        }
        catch (YetkisizIslemHatasi ex) {
            renkReddedildi = true;
        }
        catch (GecersizVeriHatasi ex) {
            renkReddedildi = false;
        }
        denetle("Oturum yokken renk listesi, renk geçersiz olsa da önce yetki yüzünden reddedilir", renkReddedildi);
    }

    // ------------------------------------------------------------------ 12

    /**
     * 12. grup (T04, T05, T06, T07, T16, T17): hasta kaydı kurallarını ve iki aramayı sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void hastaKaydiVeAramaSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = yeniSistem("hasta");
        yonetim.girisYap("gokhan", SIFRE);
        kayitDogrulamaSinamalari(yonetim);
        Hasta hasta = ayniHastaSinamalari(yonetim);
        yonetim.hastaKaydet(TC_2, "Işıl", "Işık", "Baş dönmesi", Basvuru.AYAKTAN);
        yonetim.hastaKaydet(TC_3, "İsmail", "Çelik", "Sırt ağrısı", Basvuru.AYAKTAN);
        aramaSinamalari(yonetim, hasta);
    }

    /**
     * Hasta kaydını verilen değerlerle dener.
     *
     * @param yonetim kayıt görevlisi oturumu açık sistem
     * @param tcNo    denenecek T.C. numarası
     * @param ad      denenecek ad
     * @param sikayet denenecek şikâyet
     * @return GecersizVeriHatasi atıldıysa hatalı alanın adı; atılmadıysa boş metin
     * @throws AcilServisHatasi başka bir istisna atılırsa
     */
    private static String hataliAlan(AcilServisYonetimi yonetim, String tcNo, String ad, String sikayet)
            throws AcilServisHatasi {
        try {
            yonetim.hastaKaydet(tcNo, ad, "Öztürk", sikayet, Basvuru.AYAKTAN);
            return "";
        }
        catch (GecersizVeriHatasi ex) {
            return ex.getAlanAdi();
        }
    }

    /**
     * T04, T05, T06: hatalı T.C. numarasının, boş adın ve boş şikâyetin reddedildiğini sınar.
     *
     * @param yonetim kayıt görevlisi oturumu açık, boş sistem
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void kayitDogrulamaSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        denetle("T04 10 haneli T.C. numarası reddedilir",
                hataliAlan(yonetim, "1000000014", "Çağrı", "Karın ağrısı").equals("T.C. kimlik no"));
        denetle("T05 Denetim hanesi tutmayan T.C. numarası reddedilir",
                hataliAlan(yonetim, "10000000147", "Çağrı", "Karın ağrısı").equals("T.C. kimlik no"));
        denetle("T06 Boş ad reddedilir", hataliAlan(yonetim, TC_1, "", "Karın ağrısı").equals("Ad"));
        denetle("Boş şikâyet reddedilir", hataliAlan(yonetim, TC_2, "Işıl", " ").equals("Şikâyet"));
        denetle("Reddedilen kayıtlar yarım hasta bırakmaz", yonetim.getHastaListesi().isEmpty());
    }

    /**
     * T07: aynı T.C. ile ikinci başvurunun aynı hastayı kullandığını; açık başvuru varken ya
     * da ad-soyad uyuşmazken başvurunun reddedildiğini sınar.
     *
     * @param yonetim kayıt görevlisi oturumu açık sistem
     * @return TC_1 numaralı hasta
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static Hasta ayniHastaSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        Basvuru ilk = yonetim.hastaKaydet(TC_1, "Çağrı", "Öztürk", "Karın ağrısı", Basvuru.AYAKTAN);
        denetle("Açık başvurusu olan hastaya ikinci başvuru açılmaz",
                hataliAlan(yonetim, TC_1, "Çağrı", "Baş ağrısı").equals("T.C. kimlik no"));

        // İlk başvuru kapatılır, sonra aynı T.C. ile yeniden gelinir.
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(ilk.getProtokolNo(), Triyaj.YESIL, null);
        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        yonetim.basvuruKapat(ilk.getProtokolNo(), Durum.TABURCU, "Gastrit");
        yonetim.girisYap("gokhan", SIFRE);
        denetle("Kayıtlı T.C. başka bir adla gelirse reddedilir (başka birinin dosyasına yazılmaz)",
                hataliAlan(yonetim, TC_1, "Ayşe", "Kontrol").equals("Ad soyad")
                        && hataliAlan(yonetim, TC_1, "", "Kontrol").equals("Ad soyad"));
        // Ad küçük harfle yazılsa da aynı kişidir.
        Basvuru ikinci = yonetim.hastaKaydet(TC_1, "çağrı", "ÖZTÜRK", "Kontrol", Basvuru.AYAKTAN);
        denetle("T07 Aynı T.C. ile ikinci başvuru aynı hastayı kullanır",
                ikinci.getHasta() == ilk.getHasta() && yonetim.getHastaListesi().size() == 1
                        && ikinci.getProtokolNo() != ilk.getProtokolNo());
        return ilk.getHasta();
    }

    /**
     * T16, T17: T.C. ile aramayı ve ad-soyad parçasıyla, Türkçe harf kurallarına uyan aramayı sınar.
     *
     * @param yonetim Çağrı Öztürk, Işıl Işık ve İsmail Çelik kayıtlı sistem
     * @param hasta   TC_1 numaralı hasta
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void aramaSinamalari(AcilServisYonetimi yonetim, Hasta hasta) throws AcilServisHatasi {
        boolean bulunamadi = false;
        try {
            yonetim.hastaAra(tcNo(77));
        }
        catch (KayitBulunamadiHatasi ex) {
            bulunamadi = true;
        }
        denetle("T16 Kayıtlı olmayan T.C. ile arama KayitBulunamadiHatasi atar", bulunamadi);
        denetle("T.C. ile arama doğru hastayı bulur", yonetim.hastaAra(TC_1) == hasta);

        denetle("T17 Ad parçasıyla arama: 'ışıl' -> Işıl Işık", yonetim.hastaAra("ışıl", "").size() == 1);
        denetle("T17 Büyük harfle arama Türkçe kurala uyar: 'IŞIL', 'IŞI'",
                yonetim.hastaAra("IŞIL", "IŞI").size() == 1);
        ArrayList<Hasta> bulunan = yonetim.hastaAra("", "çel");
        denetle("T17 Soyad parçasıyla arama: 'çel' -> İsmail Çelik",
                bulunan.size() == 1 && bulunan.get(0).getTcNo().equals(TC_3));
        bulunan = yonetim.hastaAra("i", "");
        denetle("T17 'i' araması 'İsmail'i bulur, 'Işıl'ı bulmaz",
                bulunan.size() == 1 && bulunan.get(0).getAd().equals("İsmail"));
        denetle("Hiç eşleşme yoksa boş liste döner", yonetim.hastaAra("Zeynep", "").isEmpty());
        boolean bosArama = false;
        try {
            yonetim.hastaAra("", " ");
        }
        catch (GecersizVeriHatasi ex) {
            bosArama = true;
        }
        denetle("Ad ve soyad boşken arama reddedilir", bosArama);
    }

    // ------------------------------------------------------------------ 13

    /**
     * 13. grup (T08, T09, T10, T11): triyaj kurallarını, bekleme sırasını ve çağırmayı sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void triyajVeSiraSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = yeniSistem("sira");
        Basvuru[] b = siraHazirla(yonetim);
        bekleyenSirasiSinamalari(yonetim, b);
        triyajKuralSinamalari(yonetim, b[1].getProtokolNo());
        triyajOneriSinamalari();
        cagirmaSinamalari(yonetim, b);
    }

    /**
     * Altı başvuru açar ve karışık düzeylerle triyaj yapar. Geliş sırası: b[0] önce, b[5] en son.
     *
     * @param yonetim boş sistem
     * @return triyajı yapılmış altı başvuru; hemşirenin oturumu açık kalır
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static Basvuru[] siraHazirla(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru[] b = new Basvuru[6];
        for (int i = 0; i < b.length; i++) {
            b[i] = yonetim.hastaKaydet(tcNo(10 + i), "Hasta", "Sıra", "Şikâyet " + (i + 1), Basvuru.AYAKTAN);
        }
        int[] kodlar = {Triyaj.SARI_1, Triyaj.YESIL, Triyaj.KIRMIZI_1, Triyaj.SARI_2, Triyaj.KIRMIZI_2, Triyaj.SARI_1};
        yonetim.girisYap("isil", SIFRE);
        for (int i = 0; i < b.length; i++) {
            yonetim.triyajYap(b[i].getProtokolNo(), kodlar[i], null);
        }
        return b;
    }

    /**
     * T09, T10: beş düzeyin sırasını, aynı düzeyde geliş sırasını, renk listesini ve sayıları sınar.
     *
     * @param yonetim sistem
     * @param b       siraHazirla'nın başvuruları
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void bekleyenSirasiSinamalari(AcilServisYonetimi yonetim, Basvuru[] b) throws AcilServisHatasi {
        ArrayList<Basvuru> sira = yonetim.listele(Durum.MUAYENE_BEKLIYOR);
        boolean beklenenSira = sira.size() == 6 && sira.get(0) == b[2] && sira.get(1) == b[4]
                && sira.get(4) == b[3] && sira.get(5) == b[1];
        denetle("T09 Kırmızı, sarı ve yeşil beş düzey sırasıyla dizilir", beklenenSira);
        denetle("T10 Aynı düzeyde önce gelen önce sıralanır (Sarı 1)", sira.get(2) == b[0] && sira.get(3) == b[5]);
        denetle("Renge göre liste: 3 sarı", yonetim.renkleListele("Sarı").size() == 3);
        boolean renkHatasi = false;
        try {
            yonetim.renkleListele("Mor");
        }
        catch (GecersizVeriHatasi ex) {
            renkHatasi = true;
        }
        denetle("Tanımsız renk reddedilir", renkHatasi);
        int[] sayilar = yonetim.bekleyenSayilari();
        denetle("Düzeylere göre bekleyen sayıları: 0,1,1,2,1,1",
                sayilar[0] == 0 && sayilar[1] == 1 && sayilar[2] == 1 && sayilar[3] == 2
                        && sayilar[4] == 1 && sayilar[5] == 1);
    }

    /**
     * T08: sınır dışı ateşin ve ambulansla gelen hastaya yeşil verilmesinin reddedildiğini sınar.
     *
     * @param yonetim    hemşire oturumu açık sistem
     * @param protokolNo muayene bekleyen bir başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void triyajKuralSinamalari(AcilServisYonetimi yonetim, int protokolNo) throws AcilServisHatasi {
        boolean atesReddedildi = false;
        try {
            yonetim.triyajYap(protokolNo, Triyaj.YESIL, new VitalBulgu(45.5, 80, 120, 80, 16, 98));
        }
        catch (GecersizVeriHatasi ex) {
            atesReddedildi = ex.getAlanAdi().equals("Ateş");
        }
        denetle("T08 Sınır dışı ateş (45.5) reddedilir", atesReddedildi);

        yonetim.girisYap("gokhan", SIFRE);
        Basvuru ambulans = yonetim.hastaKaydet(tcNo(20), "Kemal", "Tunç", "Trafik kazası", Basvuru.AMBULANS);
        yonetim.girisYap("isil", SIFRE);
        boolean yesilReddedildi = false;
        try {
            yonetim.triyajYap(ambulans.getProtokolNo(), Triyaj.YESIL, null);
        }
        catch (GecersizVeriHatasi ex) {
            yesilReddedildi = true;
        }
        denetle("Ambulansla gelen hastaya yeşil verilemez",
                yesilReddedildi && ambulans.getDurum() == Durum.TRIYAJ_BEKLIYOR);
    }

    /**
     * triyajOner'in basit kurallarını sınar (öneri; kararı hemşire verir).
     *
     * @throws GecersizVeriHatasi ölçüm değerleri reddedilirse (sınama kalır)
     */
    private static void triyajOneriSinamalari() throws GecersizVeriHatasi {
        denetle("Öneri: olağan değerler -> Yeşil",
                AcilServisYonetimi.triyajOner(new VitalBulgu(36.8, 80, 120, 80, 16, 98)) == Triyaj.YESIL);
        denetle("Öneri: oksijen %80 -> Kırmızı 1",
                AcilServisYonetimi.triyajOner(new VitalBulgu(36.8, 80, 120, 80, 16, 80)) == Triyaj.KIRMIZI_1);
        denetle("Öneri: ateş 39.8 -> Sarı 1",
                AcilServisYonetimi.triyajOner(new VitalBulgu(39.8, 95, 130, 85, 18, 97)) == Triyaj.SARI_1);
        denetle("Öneri: ölçüm yoksa öneri yok", AcilServisYonetimi.triyajOner(null) == Triyaj.YAPILMADI);
    }

    /**
     * T11: doktorun en öncelikli hastayı çağırdığını, bekleyen yoksa istisna atıldığını sınar.
     *
     * @param yonetim sistem
     * @param b       siraHazirla'nın başvuruları
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void cagirmaSinamalari(AcilServisYonetimi yonetim, Basvuru[] b) throws AcilServisHatasi {
        yonetim.girisYap("elif", SIFRE);
        Basvuru cagrilan = yonetim.siradakiHastayiCagir();
        denetle("T11 Doktor sıradakini çağırır: en önce Kırmızı 1",
                cagrilan == b[2] && cagrilan.getDurum() == Durum.MUAYENEDE
                        && cagrilan.getDoktor() == yonetim.getAktifPersonel());
        denetle("T11 Sonraki çağrı Kırmızı 2'yi getirir", yonetim.siradakiHastayiCagir() == b[4]);

        AcilServisYonetimi bos = yeniSistem("sira-bos");
        bos.girisYap("elif", SIFRE);
        boolean kimseYok = false;
        try {
            bos.siradakiHastayiCagir();
        }
        catch (KayitBulunamadiHatasi ex) {
            kimseYok = true;
        }
        denetle("Bekleyen yoksa KayitBulunamadiHatasi atılır", kimseYok);
    }

    // ------------------------------------------------------------------ 14

    /**
     * 14. grup (T13, T14, T15): yatak numarası sınırlarını, atamayı, dolu yatağı ve taburcuyu sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static void yatakVeKapatmaSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "yatak");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        Basvuru b = muayeneyeHazirla(yonetim, tcNo(30), Triyaj.SARI_1);
        yatakNumarasiSinamalari(yonetim, b.getProtokolNo());
        Basvuru c = yatakAtamaSinamalari(yonetim, klasor, b);
        yatakDolulukSinamalari(yonetim, c);
        kapatmaSinamalari(yonetim, b);
    }

    /**
     * Sınır dışı yatak numaralarının dizi hatası yerine GecersizVeriHatasi ile reddedildiğini sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param no      muayenedeki başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakNumarasiSinamalari(AcilServisYonetimi yonetim, int no) throws AcilServisHatasi {
        int reddedilen = 0;
        int[] hataliNumaralar = {0, 13, -1};
        for (int i = 0; i < hataliNumaralar.length; i++) {
            try {
                yonetim.yatakAta(no, hataliNumaralar[i]);
            }
            catch (GecersizVeriHatasi ex) {
                reddedilen++;
            }
            catch (ArrayIndexOutOfBoundsException ex) {
                System.out.println("         dizi sınırı hatası dışarı sızdı");
            }
        }
        denetle("Geçersiz yatak numaraları (0, 13, -1) GecersizVeriHatasi ile reddedilir", reddedilen == 3);
        boolean bosaltmaReddedildi = false;
        try {
            yonetim.yatakBosalt(13);
        }
        catch (GecersizVeriHatasi ex) {
            bosaltmaReddedildi = true;
        }
        denetle("Sınır dışı yatak boşaltma da reddedilir", bosaltmaReddedildi);
    }

    /**
     * T13, T14: boş yatağa atamayı, dosyaya yazılmasını ve dolu yatağa atamanın reddini sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param klasor  veri klasörü
     * @param b       muayenedeki başvuru (3 numaralı yatağa yatırılır)
     * @return 1 numaralı yatağa yatırılan ikinci başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static Basvuru yatakAtamaSinamalari(AcilServisYonetimi yonetim, File klasor, Basvuru b)
            throws AcilServisHatasi, IOException {
        yonetim.yatakAta(b.getProtokolNo(), 3);
        denetle("T13 Muayenedeki hasta boş yatağa atanır, gözleme geçer",
                b.getDurum() == Durum.GOZLEMDE && b.getYatakNo() == 3
                        && yonetim.getYataklar()[2].getBasvuru() == b);
        denetle("T13 Atama dosyaya yazılır", satirVarMi(new File(klasor, "yataklar.txt"), "3;" + b.getProtokolNo()));

        Basvuru c = muayeneyeHazirla(yonetim, tcNo(31), Triyaj.SARI_2);
        int doluYatak = 0;
        try {
            yonetim.yatakAta(c.getProtokolNo(), 3);
        }
        catch (YatakDoluHatasi ex) {
            doluYatak = ex.getYatakNo();
        }
        denetle("T14 Dolu yatağa atama YatakDoluHatasi atar ve yatak numarasını taşır", doluYatak == 3);
        denetle("T14 Reddedilen hasta muayenede kalır", c.getDurum() == Durum.MUAYENEDE);
        denetle("İlk boş yatak seçilir (1)", yonetim.yatakAta(c.getProtokolNo()) == 1);
        return c;
    }

    /**
     * Bütün yataklar dolunca numarasız YatakDoluHatasi atıldığını ve yatak boşaltmayı sınar.
     *
     * @param yonetim doktor oturumu açık, iki yatağı dolu sistem
     * @param c       1 numaralı yatakta yatan başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakDolulukSinamalari(AcilServisYonetimi yonetim, Basvuru c) throws AcilServisHatasi {
        // Kalan on yatak doldurulur.
        for (int i = 0; i < 10; i++) {
            Basvuru d = muayeneyeHazirla(yonetim, tcNo(40 + i), Triyaj.SARI_2);
            yonetim.yatakAta(d.getProtokolNo());
        }
        denetle("On iki yatak doludur (%100)", yonetim.yatakDolulugu().yuzde() == 100);
        Basvuru fazla = muayeneyeHazirla(yonetim, tcNo(50), Triyaj.YESIL);
        boolean hepsiDolu = false;
        try {
            yonetim.yatakAta(fazla.getProtokolNo());
        }
        catch (YatakDoluHatasi ex) {
            hepsiDolu = ex.getYatakNo() == 0;
        }
        denetle("Boş yatak kalmayınca YatakDoluHatasi (yatak numarasız) atılır", hepsiDolu);

        Basvuru cikan = yonetim.yatakBosalt(1);
        denetle("Yatak boşaltılınca hasta muayeneye döner",
                cikan == c && c.getDurum() == Durum.MUAYENEDE && !yonetim.getYataklar()[0].isDolu());
    }

    /**
     * T15: taburcunun yatağı boşalttığını ve günlüğe kullanıcı ve yatak bilgisiyle satır düştüğünü sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param b       3 numaralı yatakta yatan başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void kapatmaSinamalari(AcilServisYonetimi yonetim, Basvuru b) throws AcilServisHatasi {
        int no = b.getProtokolNo();
        boolean taniGerekli = false;
        try {
            yonetim.basvuruKapat(no, Durum.TABURCU, "");
        }
        catch (GecersizVeriHatasi ex) {
            taniGerekli = true;
        }
        denetle("Tanı notu olmadan kapatılamaz", taniGerekli && b.acikMi());

        yonetim.basvuruKapat(no, Durum.TABURCU, "Gözlem sonrası taburcu");
        denetle("T15 Taburcu edilen hastanın yatağı boşalır",
                !b.acikMi() && b.getYatakNo() == 0 && !yonetim.getYataklar()[2].isDolu());
        ArrayList<String> gunluk = yonetim.islemGunluguOku();
        String sonSatir = "";
        // Günlük boşsa get(-1) program hatası verirdi; önce boyuta bakılır.
        if (!gunluk.isEmpty()) {
            sonSatir = gunluk.get(gunluk.size() - 1);
        }
        denetle("T15 Günlüğe taburcu satırı düşer (kullanıcı ve yatak bilgisiyle)",
                sonSatir.contains(";elif;Başvuru kapatıldı: protokol " + no)
                        && sonSatir.contains("3 numaralı yatak boşaldı"));
    }

    // ------------------------------------------------------------------ 15

    /**
     * 15. grup: geri almanın triyajı, yatağı ve taburcuyu geri getirdiğini; hastanın iki açık
     * başvurusu olacaksa reddedildiğini sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void geriAlmaSinamalari() throws AcilServisHatasi {
        File klasor = new File(testKlasoru, "geri");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", SIFRE);
        Basvuru b = yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Karın ağrısı", Basvuru.AYAKTAN);
        triyajGeriAlmaSinamalari(yonetim, b);
        yatakGeriAlmaSinamalari(yonetim, klasor, b);
        ikinciAcikBasvuruGeriAlmaSinamasi(yonetim, b);
    }

    /**
     * Triyajın arka arkaya iki kez geri alınabildiğini ve değişiklik kalmayınca istisna atıldığını sınar.
     *
     * @param yonetim sistem
     * @param b       triyaj bekleyen başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void triyajGeriAlmaSinamalari(AcilServisYonetimi yonetim, Basvuru b) throws AcilServisHatasi {
        int no = b.getProtokolNo();
        yonetim.girisYap("isil", SIFRE);
        yonetim.triyajYap(no, Triyaj.SARI_2, null);
        yonetim.triyajYap(no, Triyaj.KIRMIZI_2, new VitalBulgu(37.0, 125, 95, 60, 26, 91));
        yonetim.geriAl(no);
        denetle("Geri al, önceki triyaj düzeyini getirir", b.getTriyajKodu() == Triyaj.SARI_2 && b.getVitalBulgu() == null);
        yonetim.geriAl(no);
        denetle("İkinci geri al, triyaj öncesine döner",
                b.getTriyajKodu() == Triyaj.YAPILMADI && b.getDurum() == Durum.TRIYAJ_BEKLIYOR);
        boolean kalmadi = false;
        try {
            yonetim.geriAl(no);
        }
        catch (KayitBulunamadiHatasi ex) {
            kalmadi = true;
        }
        denetle("Geri alınacak değişiklik kalmayınca KayitBulunamadiHatasi atılır", kalmadi);
    }

    /**
     * Yatak atamasını ve taburcuyu geri almanın yatakları tutarlı bıraktığını, geri alınmış
     * halin dosyaya da yazıldığını sınar.
     *
     * @param yonetim hemşire oturumu açık sistem
     * @param klasor  veri klasörü
     * @param b       triyaj bekleyen başvuru (sonunda 7 numaralı yatakta gözlemde kalır)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yatakGeriAlmaSinamalari(AcilServisYonetimi yonetim, File klasor, Basvuru b)
            throws AcilServisHatasi {
        int no = b.getProtokolNo();
        yonetim.triyajYap(no, Triyaj.SARI_1, null);
        yonetim.girisYap("elif", SIFRE);
        yonetim.siradakiHastayiCagir();
        yonetim.yatakAta(no, 7);
        yonetim.geriAl(no);
        denetle("Yatak atamasını geri almak yatağı da boşaltır",
                b.getDurum() == Durum.MUAYENEDE && b.getYatakNo() == 0 && !yonetim.getYataklar()[6].isDolu());

        yonetim.yatakAta(no, 7);
        yonetim.basvuruKapat(no, Durum.TABURCU, "Yanlışlıkla taburcu");
        yonetim.geriAl(no);
        denetle("Taburcuyu geri almak hastayı aynı yatağa geri koyar",
                b.getDurum() == Durum.GOZLEMDE && b.getCikisZamani() == null
                        && yonetim.getYataklar()[6].getBasvuru() == b);

        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        ikinci.girisYap("elif", SIFRE);
        denetle("Geri alınmış hal dosyaya da yazılmıştır",
                ikinci.basvuruBul(no).getDurum() == Durum.GOZLEMDE && ikinci.getYataklar()[6].isDolu());
    }

    /**
     * Taburcudan sonra aynı hasta yeniden kayıt olduysa taburcunun geri alınamadığını
     * (hastanın iki açık başvurusu olmadığını) sınar.
     *
     * @param yonetim doktor oturumu açık sistem
     * @param b       7 numaralı yatakta gözlemdeki başvuru
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void ikinciAcikBasvuruGeriAlmaSinamasi(AcilServisYonetimi yonetim, Basvuru b)
            throws AcilServisHatasi {
        int no = b.getProtokolNo();
        yonetim.basvuruKapat(no, Durum.TABURCU, "Gözlem sonrası taburcu");
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TC_1, "Ayşe", "Yılmaz", "Yeniden karın ağrısı", Basvuru.AYAKTAN);
        yonetim.girisYap("elif", SIFRE);
        boolean reddedildi = false;
        try {
            yonetim.geriAl(no);
        }
        catch (GecersizVeriHatasi ex) {
            reddedildi = true;
        }
        int acikSayisi = 0;
        ArrayList<Basvuru> acik = yonetim.listele();
        for (int i = 0; i < acik.size(); i++) {
            if (acik.get(i).getHasta() == b.getHasta()) {
                acikSayisi++;
            }
        }
        denetle("Hasta yeniden kayıt olduysa taburcu geri alınamaz (tek açık başvuru kuralı)",
                reddedildi && acikSayisi == 1 && !b.acikMi() && !yonetim.getYataklar()[6].isDolu());
    }

    // ------------------------------------------------------------------ 16

    /**
     * 16. grup: personel eklemeyi, örnek veri üreticisini, günlük raporu, dosya bilgisini ve yedeği sınar.
     *
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      dosya denetlenirken açılamazsa
     */
    private static void yoneticiSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(testKlasoru, "yonetici");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("elif", SIFRE);
        personelEklemeSinamalari(yonetim);
        tcNoUreticiSinamalari();
        ornekVeriSinamalari(yonetim);

        AcilServisYonetimi ikinci = new AcilServisYonetimi(klasor);
        ikinci.veriyiYukle();
        ikinci.girisYap("elif", SIFRE);
        denetle("Örnek veri kapatıp açınca hatasız geri gelir",
                ikinci.getAtlananSatirSayisi() == 0 && ikinci.getHastaListesi().size() == 20
                        && ikinci.yatakDolulugu().equals(yonetim.yatakDolulugu()));
        raporSinamalari(ikinci, klasor);
        yedekSinamalari(ikinci, klasor);
    }

    /**
     * Yöneticinin personel eklediğini; kullanıcı adı ve sicil numarasının tek olduğunu sınar.
     *
     * @param yonetim yönetici oturumu açık sistem
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void personelEklemeSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        yonetim.personelEkle(new Hemsire(tcNo(60), "Ömer", "Çakır", "H-002", "omer", "abcd", true));
        denetle("Yönetici personel ekler", yonetim.getPersonelListesi().size() == 4);
        String alan = "";
        try {
            yonetim.personelEkle(new KayitGorevlisi(tcNo(61), "Deniz", "Kara", "K-002", "ISIL", "abcd", 2));
        }
        catch (GecersizVeriHatasi ex) {
            alan = ex.getAlanAdi();
        }
        denetle("Aynı kullanıcı adı (büyük harfle bile) ikinci kez eklenemez", alan.equals("Kullanıcı adı"));
        alan = "";
        try {
            yonetim.personelEkle(new KayitGorevlisi(tcNo(62), "Deniz", "Kara", "D-001", "deniz", "abcd", 2));
        }
        catch (GecersizVeriHatasi ex) {
            alan = ex.getAlanAdi();
        }
        denetle("Aynı sicil numarası ikinci kez eklenemez", alan.equals("Sicil no"));
        ArrayList<Personel> kopya = yonetim.getPersonelListesi();
        kopya.clear();
        denetle("Personel listesinin kopyası verilir; kopyayı silmek asıl listeyi etkilemez",
                yonetim.getPersonelListesi().size() == 4);
    }

    /** Örnek veri üreticisinin T.C. numaralarının Kisi.tcNoGecerliMi'den geçtiğini sınar. */
    private static void tcNoUreticiSinamalari() {
        OrnekVeriUretici uretici = new OrnekVeriUretici(2026);
        boolean hepsiGecerli = true;
        for (int i = 0; i < 1000; i++) {
            if (!Kisi.tcNoGecerliMi(uretici.tcNoUret())) {
                hepsiGecerli = false;
            }
        }
        denetle("Örnek veri üreticisinin 1000 T.C. numarası Kisi.tcNoGecerliMi'den geçer", hepsiGecerli);
        denetle("tcNoTamamla bilinen numarayı üretir", OrnekVeriUretici.tcNoTamamla("100000001").equals(TC_1));
        boolean sifirReddedildi = false;
        try {
            OrnekVeriUretici.tcNoTamamla("012345678");
        }
        catch (IllegalArgumentException ex) {
            sifirReddedildi = true;
        }
        denetle("tcNoTamamla 0 ile başlayan (geçersiz) numara üretmez", sifirReddedildi);
    }

    /**
     * Sisteme 20 örnek başvuru eklendiğini, farklı aşamalarda olduklarını ve yönetici
     * olmayanın ekleyemediğini sınar.
     *
     * @param yonetim yönetici doktor oturumu açık sistem (sonunda hemşire oturumu açık kalır)
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void ornekVeriSinamalari(AcilServisYonetimi yonetim) throws AcilServisHatasi {
        OrnekVeriUretici uretici = new OrnekVeriUretici(2026);
        int eklenen = uretici.sistemiDoldur(yonetim, 20);
        // Her hastanın tek başvurusu var; durum başına bir kez saymak yeterli.
        int toplam = 0;
        int farkliDurum = 0;
        for (int d = Durum.TRIYAJ_BEKLIYOR; d <= Durum.YATIS; d++) {
            int adet = yonetim.listele(d).size();
            toplam = toplam + adet;
            if (adet > 0) {
                farkliDurum++;
            }
        }
        denetle("Örnek veri: 20 başvuru eklenir", eklenen == 20 && toplam == 20
                && yonetim.getHastaListesi().size() == 20);
        denetle("Örnek veri: başvurular en az dört farklı aşamada", farkliDurum >= 4);

        yonetim.girisYap("isil", SIFRE);
        boolean yetkisiz = false;
        try {
            uretici.sistemiDoldur(yonetim, 1);
        }
        catch (YetkisizIslemHatasi ex) {
            yetkisiz = true;
        }
        denetle("Örnek veriyi yönetici olmayan ekleyemez", yetkisiz);
    }

    /**
     * Günlük rapor dosyasının yazıldığını ve dosya bilgilerinin okunduğunu sınar.
     *
     * @param ikinci yönetici oturumu açık, 4 personel ve 20 başvurusu olan sistem
     * @param klasor veri klasörü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     * @throws IOException      rapor okunurken açılamazsa
     */
    private static void raporSinamalari(AcilServisYonetimi ikinci, File klasor) throws AcilServisHatasi, IOException {
        File rapor = new File(klasor, "gunluk-rapor.txt");
        int kayitSayisi = ikinci.gunlukRaporYaz(rapor);
        int tireliSatir = 0;
        String ilkSatir;
        try (Scanner okuyucu = new Scanner(rapor, "UTF-8")) {
            ilkSatir = okuyucu.nextLine();
            while (okuyucu.hasNextLine()) {
                if (okuyucu.nextLine().startsWith("- ")) {
                    tireliSatir++;
                }
            }
        }
        denetle("Günlük rapor dosyası yazılır (4 personel + bugünkü 20 başvuru)",
                ilkSatir.startsWith("ACİL SERVİS GÜNLÜK RAPORU") && kayitSayisi == 24 && tireliSatir == 24);

        ArrayList<String> bilgiler = ikinci.dosyaBilgileri();
        boolean bilgiTamam = bilgiler.size() == 5;
        for (int i = 0; i < bilgiler.size(); i++) {
            if (!bilgiler.get(i).contains(" bayt, son değişiklik ")) {
                bilgiTamam = false;
            }
        }
        denetle("Beş veri dosyasının boyutu ve değişiklik zamanı okunur", bilgiTamam);
    }

    /**
     * Yedeğin beş dosyayı tarihli klasöre aynen kopyaladığını ve aynı saniyede alınan iki
     * yedeğin birbirinin üzerine yazmadığını sınar.
     *
     * @param ikinci yönetici oturumu açık sistem
     * @param klasor veri klasörü
     * @throws AcilServisHatasi beklenmeyen bir işlem reddedilirse
     */
    private static void yedekSinamalari(AcilServisYonetimi ikinci, File klasor) throws AcilServisHatasi {
        int kopyalanan = ikinci.yedekAl();
        File yedek = ikinci.getSonYedekKlasoru();
        File asilBasvurular = new File(klasor, "basvurular.txt");
        File yedekBasvurular = new File(yedek, "basvurular.txt");
        denetle("Yedek beş dosyayı tarihli klasöre kopyalar",
                kopyalanan == 5 && yedek.isDirectory() && yedek.getName().startsWith("yedek-"));
        denetle("Yedekteki dosya aslıyla aynı boyuttadır",
                yedekBasvurular.length() == asilBasvurular.length()
                        && new File(yedek, "hastalar.txt").length() == new File(klasor, "hastalar.txt").length());

        ikinci.yedekAl();
        File ikinciYedek = ikinci.getSonYedekKlasoru();
        denetle("Art arda alınan iki yedek ayrı klasörlere yazılır",
                !ikinciYedek.equals(yedek) && ikinciYedek.isDirectory() && yedek.isDirectory());
    }
}

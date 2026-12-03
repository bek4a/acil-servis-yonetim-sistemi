package com.acilservis.test;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : TestCalistirici.java
 * GÖREVİ : Çekirdek sınıfları arayüz olmadan, konsolda sınar. Her sınama için "GEÇTİ" ya da
 *          "KALDI" yazar, sonunda toplamı verir. Rapordaki test senaryolarının kanıtıdır.
 * KAVRAM : main metodu olan Test... sınıfı -> ders slaytlarındaki TestCircle1,
 *          TestArrayList gibi sınıflarla aynı yöntem                    Slide01 s.12, s.86
 * KAVRAM : Çok biçimlilik, dinamik bağlama, instanceof ve casting       Slide02 s.29-40
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama Slide03 s.18
 * KAVRAM : ArrayList ve Collections.sort ile Comparable sıralama        Slide01 s.81-88, Slide04 s.27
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

        System.out.println();
        System.out.println("TOPLAM: " + gecen + " geçti, " + kalan + " kaldı");
        // Komut satırından çalıştırıldığında kalan sınama varsa çıkış kodu 1 olur.
        if (kalan > 0) {
            System.exit(1);
        }
    }

    /** Verilen numaralı sınama grubunu çalıştırır ve beklenmeyen istisnaları yakalar. */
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
                default:
                    System.out.println("Tanımsız grup: " + grupNo);
            }
        }
        // Üst sınıf yakalanınca beş alt sınıfın hepsi yakalanmış olur (Slide02 s.29).
        catch (AcilServisHatasi ex) {
            denetle("Beklenmeyen istisna: " + ex.getMessage(), false);
        }
    }

    /** Tek bir sınamanın sonucunu yazar ve sayaçları günceller. */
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

    private static void kimlikNoSinamalari() {
        denetle("Geçerli numara kabul edilir", Kisi.tcNoGecerliMi(TC_1));
        denetle("10 haneli numara reddedilir", !Kisi.tcNoGecerliMi("1000000014"));
        denetle("Sıfırla başlayan numara reddedilir", !Kisi.tcNoGecerliMi("01234567890"));
        denetle("Denetim hanesi tutmayan numara reddedilir", !Kisi.tcNoGecerliMi("10000000147"));
        denetle("Harf içeren numara reddedilir", !Kisi.tcNoGecerliMi("1000000014a"));
        denetle("null değer reddedilir", !Kisi.tcNoGecerliMi(null));
    }

    // ------------------------------------------------------------------ 2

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

    // ------------------------------------------------------------------ 4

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
}

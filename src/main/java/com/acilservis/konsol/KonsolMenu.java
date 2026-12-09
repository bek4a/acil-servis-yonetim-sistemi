package com.acilservis.konsol;

import com.acilservis.arayuz.Bicim;
import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.KayitBulunamadiHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.istisna.VeriKilitliHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Islem;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.yonetim.AcilServisYonetimi;
import com.acilservis.yonetim.RaporYazici;

import java.io.Console;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;

/*
 * DOSYA  : KonsolMenu.java
 * GÖREVİ : Uygulamanın temel akışının metin menülü sürümü: oturum açma, hasta kaydı,
 *          triyaj, bekleme listesi, sıradaki hastayı çağırma, taburcu (sevk, yatış), yeniden
 *          triyaj, "muayene olmadan ayrıldı", "hatalı kayıt", süre hedefini aşan bekleyenler,
 *          nöbet devir raporu, şifre değiştirme ve çıkış. Veri klasörü başka bir programda
 *          açıksa kilidin sahibini, zamanını ve dosyasını yazar; kilit eskiyse devralmayı sorar.
 *          Bütün işleri AcilServisYonetimi yapar; bu sınıf yalnızca soru sorar, cevabı okur
 *          ve sonucu yazar.
 *          ÇALIŞTIRMA: java ... com.acilservis.Baslatici konsol [veri-klasörü]
 * KAVRAM : Scanner ile kullanıcıdan girdi alma; nextInt ve nextLine     NYP-hafta1 s.4-5
 * KAVRAM : Karar yapıları (if-else)                                     NYP-hafta1 s.11
 * KAVRAM : Döngüler -> menü do-while, sayı okuma do-while, hatalı giriş for,
 *          geliş şekli sorusu while, listeler for                       NYP-hafta1 s.12
 * KAVRAM : switch-case ile menü seçimi                                  NYP-hafta1 s.15-16
 * KAVRAM : InputMismatchException -> sayı yerine harf yazılınca yakalanır, yanlış satır
 *          atılır ve soru doğru girilene kadar yeniden sorulur          NYP_4 s.5-8
 * KAVRAM : try-catch; üst sınıf (AcilServisHatasi) yakalanınca alt sınıfları da yakalanır  Slide03 s.18-19, Slide02 s.29
 * KAVRAM : Çoklu catch, özelden genele -> VeriKilitliHatasi ve VeriDosyasiHatasi (kayıt hatası:
 *          "Kaydedilemedi, işlem yapılmadı"), AcilServisHatasi'ndan önce  NYP_4 s.4
 * KAVRAM : Bilgi taşıyan özel istisna -> kilit mesajı getKilitSahibi, getKilitZamani, isEski'den  Slide03 s.40-41
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...)                           Slide01 s.62-66
 * KAVRAM : printf ile biçimli çıktı -> bekleme listesinin sıra numarası iki haneye hizalanır
 *          (%2d tam sayı, %s metin, %n satır sonu)                       NYP-hafta1 s.20, Slide03 s.48
 * SLAYT DIŞI: Console ve Charset (main'de): Türkçe Windows konsolu harfleri kendi kod sayfasıyla
 *          (857) gönderir; Scanner o kod sayfasıyla okumazsa "Ayşe" adı "Ay?e" olarak kaydedilirdi.
 * SLAYT DIŞI: PrintStream türünden parametre ve NoSuchElementException. Sınamanın girdiyi
 *          betikten verip çıktıyı dosyadan okuyabilmesi için Scanner ve PrintStream
 *          dışarıdan verilir (main'de System.in ve System.out); betik biterse Scanner
 *          NoSuchElementException atar ve program sonsuz döngüye girmeden kapanır.
 * İLİŞKİ : AcilServisYonetimi (tek giriş noktası), Triyaj, Durum, Basvuru, Personel, Bicim (kilit zamanı);
 *          Baslatici "konsol" argümanıyla açar; TestCalistirici betikle sınar.
 * NEDEN  : Her işi yetkisi olan rol yapar: kaydı kayıt görevlisi (gokhan), triyajı ve yeniden
 *          triyajı hemşire (isil), çağırma ve taburcuyu doktor (elif); "ayrıldı" kaydını üçü de,
 *          "hatalı kayıt"ı kayıt görevlisi ya da yönetici girer. Rol değiştirmek için menüde 1 seçilir.
 * NEDEN  : İsteğe bağlı bir not boş bırakılamaz, çünkü metinOku boş satırları atlar; boş not için
 *          "-" yazılır (bkz. muayeneOlmadanAyrildi).
 * NEDEN  : Bütün metinler nextLine ile satır olarak okunur (ad "Ayşe Nur" gibi iki sözcük
 *          olabilir). nextInt satır sonunu okumaz; ardından gelen nextLine boş satır
 *          döndürür. metinOku bu yüzden boş satırları atlar.
 */
public class KonsolMenu {

    /** Oturum açmada izin verilen deneme sayısı. */
    public static final int EN_FAZLA_DENEME = 3;

    /** Menüdeki en büyük seçenek numarası. */
    public static final int SON_SECENEK = 12;

    /** İsteğe bağlı notu boş bırakmak için yazılan işaret. */
    public static final String BOS_NOT = "-";

    private Scanner girdi;
    private PrintStream cikti;
    private AcilServisYonetimi yonetim;

    /**
     * Uygulamanın varsayılan "veri" klasörüyle çalışan menü.
     *
     * @param girdi kullanıcının yazdıklarını okuyan Scanner (main'de System.in)
     * @param cikti yazıların gönderileceği yer (main'de System.out)
     */
    public KonsolMenu(Scanner girdi, PrintStream cikti) {
        this(girdi, cikti, new File(AcilServisYonetimi.VARSAYILAN_KLASOR));
    }

    /**
     * Verilen veri klasörüyle çalışan menü (sınama geçici klasör verir).
     *
     * @param girdi       kullanıcının yazdıklarını okuyan Scanner
     * @param cikti       yazıların gönderileceği yer
     * @param veriKlasoru veri dosyalarının klasörü
     */
    public KonsolMenu(Scanner girdi, PrintStream cikti, File veriKlasoru) {
        this.girdi = girdi;
        this.cikti = cikti;
        this.yonetim = new AcilServisYonetimi(veriKlasoru);
    }

    /**
     * Menüyü çalıştırır; 0 seçilene ya da girdi bitene kadar döner.
     * AKIŞ:
     *   1) veriyiAc veri klasörünü kilitler ve dosyaları okur (ilk açılışta varsayılan personeli
     *      yazar); klasör başka bir programda açıksa kilidin sahibi, zamanı ve dosyası yazılır,
     *      kilit eskiyse devralma sorulur; açılamazsa menü açılmaz,
     *   2) oturum açılır; üç hatalı denemede program kapanır,
     *   3) menü döngüsü çalışır (bkz. menuDongusu),
     *   4) nasıl biterse bitsin (0, girdi sonu, hatalı giriş) finally içinde
     *      AcilServisYonetimi.kapat oturumu kapatır ve veri kilidini bırakır.
     */
    public void calistir() {
        cikti.println("=== Acil Servis Yönetim Sistemi (konsol) ===");
        try {
            if (!veriyiAc()) {
                return;
            }
            if (!oturumAc()) {
                cikti.println(EN_FAZLA_DENEME + " kez hatalı giriş yapıldı; program kapanıyor.");
                return;
            }
            menuDongusu();
        }
        catch (NoSuchElementException ex) {
            // Girdi bitti (ör. sınamadaki betik sona erdi ya da Ctrl+D'ye basıldı).
            cikti.println();
            cikti.println("Girdi sona erdi; program kapanıyor.");
        }
        finally {
            // finally: return ile çıkılsa da çalışır (Slide03 s.24); kilit klasörde kalmaz.
            yonetim.kapat();
        }
    }

    /**
     * Veri klasörünü yazmak için açar.
     * AKIŞ:
     *   1) AcilServisYonetimi.veriyiYukle çağrılır,
     *   2) VeriKilitliHatasi gelirse kilidin sahibi, son yenileme zamanı ve kilit dosyasının yolu
     *      yazılır; kilit eskiyse "e" ile devralınabilir (veriyiYukle(true)), değilse program kapanır,
     *   3) öbür okuma hatalarında mesaj yazılır, program kapanır.
     *
     * @return veri açıldıysa true
     * @throws NoSuchElementException girdi biterse (calistir yakalar)
     */
    private boolean veriyiAc() {
        try {
            yonetim.veriyiYukle();
            return true;
        }
        catch (VeriKilitliHatasi ex) {
            cikti.println("Veri klasörü başka bir programda açık; bu program kayıt yapmadan kapanacak.");
            cikti.println("  Kilidi tutan : " + ex.getKilitSahibi());
            cikti.println("  Son yenileme : " + Bicim.tarihSaatMetni(ex.getKilitZamani()));
            cikti.println("  Kilit dosyası: " + yonetim.getKilitDosyasi().getAbsolutePath());
            if (!ex.isEski()) {
                cikti.println("Öbür programı kapatıp yeniden deneyin.");
                return false;
            }
            return eskiKilidiDevral();
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Veriler okunamadı: " + ex.getMessage());
            return false;
        }
    }

    /**
     * Eski kilidi devralmayı sorar; "e" yazılırsa AcilServisYonetimi.veriyiYukle(true) çağrılır.
     *
     * @return kilit devralınıp veri açıldıysa true
     */
    private boolean eskiKilidiDevral() {
        cikti.println("Kilit uzun süredir yenilenmemiş; öbür program kapanmadan sonlanmış olabilir.");
        String cevap = metinOku("Öbür programın kapalı olduğundan eminseniz devralmak için e, çıkmak için h yazın: ");
        if (!cevap.equalsIgnoreCase("e")) {
            cikti.println("Kilit devralınmadı; program kapanıyor.");
            return false;
        }
        try {
            yonetim.veriyiYukle(true);
            cikti.println("Eski kilit devralındı.");
            return true;
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Kilit devralınamadı: " + ex.getMessage());
            return false;
        }
    }

    /**
     * do-while: menü yazılır, seçim okunur, switch seçime göre metodu çağırır; 0 seçilince biter.
     *
     * @throws NoSuchElementException girdi biterse (calistir yakalar)
     */
    private void menuDongusu() {
        int secim;
        do {
            menuyuYaz();
            secim = sayiOku("Seçiminiz: ");
            switch (secim) {
                case 1:
                    oturumAc();
                    break;
                case 2:
                    hastaKaydi();
                    break;
                case 3:
                    triyaj();
                    break;
                case 4:
                    beklemeListesi();
                    break;
                case 5:
                    siradakiniCagir();
                    break;
                case 6:
                    basvuruKapat();
                    break;
                case 0:
                    cikti.println("Çıkış yapılıyor. İyi çalışmalar.");
                    break;
                default:
                    ekSecenek(secim);
            }
        } while (secim != 0);
    }

    /**
     * Menünün 7-12. seçeneklerini çalıştırır (menuDongusu'ndaki switch kısa kalsın diye ayrıdır).
     *
     * @param secim kullanıcının seçtiği numara
     */
    private void ekSecenek(int secim) {
        switch (secim) {
            case 7:
                yenidenTriyaj();
                break;
            case 8:
                muayeneOlmadanAyrildi();
                break;
            case 9:
                hataliKayit();
                break;
            case 10:
                hedefiAsanlar();
                break;
            case 11:
                nobetDevirRaporu();
                break;
            case 12:
                sifreDegistir();
                break;
            default:
                cikti.println("Menüde " + secim + " yok; 0 ile " + SON_SECENEK + " arasında bir sayı girin.");
        }
    }

    /** Menüyü ve oturum açmış kişiyi yazar. */
    private void menuyuYaz() {
        cikti.println();
        Personel aktif = yonetim.getAktifPersonel();
        if (aktif == null) {
            cikti.println("Oturum: açık değil (işlem yapmak için 1'i seçin)");
        }
        else {
            cikti.println("Oturum: " + aktif.getAdSoyad() + " (" + aktif.rolAdi() + ")");
        }
        cikti.println("1 - Oturum aç / kullanıcı değiştir");
        cikti.println("2 - Hasta kaydı (kayıt görevlisi)");
        cikti.println("3 - Triyaj (hemşire)");
        cikti.println("4 - Bekleme listesi");
        cikti.println("5 - Sıradaki hastayı çağır (doktor)");
        cikti.println("6 - Taburcu, sevk ya da yatış (doktor)");
        cikti.println("7 - Yeniden triyaj (hemşire)");
        cikti.println("8 - Muayene olmadan ayrıldı");
        cikti.println("9 - Hatalı kayıt olarak kapat (kayıt görevlisi, yönetici)");
        cikti.println("10 - Süre hedefini aşan bekleyenler");
        cikti.println("11 - Nöbet devir raporu");
        cikti.println("12 - Şifre değiştir");
        cikti.println("0 - Çıkış");
    }

    /**
     * Kullanıcı adı ve şifre sorar; en fazla üç kez dener.
     *
     * @return oturum açıldıysa true, üç deneme de başarısızsa false
     */
    private boolean oturumAc() {
        for (int deneme = 1; deneme <= EN_FAZLA_DENEME; deneme++) {
            String kullaniciAdi = metinOku("Kullanıcı adı: ");
            String sifre = metinOku("Şifre: ");
            try {
                Personel personel = yonetim.girisYap(kullaniciAdi, sifre);
                cikti.println("Hoş geldiniz, " + personel.getAdSoyad() + " (" + personel.rolAdi() + ").");
                return true;
            }
            catch (KayitBulunamadiHatasi ex) {
                cikti.println(ex.getMessage() + " (deneme " + deneme + "/" + EN_FAZLA_DENEME + ")");
            }
        }
        cikti.println("Oturum açılamadı.");
        return false;
    }

    /**
     * Yeni hastanın bilgilerini sorar ve başvuru açar.
     * AKIŞ: T.C. no, ad, soyad, şikâyet satır olarak okunur; geliş şekli 1 ya da 2 olana kadar
     *       sorulur; AcilServisYonetimi.hastaKaydet yetkiyi ve bilgileri denetleyip başvuruyu
     *       açar ve dosyaya yazar. Kural dışı bir değer varsa mesajında alanın adı yazar.
     */
    private void hastaKaydi() {
        cikti.println("--- Hasta kaydı ---");
        if (!yetkiVarMi(Islem.HASTA_KAYDI, "kayıt görevlisi")) {
            return;
        }
        String tcNo = metinOku("T.C. kimlik no: ");
        String ad = metinOku("Ad: ");
        String soyad = metinOku("Soyad: ");
        String sikayet = metinOku("Şikâyet: ");
        int secim = sayiOku("Geliş şekli (1 = ayaktan, 2 = 112 ambulans): ");
        while (secim != 1 && secim != 2) {
            cikti.println("Geliş şekli 1 ya da 2 olmalı.");
            secim = sayiOku("Geliş şekli (1 = ayaktan, 2 = 112 ambulans): ");
        }
        int gelisSekli = Basvuru.AYAKTAN;
        if (secim == 2) {
            gelisSekli = Basvuru.AMBULANS;
        }
        try {
            Basvuru basvuru = yonetim.hastaKaydet(tcNo, ad, soyad, sikayet, gelisSekli);
            cikti.println("Başvuru açıldı: protokol " + basvuru.getProtokolNo() + ". Sıradaki adım: triyaj (3).");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Triyaj bekleyenleri listeler; seçilen başvuruya düzey verir.
     * AKIŞ: listele(TRIYAJ_BEKLIYOR) for ile yazılır; protokol no ve düzey (1-5) okunur;
     *       AcilServisYonetimi.triyajYap düzeyi denetler (ambulansla gelene yeşil verilmez)
     *       ve hastayı muayene sırasına sokar. Konsolda ölçüm girilmez, düzeyi hemşire seçer.
     */
    private void triyaj() {
        cikti.println("--- Triyaj ---");
        if (!yetkiVarMi(Islem.TRIYAJ, "hemşire")) {
            return;
        }
        try {
            ArrayList<Basvuru> bekleyenler = yonetim.listele(Durum.TRIYAJ_BEKLIYOR);
            if (bekleyenler.isEmpty()) {
                cikti.println("Triyaj bekleyen hasta yok. Yeni hasta kaydı için 2'yi seçin.");
                return;
            }
            for (int i = 0; i < bekleyenler.size(); i++) {
                Basvuru basvuru = bekleyenler.get(i);
                cikti.println("  Protokol " + basvuru.getProtokolNo() + " | " + basvuru.getHasta().getAdSoyad()
                        + " | " + basvuru.getSikayet() + " | " + gelisSekliMetni(basvuru));
            }
            int protokolNo = sayiOku("Protokol no: ");
            for (int kod = Triyaj.KIRMIZI_1; kod <= Triyaj.YESIL; kod++) {
                cikti.println("  " + kod + " = " + Triyaj.adiniVer(kod));
            }
            int kod = sayiOku("Triyaj düzeyi (1-5): ");
            yonetim.triyajYap(protokolNo, kod, null);
            cikti.println("Triyaj kaydedildi: protokol " + protokolNo + ", " + Triyaj.adiniVer(kod) + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Kapanmamış başvuruları bekleme sırasıyla yazar (önce triyaj bekleyenler, sonra
     * düzeye ve geliş zamanına göre muayene sırası).
     */
    private void beklemeListesi() {
        cikti.println("--- Bekleme listesi ---");
        try {
            ArrayList<Basvuru> liste = yonetim.listele();
            if (liste.isEmpty()) {
                cikti.println("Açık başvuru yok. Yeni hasta kaydı için 2'yi seçin.");
                return;
            }
            for (int i = 0; i < liste.size(); i++) {
                Basvuru basvuru = liste.get(i);
                // printf: %2d sıra numarasını iki haneye sağa yaslar (1-9 ile 10 ve sonrası alt alta
                // hizalı durur), %s metni, %d sayıyı, %n satır sonunu yazar (NYP-hafta1 s.20).
                cikti.printf("%2d. Protokol %d | %s | %s | %s | %d dk%n", i + 1, basvuru.getProtokolNo(),
                        basvuru.getHasta().getAdSoyad(), Triyaj.adiniVer(basvuru.getTriyajKodu()),
                        Durum.adiniVer(basvuru.getDurum()), basvuru.beklemeDakikasi());
            }
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Muayene sırasındaki ilk hastayı oturum açmış doktorun muayenesine alır.
     * AKIŞ: AcilServisYonetimi.siradakiHastayiCagir yetkiyi denetler, sıradaki en öncelikli
     *       başvuruyu "muayenede" yapar ve dosyaya yazar; sırada kimse yoksa mesaj yazılır.
     */
    private void siradakiniCagir() {
        cikti.println("--- Sıradaki hasta ---");
        try {
            Basvuru basvuru = yonetim.siradakiHastayiCagir();
            cikti.println("Muayeneye alındı: protokol " + basvuru.getProtokolNo() + ", "
                    + basvuru.getHasta().getAdSoyad() + " (" + Triyaj.adiniVer(basvuru.getTriyajKodu()) + ").");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Muayenedeki ya da gözlemdeki bir başvuruyu kapatır (taburcu, sevk ya da yatış).
     * AKIŞ: muayenede ve gözlemde olanlar yazılır; protokol no ve çıkış şekli okunur, switch
     *       çıkış şeklini Durum koduna çevirir; tanı notu okunur; AcilServisYonetimi.basvuruKapat
     *       başvuruyu kapatır, hasta yataktaysa yatağı boşaltır ve dosyaya yazar.
     */
    private void basvuruKapat() {
        cikti.println("--- Taburcu, sevk ya da yatış ---");
        if (!yetkiVarMi(Islem.MUAYENE, "doktor")) {
            return;
        }
        try {
            ArrayList<Basvuru> muayenede = yonetim.listele(Durum.MUAYENEDE);
            ArrayList<Basvuru> gozlemde = yonetim.listele(Durum.GOZLEMDE);
            if (muayenede.isEmpty() && gozlemde.isEmpty()) {
                cikti.println("Muayenede ya da gözlemde hasta yok. Önce 5 ile sıradaki hastayı çağırın.");
                return;
            }
            for (int i = 0; i < muayenede.size(); i++) {
                cikti.println("  Protokol " + muayenede.get(i).getProtokolNo() + " | "
                        + muayenede.get(i).getHasta().getAdSoyad() + " | Muayenede");
            }
            for (int i = 0; i < gozlemde.size(); i++) {
                cikti.println("  Protokol " + gozlemde.get(i).getProtokolNo() + " | "
                        + gozlemde.get(i).getHasta().getAdSoyad() + " | Gözlemde, yatak " + gozlemde.get(i).getYatakNo());
            }
            int protokolNo = sayiOku("Protokol no: ");
            int cikisDurumu = cikisDurumuOku();
            if (cikisDurumu < 0) {
                cikti.println("Çıkış şekli 1, 2 ya da 3 olmalı; işlem yapılmadı.");
                return;
            }
            String taniNotu = metinOku("Tanı ve sonuç notu: ");
            yonetim.basvuruKapat(protokolNo, cikisDurumu, taniNotu);
            cikti.println("Başvuru kapatıldı: protokol " + protokolNo + ", " + Durum.adiniVer(cikisDurumu) + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Muayene bekleyen bir hastanın triyaj düzeyini gerekçeyle değiştirir.
     * AKIŞ: listele(MUAYENE_BEKLIYOR) yazılır; protokol no, yeni düzey ve değişiklik nedeni okunur;
     *       AcilServisYonetimi.yenidenTriyajYap yetkiyi (triyaj), durumu ve nedenin uzunluğunu
     *       (en az GEREKCE_EN_AZ_UZUNLUK karakter) denetler, eski triyajı geçmişe yazar.
     */
    private void yenidenTriyaj() {
        cikti.println("--- Yeniden triyaj ---");
        if (!yetkiVarMi(Islem.TRIYAJ, "hemşire")) {
            return;
        }
        try {
            if (!basvurulariYaz(yonetim.listele(Durum.MUAYENE_BEKLIYOR),
                    "Muayene bekleyen hasta yok; yeniden triyaj yalnızca muayene bekleyen hastada yapılır.")) {
                return;
            }
            int protokolNo = sayiOku("Protokol no: ");
            for (int kod = Triyaj.KIRMIZI_1; kod <= Triyaj.YESIL; kod++) {
                cikti.println("  " + kod + " = " + Triyaj.adiniVer(kod));
            }
            int kod = sayiOku("Yeni triyaj düzeyi (1-5): ");
            String neden = metinOku("Değişiklik nedeni (en az " + AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK + " karakter): ");
            yonetim.yenidenTriyajYap(protokolNo, kod, null, neden);
            cikti.println("Yeniden triyaj kaydedildi: protokol " + protokolNo + ", " + Triyaj.adiniVer(kod) + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Triyaj ya da muayene bekleyen hastanın muayene olmadan ayrıldığını kaydeder.
     * AKIŞ: bekleyenler yazılır; protokol no ve isteğe bağlı not ("-" = not yok) okunur;
     *       AcilServisYonetimi.muayeneOlmadanAyrildi başvuruyu "Muayene olmadan ayrıldı" diye kapatır.
     */
    private void muayeneOlmadanAyrildi() {
        cikti.println("--- Muayene olmadan ayrıldı ---");
        try {
            ArrayList<Basvuru> bekleyenler = yonetim.listele(Durum.TRIYAJ_BEKLIYOR);
            bekleyenler.addAll(yonetim.listele(Durum.MUAYENE_BEKLIYOR));
            if (!basvurulariYaz(bekleyenler, "Bekleyen hasta yok.")) {
                return;
            }
            int protokolNo = sayiOku("Protokol no: ");
            String not = metinOku("Not (yoksa " + BOS_NOT + " yazın): ");
            if (not.equals(BOS_NOT)) {
                not = "";
            }
            yonetim.muayeneOlmadanAyrildi(protokolNo, not);
            cikti.println("Kaydedildi: protokol " + protokolNo + " muayene olmadan ayrıldı.");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Yanlışlıkla açılmış başvuruyu silmeden "Hatalı kayıt" olarak kapatır.
     * AKIŞ: açık başvurular yazılır; protokol no ve neden okunur; AcilServisYonetimi.hataliKayitKapat
     *       yetkiyi ve nedenin uzunluğunu denetler, başvuruyu kapatır (hatalı kayıtlar istatistikte
     *       gelişlere sayılmaz).
     */
    private void hataliKayit() {
        cikti.println("--- Hatalı kayıt olarak kapat ---");
        if (!yetkiVarMi(Islem.HATALI_KAYIT, "kayıt görevlisi ya da yönetici")) {
            return;
        }
        try {
            if (!basvurulariYaz(yonetim.listele(), "Açık başvuru yok.")) {
                return;
            }
            int protokolNo = sayiOku("Protokol no: ");
            String neden = metinOku("Neden (en az " + AcilServisYonetimi.GEREKCE_EN_AZ_UZUNLUK + " karakter): ");
            yonetim.hataliKayitKapat(protokolNo, neden);
            cikti.println("Başvuru hatalı kayıt olarak kapatıldı: protokol " + protokolNo + ".");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Tebliğ Ek-4 süre hedefi şu an aşılmış bekleyenleri yazar (Kırmızı 1 ve 2; süre gelişten ölçülür,
     * bu proje yorumudur).
     */
    private void hedefiAsanlar() {
        cikti.println("--- Süre hedefini aşan bekleyenler ---");
        try {
            ArrayList<Basvuru> liste = yonetim.hedefiAsanBekleyenler();
            if (liste.isEmpty()) {
                cikti.println("Süre hedefi aşılmış bekleyen yok.");
                return;
            }
            for (int i = 0; i < liste.size(); i++) {
                Basvuru basvuru = liste.get(i);
                cikti.println("SÜRE HEDEFİ AŞILDI: protokol " + basvuru.getProtokolNo() + " | "
                        + basvuru.getHasta().getAdSoyad() + " | " + Triyaj.adiniVer(basvuru.getTriyajKodu())
                        + " | hedef: " + Triyaj.hedefMetni(basvuru.getTriyajKodu()) + " | " + basvuru.beklemeDakikasi()
                        + " dk bekliyor");
            }
            cikti.println("Süre gelişten ölçülür (proje yorumu).");
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Nöbet devir raporunu düz metin olarak raporlar klasörüne yazar ve dosyanın yolunu söyler.
     * AKIŞ: AcilServisYonetimi.nobetDevirRaporuYaz(RaporYazici.METIN) varsayılan nöbet süresiyle
     *       (8 saat, proje varsayımı) raporu yazar; her rol yazabilir.
     */
    private void nobetDevirRaporu() {
        cikti.println("--- Nöbet devir raporu ---");
        try {
            File dosya = yonetim.nobetDevirRaporuYaz(RaporYazici.METIN);
            cikti.println("Rapor yazıldı: " + dosya.getAbsolutePath());
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Oturum açmış kişinin şifresini değiştirir.
     * AKIŞ: eski şifre, yeni şifre ve tekrarı okunur; tekrar tutmazsa işlem yapılmaz;
     *       AcilServisYonetimi.sifreDegistir eski şifreyi denetler ve yenisinin özetini kaydeder.
     */
    private void sifreDegistir() {
        cikti.println("--- Şifre değiştir ---");
        String eski = metinOku("Eski şifre: ");
        String yeni = metinOku("Yeni şifre: ");
        String tekrar = metinOku("Yeni şifre (tekrar): ");
        if (!yeni.equals(tekrar)) {
            cikti.println("Yeni şifre (tekrar), yeni şifreyle aynı değil; şifre değişmedi.");
            return;
        }
        try {
            yonetim.sifreDegistir(eski, yeni);
            cikti.println("Şifre değiştirildi.");
        }
        catch (VeriDosyasiHatasi ex) {
            kayitHatasiYaz(ex);
        }
        catch (AcilServisHatasi ex) {
            cikti.println("Hata: " + ex.getMessage());
        }
    }

    /**
     * Çıkış şeklini sorar; switch seçimi Durum koduna çevirir.
     *
     * @return Durum.TABURCU, Durum.SEVK ya da Durum.YATIS; seçim 1-3 dışındaysa -1
     */
    private int cikisDurumuOku() {
        int secim = sayiOku("Çıkış şekli (1 = taburcu, 2 = sevk, 3 = servise yatış): ");
        switch (secim) {
            case 1:
                return Durum.TABURCU;
            case 2:
                return Durum.SEVK;
            case 3:
                return Durum.YATIS;
            default:
                return -1;
        }
    }

    /**
     * Oturumdaki kişinin bu işlemi yapıp yapamayacağına, sorular sorulmadan ÖNCE bakar. Böylece
     * ör. hemşire "Hasta kaydı"nı seçince beş soruyu boşuna cevaplamaz. Asıl yetki denetimini
     * yine çekirdek yapar (AcilServisYonetimi); bu metot yalnızca kullanıcıyı erken uyarır.
     * yapabilirMi soyut bir metottur; hangi rolün gövdesinin çalışacağına nesnenin gerçek sınıfı
     * karar verir (dinamik bağlama, Slide02 s.30-33).
     *
     * @param islem    Islem sınıfındaki işlem kodu
     * @param kimYapar işlemi yapabilen rolün adı (mesajda görünür)
     * @return oturum açık ve rol bu işlemi yapabiliyorsa true
     */
    private boolean yetkiVarMi(int islem, String kimYapar) {
        Personel aktif = yonetim.getAktifPersonel();
        if (aktif == null) {
            cikti.println("Önce oturum açın (1).");
            return false;
        }
        if (!aktif.yapabilirMi(islem)) {
            cikti.println("Bu işlemi " + kimYapar + " yapar; siz " + aktif.rolAdi()
                    + " olarak oturum açtınız. Kullanıcı değiştirmek için 1'i seçin.");
            return false;
        }
        return true;
    }

    /**
     * Kayıt hatasını (VeriDosyasiHatasi) arayüzdeki ekranlarla aynı cümleyle yazar. Çekirdek böyle
     * bir hatada işlemi bellekte ve diskte geri sarmıştır; kullanıcıya işlemin YAPILMADIĞI söylenir.
     *
     * @param ex çekirdeğin attığı istisna (mesajı hangi dosyanın yazılamadığını söyler)
     */
    private void kayitHatasiYaz(VeriDosyasiHatasi ex) {
        cikti.println("Kaydedilemedi, işlem yapılmadı (" + ex.getMessage() + ").");
    }

    /**
     * Başvuruları protokol, hasta, düzey ve durumla birer satır yazar.
     *
     * @param liste       yazılacak başvurular
     * @param bosMesaji   liste boşsa yazılacak cümle
     * @return liste boş değilse true
     */
    private boolean basvurulariYaz(ArrayList<Basvuru> liste, String bosMesaji) {
        if (liste.isEmpty()) {
            cikti.println(bosMesaji);
            return false;
        }
        for (int i = 0; i < liste.size(); i++) {
            Basvuru basvuru = liste.get(i);
            cikti.println("  Protokol " + basvuru.getProtokolNo() + " | " + basvuru.getHasta().getAdSoyad() + " | "
                    + Triyaj.adiniVer(basvuru.getTriyajKodu()) + " | " + Durum.adiniVer(basvuru.getDurum()));
        }
        return true;
    }

    /**
     * Soruyu yazar ve bir tam sayı okur. Sayı yerine başka bir şey yazılırsa nextInt
     * InputMismatchException atar; yanlış satır nextLine ile atılır ve soru yeniden sorulur.
     * (Sayı biçimi hatalarını yakalayıp soruyu yineleme, NYP_4 s.5-8: doğru girilene kadar okur.)
     * AKIŞ:
     *   1) soru yazılır, nextInt bir tam sayı okur,
     *   2) satırın geri kalanı nextLine ile okunur; boş değilse (ör. "2 30000001004") soru
     *      yeniden sorulur, böylece fazladan yazı sorulmadan bir sonraki soruya cevap olmaz,
     *   3) sayı yazılmadıysa ya da int sınırını aşıyorsa (InputMismatchException) yanlış satır
     *      atılır ve soru yeniden sorulur.
     *
     * @param soru ekrana yazılacak soru
     * @return okunan sayı
     * @throws NoSuchElementException girdi bittiyse (calistir yakalar)
     */
    private int sayiOku(String soru) {
        int sayi = 0;
        boolean devamEt = true;
        do {
            cikti.print(soru);
            try {
                sayi = girdi.nextInt();
                // nextInt satır sonunu okumaz; satırın kalanı burada okunur. Girdi sayıdan hemen
                // sonra bittiyse (satır sonu yoksa) okunacak satır yoktur.
                String kalan = "";
                if (girdi.hasNextLine()) {
                    kalan = girdi.nextLine().trim();
                }
                if (kalan.isEmpty()) {
                    devamEt = false;
                }
                else {
                    cikti.println("Satırda sayıdan sonra fazladan yazı var (\"" + kalan
                            + "\"); lütfen yalnızca bir tam sayı girin.");
                }
            }
            catch (InputMismatchException ex) {
                // Yanlış yazılan kısım hâlâ girdide durur; atılmazsa nextInt onu yeniden okur
                // ve döngü hiç bitmez. int sınırını aşan sayı da (ör. 99999999999) buraya düşer.
                String yanlis = girdi.nextLine().trim();
                cikti.println("\"" + yanlis + "\" geçerli bir tam sayı değil; lütfen bir tam sayı girin.");
            }
        } while (devamEt);
        return sayi;
    }

    /**
     * Soruyu yazar ve bir satır okur. Boş satırlar atlanır (bkz. dosya başındaki NEDEN).
     *
     * @param soru ekrana yazılacak soru
     * @return baştaki ve sondaki boşlukları atılmış satır
     * @throws NoSuchElementException girdi bittiyse (calistir yakalar)
     */
    private String metinOku(String soru) {
        cikti.print(soru);
        String satir = girdi.nextLine();
        while (satir.trim().isEmpty()) {
            satir = girdi.nextLine();
        }
        return satir.trim();
    }

    /**
     * @param basvuru geliş şekli yazılacak başvuru
     * @return "ayaktan" ya da "112 ambulans"
     */
    private static String gelisSekliMetni(Basvuru basvuru) {
        if (basvuru.getGelisSekli() == Basvuru.AMBULANS) {
            return "112 ambulans";
        }
        return "ayaktan";
    }

    /**
     * Konsol menüsünü klavye ve ekranla çalıştırır.
     *
     * @param args isteğe bağlı: ilk argüman veri klasörü (verilmezse "veri")
     */
    public static void main(String[] args) {
        // Konsol penceresinden çalışılıyorsa girdi, konsolun kendi kod sayfasıyla okunur (Türkçe
        // Windows'ta 857). Girdi bir dosyadan ya da betikten geliyorsa (System.console() null)
        // Java'nın varsayılanı kullanılır. Console.charset() Java 17'de vardır.
        Charset kodlama = Charset.defaultCharset();
        Console konsol = System.console();
        if (konsol != null) {
            kodlama = konsol.charset();
        }
        Scanner girdi = new Scanner(System.in, kodlama.name());
        KonsolMenu menu;
        if (args.length > 0) {
            menu = new KonsolMenu(girdi, System.out, new File(args[0]));
        }
        else {
            menu = new KonsolMenu(girdi, System.out);
        }
        menu.calistir();
    }
}

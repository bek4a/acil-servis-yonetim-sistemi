package com.acilservis.veri;

import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Kaydedilebilir;
import com.acilservis.model.Personel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Scanner;

/*
 * DOSYA  : IslemGunlugu.java
 * GÖREVİ : Yapılan her işlemi islem-gunlugu.txt dosyasının sonuna bir satır olarak ekler.
 *          Satır: zaman;kullanıcı;mesaj
 *          Böylece "kim, ne zaman, ne yaptı" sorusu sonradan cevaplanabilir.
 * KAVRAM : Aşırı yükleme -> yaz(mesaj) ve yaz(mesaj, kim) aynı adda, farklı parametreli
 *                                                                           Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Kalıtım -> dosya yolu, klasör hazırlama ve okuma DosyaDeposu'ndan gelir  Slide02 s.3
 * KAVRAM : Çok biçimli catch -> IOException yakalanınca alt sınıfları da yakalanır
 *          (FileNotFoundException, UnsupportedEncodingException)            Slide03 s.7-10, s.18-19
 * KAVRAM : GregorianCalendar ile tarihin parçalarını alma                  Slide04 s.12-16
 * İLİŞKİ : DosyaDeposu (üst sınıf); AcilServisYonetimi her başarılı işlemden sonra yaz() çağırır
 *          (nesneyi yonetim.VeriDosyalari kurar). Yedekten geri yüklemede günlük değiştirilmez.
 * NEDEN  : Günlüğe yazılamaması asıl işlemi durdurmamalı (hasta kaydı açıldıysa açılmıştır).
 *          Bu yüzden yaz() istisna atmaz; sorun olursa konsola yazar ve false döndürür.
 * NEDEN  : Tarayıcıdaki sürümde (CheerpJ, /files/ klasörü) dosya EKLEME kipinde açılınca
 *          yazılan satır dosyanın sonuna değil BAŞINA gider ve eski satırların üzerine yazar;
 *          günlük bozulur. Her seferinde bütün günlüğü okuyup yeniden yazmak her yerde
 *          doğru çalışır ama masaüstünde gereksiz yavaştır; ortamın adına bakmak ise
 *          kırılgandır. Seçilen yol: günlük ilk kez yazılırken küçük bir deneme dosyasına "1"
 *          yazılır, ekleme kipinde "2" eklenir ve geri okunur. "1, 2" okunursa ekleme kipine
 *          güvenilir (masaüstü: hızlı yol); okunmazsa günlük her satırda okunup yeniden
 *          yazılır (yavaş ama doğru yol). Birkaç bin satırlık günlük birkaç yüz KB'dır;
 *          yeniden yazmak her işlemde zaten yeniden yazılan veri dosyalarıyla aynı ölçüdedir.
 *          Yeniden yazma tek dosyalık iki aşamalı kayıttır (DosyaDeposu.satirlariYaz): onay
 *          dosyası yazmaz, veri dosyalarının "kayit.onay" dosyasına dokunmaz.
 */
public class IslemGunlugu extends DosyaDeposu {

    /** Oturum açmış kimse yokken yazılan satırlarda kullanıcı yerine yazılan ad. */
    public static final String SISTEM_KULLANICISI = "sistem";

    /** Ekleme kipinin denenmesinde kullanılan geçici dosyanın adı. */
    public static final String DENEME_DOSYASI_ADI = "ekleme-denemesi.tmp";

    /** Ekleme kipi henüz denenmedi. */
    private static final int BILINMIYOR = 0;
    /** Ekleme kipi satırı sona ekliyor (masaüstü). */
    private static final int GUVENILIR = 1;
    /** Ekleme kipi satırı sona eklemiyor (tarayıcı); günlük yeniden yazılarak güncellenir. */
    private static final int GUVENILMEZ = 2;

    /** Ekleme kipinin bu ortamdaki durumu; ilk yazmada bir kez denenir. */
    private int eklemeDurumu = BILINMIYOR;

    /**
     * @param veriKlasoru veri dosyalarının bulunduğu klasör
     */
    public IslemGunlugu(File veriKlasoru) {
        super(veriKlasoru);
    }

    /** @return bu deponun dosya adı: "islem-gunlugu.txt" */
    @Override
    public String dosyaAdi() {
        return "islem-gunlugu.txt";
    }

    /** @return alanların sırasını anlatan, "#" ile başlayan başlık satırı */
    @Override
    public String baslikSatiri() {
        return "# zaman;kullanici;mesaj";
    }

    /**
     * Kullanıcısı olmayan (sistemin kendi yaptığı) bir işlemi günlüğe yazar.
     * İşi iki parametreli metoda devreder; yazma kodu tek yerde kalır.
     *
     * @param mesaj yapılan işlemin açıklaması
     * @return satır yazıldıysa true
     */
    public boolean yaz(String mesaj) {
        return yaz(mesaj, null);
    }

    /**
     * Bir işlemi, onu yapan personelle birlikte günlüğün sonuna ekler.
     * AKIŞ:
     *   1) satır hazırlanır (zaman, kullanıcı adı, temizlenmiş mesaj),
     *   2) klasör yoksa oluşturulur,
     *   3) ekleme kipine güveniliyorsa satır dosyanın sonuna eklenir; güvenilmiyorsa bütün
     *      satırlar okunur, yenisi sona konur ve dosya yeniden yazılır (bkz. NEDEN),
     *   4) herhangi bir adımda sorun çıkarsa istisna dışarı atılmaz.
     *
     * @param mesaj yapılan işlemin açıklaması
     * @param kim   işlemi yapan personel; null ise "sistem" yazılır
     * @return satır yazıldıysa true, yazılamadıysa false
     */
    public boolean yaz(String mesaj, Personel kim) {
        String kullanici = SISTEM_KULLANICISI;
        if (kim != null) {
            kullanici = kim.getKullaniciAdi();
        }
        String satir = zamanMetni(new Date()) + Kaydedilebilir.AYRAC + kullanici
                + Kaydedilebilir.AYRAC + Kaydedilebilir.temizle(mesaj);
        try {
            klasoruHazirla();
            if (eklemeGuvenilirMi()) {
                return sonaEkle(satir);
            }
            ArrayList<String> satirlar = satirlariOku();
            satirlar.add(satir);
            satirlariYaz(satirlar);
            return true;
        }
        catch (IOException ex) {
            System.out.println("İşlem günlüğüne yazılamadı: " + ex.getMessage());
            return false;
        }
        catch (VeriDosyasiHatasi ex) {
            System.out.println("İşlem günlüğüne yazılamadı: " + ex.getMessage());
            return false;
        }
    }

    /**
     * Satırı dosyanın sonuna ekleme kipinde yazar; dosya yeni oluşuyorsa önce başlık yazılır.
     *
     * @param satir eklenecek satır
     * @return yazma hatası olmadıysa true
     * @throws IOException dosya açılamazsa
     */
    private boolean sonaEkle(String satir) throws IOException {
        File dosya = getDosya();
        boolean yeniDosya = !dosya.exists();
        // SLAYT DIŞI: FileOutputStream(dosya, true) ve OutputStreamWriter. Slayttaki
        // PrintWriter(dosya) dosyayı her açışta siler; sona EKLEMEK için bu yol gerekir.
        try (PrintWriter yazici = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(dosya, true), "UTF-8"))) {
            if (yeniDosya) {
                yazici.println(baslikSatiri());
            }
            yazici.println(satir);
            // SLAYT DIŞI: checkError(); PrintWriter yazma hatasını yalnızca böyle bildirir.
            return !yazici.checkError();
        }
    }

    /**
     * Ekleme kipinin bu ortamda satırı gerçekten sona ekleyip eklemediğini söyler. İlk
     * çağrıda deneme yapılır (bkz. NEDEN), sonuç saklanır. protected: sınama, bir alt sınıfta
     * bu metodu override ederek yavaş yolu masaüstünde de çalıştırabilir.
     *
     * @return ekleme kipine güvenilebiliyorsa true
     */
    protected boolean eklemeGuvenilirMi() {
        if (eklemeDurumu == BILINMIYOR) {
            if (eklemeyiDene()) {
                eklemeDurumu = GUVENILIR;
            }
            else {
                eklemeDurumu = GUVENILMEZ;
                System.out.println("İşlem günlüğü: ekleme kipi satırı sona eklemiyor; günlük yeniden "
                        + "yazılarak güncellenecek");
            }
        }
        return eklemeDurumu == GUVENILIR;
    }

    /**
     * Deneme dosyasına "1" yazar, ekleme kipinde "2" ekler ve geri okur; dosyayı sonra siler.
     *
     * @return dosyada sırasıyla "1" ve "2" satırları varsa true
     */
    private boolean eklemeyiDene() {
        File deneme = new File(getVeriKlasoru(), DENEME_DOSYASI_ADI);
        try {
            try (PrintWriter yazici = new PrintWriter(deneme, "UTF-8")) {
                yazici.println("1");
            }
            // SLAYT DIŞI: ekleme kipi (bkz. sonaEkle); burada yalnızca bu ortamda güvenilir olup
            // olmadığını denemek için kullanılır.
            try (PrintWriter yazici = new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(deneme, true), "UTF-8"))) {
                yazici.println("2");
            }
            ArrayList<String> okunan = new ArrayList<String>();
            try (Scanner okuyucu = new Scanner(deneme, "UTF-8")) {
                while (okuyucu.hasNextLine()) {
                    okunan.add(okuyucu.nextLine());
                }
            }
            return okunan.size() == 2 && okunan.get(0).equals("1") && okunan.get(1).equals("2");
        }
        catch (IOException ex) {
            // UnsupportedEncodingException ve FileNotFoundException, IOException'ın alt sınıflarıdır.
            return false;
        }
        finally {
            // finally: deneme başarılı da olsa başarısız da olsa dosya silinir (Slide03 s.24).
            deneme.delete();
        }
    }

    /**
     * Günlükteki bütün satırları okur (yönetici ekranında göstermek için).
     *
     * @return "zaman;kullanıcı;mesaj" biçiminde satırlar; dosya yoksa boş liste
     * @throws VeriDosyasiHatasi dosya var ama okunamıyorsa
     */
    public ArrayList<String> kayitlariOku() throws VeriDosyasiHatasi {
        return satirlariOku();
    }

    /**
     * Tarihi "gg.aa.yyyy ss:dd:sn" biçiminde metne çevirir. Günlükte, raporda ve dosya
     * bilgilerinde aynı biçim kullanılsın diye static ve public yazıldı.
     *
     * @param zaman çevrilecek tarih
     * @return ör. "08.12.2026 14:05:09"
     */
    public static String zamanMetni(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        // Calendar.MONTH 0'dan başlar (0 = Ocak); bu yüzden 1 eklenir.
        return ikiHane(takvim.get(Calendar.DAY_OF_MONTH)) + "." + ikiHane(takvim.get(Calendar.MONTH) + 1)
                + "." + takvim.get(Calendar.YEAR) + " " + ikiHane(takvim.get(Calendar.HOUR_OF_DAY))
                + ":" + ikiHane(takvim.get(Calendar.MINUTE)) + ":" + ikiHane(takvim.get(Calendar.SECOND));
    }

    /**
     * Tek haneli sayının başına sıfır koyar: 5 -> "05", 12 -> "12".
     *
     * @param sayi 0 ya da pozitif sayı
     * @return en az iki haneli metin
     */
    public static String ikiHane(int sayi) {
        if (sayi < 10) {
            return "0" + sayi;
        }
        return String.valueOf(sayi);
    }
}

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
 * İLİŞKİ : DosyaDeposu (üst sınıf); AcilServisYonetimi her başarılı işlemden sonra yaz() çağırır.
 * NEDEN  : Günlüğe yazılamaması asıl işlemi durdurmamalı (hasta kaydı açıldıysa açılmıştır).
 *          Bu yüzden yaz() istisna atmaz; sorun olursa konsola yazar ve false döndürür.
 */
public class IslemGunlugu extends DosyaDeposu {

    /** Oturum açmış kimse yokken yazılan satırlarda kullanıcı yerine yazılan ad. */
    public static final String SISTEM_KULLANICISI = "sistem";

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
     * Bir işlemi, onu yapan personelle birlikte dosyanın sonuna ekler.
     * AKIŞ:
     *   1) satır hazırlanır (zaman, kullanıcı adı, temizlenmiş mesaj),
     *   2) klasör yoksa oluşturulur,
     *   3) dosya EKLEME kipinde açılır; dosya yeni oluşuyorsa önce başlık yazılır,
     *   4) satır yazılır. Herhangi bir adımda sorun çıkarsa istisna dışarı atılmaz.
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
        File dosya = getDosya();
        try {
            klasoruHazirla();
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

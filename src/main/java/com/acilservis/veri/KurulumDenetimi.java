package com.acilservis.veri;

import com.acilservis.istisna.VeriDosyasiHatasi;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.Scanner;

/*
 * DOSYA  : KurulumDenetimi.java
 * GÖREVİ : "Bu bilgisayarda veri klasörüne dosya yazılıp okunabiliyor mu?" sorusunu sınar: veri
 *          klasörü yoksa oluşturur, içine Türkçe harfli bir deneme dosyası yazar, geri okur,
 *          karşılaştırır ve deneme dosyasını siler. Veri dosyalarına dokunmaz.
 * KAVRAM : File sınıfı (exists, mkdirs, length, delete), PrintWriter ile yazma, Scanner ile
 *          okuma                                                         Slide03 s.43-46, s.48, s.50
 * KAVRAM : try-with-resources -> dosya, iş bitince kendiliğinden kapanır  Slide03 s.49
 * KAVRAM : Çoklu catch ve Java'nın istisnası yerine kendi özel istisnamızı atma  Slide03 s.16-19
 * KAVRAM : finally -> denetim başarısız olsa da deneme dosyası silinir   Slide03 s.24
 * İLİŞKİ : AcilServisYonetimi.kurulumDenetimiYap çağırır; "Sistem bilgisi" ekranının
 *          (arayuz.KurulumDenetleyici) "Denetimi çalıştır" düğmesi sonucu gösterir.
 * NEDEN  : Dosya işi denetleyicide değil burada yapılır: MVC'de dosyaya dokunan model ve veri
 *          katmanıdır, denetleyici yalnızca sonucu gösterir (NYP_JavaFx s.8). Deneme dosyası iş
 *          bitince silinir; veri klasöründe belgelenmemiş bir dosya kalmaz.
 */
public class KurulumDenetimi {

    /** Deneme dosyasının adı. */
    public static final String DOSYA_ADI = "kurulum-denetimi.txt";

    /** Deneme dosyasına yazılan satır; Türkçe harflerin bozulmadan saklandığını sınar. */
    public static final String DENEME_SATIRI = "Türkçe harf denemesi: ğ ü ş ı ö ç Ğ Ü Ş İ Ö Ç";

    /** Denetlenen veri klasörü. */
    private File veriKlasoru;

    /**
     * @param veriKlasoru denetlenecek veri klasörü (henüz olmayabilir)
     */
    public KurulumDenetimi(File veriKlasoru) {
        this.veriKlasoru = veriKlasoru;
    }

    /**
     * Denetimi çalıştırır.
     * AKIŞ:
     *   1) veri klasörü yoksa oluşturulur; oluşturulamazsa denetim orada biter,
     *   2) deneme dosyası yazılır ve geri okunur,
     *   3) okunan satır yazılanla karşılaştırılır,
     *   4) finally: sonuç ne olursa olsun deneme dosyası silinir.
     *
     * @return deneme dosyasının boyutu (bayt); denetim başarılıysa döner
     * @throws VeriDosyasiHatasi klasör oluşturulamazsa, dosya yazılamaz ya da okunamazsa, ya da
     *                           okunan satır yazılandan farklıysa (mesaj nedenini ve tam yolu söyler)
     */
    public long calistir() throws VeriDosyasiHatasi {
        if (!veriKlasoru.exists() && !veriKlasoru.mkdirs()) {
            throw new VeriDosyasiHatasi(veriKlasoru.getAbsolutePath(), "veri klasörü oluşturulamadı", null);
        }
        File dosya = new File(veriKlasoru, DOSYA_ADI);
        try {
            yaz(dosya);
            long boyut = dosya.length();
            String okunan = oku(dosya);
            if (!DENEME_SATIRI.equals(okunan)) {
                throw new VeriDosyasiHatasi(dosya.getAbsolutePath(),
                        "dosya okundu ama içerik farklı; karakter kodlamasında sorun olabilir", null);
            }
            return boyut;
        }
        // FileNotFoundException ile UnsupportedEncodingException birbirinden bağımsız iki türdür;
        // her biri ayrı bir catch ile yakalanır (Slide03 s.18-19).
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(dosya.getAbsolutePath(), "dosya yazılamadı ya da okunamadı", ex);
        }
        catch (UnsupportedEncodingException ex) {
            throw new VeriDosyasiHatasi(dosya.getAbsolutePath(), "UTF-8 kodlaması desteklenmiyor", ex);
        }
        finally {
            // delete(): dosya yoksa (hiç yazılamadıysa) false döner; silinecek bir şey de yoktur.
            dosya.delete();
        }
    }

    /**
     * Deneme satırını dosyaya yazar. try-with-resources sayesinde yazma bitince dosya kapanır.
     *
     * @param dosya yazılacak dosya
     * @throws FileNotFoundException        dosya açılamazsa
     * @throws UnsupportedEncodingException UTF-8 desteklenmiyorsa
     */
    private static void yaz(File dosya) throws FileNotFoundException, UnsupportedEncodingException {
        try (PrintWriter yazici = new PrintWriter(dosya, "UTF-8")) {
            yazici.println(DENEME_SATIRI);
        }
    }

    /**
     * Dosyanın ilk satırını okur.
     *
     * @param dosya okunacak dosya
     * @return ilk satır; dosya boşsa boş metin
     * @throws FileNotFoundException dosya bulunamazsa
     */
    private static String oku(File dosya) throws FileNotFoundException {
        try (Scanner okuyucu = new Scanner(dosya, "UTF-8")) {
            if (okuyucu.hasNextLine()) {
                return okuyucu.nextLine();
            }
            return "";
        }
    }
}

package com.acilservis.yonetim;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Raporlanabilir;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;

/*
 * DOSYA  : RaporYazici.java
 * GÖREVİ : Bir Rapor nesnesini dosyaya yazan sınıfların ortak üst sınıfıdır. Yazmanın SIRASI
 *          burada, tek bir metotta (yaz) sabittir; her adımın NASIL yazılacağı (düz metin, CSV,
 *          HTML) alt sınıflara bırakılmış soyut metotlardır.
 * KAVRAM : Soyut sınıf -> somut akış (yaz) ile soyut adımlar bir arada    Slide04 s.4-10, NYP_4 s.10
 * KAVRAM : final metot -> alt sınıf akışın sırasını değiştiremez, yalnızca adımları doldurur
 *                                                                        Slide02 s.55-56
 * KAVRAM : protected -> adım metotlarını alt sınıflar yazar, bu sınıf çağırır; erişim kuralı
 *          aynı paketteki (yonetim) sınıflara da izin verir, başka paket kullanamaz  Slide02 s.49-53
 * KAVRAM : Dinamik bağlama -> yaz() içinde çağrılan satirYaz, nesne hangi alt sınıftansa onun
 *          gövdesidir                                                     Slide02 s.30-33
 * KAVRAM : Arayüz türünden parametre -> her satır Raporlanabilir olarak gelir   Slide04 s.17-22
 * KAVRAM : PrintWriter, try-with-resources                              Slide03 s.48-49
 * İLİŞKİ : Alt sınıflar: MetinRaporYazici (.txt), CsvRaporYazici (.csv), HtmlRaporYazici (.html).
 *          Rapor ve RaporBolumu (yazılan içerik); AcilServisYonetimi (olustur ile seçer, yaz'ı çağırır).
 * NEDEN  : Üç biçimde de adımlar aynıdır: dosyayı aç, başlığı yaz, her bölümde her satırı yaz,
 *          özeti yaz, kapanışı yaz, dosyayı kapat. Bu sıra bir kez yazıldı; yeni bir biçim için
 *          yalnızca yeni bir alt sınıf yazılır.
 *
 * AKIŞ (yaz):
 *   1) hedef dosya UTF-8 olarak açılır,
 *   2) dosyaBasi: biçimin dosya başında istediği işaret (CSV'de BOM),
 *   3) baslikYaz: rapor başlığı, açıklama, zaman, hazırlayan,
 *   4) her bölüm için bolumBasiYaz; bölümdeki her Raporlanabilir için satirYaz; bölüm boşsa
 *      bosBolumYaz; sonra bolumSonuYaz,
 *   5) ozetBasiYaz, her özet sayı için ozetSatiriYaz, ozetSonuYaz,
 *   6) sonYaz: raporun kapanışı,
 *   7) try bloğundan çıkınca dosya kapanır; yazma hatası varsa VeriDosyasiHatasi atılır.
 */
public abstract class RaporYazici {

    /** Düz metin raporu (.txt). */
    public static final int METIN = 1;
    /** Excel'in açabildiği, noktalı virgülle ayrılmış değerler (.csv). */
    public static final int CSV = 2;
    /** Yazdırılabilir, tek dosyalık web sayfası (.html). */
    public static final int HTML = 3;

    /**
     * Biçim koduna göre doğru alt sınıfın nesnesini verir. Dönüş türünün üst sınıf
     * (RaporYazici) olması çok biçimliliktir: çağıran kod hangi alt sınıfın geldiğini
     * bilmeden yaz() çağırır (Slide02 s.29).
     *
     * @param bicim METIN, CSV ya da HTML
     * @return o biçimin yazıcısı
     * @throws GecersizVeriHatasi biçim bu üçünden biri değilse
     */
    public static RaporYazici olustur(int bicim) throws GecersizVeriHatasi {
        switch (bicim) {
            case METIN:
                return new MetinRaporYazici();
            case CSV:
                return new CsvRaporYazici();
            case HTML:
                return new HtmlRaporYazici();
            default:
                throw new GecersizVeriHatasi("Rapor biçimi", String.valueOf(bicim), "metin, CSV ya da HTML olmalı");
        }
    }

    /**
     * Raporu verilen dosyaya yazar (bkz. dosya başındaki AKIŞ). final: alt sınıf bu sırayı
     * değiştiremez.
     *
     * @param rapor yazılacak rapor
     * @param hedef yazılacak dosya (varsa üzerine yazılır)
     * @return yazılan Raporlanabilir satır sayısı
     * @throws VeriDosyasiHatasi dosya açılamaz ya da yazılamazsa
     */
    public final int yaz(Rapor rapor, File hedef) throws VeriDosyasiHatasi {
        int yazilan = 0;
        // SLAYT DIŞI: kodlama parametreli yapıcı (bkz. DosyaDeposu.yeniDosyayaYaz).
        try (PrintWriter yazici = new PrintWriter(hedef, "UTF-8")) {
            dosyaBasi(yazici);
            baslikYaz(yazici, rapor);
            ArrayList<RaporBolumu> bolumler = rapor.getBolumler();
            for (int i = 0; i < bolumler.size(); i++) {
                yazilan += bolumuYaz(yazici, bolumler.get(i));
            }
            ozetBasiYaz(yazici);
            for (int i = 0; i < rapor.getOzetSayisi(); i++) {
                ozetSatiriYaz(yazici, rapor.getOzetEtiketi(i), rapor.getOzetDegeri(i));
            }
            ozetSonuYaz(yazici);
            sonYaz(yazici, rapor);
            // SLAYT DIŞI: checkError(); PrintWriter yazma hatasını yalnızca böyle bildirir.
            if (yazici.checkError()) {
                throw new VeriDosyasiHatasi(hedef.getName(), "rapor yazılırken hata oluştu", null);
            }
        }
        catch (FileNotFoundException ex) {
            throw new VeriDosyasiHatasi(hedef.getName(), "rapor dosyası açılamadı", ex);
        }
        catch (UnsupportedEncodingException ex) {
            throw new VeriDosyasiHatasi(hedef.getName(), "UTF-8 kodlaması desteklenmiyor", ex);
        }
        return yazilan;
    }

    /**
     * AKIŞ'ın 4. adımı: bir bölümü başlığı, satırları ve kapanışıyla yazar.
     *
     * @param yazici açık dosya
     * @param bolum  yazılacak bölüm
     * @return yazılan satır sayısı
     */
    private int bolumuYaz(PrintWriter yazici, RaporBolumu bolum) {
        bolumBasiYaz(yazici, bolum);
        ArrayList<Raporlanabilir> satirlar = bolum.getSatirlar();
        for (int i = 0; i < satirlar.size(); i++) {
            // Dinamik bağlama: satirYaz alt sınıfınki; satırın raporAlanlari ise satır nesnesinin
            // kendi sınıfınınki (Basvuru, Personel ya da RaporSatiri).
            satirYaz(yazici, bolum, satirlar.get(i));
        }
        if (satirlar.isEmpty()) {
            bosBolumYaz(yazici, bolum);
        }
        bolumSonuYaz(yazici, bolum);
        return satirlar.size();
    }

    /** @return dosya uzantısı, noktasız (ör. "txt"); raporların dosya adında kullanılır */
    public abstract String dosyaUzantisi();

    /**
     * Dosyanın en başına biçimin istediği işareti yazar. Çoğu biçimde bir şey yazılmaz; bu
     * yüzden soyut değil, gövdesi boştur ve gereken alt sınıf (CSV) override eder.
     *
     * @param yazici açık dosya
     */
    protected void dosyaBasi(PrintWriter yazici) {
    }

    /**
     * Rapor başlığını, açıklamayı, zamanı ve hazırlayanı yazar.
     *
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    protected abstract void baslikYaz(PrintWriter yazici, Rapor rapor);

    /**
     * Bölüm başlığını (ve tablo biçimlerinde sütun başlıklarını) yazar.
     *
     * @param yazici açık dosya
     * @param bolum  yazılan bölüm
     */
    protected abstract void bolumBasiYaz(PrintWriter yazici, RaporBolumu bolum);

    /**
     * Tek bir Raporlanabilir'in satırını yazar.
     *
     * @param yazici açık dosya
     * @param bolum  satırın bölümü
     * @param kayit  yazılacak satır
     */
    protected abstract void satirYaz(PrintWriter yazici, RaporBolumu bolum, Raporlanabilir kayit);

    /**
     * Bölümde hiç satır yoksa bunu söyleyen satırı yazar.
     *
     * @param yazici açık dosya
     * @param bolum  boş bölüm
     */
    protected abstract void bosBolumYaz(PrintWriter yazici, RaporBolumu bolum);

    /**
     * Bölümü kapatır (ör. HTML'de tabloyu). Gövdesi boştur; gereken alt sınıf override eder.
     *
     * @param yazici açık dosya
     * @param bolum  kapanan bölüm
     */
    protected void bolumSonuYaz(PrintWriter yazici, RaporBolumu bolum) {
    }

    /**
     * Özet bölümünün başlığını yazar.
     *
     * @param yazici açık dosya
     */
    protected abstract void ozetBasiYaz(PrintWriter yazici);

    /**
     * Tek bir özet sayıyı yazar.
     *
     * @param yazici açık dosya
     * @param etiket ne olduğu
     * @param deger  değeri
     */
    protected abstract void ozetSatiriYaz(PrintWriter yazici, String etiket, String deger);

    /**
     * Özet bölümünü kapatır. Gövdesi boştur; gereken alt sınıf override eder.
     *
     * @param yazici açık dosya
     */
    protected void ozetSonuYaz(PrintWriter yazici) {
    }

    /**
     * Raporun kapanış satırlarını yazar.
     *
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    protected abstract void sonYaz(PrintWriter yazici, Rapor rapor);
}

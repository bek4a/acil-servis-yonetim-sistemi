package com.acilservis.yonetim;

import com.acilservis.model.Raporlanabilir;
import com.acilservis.veri.DosyaDeposu;
import com.acilservis.veri.IslemGunlugu;

import java.io.PrintWriter;

/*
 * DOSYA  : CsvRaporYazici.java
 * GÖREVİ : Raporu Excel'in doğrudan açabildiği CSV dosyasına yazar. Her satırın ilk sütunu
 *          bölüm adıdır, sonra kaydın raporAlanlari sütunları gelir; her bölümün başında
 *          sütun başlıkları satırı vardır. Özet sayılar "Özet" satırları olarak sondadır.
 * KAVRAM : Kalıtım ve soyut metotları override etme                      Slide02 s.21-23, Slide04 s.4-10
 * KAVRAM : Karar yapıları ve döngüler -> tırnaklama kuralı, alanları birleştirme   NYP-hafta1 s.11-12
 * İLİŞKİ : RaporYazici (üst sınıf); DosyaDeposu.BOM (dosya başı işareti).
 * NEDEN  : Ayraç noktalı virgüldür: Türkçe Windows'ta ondalık ayracı virgül olduğu için Excel
 *          liste ayracı olarak ";" bekler; virgülle ayrılmış dosya tek sütunda açılırdı.
 * NEDEN  : SLAYT DIŞI: UTF-8 BOM (görünmez U+FEFF işareti) dosyanın en başına yazılır. Excel BOM'suz CSV
 *          dosyasını Windows'un eski Türkçe kodlamasıyla okur ve "ş, ğ, ı, İ" harflerini bozuk
 *          gösterir; BOM'u görünce dosyanın UTF-8 olduğunu anlar. (Veri dosyalarına BOM
 *          yazılmaz; okurken varsa silinir, bkz. DosyaDeposu.satirlariOku.)
 * KURAL  : Tırnaklama (RFC 4180): alanda ayraç, çift tırnak ya da satır sonu varsa alan çift
 *          tırnak içine alınır, içindeki her çift tırnak iki kez yazılır. "=", "+", "-", "@",
 *          sekme ya da satır başı (CR) ile başlayan alanın başına tek tırnak konur: Excel onu
 *          formül sanıp çalıştırmasın (hastanın şikâyet metni bile olsa). Yalnızca "-" olan
 *          alan formül olamaz, dokunulmaz; eksi sayılar da tek tırnaklı yazılır (rapor dosyasıdır,
 *          hesap için değil).
 */
public class CsvRaporYazici extends RaporYazici {

    /** Sütun ayracı (bkz. dosya başındaki NEDEN). */
    public static final String AYRAC = ";";

    /** @return "csv" */
    @Override
    public String dosyaUzantisi() {
        return "csv";
    }

    /**
     * Excel'in dosyayı UTF-8 olarak tanıması için BOM yazar.
     *
     * @param yazici açık dosya
     */
    @Override
    protected void dosyaBasi(PrintWriter yazici) {
        // print: BOM'dan sonra satır sonu gelmemeli, ilk satır BOM'un hemen ardından başlar.
        yazici.print(DosyaDeposu.BOM);
    }

    /**
     * Başlık, zaman, hazırlayan ve açıklama ayrı satırlarda, ikişer sütun.
     *
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    @Override
    protected void baslikYaz(PrintWriter yazici, Rapor rapor) {
        String[] baslik = {"Rapor", rapor.getBaslik()};
        satirYazdir(yazici, baslik);
        String[] zaman = {"Zaman", IslemGunlugu.zamanMetni(rapor.getZaman())};
        satirYazdir(yazici, zaman);
        String[] hazirlayan = {"Hazırlayan", rapor.getHazirlayan()};
        satirYazdir(yazici, hazirlayan);
        if (!rapor.getAciklama().isEmpty()) {
            String[] aciklama = {"Açıklama", rapor.getAciklama()};
            satirYazdir(yazici, aciklama);
        }
    }

    /**
     * Boş satır, sonra "Bölüm" ve sütun başlıkları.
     *
     * @param yazici açık dosya
     * @param bolum  yazılan bölüm
     */
    @Override
    protected void bolumBasiYaz(PrintWriter yazici, RaporBolumu bolum) {
        yazici.println();
        satirYazdir(yazici, basaEkle("Bölüm", bolum.getSutunBasliklari()));
    }

    /**
     * Bölüm adı ve kaydın sütunları.
     *
     * @param yazici açık dosya
     * @param bolum  satırın bölümü
     * @param kayit  yazılacak satır
     */
    @Override
    protected void satirYaz(PrintWriter yazici, RaporBolumu bolum, Raporlanabilir kayit) {
        satirYazdir(yazici, basaEkle(bolum.getBaslik(), kayit.raporAlanlari()));
    }

    /**
     * @param yazici açık dosya
     * @param bolum  boş bölüm
     */
    @Override
    protected void bosBolumYaz(PrintWriter yazici, RaporBolumu bolum) {
        String[] satir = {bolum.getBaslik(), "kayıt yok"};
        satirYazdir(yazici, satir);
    }

    /** @param yazici açık dosya */
    @Override
    protected void ozetBasiYaz(PrintWriter yazici) {
        yazici.println();
        String[] baslik = {"Bölüm", "Özet", "Değer"};
        satirYazdir(yazici, baslik);
    }

    /**
     * @param yazici açık dosya
     * @param etiket ne olduğu
     * @param deger  değeri
     */
    @Override
    protected void ozetSatiriYaz(PrintWriter yazici, String etiket, String deger) {
        String[] satir = {"Özet", etiket, deger};
        satirYazdir(yazici, satir);
    }

    /**
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    @Override
    protected void sonYaz(PrintWriter yazici, Rapor rapor) {
        yazici.println();
        String[] son = {"Rapor sonu", rapor.toplamSatirSayisi() + " kayıt"};
        satirYazdir(yazici, son);
    }

    /**
     * Alanları tırnaklayıp ayraçla birleştirir ve bir satır olarak yazar.
     *
     * @param yazici  açık dosya
     * @param alanlar satırın alanları
     */
    private static void satirYazdir(PrintWriter yazici, String[] alanlar) {
        String satir = "";
        for (int i = 0; i < alanlar.length; i++) {
            if (i > 0) {
                satir = satir + AYRAC;
            }
            satir = satir + alanHazirla(alanlar[i]);
        }
        yazici.println(satir);
    }

    /**
     * Tek bir alanı CSV kuralına göre hazırlar (bkz. dosya başındaki KURAL).
     * public static: sınamalar tırnaklama kuralını dosya yazmadan da denetleyebilsin.
     *
     * @param alan ham alan; null olabilir
     * @return dosyaya yazılacak hali, ör. ab;c -> "ab;c" , a"b -> "a""b"
     */
    public static String alanHazirla(String alan) {
        if (alan == null) {
            return "";
        }
        String deger = alan;
        if (formulGibiBasliyorMu(deger)) {
            deger = "'" + deger;
        }
        boolean tirnakGerekir = deger.indexOf(';') >= 0 || deger.indexOf('"') >= 0
                || deger.indexOf('\n') >= 0 || deger.indexOf('\r') >= 0;
        if (!tirnakGerekir) {
            return deger;
        }
        // İçerideki her çift tırnak iki kez yazılır; sonra alan çift tırnak içine alınır.
        return "\"" + deger.replace("\"", "\"\"") + "\"";
    }

    /**
     * Excel'in formül sayabileceği bir karakterle mi başlıyor? (bkz. dosya başındaki KURAL)
     *
     * @param deger alan
     * @return ilk karakter =, +, @, sekme ya da CR ise, ya da "-" ile başlayıp devam ediyorsa true
     */
    private static boolean formulGibiBasliyorMu(String deger) {
        if (deger.isEmpty()) {
            return false;
        }
        char ilk = deger.charAt(0);
        if (ilk == '-') {
            return deger.length() > 1;
        }
        return ilk == '=' || ilk == '+' || ilk == '@' || ilk == '\t' || ilk == '\r';
    }

    /**
     * Dizinin başına bir eleman ekler.
     *
     * @param ilk   başa gelecek eleman
     * @param dizi  kalan elemanlar
     * @return bir eleman uzun yeni dizi
     */
    private static String[] basaEkle(String ilk, String[] dizi) {
        String[] yeni = new String[dizi.length + 1];
        yeni[0] = ilk;
        for (int i = 0; i < dizi.length; i++) {
            yeni[i + 1] = dizi[i];
        }
        return yeni;
    }
}

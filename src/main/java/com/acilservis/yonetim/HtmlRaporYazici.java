package com.acilservis.yonetim;

import com.acilservis.model.Raporlanabilir;
import com.acilservis.veri.IslemGunlugu;

import java.io.PrintWriter;

/*
 * DOSYA  : HtmlRaporYazici.java
 * GÖREVİ : Raporu tek dosyalık, tarayıcıda açılıp yazdırılabilen bir web sayfasına (.html)
 *          yazar: her bölüm bir tablo, özet sayılar ayrı bir tablo. Biçim (renkler, yazı) sayfanın
 *          içindeki <style> bölümündedir; dışarıdan dosya, yazı tipi ya da betik yüklenmez.
 * KAVRAM : Kalıtım ve soyut metotları override etme                      Slide02 s.21-23, Slide04 s.4-10
 * KAVRAM : static sabit -> sayfanın biçimi bir kez tanımlanır            Slide01 s.41-43
 * İLİŞKİ : RaporYazici (üst sınıf). Renkler arayüzün paletinden (arayuz/stil.css): lacivert
 *          #1B365D, mavi #005A9C, buz mavisi #A0E0EF, sayfa #F5F9FC, ikincil yazı #4D6280.
 * NEDEN  : Rapordaki her metin (hasta adı, şikâyet, açıklama) sayfaya yazılmadan önce kaçışlanır:
 *          "<" yerine "&lt;" yazılır ... Kaçışlanmasaydı "<b>" gibi bir şikâyet metni sayfanın
 *          yapısını bozar, "<script>" ise tarayıcıda çalışırdı.
 * NEDEN  : Sayfa çevrimdışı açılabilsin ve yıllar sonra da aynı görünsün diye her şey tek
 *          dosyadadır. Yazdırırken (@media print) gölge ve zemin renkleri sadeleşir, tablo
 *          satırları sayfa sonunda bölünmez.
 */
public class HtmlRaporYazici extends RaporYazici {

    /** Sayfanın biçimi: yalnızca arayüz paletindeki renkler. */
    private static final String STIL = "body{font-family:Arial,Helvetica,sans-serif;color:#1B365D;"
            + "background:#F5F9FC;margin:0;padding:24px 32px;font-size:14px}"
            + "h1{font-size:22px;margin:0 0 4px 0}h2{font-size:17px;margin:28px 0 8px 0;color:#005A9C}"
            + ".bilgi{color:#4D6280;margin:2px 0}"
            + "table{border-collapse:collapse;width:100%;background:white;border:1px solid #A0E0EF}"
            + "th{background:#1B365D;color:white;text-align:left;padding:6px 8px;font-weight:bold}"
            + "td{padding:5px 8px;border-top:1px solid #E3F4F9;vertical-align:top}"
            + "tr:nth-child(even) td{background:#F5F9FC}"
            + ".bos{color:#4D6280;font-style:italic}"
            + ".son{margin-top:28px;color:#4D6280;font-size:12px;border-top:1px solid #A0E0EF;padding-top:8px}"
            + "@media print{body{background:white;padding:0}h2{break-after:avoid}tr{break-inside:avoid}"
            + "th{background:#1B365D !important;-webkit-print-color-adjust:exact;print-color-adjust:exact}}";

    /** @return "html" */
    @Override
    public String dosyaUzantisi() {
        return "html";
    }

    /**
     * Sayfanın başı (doctype, kodlama, başlık, biçim) ve rapor başlığı.
     *
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    @Override
    protected void baslikYaz(PrintWriter yazici, Rapor rapor) {
        yazici.println("<!DOCTYPE html>");
        yazici.println("<html lang=\"tr\"><head><meta charset=\"UTF-8\">");
        yazici.println("<title>" + kacisla(rapor.getBaslik()) + "</title>");
        yazici.println("<style>" + STIL + "</style></head><body>");
        yazici.println("<h1>" + kacisla(rapor.getBaslik()) + "</h1>");
        yazici.println("<p class=\"bilgi\">" + kacisla(IslemGunlugu.zamanMetni(rapor.getZaman()))
                + " &middot; Hazırlayan: " + kacisla(rapor.getHazirlayan()) + "</p>");
        if (!rapor.getAciklama().isEmpty()) {
            yazici.println("<p class=\"bilgi\">" + kacisla(rapor.getAciklama()) + "</p>");
        }
    }

    /**
     * Bölüm başlığı ve tablonun başlık satırı.
     *
     * @param yazici açık dosya
     * @param bolum  yazılan bölüm
     */
    @Override
    protected void bolumBasiYaz(PrintWriter yazici, RaporBolumu bolum) {
        yazici.println("<h2>" + kacisla(bolum.getBaslik()) + " (" + bolum.getSatirSayisi() + ")</h2>");
        yazici.println("<table>");
        hucreSatiriYaz(yazici, "th", bolum.getSutunBasliklari());
    }

    /**
     * Kaydın sütunlarından bir tablo satırı.
     *
     * @param yazici açık dosya
     * @param bolum  satırın bölümü
     * @param kayit  yazılacak satır
     */
    @Override
    protected void satirYaz(PrintWriter yazici, RaporBolumu bolum, Raporlanabilir kayit) {
        hucreSatiriYaz(yazici, "td", kayit.raporAlanlari());
    }

    /**
     * Bütün sütunları kaplayan tek hücreli "kayıt yok" satırı.
     *
     * @param yazici açık dosya
     * @param bolum  boş bölüm
     */
    @Override
    protected void bosBolumYaz(PrintWriter yazici, RaporBolumu bolum) {
        yazici.println("<tr><td class=\"bos\" colspan=\"" + bolum.getSutunBasliklari().length
                + "\">Kayıt yok</td></tr>");
    }

    /**
     * @param yazici açık dosya
     * @param bolum  kapanan bölüm
     */
    @Override
    protected void bolumSonuYaz(PrintWriter yazici, RaporBolumu bolum) {
        yazici.println("</table>");
    }

    /** @param yazici açık dosya */
    @Override
    protected void ozetBasiYaz(PrintWriter yazici) {
        yazici.println("<h2>Özet</h2>");
        yazici.println("<table>");
        String[] basliklar = {"Gösterge", "Değer"};
        hucreSatiriYaz(yazici, "th", basliklar);
    }

    /**
     * @param yazici açık dosya
     * @param etiket ne olduğu
     * @param deger  değeri
     */
    @Override
    protected void ozetSatiriYaz(PrintWriter yazici, String etiket, String deger) {
        String[] hucreler = {etiket, deger};
        hucreSatiriYaz(yazici, "td", hucreler);
    }

    /** @param yazici açık dosya */
    @Override
    protected void ozetSonuYaz(PrintWriter yazici) {
        yazici.println("</table>");
    }

    /**
     * Kapanış notu ve sayfanın sonu.
     *
     * @param yazici açık dosya
     * @param rapor  yazılan rapor
     */
    @Override
    protected void sonYaz(PrintWriter yazici, Rapor rapor) {
        yazici.println("<p class=\"son\">Rapor sonu (" + rapor.toplamSatirSayisi()
                + " kayıt). Acil Servis Yönetim Sistemi; örnek ve uydurma verilerle hazırlanmış ders projesi.</p>");
        yazici.println("</body></html>");
    }

    /**
     * Bir tablo satırı yazar.
     *
     * @param yazici  açık dosya
     * @param etiket  "th" (başlık hücresi) ya da "td" (veri hücresi)
     * @param hucreler hücre metinleri (kaçışlanmamış)
     */
    private static void hucreSatiriYaz(PrintWriter yazici, String etiket, String[] hucreler) {
        String satir = "<tr>";
        for (int i = 0; i < hucreler.length; i++) {
            satir = satir + "<" + etiket + ">" + kacisla(hucreler[i]) + "</" + etiket + ">";
        }
        yazici.println(satir + "</tr>");
    }

    /**
     * Metni HTML içine güvenle yazılacak hale getirir. "&" EN ÖNCE değiştirilir; sonra
     * değiştirilseydi "&lt;" içindeki "&" de yeniden kaçışlanır, "&amp;lt;" olurdu.
     * public static: sınamalar kuralı dosya yazmadan da denetleyebilsin.
     *
     * @param metin ham metin; null olabilir
     * @return kaçışlanmış metin, ör. a<b & "c" -> a&lt;b &amp; &quot;c&quot;
     */
    public static String kacisla(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}

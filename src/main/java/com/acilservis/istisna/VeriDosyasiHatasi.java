package com.acilservis.istisna;

/*
 * DOSYA  : VeriDosyasiHatasi.java
 * GÖREVİ : Bir veri dosyası açılamadığında, yazılamadığında ya da okunamadığında atılır.
 * KAVRAM : Java'nın istisnasını yakalayıp yerine kendi özel istisnamızı atma -> dosya
 *          katmanı Java'nın attığı istisnayı (ör. FileNotFoundException) yakalar ve yerine
 *          anlaşılır Türkçe mesajlı bu istisnayı atar                 throw Slide03 s.16-17,
 *          özel istisna sınıfı s.40-41. Asıl istisna "neden" olarak saklanır ve getCause()
 *          ile okunur (zincirleme istisna slaytta yok).
 * İLİŞKİ : AcilServisHatasi (üst sınıf); dosya deposu sınıfları atar.
 * NEDEN  : Dosya hatası ayrı bir türdür: ekranlar onu yakalayınca "Kaydedilemedi, işlem
 *          yapılmadı" der ve listeyi yeniler; kural hatası (GecersizVeriHatasi) gibi davranmaz.
 */
public class VeriDosyasiHatasi extends AcilServisHatasi {

    /** Sorun çıkan dosyanın adı. */
    private String dosyaAdi;

    /**
     * @param dosyaAdi sorun çıkan dosyanın adı
     * @param aciklama ne yapılırken sorun çıktığı
     * @param neden    Java'nın attığı asıl istisna
     */
    public VeriDosyasiHatasi(String dosyaAdi, String aciklama, Throwable neden) {
        super(dosyaAdi + ": " + aciklama, neden);
        this.dosyaAdi = dosyaAdi;
    }

    /** @return sorun çıkan dosyanın adı */
    public String getDosyaAdi() {
        return dosyaAdi;
    }
}

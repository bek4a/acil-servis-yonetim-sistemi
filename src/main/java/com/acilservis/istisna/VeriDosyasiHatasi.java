package com.acilservis.istisna;

/*
 * DOSYA  : VeriDosyasiHatasi.java
 * GÖREVİ : Bir veri dosyası açılamadığında, yazılamadığında ya da okunamadığında atılır.
 * KAVRAM : İstisnayı yeniden atma ve zincirleme -> dosya katmanı Java'nın attığı
 *          istisnayı (ör. FileNotFoundException) yakalar, anlaşılır bir Türkçe mesajla
 *          bu sınıfa sarar ve yeniden atar; asıl neden getCause() ile durur   Slide03 s.23
 * İLİŞKİ : AcilServisHatasi (üst sınıf); dosya deposu sınıfları atar.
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

package com.acilservis.istisna;

import java.util.Date;

/*
 * DOSYA  : VeriKilitliHatasi.java
 * GÖREVİ : Veri klasörü başka bir yazıcı programda açıkken (kilit dosyası taze) ikinci bir
 *          program yazmak için açılmak istendiğinde, ya da bu programın kilidi elinden
 *          alındıktan sonra kayıt yapılmak istendiğinde atılır.
 * KAVRAM : Bilgi taşıyan özel istisna -> kilidin sahibini, zamanını ve eski olup olmadığını
 *          taşır; ekran bunlara bakarak "devral" seçeneğini sunup sunmayacağına karar verir
 *                                                                  Slide03 s.40-41
 * KAVRAM : Kalıtım -> VeriDosyasiHatasi'ndan türer; "throws VeriDosyasiHatasi" yazan bütün
 *          metotlar (veriyiYukle, veriyiKaydet ve kaydeden her işlem) bu istisnayı da atabilir,
 *          imzaları değişmez; "catch (VeriDosyasiHatasi ex)" yazan ekranlar da yakalar  Slide02 s.29
 * İLİŞKİ : VeriDosyasiHatasi (üst sınıf); veri.VeriKilidi atar, AcilServisYonetimi dışarı geçirir.
 * NEDEN  : İki program aynı dosyalara yazarsa biri öbürünün kaydını siler; bu istisna ikinci
 *          programın yazmasını durdurur ve ekrana kilidin kimde olduğunu söyletir.
 */
public class VeriKilitliHatasi extends VeriDosyasiHatasi {

    /** Kilidi tutan kullanıcının adı (kilit dosyasından okunur); okunamadıysa "bilinmiyor". */
    private String kilitSahibi;

    /** Kilidin son yenilendiği an; okunamadıysa null. */
    private Date kilitZamani;

    /** Kilit, sahibi uzun süredir işlem yapmadığı için eski sayılıyorsa true. */
    private boolean eski;

    /**
     * @param dosyaAdi    kilit dosyasının adı
     * @param aciklama    kullanıcıya gösterilecek açıklama
     * @param kilitSahibi kilidi tutan kullanıcı
     * @param kilitZamani kilidin son yenilendiği an; bilinmiyorsa null
     * @param eski        kilit eskiyse true (açıkça devralınabilir)
     */
    public VeriKilitliHatasi(String dosyaAdi, String aciklama, String kilitSahibi, Date kilitZamani,
                             boolean eski) {
        super(dosyaAdi, aciklama, null);
        this.kilitSahibi = kilitSahibi;
        // Date değiştirilebilir bir nesnedir; kopyası saklanır (Slide01 s.59).
        if (kilitZamani != null) {
            this.kilitZamani = new Date(kilitZamani.getTime());
        }
        this.eski = eski;
    }

    /** @return kilidi tutan kullanıcının adı */
    public String getKilitSahibi() {
        return kilitSahibi;
    }

    /** @return kilidin son yenilendiği anın kopyası; bilinmiyorsa null */
    public Date getKilitZamani() {
        if (kilitZamani == null) {
            return null;
        }
        return new Date(kilitZamani.getTime());
    }

    /** @return kilit eskiyse (veriyiYukle(true) ile devralınabilirse) true */
    public boolean isEski() {
        return eski;
    }
}

package com.acilservis.istisna;

/*
 * DOSYA  : GecersizVeriHatasi.java
 * GÖREVİ : Kullanıcının girdiği bir değer kurala uymadığında atılır
 *          (boş ad, hatalı T.C. kimlik numarası, sınır dışı ateş değeri gibi).
 * KAVRAM : Bilgi taşıyan özel istisna -> slayttaki InvalidRadiusException hatalı
 *          yarıçapı taşıyordu; bu sınıf hatalı alanın adını ve girilen değeri taşır  Slide03 s.41
 * İLİŞKİ : AcilServisHatasi (üst sınıf). Model sınıflarının setter metotları atar,
 *          arayüz yakalayıp mesajı ilgili alanın altında gösterir.
 * NEDEN  : Alanın adı istisnada taşınır: ekran hangi alanı kırmızı çerçeveyle işaretleyeceğini
 *          mesajı ayrıştırmadan getAlanAdi() ile öğrenir.
 */
public class GecersizVeriHatasi extends AcilServisHatasi {

    /** Hatalı değerin girildiği alanın adı, ör. "T.C. kimlik no". */
    private String alanAdi;

    /** Kullanıcının girdiği hatalı değer (metin olarak). */
    private String girilenDeger;

    /**
     * @param alanAdi      hatalı alanın adı
     * @param girilenDeger kullanıcının girdiği değer
     * @param aciklama     değerin neden geçersiz olduğu
     */
    public GecersizVeriHatasi(String alanAdi, String girilenDeger, String aciklama) {
        super(alanAdi + " geçersiz: " + aciklama);
        this.alanAdi = alanAdi;
        this.girilenDeger = girilenDeger;
    }

    /** @return hatalı alanın adı */
    public String getAlanAdi() {
        return alanAdi;
    }

    /** @return kullanıcının girdiği hatalı değer */
    public String getGirilenDeger() {
        return girilenDeger;
    }
}

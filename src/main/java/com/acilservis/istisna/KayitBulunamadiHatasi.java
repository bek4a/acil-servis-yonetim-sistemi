package com.acilservis.istisna;

/*
 * DOSYA  : KayitBulunamadiHatasi.java
 * GÖREVİ : Aranan hasta, başvuru ya da personel bulunamadığında atılır.
 * KAVRAM : Özel istisna sınıfı                                                  Slide03 s.40
 * İLİŞKİ : AcilServisHatasi (üst sınıf)
 * NEDEN  : "Bulunamadı" ayrı bir türdür: çağıran onu yetki ya da dosya hatasından ayrı
 *          yakalayıp (ör. oturum açmada) kendi cümlesini yazabilir.
 */
public class KayitBulunamadiHatasi extends AcilServisHatasi {

    /**
     * @param mesaj neyin, hangi değerle arandığını söyleyen açıklama
     */
    public KayitBulunamadiHatasi(String mesaj) {
        super(mesaj);
    }
}

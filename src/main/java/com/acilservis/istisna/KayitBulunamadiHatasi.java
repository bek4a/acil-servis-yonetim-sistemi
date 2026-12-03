package com.acilservis.istisna;

/*
 * DOSYA  : KayitBulunamadiHatasi.java
 * GÖREVİ : Aranan hasta, başvuru ya da personel bulunamadığında atılır.
 * KAVRAM : Özel istisna sınıfı                                                  Slide03 s.40
 * İLİŞKİ : AcilServisHatasi (üst sınıf)
 */
public class KayitBulunamadiHatasi extends AcilServisHatasi {

    /**
     * @param mesaj neyin, hangi değerle arandığını söyleyen açıklama
     */
    public KayitBulunamadiHatasi(String mesaj) {
        super(mesaj);
    }
}

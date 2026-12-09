package com.acilservis.pano;

import com.acilservis.istisna.AcilServisHatasi;

import java.util.Date;

/*
 * DOSYA  : VeriKaynagi.java
 * GÖREVİ : Bekleme panosunun veriyi nereden aldığını tanımlar. Pano yalnızca bu arayüzü
 *          tanır; verinin dosyadan mı (normal kip) yoksa panonun kendi sisteminden mi
 *          (tanıtım kipi) geldiğini bilmez.
 * KAVRAM : Arayüz -> yalnızca metot başlıkları; gövdeyi uygulayan sınıflar yazar  Slide04 s.17-22
 * KAVRAM : Çok biçimlilik ve dinamik bağlama -> pano "kaynak.panoVerisiVer(...)" der;
 *          çalışan gövde, nesne hangi sınıftansa onunkidir                Slide02 s.29-33
 * İLİŞKİ : Uygulayan sınıflar: KlasorKaynagi (normal kip, salt okunur),
 *          PanoTanitimi (tanıtım kipi, kendi verisiyle çalışır). Kullanan: BeklemePanosu.
 * NEDEN  : Pano verinin nereden geldiğini bilmez: aynı pencere hem salt okunur klasörle hem
 *          tanıtım sistemiyle çalışır; yeni bir kaynak eklemek için yalnızca bu arayüz uygulanır.
 */
public interface VeriKaynagi {

    /**
     * Panoda gösterilecek güncel veriyi verir.
     *
     * @param simdi bekleme sürelerinin hesaplanacağı an
     * @return panonun göstereceği veri
     * @throws AcilServisHatasi veri okunamazsa (pano eski veriyi göstermeye devam eder)
     */
    PanoVerisi panoVerisiVer(Date simdi) throws AcilServisHatasi;

    /** @return panonun alt satırında gösterilecek açıklama, ör. hangi klasörün okunduğu */
    String aciklama();
}

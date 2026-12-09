package com.acilservis.yonetim;

/*
 * DOSYA  : DegisiklikDinleyicisi.java
 * GÖREVİ : Verideki her başarılı ve kaydedilmiş değişiklikten haberdar olmak isteyen sınıfların
 *          sözleşmesidir. Ana pencere "Son işlem: ..." yazısını ve açık ekranı bununla yeniler.
 * KAVRAM : Arayüz -> tek soyut metot; uygulayan sınıf gövdesini kendisi yazar   Slide04 s.17-22
 * KAVRAM : Olay, kaynak, dinleyici, yetkilendirme modeli. Derste düğme için anlatılanın
 *          aynısıdır:                                                    Slide05 s.11-13
 *            düğme (kaynak)       -> AcilServisYonetimi (kaynak)
 *            ActionListener       -> DegisiklikDinleyicisi
 *            addActionListener    -> dinleyiciEkle (kaynak dinleyicileri bir listede tutar)
 *            tıklama (olay)       -> kaydedilmiş bir değişiklik (ör. triyaj yapıldı)
 *            actionPerformed(e)   -> veriDegisti(aciklama): olay olunca listedeki HER
 *                                    dinleyicinin bu metodu sırayla çağrılır
 * İLİŞKİ : AcilServisYonetimi (kaynak: listeyi tutar, değişiklikten sonra çağırır);
 *          arayuz.AnaPencereDenetleyici (iç sınıfla uygular). Sınamalarda sayan dinleyici
 *          isimli bir static iç içe sınıftır (TasarimSinamalari.SayanDinleyici); hata atan
 *          dinleyici ise anonim iç sınıftır (Slide05 s.23-24).
 * NEDEN  : Yönetim sınıfı ekranları tanımaz (çekirdek arayüzden bağımsızdır). Ekranın
 *          değişiklikten haberdar olması için yönetim sınıfının ekran sınıflarını bilmesi
 *          gerekmez; yalnızca bu arayüzü bilir. Konsol menüsü ya da başka bir arayüz de aynı
 *          arayüzü uygulayarak haber alabilir.
 */
public interface DegisiklikDinleyicisi {

    /**
     * Veri değiştikten, dosyalara kaydedildikten ve işlem günlüğüne yazıldıktan SONRA çağrılır.
     * Kaydı başarısız olan ya da geri sarılan işlemde hiç çağrılmaz. Dinleyici istisna atsa
     * bile işlem geri alınmaz ve öbür dinleyiciler yine çağrılır.
     *
     * @param aciklama değişikliği anlatan, günlüğe yazılan cümle (ör. "Triyaj yapıldı: protokol 12, Sarı 2")
     */
    void veriDegisti(String aciklama);
}

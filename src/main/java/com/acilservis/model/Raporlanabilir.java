package com.acilservis.model;

/*
 * DOSYA  : Raporlanabilir.java
 * GÖREVİ : Rapora bir satır olarak girebilen sınıfların sözleşmesidir. Bir nesne kendini hem
 *          tek satırlık metin olarak (metin raporu) hem de ayrı sütunlar olarak (CSV ve HTML
 *          tablosu) anlatabilir.
 * KAVRAM : Arayüz -> birbirinden bağımsız sınıflara ortak davranış kazandırır   Slide04 s.18
 * KAVRAM : Bir sınıf birden çok arayüzü uygulayabilir (Basvuru hem Kaydedilebilir
 *          hem Raporlanabilir hem Comparable)                           JavaInterface s.4-6
 * İLİŞKİ : Basvuru, Personel ve yonetim.RaporSatiri uygular; yonetim.RaporYazici her satırı
 *          Raporlanabilir türünden alır, gelen nesnenin gerçek türünü bilmesi gerekmez.
 * NEDEN  : raporAlanlari sonradan eklendi. Arayüze metot eklenince onu uygulayan HER sınıf o
 *          metodu yazmak zorundadır (derleyici yazılmayanı hata sayar); bu yüzden Basvuru ve
 *          Personel'e de eklendi.
 */
public interface Raporlanabilir {

    /** @return raporda bu nesneyi anlatan tek satır */
    String raporSatiri();

    /**
     * @return aynı bilgiler, her sütun ayrı bir eleman olarak (CSV ve HTML tablosu için); sütun
     *         başlıkları raporun bölümünde yazılıdır
     */
    String[] raporAlanlari();
}

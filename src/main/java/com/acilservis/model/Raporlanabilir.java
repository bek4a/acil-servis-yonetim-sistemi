package com.acilservis.model;

/*
 * DOSYA  : Raporlanabilir.java
 * GÖREVİ : Günlük rapora bir satır olarak girebilen sınıfların sözleşmesidir.
 * KAVRAM : Arayüz -> birbirinden bağımsız sınıflara ortak davranış kazandırır   Slide04 s.18
 * KAVRAM : Bir sınıf birden çok arayüzü uygulayabilir (Basvuru hem Kaydedilebilir
 *          hem Raporlanabilir hem Comparable)                           JavaInterface s.4-6
 * İLİŞKİ : Basvuru ve Personel uygular; rapor yazan metot parametre olarak
 *          Raporlanabilir alır, gelen nesnenin gerçek türünü bilmesi gerekmez.
 */
public interface Raporlanabilir {

    /** @return raporda bu nesneyi anlatan tek satır */
    String raporSatiri();
}

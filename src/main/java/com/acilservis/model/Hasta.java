package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

import java.util.Date;

/*
 * DOSYA  : Hasta.java
 * GÖREVİ : Acil servise başvuran kişiyi temsil eder. Kimlik bilgisi Kisi'den gelir;
 *          bu sınıf kan grubu ve alerji notunu ekler.
 * KAVRAM : Kalıtım (extends) -> Hasta bir Kisi'dir                      Slide02 s.3, NYP_Hafta3.1 s.9-11
 * KAVRAM : super(...) ile üst sınıf yapıcısını çağırma                  Slide02 s.6-8
 * KAVRAM : Soyut metodu override etme (rolAdi)                          Slide04 s.4
 * KAVRAM : super.toString() ile üst sınıf metodunu çağırma              Slide02 s.20
 * İLİŞKİ : Kisi (üst sınıf); her Basvuru nesnesi bir Hasta tutar.
 */
public class Hasta extends Kisi {

    /** Kabul edilen kan grupları; bir diziyle tutulur çünkü sayısı sabittir (Slide01 s.89). */
    public static final String[] KAN_GRUPLARI = {
            "Bilinmiyor", "A Rh+", "A Rh-", "B Rh+", "B Rh-", "AB Rh+", "AB Rh-", "0 Rh+", "0 Rh-"
    };

    private String kanGrubu = KAN_GRUPLARI[0];
    private String alerjiNotu = "";

    /** Parametresiz yapıcı; önce üst sınıfın parametresiz yapıcısı örtük olarak çağrılır. */
    public Hasta() {
    }

    /** Yalnızca kimliği bilinen hasta için. */
    public Hasta(String tcNo, String ad, String soyad) throws GecersizVeriHatasi {
        // super(...) ilk satırda olmak zorundadır (Slide02 s.7)
        super(tcNo, ad, soyad);
    }

    /**
     * @param kanGrubu   KAN_GRUPLARI dizisindeki değerlerden biri
     * @param alerjiNotu bilinen alerjiler; yoksa boş metin
     */
    public Hasta(String tcNo, String ad, String soyad, Date dogumTarihi,
                 String kanGrubu, String alerjiNotu) throws GecersizVeriHatasi {
        super(tcNo, ad, soyad, dogumTarihi);
        setKanGrubu(kanGrubu);
        setAlerjiNotu(alerjiNotu);
    }

    /** Soyut rolAdi() metodunun bu sınıftaki gövdesi. */
    @Override
    public String rolAdi() {
        return "Hasta";
    }

    public String getKanGrubu() {
        return kanGrubu;
    }

    /**
     * @throws GecersizVeriHatasi değer KAN_GRUPLARI dizisinde yoksa
     */
    public void setKanGrubu(String kanGrubu) throws GecersizVeriHatasi {
        // Dizide doğrusal arama: değer listede var mı?
        for (int i = 0; i < KAN_GRUPLARI.length; i++) {
            if (KAN_GRUPLARI[i].equals(kanGrubu)) {
                this.kanGrubu = kanGrubu;
                return;
            }
        }
        throw new GecersizVeriHatasi("Kan grubu", kanGrubu, "listedeki değerlerden biri olmalı");
    }

    public String getAlerjiNotu() {
        return alerjiNotu;
    }

    public void setAlerjiNotu(String alerjiNotu) {
        this.alerjiNotu = Kaydedilebilir.temizle(alerjiNotu);
    }

    /**
     * Kaydedilebilir arayüzünden gelen metot.
     * Satır: tcNo;ad;soyad;doğumTarihi;kanGrubu;alerjiNotu
     */
    @Override
    public String dosyaSatirinaCevir() {
        return ortakAlanlar() + AYRAC + kanGrubu + AYRAC + alerjiNotu;
    }

    /** Kisi'deki toString'in üzerine kan grubunu ekler. */
    @Override
    public String toString() {
        return super.toString() + ", kan grubu " + kanGrubu;
    }
}

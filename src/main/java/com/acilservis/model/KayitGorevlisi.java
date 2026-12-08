package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : KayitGorevlisi.java
 * GÖREVİ : Hasta kabul bankosunda çalışan görevliyi temsil eder; yalnızca hasta kaydı açar.
 * KAVRAM : Kalıtım ve soyut metotları override etme                     Slide02 s.21, Slide04 s.4
 * İLİŞKİ : Personel (üst sınıf)
 */
public class KayitGorevlisi extends Personel {

    /** Görevlinin oturduğu banko numarası. */
    private int bankoNo = 1;

    public KayitGorevlisi() {
    }

    public KayitGorevlisi(String tcNo, String ad, String soyad, String sicilNo,
                          String kullaniciAdi, String sifre, int bankoNo) throws GecersizVeriHatasi {
        super(tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre);
        setBankoNo(bankoNo);
    }

    @Override
    public String rolAdi() {
        return "Kayıt görevlisi";
    }

    @Override
    public String gorevTanimi() {
        return "Başvuran hastanın kimlik bilgilerini alır ve kaydını açar.";
    }

    /**
     * Kayıt görevlisi tıbbi işlem yapamaz: kayıt açar, ayrılan hastayı kaydeder ve kendi işi
     * olan kaydın yanlış açıldığını "hatalı kayıt" olarak kapatabilir.
     *
     * @param islem Islem sınıfındaki sabitlerden biri
     * @return kayıt görevlisi bu işlemi yapabiliyorsa true
     */
    @Override
    public boolean yapabilirMi(int islem) {
        return islem == Islem.HASTA_KAYDI || islem == Islem.AYRILMA_KAYDI || islem == Islem.HATALI_KAYIT;
    }

    @Override
    public String turKodu() {
        return "KAYIT";
    }

    @Override
    protected String ozelAlan() {
        return String.valueOf(bankoNo);
    }

    public int getBankoNo() {
        return bankoNo;
    }

    /**
     * KAVRAM: Kontrolsüz istisna -> IllegalArgumentException, RuntimeException'dan türer;
     *         throws ile bildirmek zorunlu değildir (Slide03 s.11-13). Slayttaki setRadius
     *         örneği de aynı istisnayı atar (Slide03 s.17). Buradaki hata kullanıcı girdisinden
     *         değil program hatasından doğabileceği için bu tür seçildi.
     */
    public void setBankoNo(int bankoNo) {
        if (bankoNo < 1) {
            throw new IllegalArgumentException("Banko numarası 1'den küçük olamaz: " + bankoNo);
        }
        this.bankoNo = bankoNo;
    }
}

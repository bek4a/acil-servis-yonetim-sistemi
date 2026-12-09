package com.acilservis.model;

import com.acilservis.istisna.GecersizVeriHatasi;

/*
 * DOSYA  : KayitGorevlisi.java
 * GÖREVİ : Hasta kabul bankosunda çalışan görevliyi temsil eder; yalnızca hasta kaydı açar.
 * KAVRAM : Kalıtım ve soyut metotları override etme                     Slide02 s.21, Slide04 s.4
 * İLİŞKİ : Personel (üst sınıf)
 * NEDEN  : Banko numarası yalnızca kayıt görevlisine özgüdür; bu yüzden Personel'de değil burada durur.
 */
public class KayitGorevlisi extends Personel {

    /** Görevlinin oturduğu banko numarası. */
    private int bankoNo = 1;

    /** Parametresiz yapıcı: alanlar sonradan setter ile doldurulur. */
    public KayitGorevlisi() {
    }

    /**
     * Bütün alanları alan yapıcı: kişi ve personel alanlarını super(...) ile üst sınıfa verir
     * (Slide02 s.4-17), sonra rolün kendi alanını atar.
     *
     * @param tcNo         T.C. kimlik numarası
     * @param ad           ad
     * @param soyad        soyad
     * @param sicilNo      sicil numarası
     * @param kullaniciAdi oturum açma adı
     * @param sifre        şifre (saklanmaz; tuzu ve özeti saklanır)
     * @param bankoNo      çalıştığı banko numarası
     * @throws GecersizVeriHatasi bir değer kurala uymuyorsa
     */
    public KayitGorevlisi(String tcNo, String ad, String soyad, String sicilNo,
                          String kullaniciAdi, String sifre, int bankoNo) throws GecersizVeriHatasi {
        super(tcNo, ad, soyad, sicilNo, kullaniciAdi, sifre);
        setBankoNo(bankoNo);
    }

    /** @return "Kayıt görevlisi" */
    @Override
    public String rolAdi() {
        return "Kayıt görevlisi";
    }

    /** @return kayıt görevlisinin görev tanımı (rapor ve sistem bilgisi ekranı için) */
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

    /** @return dosyadaki tür işareti: "KAYIT" */
    @Override
    public String turKodu() {
        return "KAYIT";
    }

    /** @return dosyada rolün özel alanı: banko numarası */
    @Override
    protected String ozelAlan() {
        return String.valueOf(bankoNo);
    }

    /** @return çalıştığı kayıt bankosunun numarası */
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

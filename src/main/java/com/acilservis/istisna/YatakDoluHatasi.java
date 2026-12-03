package com.acilservis.istisna;

/*
 * DOSYA  : YatakDoluHatasi.java
 * GÖREVİ : Dolu bir yatağa hasta atanmak istendiğinde ya da hiç boş yatak
 *          kalmadığında atılır.
 * KAVRAM : Bilgi taşıyan özel istisna (hangi yatak olduğunu taşır)              Slide03 s.41
 * KAVRAM : Aşırı yüklü yapıcılar -> aynı adda, farklı parametreli iki yapıcı    NYP_Hafta3.1 s.2-5
 * İLİŞKİ : AcilServisHatasi (üst sınıf); Yatak sınıfı atar.
 */
public class YatakDoluHatasi extends AcilServisHatasi {

    /** Dolu olan yatağın numarası; "hiç boş yatak yok" durumunda 0. */
    private int yatakNo;

    /** Belirli bir yatak doluysa kullanılır. */
    public YatakDoluHatasi(int yatakNo) {
        super(yatakNo + " numaralı yatak dolu");
        this.yatakNo = yatakNo;
    }

    /** Hiç boş yatak kalmadığında kullanılır. */
    public YatakDoluHatasi() {
        super("Boş gözlem yatağı kalmadı");
        this.yatakNo = 0;
    }

    /** @return dolu yatağın numarası; belirli bir yatak değilse 0 */
    public int getYatakNo() {
        return yatakNo;
    }
}

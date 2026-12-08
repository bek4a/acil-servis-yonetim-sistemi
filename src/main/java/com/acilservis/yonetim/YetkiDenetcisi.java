package com.acilservis.yonetim;

import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Islem;
import com.acilservis.model.Personel;

/*
 * DOSYA  : YetkiDenetcisi.java
 * GÖREVİ : Oturum açmış personeli tutar ve bir işlemden önce "oturum var mı, bu rol bu işlemi
 *          yapabilir mi" sorularını cevaplar; cevap hayırsa YetkisizIslemHatasi atar.
 * KAVRAM : Çok biçimlilik ve dinamik bağlama -> aktifPersonel.yapabilirMi(islem) çağrısında
 *          çalışan gövde, nesne doktor mu hemşire mi kayıt görevlisi mi ise onunkidir  Slide02 s.29-33
 * KAVRAM : Aşırı yükleme -> yetkiDenetle(islem) ve yetkiDenetle(islem, digerIslem)   Slide02 s.24-26
 * KAVRAM : throw ile özel istisna atma                                  Slide03 s.16-17, s.40-41
 * KAVRAM : Sınıf tasarımı, sorumlulukları ayırmak -> tek işi olan sınıf     Slide04 s.39-40
 * İLİŞKİ : AcilServisYonetimi (her işlemin ilk satırında çağırır); model.Personel ve alt
 *          sınıfları (yapabilirMi), model.Islem (işlem kodları ve adları).
 * NEDEN  : Yetki kuralı tek yerde durur; yeni bir işlem eklendiğinde yalnızca Islem'e kod ve
 *          rollerin yapabilirMi metotlarına satır eklenir. Paket görünürlüğündedir.
 */
class YetkiDenetcisi {

    /** Oturum açmış personel; kimse oturum açmadıysa null. */
    private Personel aktifPersonel;

    /** @return oturum açmış personel; kimse oturum açmadıysa null */
    Personel getAktifPersonel() {
        return aktifPersonel;
    }

    /** @param personel oturum açan personel; oturumu kapatmak için null */
    void setAktifPersonel(Personel personel) {
        this.aktifPersonel = personel;
    }

    /**
     * Oturum açılmış mı bakar. Yalnızca okuma yapan işlemler (arama, listeleme) bunu kullanır.
     *
     * @throws YetkisizIslemHatasi kimse oturum açmamışsa
     */
    void oturumDenetle() throws YetkisizIslemHatasi {
        if (aktifPersonel == null) {
            throw new YetkisizIslemHatasi("Bu işlem için önce oturum açılmalı");
        }
    }

    /**
     * Oturum açmış personelin verilen işlemi yapıp yapamayacağına bakar.
     * yapabilirMi soyut bir metottur; hangi gövdenin çalışacağını nesnenin gerçek sınıfı
     * belirler (dinamik bağlama).
     *
     * @param islem Islem sınıfındaki kodlardan biri
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol bu işlemi yapamıyorsa
     */
    void yetkiDenetle(int islem) throws YetkisizIslemHatasi {
        if (aktifPersonel == null) {
            throw new YetkisizIslemHatasi(Islem.adiniVer(islem) + " için önce oturum açılmalı");
        }
        if (!aktifPersonel.yapabilirMi(islem)) {
            throw new YetkisizIslemHatasi(aktifPersonel.rolAdi() + " rolü " + Islem.adiniVer(islem)
                    + " işlemini yapamaz");
        }
    }

    /**
     * Oturum açmış personelin verilen iki işlemden en az birini yapıp yapamayacağına bakar
     * (aşırı yükleme). Kimliği bilinmeyen hastanın kaydı gibi, iki farklı rolün yapabildiği
     * işlemler için.
     *
     * @param islem      Islem sınıfındaki kodlardan biri
     * @param digerIslem yeterli sayılan ikinci işlem kodu
     * @throws YetkisizIslemHatasi oturum yoksa ya da rol iki işlemden hiçbirini yapamıyorsa
     */
    void yetkiDenetle(int islem, int digerIslem) throws YetkisizIslemHatasi {
        if (aktifPersonel != null && aktifPersonel.yapabilirMi(digerIslem)) {
            return;
        }
        yetkiDenetle(islem);
    }
}

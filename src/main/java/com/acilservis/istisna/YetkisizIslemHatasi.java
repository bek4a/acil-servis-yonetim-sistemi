package com.acilservis.istisna;

/*
 * DOSYA  : YetkisizIslemHatasi.java
 * GÖREVİ : Oturum açmış personelin rolü, yapmak istediği işleme izin vermediğinde atılır
 *          (ör. kayıt görevlisinin muayene sonucu girmeye çalışması).
 * KAVRAM : Özel istisna sınıfı                                                  Slide03 s.40
 * İLİŞKİ : AcilServisHatasi (üst sınıf)
 * NEDEN  : Yetki kuralı ekranda değil çekirdektedir; ekran düğmeyi gizlemeyi unutsa bile
 *          işlem bu istisnayla reddedilir.
 */
public class YetkisizIslemHatasi extends AcilServisHatasi {

    /**
     * @param mesaj hangi işlemin hangi rolü gerektirdiğini söyleyen açıklama
     */
    public YetkisizIslemHatasi(String mesaj) {
        super(mesaj);
    }
}

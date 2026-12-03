package com.acilservis.istisna;

/*
 * DOSYA  : AcilServisHatasi.java
 * GÖREVİ : Uygulamaya özgü bütün istisnaların ortak üst sınıfıdır.
 * KAVRAM : Özel istisna sınıfı -> Exception sınıfı genişletilerek tanımlanır   Slide03 s.40
 * KAVRAM : Kontrollü istisna   -> Exception'dan türediği için derleyici, bu istisnayı
 *          atan metodu çağıran yeri try-catch yazmaya ya da throws ile bildirmeye zorlar  Slide03 s.11, s.21
 * KAVRAM : Kalıtım -> beş alt sınıf bu sınıftan türer; "catch (AcilServisHatasi ex)"
 *          yazan yer beşini birden yakalar (çok biçimlilik)                     Slide02 s.29
 * NEDEN  : Hazır istisnalar (IOException gibi) "yatak dolu" ya da "yetkisiz işlem" gibi
 *          bize özgü durumları anlatmaz. Slayttaki öneri: hazır sınıflar yetmiyorsa
 *          kendi sınıfını tanımla.
 * AD     : Lab ödevindeki adlandırma izlendi: KucukDegerHatasi gibi "...Hatasi" (NYP_4 s.9).
 */
public class AcilServisHatasi extends Exception {

    /**
     * @param mesaj kullanıcıya gösterilecek Türkçe açıklama
     */
    public AcilServisHatasi(String mesaj) {
        // Mesaj üst sınıfa (Exception) verilir; sonradan getMessage() ile geri alınır.
        super(mesaj);
    }

    /**
     * Başka bir istisnayı sararak oluşturur (zincirleme istisna).
     *
     * @param mesaj kullanıcıya gösterilecek Türkçe açıklama
     * @param neden bu hataya yol açan asıl istisna; getCause() ile geri alınır
     */
    public AcilServisHatasi(String mesaj, Throwable neden) {
        super(mesaj, neden);
    }
}

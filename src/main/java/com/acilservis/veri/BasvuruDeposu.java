package com.acilservis.veri;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : BasvuruDeposu.java
 * GÖREVİ : Başvuruları basvurular.txt dosyasına yazar ve dosyadan geri okur.
 *          Satır: protokolNo;hastaTcNo;gelişZamanı;şikâyet;gelişŞekli;triyajKodu;durum;
 *                 doktorSicilNo;yatakNo;tanıNotu;vitalBulgular;çıkışZamanı
 *          Dosyada hastanın ve doktorun kendisi değil kimlik numarası durur; okurken bu
 *          numaralarla, önceden okunmuş hasta ve personel listelerinden doğru nesne bulunur.
 * KAVRAM : Referans alan -> başvuru, bulunan Hasta nesnesinin referansını tutar; aynı
 *          hastanın iki başvurusu AYNI Hasta nesnesini gösterir           Slide01 s.28-31
 * KAVRAM : instanceof ve casting -> personel listesinden gelen nesne Doktor mu?  Slide02 s.34-37
 * KAVRAM : static metot çağırma -> Basvuru.sayaciAyarla(...)              Slide01 s.41-43
 * İLİŞKİ : DosyaDeposu (üst sınıf); Basvuru, Hasta, Doktor, VitalBulgu
 */
public class BasvuruDeposu extends DosyaDeposu {

    /** Bir başvuru satırındaki alan sayısı. */
    private static final int ALAN_SAYISI = 12;

    /**
     * @param veriKlasoru veri dosyalarının bulunduğu klasör
     */
    public BasvuruDeposu(File veriKlasoru) {
        super(veriKlasoru);
    }

    /** @return bu deponun dosya adı: "basvurular.txt" */
    @Override
    public String dosyaAdi() {
        return "basvurular.txt";
    }

    /** @return alanların sırasını anlatan, "#" ile başlayan başlık satırı */
    @Override
    public String baslikSatiri() {
        return "# protokolNo;hastaTcNo;gelisZamani;sikayet;gelisSekli;triyajKodu;durum;"
                + "doktorSicilNo;yatakNo;taniNotu;vitalBulgular;cikisZamani";
    }

    /**
     * Bütün başvuruları dosyaya yazar; dosyadaki eski içerik yerini yenisine bırakır
     * (iki aşamalı yazma, bkz. DosyaDeposu.satirlariYaz).
     *
     * @param basvurular yazılacak başvurular (açık ve kapalı hepsi)
     * @throws VeriDosyasiHatasi dosya yazılamazsa
     */
    public void kaydet(ArrayList<Basvuru> basvurular) throws VeriDosyasiHatasi {
        satirlariYaz(satirlaraCevir(basvurular));
    }

    /**
     * Başvuruları dosya satırlarına çevirir; dosyaya yazmaz (bkz. IkiAsamaliKayit).
     *
     * @param basvurular çevrilecek başvurular
     * @return her başvuru için bir satır
     */
    public ArrayList<String> satirlaraCevir(ArrayList<Basvuru> basvurular) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < basvurular.size(); i++) {
            satirlar.add(basvurular.get(i).dosyaSatirinaCevir());
        }
        return satirlar;
    }

    /**
     * Dosyadaki başvuruları okur ve her birini hastasına ve doktoruna bağlar.
     * AKIŞ:
     *   1) her satır bir başvuruya çevrilir; bozuk satır atlanıp sayılır,
     *   2) okunan en büyük protokol numarası akılda tutulur,
     *   3) sonunda Basvuru'nun static sayacı bu numaranın bir fazlasına getirilir; böylece
     *      yeni açılan başvuru eski bir numarayı yeniden almaz.
     *
     * @param hastalar        önceden okunmuş hastalar (T.C. numarasıyla aranır)
     * @param personelListesi önceden okunmuş personel (doktor sicil numarasıyla aranır)
     * @return okunan başvurular; dosya yoksa boş liste
     * @throws VeriDosyasiHatasi dosya var ama açılamıyorsa
     */
    public ArrayList<Basvuru> yukle(ArrayList<Hasta> hastalar, ArrayList<Personel> personelListesi)
            throws VeriDosyasiHatasi {
        ArrayList<String> satirlar = satirlariOku();
        ArrayList<Basvuru> basvurular = new ArrayList<Basvuru>();
        int enBuyukProtokolNo = 0;
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            try {
                Basvuru basvuru = satirdanBasvuru(satir, hastalar, personelListesi);
                // Basvuru.equals protokol numarasına bakar: aynı numara ikinci kez gelmiş.
                if (basvurular.contains(basvuru)) {
                    satirAtla(satir, "aynı protokol numarası ikinci kez yazılmış");
                }
                else {
                    basvurular.add(basvuru);
                    if (basvuru.getProtokolNo() > enBuyukProtokolNo) {
                        enBuyukProtokolNo = basvuru.getProtokolNo();
                    }
                }
            }
            catch (GecersizVeriHatasi ex) {
                satirAtla(satir, ex.getMessage());
            }
        }
        Basvuru.sayaciAyarla(enBuyukProtokolNo);
        return basvurular;
    }

    /**
     * Tek satırdan başvuru üretir.
     * AKIŞ:
     *   1) satır on iki alana ayrılır, sayılar ve tarihler çevrilir,
     *   2) hasta T.C. numarasıyla, doktor sicil numarasıyla bulunur,
     *   3) alanların birbiriyle tutarlı olduğu denetlenir (kayitliDurumuYukle denetlemez),
     *   4) başvuru, protokol numarası ve geliş zamanı verilen yapıcıyla oluşturulur,
     *   5) triyaj, durum, doktor, yatak gibi kayıtlı değerler kayitliDurumuYukle ile yüklenir.
     *
     * @param satir           dosyadan okunan satır
     * @param hastalar        önceden okunmuş hastalar
     * @param personelListesi önceden okunmuş personel
     * @return satırdaki başvuru
     * @throws GecersizVeriHatasi alan sayısı ya da bir değer yanlışsa, alanlar birbiriyle
     *                            çelişiyorsa, hasta veya doktor bulunamazsa
     */
    private Basvuru satirdanBasvuru(String satir, ArrayList<Hasta> hastalar,
                                    ArrayList<Personel> personelListesi) throws GecersizVeriHatasi {
        String[] alan = alanlaraAyir(satir, ALAN_SAYISI);
        int protokolNo = tamSayiOku("Protokol no", alan[0]);
        Hasta hasta = hastaBul(alan[1], hastalar);
        Date gelisZamani = tarihOku("Geliş zamanı", alan[2]);
        String sikayet = alan[3];
        int gelisSekli = tamSayiOku("Geliş şekli", alan[4]);
        int triyajKodu = tamSayiOku("Triyaj kodu", alan[5]);
        int durum = tamSayiOku("Durum", alan[6]);
        Doktor doktor = doktorBul(alan[7], personelListesi);
        int yatakNo = tamSayiOku("Yatak no", alan[8]);
        String taniNotu = alan[9];
        VitalBulgu vital = VitalBulgu.metindenOlustur(alan[10]);
        Date cikisZamani = tarihOku("Çıkış zamanı", alan[11]);

        if (protokolNo < 1) {
            throw new GecersizVeriHatasi("Protokol no", alan[0], "1'den küçük olamaz");
        }
        if (triyajKodu != Triyaj.YAPILMADI && !Triyaj.gecerliMi(triyajKodu)) {
            throw new GecersizVeriHatasi("Triyaj kodu", alan[5], "0 ile 5 arasında olmalı");
        }
        if (durum < Durum.TRIYAJ_BEKLIYOR || durum > Durum.YATIS) {
            throw new GecersizVeriHatasi("Durum", alan[6], "tanımlı bir durum kodu olmalı");
        }
        if (yatakNo < 0) {
            throw new GecersizVeriHatasi("Yatak no", alan[8], "negatif olamaz");
        }
        tutarlilikDenetle(durum, triyajKodu, gelisSekli, doktor, yatakNo, cikisZamani);

        // Yapıcı geliş şeklini, geliş zamanını ve şikâyeti denetler.
        Basvuru basvuru = new Basvuru(protokolNo, hasta, gelisZamani, sikayet, gelisSekli);
        basvuru.kayitliDurumuYukle(triyajKodu, durum, vital, doktor, yatakNo, taniNotu, cikisZamani);
        return basvuru;
    }

    /**
     * Satırdaki değerlerin, başvurunun geçiş kurallarıyla elde edilebilecek bir durumu
     * gösterip göstermediğine bakar. Elle düzeltilmiş ya da yarım kalmış bir satır, yalnızca
     * kurallara uyan metotlarla (triyajUygula, muayeneyeAl ...) ulaşılamayacak bir durum
     * yazabilir; ör. triyajsız ama muayene bekleyen başvuru, triyaj kodu 0 olduğu için
     * Kırmızı 1'den önce çağrılırdı.
     *
     * @param durum       satırdaki durum kodu
     * @param triyajKodu  satırdaki triyaj kodu
     * @param gelisSekli  satırdaki geliş şekli
     * @param doktor      satırdaki sicil numarasıyla bulunan doktor; yoksa null
     * @param yatakNo     satırdaki yatak numarası
     * @param cikisZamani satırdaki çıkış zamanı; yoksa null
     * @throws GecersizVeriHatasi değerler birbiriyle çelişiyorsa
     */
    private static void tutarlilikDenetle(int durum, int triyajKodu, int gelisSekli, Doktor doktor,
                                          int yatakNo, Date cikisZamani) throws GecersizVeriHatasi {
        String durumAdi = Durum.adiniVer(durum);
        // Triyaj bekleyenin kodu 0'dır; triyajı geçmiş başvurunun kodu beş düzeyden biridir.
        if (durum == Durum.TRIYAJ_BEKLIYOR && triyajKodu != Triyaj.YAPILMADI) {
            throw new GecersizVeriHatasi("Triyaj kodu", String.valueOf(triyajKodu), durumAdi + " başvuruda 0 olmalı");
        }
        if (durum != Durum.TRIYAJ_BEKLIYOR && !Triyaj.gecerliMi(triyajKodu)) {
            throw new GecersizVeriHatasi("Triyaj kodu", String.valueOf(triyajKodu), durumAdi + " başvuruda 1 ile 5 arasında olmalı");
        }
        // Tebliğ madde 8/5: ambulansla gelen hasta yeşil alana alınmaz.
        if (gelisSekli == Basvuru.AMBULANS && triyajKodu == Triyaj.YESIL) {
            throw new GecersizVeriHatasi("Triyaj kodu", String.valueOf(triyajKodu), "ambulansla gelen hasta yeşil olamaz");
        }
        // Muayeneye alınmış (muayenede, gözlemde ya da kapanmış) başvurunun doktoru vardır.
        boolean muayeneEdildi = durum == Durum.MUAYENEDE || durum == Durum.GOZLEMDE || Durum.kapaliMi(durum);
        if (muayeneEdildi && doktor == null) {
            throw new GecersizVeriHatasi("Doktor sicil no", "", durumAdi + " başvuruda boş olamaz");
        }
        // Yalnızca gözlemdeki başvurunun yatağı vardır (0 "yatak yok" demektir).
        if (durum == Durum.GOZLEMDE && yatakNo < 1) {
            throw new GecersizVeriHatasi("Yatak no", String.valueOf(yatakNo), "gözlemdeki başvuruda 1 ya da büyük olmalı");
        }
        if (durum != Durum.GOZLEMDE && yatakNo != 0) {
            throw new GecersizVeriHatasi("Yatak no", String.valueOf(yatakNo), durumAdi + " başvuruda 0 olmalı");
        }
        // Çıkış zamanı yalnızca kapanmış başvuruda vardır.
        if (Durum.kapaliMi(durum) && cikisZamani == null) {
            throw new GecersizVeriHatasi("Çıkış zamanı", "", "kapanmış başvuruda boş olamaz");
        }
        if (!Durum.kapaliMi(durum) && cikisZamani != null) {
            throw new GecersizVeriHatasi("Çıkış zamanı", String.valueOf(cikisZamani.getTime()), "açık başvuruda boş olmalı");
        }
    }

    /**
     * Listede verilen T.C. numaralı hastayı arar.
     *
     * @param tcNo     dosyadaki hasta T.C. numarası
     * @param hastalar önceden okunmuş hastalar
     * @return bulunan hasta
     * @throws GecersizVeriHatasi hasta dosyasında böyle bir hasta yoksa
     */
    private static Hasta hastaBul(String tcNo, ArrayList<Hasta> hastalar) throws GecersizVeriHatasi {
        for (int i = 0; i < hastalar.size(); i++) {
            if (hastalar.get(i).getTcNo().equals(tcNo)) {
                return hastalar.get(i);
            }
        }
        throw new GecersizVeriHatasi("Hasta T.C. no", tcNo, "hasta dosyasında böyle bir hasta yok");
    }

    /**
     * Listede verilen sicil numaralı doktoru arar.
     *
     * @param sicilNo         boşsa başvuruya henüz doktor atanmamış demektir
     * @param personelListesi önceden okunmuş personel
     * @return bulunan doktor; sicil numarası boşsa null
     * @throws GecersizVeriHatasi böyle bir doktor yoksa
     */
    private static Doktor doktorBul(String sicilNo, ArrayList<Personel> personelListesi)
            throws GecersizVeriHatasi {
        if (sicilNo.isEmpty()) {
            return null;
        }
        for (int i = 0; i < personelListesi.size(); i++) {
            Personel personel = personelListesi.get(i);
            // Sicil numarası tutsa bile nesne bir hemşire olabilir; önce türü sınanır,
            // sonra Doktor türüne dönüştürülür.
            if (personel instanceof Doktor && personel.getSicilNo().equals(sicilNo)) {
                return (Doktor) personel;
            }
        }
        throw new GecersizVeriHatasi("Doktor sicil no", sicilNo, "personel dosyasında böyle bir doktor yok");
    }
}

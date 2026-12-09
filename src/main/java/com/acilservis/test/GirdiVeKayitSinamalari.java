package com.acilservis.test;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Hasta;
import com.acilservis.model.Kaydedilebilir;
import com.acilservis.model.Kisi;
import com.acilservis.model.Raporlanabilir;
import com.acilservis.pano.KlasorKaynagi;
import com.acilservis.veri.IkiAsamaliKayit;
import com.acilservis.veri.KurulumDenetimi;
import com.acilservis.yonetim.AcilServisYonetimi;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;

/*
 * DOSYA  : GirdiVeKayitSinamalari.java
 * GÖREVİ : Son eklenen kuralların sınamaları: yapıştırılan metindeki görünmeyen satır ayırıcıların
 *          (U+2028, U+0085) ve sekmenin temizlenmesi, ad kuralı ve uzunluk sınırları, arayüz türünden
 *          değişken ve arayüze dönüşüm (Kisi -> Raporlanabilir), kan grubu listesinin Arrays.asList
 *          ile kurulması, kimlik bağlamada ArrayList.set, kurulum denetiminin deneme dosyasını
 *          silmesi, konsolun erken yetki uyarısı ve printf'li bekleme listesi, kayıt sürerken
 *          panonun okumayı ertelemesi. TestCalistirici 45. grup olarak çağırır.
 * KAVRAM : Arayüz türünden değişken ve arayüze dönüşüm (casting) ->
 *          "((Raporlanabilir) kisiler[i]).raporSatiri()"; slayttaki SekilTest örneğinin karşılığı
 *                                                                  JavaInterface s.8, Slide04 s.20, s.35
 * KAVRAM : instanceof -> dönüşümden önce nesnenin arayüzü uygulayıp uygulamadığı sınanır  Slide02 s.37
 * KAVRAM : try-catch ile beklenen istisnanın gerçekten atıldığını sınama   Slide03 s.18-19
 * İLİŞKİ : TestCalistirici (denetle, yeniSistem, tcNo, getTestKlasoru, konsoluCalistir, kacKez),
 *          model, veri, pano ve konsol paketleri.
 * NEDEN  : Bu sınamalar bir hatanın yeniden çıkmasını önler: ör. U+2028'li bir şikâyet bir
 *          zamanlar kayıt başarılı görünürken program yeniden açılınca kayboluyordu.
 */
final class GirdiVeKayitSinamalari {

    /** Varsayılan personelin şifresi. */
    private static final String SIFRE = TestCalistirici.SIFRE;

    /** Yalnızca static metot taşır; nesnesi oluşturulmaz. */
    private GirdiVeKayitSinamalari() {
    }

    /**
     * Sayaca sonuç yazar (kısa yazım için).
     *
     * @param aciklama sınamanın açıklaması
     * @param kosul    sınama geçtiyse true
     */
    private static void denetle(String aciklama, boolean kosul) {
        TestCalistirici.denetle(aciklama, kosul);
    }

    /**
     * 45. grubun bütün sınamalarını sırayla çalıştırır.
     *
     * @throws AcilServisHatasi hazırlık işlemlerinden biri beklenmedik biçimde reddedilirse
     * @throws IOException      sınama dosyası hazırlanamaz ya da okunamazsa
     */
    static void sinamalariCalistir() throws AcilServisHatasi, IOException {
        temizlemeSinamalari();
        adKuraliSinamalari();
        arayuzSinamalari();
        kimlikBaglamaSinamalari();
        kurulumDenetimiSinamalari();
        konsolSinamalari();
        panoErtelemeSinamalari();
    }

    /**
     * temizle(): satır ayırıcılar ve sekme boşluk olur, ayraç virgül olur; U+2028 içeren şikâyet
     * dosyaya yazılıp yeniden okununca başvuru kaybolmaz.
     *
     * @throws AcilServisHatasi hazırlık işlemi reddedilirse
     */
    private static void temizlemeSinamalari() throws AcilServisHatasi {
        String temiz = Kaydedilebilir.temizle("baş ağrısı\u0085ve\tbulantı;kusma ");
        denetle("temizle: U+2028, U+0085, U+2029 ve sekme boşluk olur, \";\" virgül olur",
                temiz.equals("baş ağrısı ve bulantı,kusma"));

        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("girdi-temizleme");
        yonetim.girisYap("gokhan", SIFRE);
        int no = yonetim.hastaKaydet(TestCalistirici.tcNo(1201), "Elif", "Yılmaz", "baş ağrısı",
                Basvuru.AYAKTAN).getProtokolNo();
        yonetim.kapat();

        AcilServisYonetimi ikinci = TestCalistirici.yeniSistem("girdi-temizleme");
        ikinci.girisYap("elif", SIFRE);
        Basvuru okunan = ikinci.basvuruBul(no);
        denetle("U+2028 içeren şikâyet yeniden yüklenince kaybolmaz, satır bölünmez",
                okunan.getSikayet().equals("baş ağrısı") && ikinci.getYuklemeUyarilari().isEmpty());
        ikinci.kapat();
    }

    /**
     * Ad kuralı: harf, boşluk, tire, kesme işareti ve nokta; 50 karakter sınırı; şikâyet 500 karakter.
     */
    private static void adKuraliSinamalari() {
        denetle("Ad kuralı: \"Ayşe Nur\", \"Kaya-Demir\", \"D'Souza\" ve \"M. Ali\" kabul edilir",
                adKabulMu("Ayşe Nur") && adKabulMu("Kaya-Demir") && adKabulMu("D'Souza") && adKabulMu("M. Ali"));
        denetle("Ad kuralı: \"!!\", emoji, \";\" ve \"<b>\" içeren ad reddedilir",
                !adKabulMu("!!") && !adKabulMu("Ali😀") && !adKabulMu("Yıl;maz") && !adKabulMu("<b>Ali"));
        String uzun = "";
        for (int i = 0; i < Kisi.AD_EN_UZUN + 1; i++) {
            uzun = uzun + "a";
        }
        denetle("Ad kuralı: " + (Kisi.AD_EN_UZUN + 1) + " karakterlik ad reddedilir, hata alanı \"Ad\"",
                !adKabulMu(uzun) && reddedilenAlan(uzun).equals("Ad"));

        String uzunMetin = "";
        for (int i = 0; i < Kaydedilebilir.METIN_EN_UZUN + 1; i++) {
            uzunMetin = uzunMetin + "x";
        }
        boolean reddedildi = false;
        try {
            new Basvuru(new Hasta(TestCalistirici.tcNo(1202), "Elif", "Yılmaz"), uzunMetin, Basvuru.AYAKTAN);
        }
        catch (GecersizVeriHatasi ex) {
            reddedildi = ex.getAlanAdi().equals("Şikâyet");
        }
        denetle("Şikâyet " + Kaydedilebilir.METIN_EN_UZUN + " karakterden uzunsa reddedilir", reddedildi);
    }

    /**
     * @param ad denenecek ad
     * @return Hasta bu adla oluşturulabiliyorsa true
     */
    private static boolean adKabulMu(String ad) {
        return reddedilenAlan(ad).isEmpty();
    }

    /**
     * @param ad denenecek ad
     * @return ad reddedilirse hatanın alan adı; kabul edilirse boş metin
     */
    private static String reddedilenAlan(String ad) {
        try {
            new Hasta(TestCalistirici.tcNo(1203), ad, "Kaya");
            return "";
        }
        catch (GecersizVeriHatasi ex) {
            return ex.getAlanAdi();
        }
    }

    /**
     * Arayüz türünden değişken ve arayüze dönüşüm. Kisi dizisinde hasta da personel de durur;
     * yalnızca Personel Raporlanabilir'i uygular. Slayttaki "((Cizilebilir) ucgen).ciz()" gibi,
     * Kisi türündeki değişken önce instanceof ile sınanır, sonra arayüze dönüştürülür.
     * Kan grubu listesinin (Arrays.asList) geçerli ve geçersiz değeri de burada sınanır.
     *
     * @throws GecersizVeriHatasi örnek kişiler oluşturulamazsa
     */
    private static void arayuzSinamalari() throws GecersizVeriHatasi {
        Kisi[] kisiler = {
                new Hasta(TestCalistirici.tcNo(1204), "Deniz", "Kaya"),
                new Doktor(TestCalistirici.tcNo(1205), "Elif", "Aydın", "D-120", "elif120", SIFRE, "Acil tıp")
        };
        int raporlanabilir = 0;
        String satir = "";
        for (int i = 0; i < kisiler.length; i++) {
            if (kisiler[i] instanceof Raporlanabilir) {
                // Kisi türünde değişken arayüz türüne dönüştürülür; raporSatiri ancak böyle çağrılır.
                satir = ((Raporlanabilir) kisiler[i]).raporSatiri();
                raporlanabilir++;
            }
        }
        denetle("Arayüze dönüşüm: Kisi dizisinde yalnızca Doktor Raporlanabilir'dir, raporSatiri çağrılır",
                raporlanabilir == 1 && satir.contains("Elif Aydın"));

        // Arayüz türünden değişken: Hasta da Doktor da Kaydedilebilir'dir (DosyaDeposu.satirEkle aynı türü alır).
        Kaydedilebilir kayit = kisiler[1];
        denetle("Arayüz türünden değişken: Kaydedilebilir değişkende Doktor kendi satırını üretir",
                kayit.dosyaSatirinaCevir().startsWith("DOKTOR"));

        Hasta hasta = (Hasta) kisiler[0];
        boolean gecerliKabul;
        boolean gecersizRed = false;
        hasta.setKanGrubu("AB Rh-");
        gecerliKabul = hasta.getKanGrubu().equals("AB Rh-");
        try {
            hasta.setKanGrubu("C Rh+");
        }
        catch (GecersizVeriHatasi ex) {
            gecersizRed = true;
        }
        denetle("Kan grubu Arrays.asList ile kurulan listede aranır: \"AB Rh-\" kabul, \"C Rh+\" ret",
                gecerliKabul && gecersizRed && hasta.getKanGrubu().equals("AB Rh-"));
    }

    /**
     * Kimlik bağlama: geçici kaydın başka başvurusu yoksa yeni hasta, listede onun yerine konur
     * (ArrayList.set); geçici kayıt listeden çıkar, hasta sayısı değişmez.
     *
     * @throws AcilServisHatasi hazırlık işlemi reddedilirse
     */
    private static void kimlikBaglamaSinamalari() throws AcilServisHatasi {
        AcilServisYonetimi yonetim = TestCalistirici.yeniSistem("girdi-kimlik");
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TestCalistirici.tcNo(1206), "Mert", "Ünal", "Öksürük", Basvuru.AYAKTAN);
        Basvuru kb = yonetim.kimligiBilinmeyenKaydet(40, "Erkek", "Mavi mont", "Bilinci kapalı", Basvuru.AMBULANS);
        int oncekiSayi = yonetim.getHastaListesi().size();
        int geciciYeri = yonetim.getHastaListesi().indexOf(kb.getHasta());
        String tc = TestCalistirici.tcNo(1207);
        yonetim.kimlikBagla(kb.getProtokolNo(), tc, "Can", "Demir", null, null);
        ArrayList<Hasta> sonra = yonetim.getHastaListesi();
        denetle("Kimlik bağlama: yeni hasta geçici kaydın listedeki yerine konur (set), sayı değişmez",
                sonra.size() == oncekiSayi && sonra.get(geciciYeri).getTcNo().equals(tc));
        yonetim.kapat();
    }

    /**
     * Kurulum denetimi: deneme dosyası yazılıp okunur ve silinir; klasör yerine dosya varsa
     * VeriDosyasiHatasi atılır ve mesaj tam yolu söyler.
     *
     * @throws IOException engel dosyası yazılamazsa
     */
    private static void kurulumDenetimiSinamalari() throws IOException {
        File klasor = new File(TestCalistirici.getTestKlasoru(), "girdi-kurulum");
        long boyut = -1;
        try {
            boyut = new KurulumDenetimi(klasor).calistir();
        }
        catch (VeriDosyasiHatasi ex) {
            boyut = -1;
        }
        denetle("Kurulum denetimi: deneme dosyası yazılıp aynen okunur, sonra silinir",
                boyut > 0 && !new File(klasor, KurulumDenetimi.DOSYA_ADI).exists());

        File engel = new File(TestCalistirici.getTestKlasoru(), "girdi-kurulum-engel");
        TestCalistirici.dosyayaYaz(engel, new String[] {"klasör değil"});
        String mesaj = "";
        try {
            new KurulumDenetimi(engel).calistir();
        }
        catch (VeriDosyasiHatasi ex) {
            mesaj = ex.getMessage();
        }
        denetle("Kurulum denetimi: veri klasörü yerine dosya varsa hata atılır, mesaj tam yolu söyler",
                mesaj.contains(engel.getAbsolutePath()));
    }

    /**
     * Konsol: hemşire "Hasta kaydı"nı seçince sorular sorulmadan yetki uyarısı yazılır; bekleme
     * listesi printf ile iki haneye hizalı yazılır.
     *
     * @throws AcilServisHatasi hazırlık işlemi reddedilirse
     * @throws IOException      çıktı dosyası yazılamaz ya da okunamazsa
     */
    private static void konsolSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(TestCalistirici.getTestKlasoru(), "girdi-konsol");
        AcilServisYonetimi hazirlik = new AcilServisYonetimi(klasor);
        hazirlik.veriyiYukle();
        hazirlik.girisYap("gokhan", SIFRE);
        hazirlik.hastaKaydet(TestCalistirici.tcNo(1208), "Selin", "Uçar", "Baş dönmesi", Basvuru.AYAKTAN);
        hazirlik.kapat();

        String cikti = TestCalistirici.konsoluCalistir(klasor, "isil\n1234\n2\n4\n0\n", "girdi-konsol.txt");
        denetle("Konsol: hemşire hasta kaydını seçince soru sorulmadan \"kayıt görevlisi yapar\" yazılır",
                cikti.contains("Bu işlemi kayıt görevlisi yapar") && !cikti.contains("T.C. kimlik no:"));
        denetle("Konsol: bekleme listesi printf ile yazılır (\" 1. Protokol\", sıra iki haneye hizalı)",
                cikti.contains("\n 1. Protokol ") && TestCalistirici.kacKez(cikti, "Selin Uçar") == 1);
    }

    /**
     * Pano: klasörde kaydın ara dosyası (kayit.onay) varken okuma ertelenir, önceki veri kalır;
     * en çok EN_FAZLA_ERTELEME tur sonra yine okunur.
     *
     * @throws AcilServisHatasi hazırlık işlemi reddedilirse
     * @throws IOException      ara dosya yazılamazsa
     */
    private static void panoErtelemeSinamalari() throws AcilServisHatasi, IOException {
        File klasor = new File(TestCalistirici.getTestKlasoru(), "girdi-pano");
        AcilServisYonetimi yonetim = new AcilServisYonetimi(klasor);
        yonetim.veriyiYukle();
        yonetim.girisYap("gokhan", SIFRE);
        yonetim.hastaKaydet(TestCalistirici.tcNo(1209), "Ada", "Kurt", "Karın ağrısı", Basvuru.AYAKTAN);

        KlasorKaynagi kaynak = new KlasorKaynagi(klasor);
        int ilk = kaynak.panoVerisiVer(new Date()).satirSayisi();
        // Yeni bir hasta kaydedilir; sonra kaydın ortası taklit edilir: ara dosya (kayit.onay) klasörde.
        yonetim.hastaKaydet(TestCalistirici.tcNo(1210), "Efe", "Kara", "Öksürük", Basvuru.AYAKTAN);
        File onay = new File(klasor, IkiAsamaliKayit.ONAY_DOSYASI_ADI);
        TestCalistirici.dosyayaYaz(onay, new String[] {"sınama"});
        // Dosya zamanı aynı milisaniyeye düşmesin diye zaman bir saniye ileri alınır.
        File basvurular = new File(klasor, "basvurular.txt");
        basvurular.setLastModified(basvurular.lastModified() + 1000);
        int ertelenmis = kaynak.panoVerisiVer(new Date()).satirSayisi();
        boolean surerken = kaynak.kayitSuruyorMu();
        for (int i = 0; i < KlasorKaynagi.EN_FAZLA_ERTELEME; i++) {
            kaynak.panoVerisiVer(new Date());
        }
        int sonunda = kaynak.panoVerisiVer(new Date()).satirSayisi();
        onay.delete();
        yonetim.kapat();
        denetle("Pano: kayıt sürerken (kayit.onay var) okuma ertelenir, önceki liste kalır",
                surerken && ertelenmis == ilk);
        denetle("Pano: ara dosya kalırsa en çok " + KlasorKaynagi.EN_FAZLA_ERTELEME + " tur sonra yine okunur",
                sonunda == ilk + 1);
    }
}

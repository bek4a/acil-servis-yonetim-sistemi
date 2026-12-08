package com.acilservis.yonetim;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YatakDoluHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Doktor;
import com.acilservis.model.Durum;
import com.acilservis.model.Hasta;
import com.acilservis.model.Personel;
import com.acilservis.model.Triyaj;
import com.acilservis.model.VitalBulgu;

import java.util.Random;

/*
 * DOSYA  : OrnekVeriUretici.java
 * GÖREVİ : Uygulamayı gerçek hasta bilgisi kullanmadan gösterebilmek için uydurma hasta ve
 *          başvuru üretir. Adlar, soyadlar ve şikâyetler sabit dizilerden rastgele seçilir;
 *          T.C. numaraları rastgele ama denetim haneleri doğru olarak hesaplanır.
 * KAVRAM : Random sınıfı; aynı tohum (seed) her seferinde aynı sayı dizisini üretir   Slide01 s.38-39
 * KAVRAM : Dizi -> sayısı belli, değişmeyen seçenekler dizide tutulur      Slide01 s.89, NYP_Hafta3.1 s.6
 * KAVRAM : Aşırı yüklü yapıcılar ve this(...)                             Slide01 s.62-66
 * İLİŞKİ : AcilServisYonetimi (üretilen başvurular ornekBasvuruEkle ve yatakAta ile eklenir),
 *          Kisi.tcNoGecerliMi ile aynı denetim hanesi kuralı
 * NEDEN  : Ad ve soyadlar yaygın Türkçe adlardan rastgele birleştirilir; gerçek bir kişiye ait değildir.
 *          T.C. numaraları rastgeledir; denetim haneleri doğru olduğu için gerçek bir numaraya
 *          denk gelebilir, ama hiçbir kişiyle eşleştirilmez, yalnızca gösterim içindir.
 */
public class OrnekVeriUretici {

    private static final String[] ADLAR = {
            "Ayşe", "Mehmet", "Zeynep", "Mustafa", "Elif", "Ahmet", "Fatma", "Emre", "Büşra", "Can",
            "Şule", "Oğuz", "Gülşen", "İbrahim", "Özge", "Uğur", "Ceren", "Barış", "Ilgaz", "Çiğdem"
    };

    private static final String[] SOYADLAR = {
            "Yılmaz", "Kaya", "Demir", "Şahin", "Çelik", "Yıldız", "Öztürk", "Aydın", "Arslan", "Doğan",
            "Kılıç", "Aslan", "Çetin", "Koç", "Kurt", "Özdemir", "Ünal", "Güneş", "Erdoğan", "Işık"
    };

    private static final String[] SIKAYETLER = {
            "Göğüs ağrısı", "Nefes darlığı", "Karın ağrısı", "Baş ağrısı", "Yüksek ateş", "Baş dönmesi",
            "Bilek burkulması", "Kesik yarası", "Bulantı ve kusma", "Boğaz ağrısı", "Sırt ağrısı",
            "Alerjik döküntü", "Çarpıntı", "Düşme sonrası kalça ağrısı", "İshal"
    };

    private static final String[] TANILAR = {
            "Kas ağrısı; istirahat önerildi", "Üst solunum yolu enfeksiyonu", "Gastroenterit",
            "Yumuşak doku travması", "Gerilim tipi baş ağrısı", "Yara dikildi, pansuman önerildi"
    };

    private Random rastgele;

    /** Her çalıştırmada farklı veri üretir (tohum, o anki zamandan alınır). */
    public OrnekVeriUretici() {
        this(System.currentTimeMillis());
    }

    /**
     * Aynı tohumla her seferinde aynı veriyi üretir; sınamalarda sonucun tekrarlanabilmesi için.
     *
     * @param tohum Random nesnesinin başlangıç değeri
     */
    public OrnekVeriUretici(long tohum) {
        rastgele = new Random(tohum);
    }

    /**
     * İlk dokuz hanesi verilen numaranın iki denetim hanesini hesaplar ve 11 haneli
     * T.C. kimlik numarasını döndürür. Kural Kisi.tcNoGecerliMi ile aynıdır:
     *   10. hane = ((1,3,5,7,9. hanelerin toplamı x 7) - (2,4,6,8. hanelerin toplamı)) mod 10
     *   11. hane = ilk 10 hanenin toplamı mod 10
     *
     * @param ilkDokuzHane ilk hanesi 0 olmayan, dokuz rakamdan oluşan metin
     * @return 11 haneli, denetim haneleri doğru numara
     * @throws IllegalArgumentException metin dokuz rakam değilse ya da ilk hane 0 ise (program hatası)
     */
    public static String tcNoTamamla(String ilkDokuzHane) {
        if (ilkDokuzHane == null || ilkDokuzHane.length() != 9) {
            throw new IllegalArgumentException("Dokuz hane bekleniyordu: " + ilkDokuzHane);
        }
        int[] hane = new int[9];
        for (int i = 0; i < 9; i++) {
            char c = ilkDokuzHane.charAt(i);
            if (c < '0' || c > '9') {
                throw new IllegalArgumentException("Yalnızca rakam olmalı: " + ilkDokuzHane);
            }
            hane[i] = c - '0';
        }
        // Kisi.tcNoGecerliMi 0 ile başlayan numarayı reddeder; böyle numara üretilmesin.
        if (hane[0] == 0) {
            throw new IllegalArgumentException("İlk hane 0 olamaz: " + ilkDokuzHane);
        }
        int tekler = hane[0] + hane[2] + hane[4] + hane[6] + hane[8];
        int ciftler = hane[1] + hane[3] + hane[5] + hane[7];
        // % işleci negatif sonuç verebildiği için 10 eklenip yeniden mod alınır.
        int onuncu = ((tekler * 7 - ciftler) % 10 + 10) % 10;
        int ilkOnToplami = onuncu;
        for (int i = 0; i < 9; i++) {
            ilkOnToplami += hane[i];
        }
        int onBirinci = ilkOnToplami % 10;
        return ilkDokuzHane + onuncu + onBirinci;
    }

    /**
     * @return rastgele, denetim haneleri doğru bir T.C. kimlik numarası
     */
    public String tcNoUret() {
        // İlk hane 1-9 arası olmalı; nextInt(9) 0-8 verir, 1 eklenir.
        String ilkDokuz = String.valueOf(rastgele.nextInt(9) + 1);
        for (int i = 1; i < 9; i++) {
            ilkDokuz = ilkDokuz + rastgele.nextInt(10);
        }
        return tcNoTamamla(ilkDokuz);
    }

    /**
     * @return rastgele ad, soyad ve T.C. numarasıyla uydurma hasta
     * @throws GecersizVeriHatasi üretilen değer kurala uymazsa (beklenmez)
     */
    public Hasta hastaUret() throws GecersizVeriHatasi {
        String ad = ADLAR[rastgele.nextInt(ADLAR.length)];
        String soyad = SOYADLAR[rastgele.nextInt(SOYADLAR.length)];
        Hasta hasta = new Hasta(tcNoUret(), ad, soyad);
        hasta.setKanGrubu(Hasta.KAN_GRUPLARI[rastgele.nextInt(Hasta.KAN_GRUPLARI.length)]);
        return hasta;
    }

    /**
     * Giriş sınırlarının içinde, olağan ile hafif bozuk arasında değişen ölçümler üretir.
     *
     * @return rastgele vital bulgu
     * @throws GecersizVeriHatasi üretilen değer sınır dışına çıkarsa (beklenmez)
     */
    public VitalBulgu vitalBulguUret() throws GecersizVeriHatasi {
        // Ateş 36.0 ile 40.5 arası, ondalık bir hane: önce 360-405 arası tam sayı, sonra 10'a bölünür.
        double ates = (360 + rastgele.nextInt(46)) / 10.0;
        int nabiz = 55 + rastgele.nextInt(85);
        int sistolik = 85 + rastgele.nextInt(105);
        // Küçük tansiyon büyükten 40-60 eksik: her zaman ondan küçük ve en az 25 kalır.
        int diyastolik = sistolik - 40 - rastgele.nextInt(21);
        int solunum = 12 + rastgele.nextInt(18);
        int spo2 = 88 + rastgele.nextInt(13);
        return new VitalBulgu(ates, nabiz, sistolik, diyastolik, solunum, spo2);
    }

    /**
     * Yeni bir hasta ve onun triyaj bekleyen başvurusunu üretir. Başvuru sisteme eklenmez.
     *
     * @return triyaj bekleyen uydurma başvuru
     * @throws GecersizVeriHatasi üretilen değer kurala uymazsa (beklenmez)
     */
    public Basvuru basvuruUret() throws GecersizVeriHatasi {
        Hasta hasta = hastaUret();
        String sikayet = SIKAYETLER[rastgele.nextInt(SIKAYETLER.length)];
        // Dört başvurudan biri ambulansla gelsin.
        int gelisSekli = Basvuru.AYAKTAN;
        if (rastgele.nextInt(4) == 0) {
            gelisSekli = Basvuru.AMBULANS;
        }
        return new Basvuru(hasta, sikayet, gelisSekli);
    }

    /**
     * Örnek veride kullanılacak triyaj düzeyini seçer: ölçümden gelen öneri; öneri yoksa
     * (ölçümler hiçbir kurala uymuyorsa) Yeşil. Ambulansla gelen hastaya yeşil verilmez,
     * Sarı kategori 2 seçilir (Tebliğ madde 8/5). Gerçek kullanımda düzeyi personel seçer;
     * bu metot yalnızca uydurma veri içindir.
     * static: nesnenin alanlarını kullanmaz; PanoTanitimi de nesne oluşturmadan çağırır.
     *
     * @param vital      ölçülen değerler
     * @param gelisSekli Basvuru.AYAKTAN ya da Basvuru.AMBULANS
     * @return beş düzeyden biri
     */
    public static int ornekTriyajKodu(VitalBulgu vital, int gelisSekli) {
        int kod = AcilServisYonetimi.triyajOner(vital);
        if (kod == Triyaj.YAPILMADI) {
            kod = Triyaj.YESIL;
        }
        if (kod == Triyaj.YESIL && gelisSekli == Basvuru.AMBULANS) {
            kod = Triyaj.SARI_2;
        }
        return kod;
    }

    /**
     * Sisteme farklı aşamalarda adet kadar uydurma başvuru ekler: triyaj bekleyen, muayene
     * bekleyen, muayenede, gözlemde ve taburcu edilmiş.
     * Oturumu yönetici bir doktor açmış olmalıdır (ilk açılıştaki "elif" kullanıcısı gibi):
     * ekleme yönetici yetkisi, muayene ve gözlem doktor yetkisi ister.
     * AKIŞ (her başvuru için):
     *   1) başvuru üretilir, aşama rastgele seçilir (0-4),
     *   2) aşama 1 ve üstünde vital bulgu ölçülür, triyaj önerisi uygulanır (öneri yoksa Yeşil),
     *   3) aşama 2 ve üstünde aktif doktor muayeneye alır, aşama 4'te taburcu eder,
     *   4) başvuru sisteme eklenir; aşama 3'te ilk boş yatağa yatırılır (yatak yoksa muayenede kalır).
     *
     * @param yonetim doldurulacak sistem
     * @param adet    eklenecek başvuru sayısı
     * @return gerçekten eklenen başvuru sayısı (aynı T.C. numarası denk gelirse eksik olabilir)
     * @throws YetkisizIslemHatasi aktif kullanıcı yönetici bir doktor değilse
     * @throws AcilServisHatasi    ekleme sırasında başka bir hata olursa
     */
    public int sistemiDoldur(AcilServisYonetimi yonetim, int adet) throws AcilServisHatasi {
        Personel aktif = yonetim.getAktifPersonel();
        if (!(aktif instanceof Doktor) || !aktif.isYonetici()) {
            throw new YetkisizIslemHatasi("Örnek veriyi yalnızca yönetici doktor ekleyebilir");
        }
        Doktor doktor = (Doktor) aktif;
        int eklenen = 0;
        for (int i = 0; i < adet; i++) {
            Basvuru basvuru = basvuruUret();
            int asama = rastgele.nextInt(5);
            if (asama >= 1) {
                VitalBulgu vital = vitalBulguUret();
                basvuru.triyajUygula(ornekTriyajKodu(vital, basvuru.getGelisSekli()), vital);
            }
            if (asama >= 2) {
                basvuru.muayeneyeAl(doktor);
            }
            if (asama == 4) {
                basvuru.kapat(Durum.TABURCU, TANILAR[rastgele.nextInt(TANILAR.length)]);
            }
            try {
                yonetim.ornekBasvuruEkle(basvuru);
                eklenen++;
            }
            catch (GecersizVeriHatasi ex) {
                // Rastgele T.C. numarası kayıtlı bir hastaya denk geldiyse bu başvuru atlanır.
                System.out.println("Örnek başvuru eklenmedi: " + ex.getMessage());
                continue;
            }
            if (asama == 3) {
                try {
                    yonetim.yatakAta(basvuru.getProtokolNo());
                }
                catch (YatakDoluHatasi ex) {
                    // Boş yatak kalmadıysa hasta muayenede kalır.
                }
            }
        }
        return eklenen;
    }
}

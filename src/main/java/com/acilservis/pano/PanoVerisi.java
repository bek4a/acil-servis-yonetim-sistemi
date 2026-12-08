package com.acilservis.pano;

import com.acilservis.model.Basvuru;
import com.acilservis.model.Durum;
import com.acilservis.model.Oran;
import com.acilservis.model.Triyaj;
import com.acilservis.model.Yatak;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

/*
 * DOSYA  : PanoVerisi.java
 * GÖREVİ : Bekleme panosunda o an gösterilecek her şeyi pencereden bağımsız olarak hazırlar:
 *          sıralı satırlar, renk başına bekleyen sayıları, yatak doluluğu. Ekranı çizen
 *          sınıflar hesap yapmaz, yalnızca bu nesneyi okur.
 * KAVRAM : ArrayList ve klasik for döngüsü                             Slide01 s.81-88
 * KAVRAM : Comparable -> bekleme sırası Basvuru.compareTo ile kurulur; slayttaki
 *          Arrays.sort'un ArrayList için olanı Collections.sort kullanılır  Slide04 s.23-28
 * KAVRAM : Nesne dizisi (Yatak[]) üzerinde dolaşma                      Slide01 s.70-73
 * KAVRAM : static metot -> adiMaskele nesne oluşturmadan çağrılır       Slide01 s.41-43
 * İLİŞKİ : Girdi: Basvuru listesi ve Yatak dizisi (KlasorKaynagi ya da PanoTanitimi verir).
 *          Çıktı: PanoSatiri listesi; BeklemePanosu, ListePaneli, SayacKutusu, YatakPaneli okur.
 * NEDEN  : Hesap ile çizim ayrı tutuldu: sınama (TestCalistirici) pencere açmadan bu
 *          sınıfın sonuçlarını denetleyebilir.
 * NEDEN  : Pano herkesin gördüğü bir ekrandır. Hastanın adı baş harfleri dışında gizlenir;
 *          T.C. numarası ve şikâyet (sağlık bilgisi) panoya hiç konmaz.
 */
public class PanoVerisi {

    /** Ad gizlenirken her sözcüğün baş harfinden sonra konan işaret (uzunluğu ele vermez). */
    public static final String GIZLEME_ISARETI = "***";

    /** Önce muayene sırasındakiler (sıralı), sonra triyaj bekleyenler (geliş sırasıyla). */
    private ArrayList<PanoSatiri> satirlar = new ArrayList<PanoSatiri>();

    /** İndis triyaj kodudur: [0] triyaj bekleyen, [1] Kırmızı 1 ... [5] Yeşil. */
    private int[] bekleyenSayilari = new int[Triyaj.YESIL + 1];

    /** Her yatak için dolu mu boş mu; indis 0 = 1 numaralı yatak. */
    private boolean[] yatakDoluMu;

    private Oran yatakDolulugu;

    /** Verinin hazırlandığı an (panodaki "son yenileme" bilgisi). */
    private Date hazirlanmaZamani;

    /** Veri dosyalarında okunamayıp atlanan satır sayısı (normal kipte KlasorKaynagi yazar). */
    private int atlananSatirSayisi = 0;

    /**
     * Başvurulardan ve yataklardan panonun göstereceği veriyi hazırlar.
     * AKIŞ:
     *   1) muayene bekleyenler ve triyaj bekleyenler iki ayrı listeye ayrılır,
     *   2) iki liste de Collections.sort ile Basvuru.compareTo'ya göre dizilir
     *      (önce düzey, eşitse önce gelen; triyaj bekleyenlerin düzeyi 0 olduğu için
     *      onlar yalnızca geliş zamanına göre dizilir),
     *   3) muayene bekleyenlere 1'den başlayan sıra numarası verilir; triyaj
     *      bekleyenlerin henüz sırası yoktur, listenin sonuna eklenir,
     *   4) her satır sayılır, yataklar dolaşılıp dolu olanlar işaretlenir.
     *
     * @param basvurular sistemdeki başvurular (açık ya da kapalı, sırasız olabilir)
     * @param yataklar   gözlem yatakları
     * @param simdi      bekleme sürelerinin hesaplanacağı an
     */
    public PanoVerisi(ArrayList<Basvuru> basvurular, Yatak[] yataklar, Date simdi) {
        hazirlanmaZamani = new Date(simdi.getTime());

        ArrayList<Basvuru> muayeneBekleyenler = new ArrayList<Basvuru>();
        ArrayList<Basvuru> triyajBekleyenler = new ArrayList<Basvuru>();
        for (int i = 0; i < basvurular.size(); i++) {
            Basvuru basvuru = basvurular.get(i);
            if (basvuru.getDurum() == Durum.MUAYENE_BEKLIYOR) {
                muayeneBekleyenler.add(basvuru);
            }
            else if (basvuru.getDurum() == Durum.TRIYAJ_BEKLIYOR) {
                triyajBekleyenler.add(basvuru);
            }
        }
        Collections.sort(muayeneBekleyenler);
        Collections.sort(triyajBekleyenler);

        for (int i = 0; i < muayeneBekleyenler.size(); i++) {
            satirEkle(new PanoSatiri(i + 1, muayeneBekleyenler.get(i), simdi));
        }
        for (int i = 0; i < triyajBekleyenler.size(); i++) {
            satirEkle(new PanoSatiri(PanoSatiri.SIRA_YOK, triyajBekleyenler.get(i), simdi));
        }

        yatakDoluMu = new boolean[yataklar.length];
        int dolu = 0;
        for (int i = 0; i < yataklar.length; i++) {
            yatakDoluMu[i] = yataklar[i].isDolu();
            if (yatakDoluMu[i]) {
                dolu++;
            }
        }
        // Oran'ın paydası sıfır olamaz; yatak dizisi boş gelirse 0/1 gösterilir.
        if (yataklar.length == 0) {
            yatakDolulugu = new Oran(0, 1);
        }
        else {
            yatakDolulugu = new Oran(dolu, yataklar.length);
        }
    }

    /**
     * Satırı listeye ekler ve düzeyinin sayacını bir artırır.
     *
     * @param satir eklenecek satır
     */
    private void satirEkle(PanoSatiri satir) {
        satirlar.add(satir);
        bekleyenSayilari[satir.getTriyajKodu()]++;
    }

    /**
     * Adı ve soyadı, her sözcüğün yalnızca baş harfi görünecek biçimde gizler.
     * "Çağrı" + "Öztürk" -> "Ç*** Ö***", "Ayşe Nur" + "Yılmaz" -> "A*** N*** Y***".
     * Her sözcüğe aynı sayıda yıldız konur; adın uzunluğu da belli olmaz.
     * AKIŞ: ad ve soyad tek metinde birleştirilir; metin harf harf dolaşılır; boşluktan
     *       sonra gelen (ya da en baştaki) harf, sözcüğün baş harfidir: büyütülüp yazılır,
     *       arkasına yıldızlar eklenir; sözcüğün öbür harfleri atlanır.
     *
     * @param ad    hastanın adı; null olabilir
     * @param soyad hastanın soyadı; null olabilir
     * @return gizlenmiş ad; ikisi de boşsa boş metin
     */
    public static String adiMaskele(String ad, String soyad) {
        String adSoyad = "";
        if (ad != null) {
            adSoyad = ad;
        }
        if (soyad != null) {
            adSoyad = adSoyad + " " + soyad;
        }
        // SLAYT DIŞI: Locale. Türkçe kuralı verilmezse "i" harfi "İ" değil "I" olur.
        Locale turkce = Locale.forLanguageTag("tr-TR");
        String sonuc = "";
        boolean sozcukBasi = true;
        for (int i = 0; i < adSoyad.length(); i++) {
            char harf = adSoyad.charAt(i);
            if (harf == ' ') {
                sozcukBasi = true;
            }
            else if (sozcukBasi) {
                if (!sonuc.isEmpty()) {
                    sonuc = sonuc + " ";
                }
                sonuc = sonuc + String.valueOf(harf).toUpperCase(turkce) + GIZLEME_ISARETI;
                sozcukBasi = false;
            }
        }
        return sonuc;
    }

    /** @return satırların kopyası: önce muayene sırası, sonra triyaj bekleyenler */
    public ArrayList<PanoSatiri> getSatirlar() {
        ArrayList<PanoSatiri> kopya = new ArrayList<PanoSatiri>();
        for (int i = 0; i < satirlar.size(); i++) {
            kopya.add(satirlar.get(i));
        }
        return kopya;
    }

    /** @return panodaki satır sayısı */
    public int satirSayisi() {
        return satirlar.size();
    }

    /**
     * @param indis 0'dan başlayan satır indisi
     * @return o satır; indis sınır dışındaysa null
     */
    public PanoSatiri satirVer(int indis) {
        // Sınır dışı indis IndexOutOfBoundsException atardı; fareyle boş yere tıklamak
        // beklenen bir durum olduğu için if ile denetlenir (Slide03 s.38-39).
        if (indis < 0 || indis >= satirlar.size()) {
            return null;
        }
        return satirlar.get(indis);
    }

    /**
     * Protokol numarasıyla satır arar (seçili satır yenilemeden sonra yeniden bulunsun diye).
     *
     * @param protokolNo aranan protokol numarası
     * @return bulunan satır; yoksa (ör. hasta muayeneye alındıysa) null
     */
    public PanoSatiri protokolIleBul(int protokolNo) {
        for (int i = 0; i < satirlar.size(); i++) {
            if (satirlar.get(i).getProtokolNo() == protokolNo) {
                return satirlar.get(i);
            }
        }
        return null;
    }

    /** @return muayene sırasındaki kırmızı (kategori 1 ve 2) hasta sayısı */
    public int getKirmiziSayisi() {
        return bekleyenSayilari[Triyaj.KIRMIZI_1] + bekleyenSayilari[Triyaj.KIRMIZI_2];
    }

    /** @return muayene sırasındaki sarı (kategori 1 ve 2) hasta sayısı */
    public int getSariSayisi() {
        return bekleyenSayilari[Triyaj.SARI_1] + bekleyenSayilari[Triyaj.SARI_2];
    }

    /** @return muayene sırasındaki yeşil hasta sayısı */
    public int getYesilSayisi() {
        return bekleyenSayilari[Triyaj.YESIL];
    }

    /** @return triyajı henüz yapılmamış hasta sayısı */
    public int getTriyajBekleyenSayisi() {
        return bekleyenSayilari[Triyaj.YAPILMADI];
    }

    /** @return dolu yatak sayısının toplam yatak sayısına oranı */
    public Oran getYatakDolulugu() {
        return yatakDolulugu;
    }

    /**
     * @param indis 0'dan başlayan yatak indisi (1 numaralı yatak için 0)
     * @return yatak doluysa true
     */
    public boolean yatakDoluMu(int indis) {
        return yatakDoluMu[indis];
    }

    /** @return toplam yatak sayısı */
    public int yatakSayisi() {
        return yatakDoluMu.length;
    }

    /** @return verinin hazırlandığı anın kopyası */
    public Date getHazirlanmaZamani() {
        return new Date(hazirlanmaZamani.getTime());
    }

    /** @return veri dosyalarında okunamayıp atlanan satır sayısı; sorun yoksa 0 */
    public int getAtlananSatirSayisi() {
        return atlananSatirSayisi;
    }

    /**
     * @param sayi veri dosyalarında atlanan satır sayısı (depoların sayılarının toplamı)
     */
    public void setAtlananSatirSayisi(int sayi) {
        atlananSatirSayisi = sayi;
    }
}

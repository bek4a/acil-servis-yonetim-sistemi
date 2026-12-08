package com.acilservis.site;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;

/*
 * DOSYA  : SiteTarayici.java
 * GÖREVİ : Projenin web sitesini bağlantıları izleyerek gezer ve her sayfanın bağlantılarını,
 *          açılamayan (kırık) bağlantıları raporlar. Yalnızca başlangıç adresinin klasörü
 *          altındaki sayfalara gider ve en fazla verilen sayıda sayfa gezer; site dışı
 *          bağlantılar rapora yazılır ama açılmaz.
 *          ÇALIŞTIRMA: java ... com.acilservis.site.SiteTarayici [başlangıç-adresi] [en-fazla-sayfa]
 * KAVRAM : Web crawler algoritması -> iki liste: gezilmeyi bekleyen adresler ve gezilmiş
 *          adresler; while döngüsü bekleyen liste boşalana ya da sınıra ulaşılana kadar
 *          döner; her adres yalnızca bir kez gezilir                    Slide03 s.54-56
 * KAVRAM : Web'den veri okuma (WebOkuyucu ile URL + Scanner)             Slide03 s.52-53
 * KAVRAM : ArrayList -> add, remove(0), contains, isEmpty, size          Slide01 s.81-88
 * KAVRAM : Çoklu catch; önce alt sınıf (FileNotFoundException), sonra üst sınıf  Slide03 s.18-19
 * SLAYT DIŞI: URL(URL, String) yapıcısı. Sayfalardaki göreli bağlantıları ("a.html",
 *          "../index.html") tam adrese çevirir; elle yapmak hem uzun hem hataya açık olurdu.
 * İLİŞKİ : WebOkuyucu (sayfayı okur), TaranmisSayfa (her sayfanın sonucu), SiteDuyurusu
 *          (site adresi sabiti). Adres file: da olabilir; sınama geçici HTML dosyalarıyla çalışır.
 * NEDEN  : Slayttaki algoritma bütün Web'i gezer. Biz yalnızca kendi sitemizi denetlemek
 *          istediğimiz için başlangıç adresinin klasörü dışına çıkılmaz.
 */
public class SiteTarayici {

    /** Sayfa sayısı verilmezse gezilecek en fazla sayfa. */
    public static final int VARSAYILAN_EN_FAZLA_SAYFA = 30;

    /** HTML'de bağlantının başladığı yer; bağlantı adresi bundan sonraki tırnağa kadardır. */
    private static final String HREF = "href=\"";

    private String baslangicAdresi;
    /** Gezilmesine izin verilen adreslerin ortak başı: başlangıç adresinin son "/" işaretine kadarı. */
    private String kapsam;
    private int enFazlaSayfa;
    /** Gezilen her sayfanın sonucu, geziliş sırasıyla. */
    private ArrayList<TaranmisSayfa> sayfalar = new ArrayList<TaranmisSayfa>();

    /**
     * @param baslangicAdresi ilk açılacak sayfa, ör. ".../index.html" ya da ".../"
     * @param enFazlaSayfa    gezilecek en fazla sayfa sayısı (en az 1)
     */
    public SiteTarayici(String baslangicAdresi, int enFazlaSayfa) {
        // Kapsam, bağlantılarla aynı biçimde yazılmış adresten kesilmeli (bkz. adresiDuzenle).
        this.baslangicAdresi = adresiDuzenle(baslangicAdresi);
        this.kapsam = this.baslangicAdresi.substring(0, this.baslangicAdresi.lastIndexOf('/') + 1);
        this.enFazlaSayfa = enFazlaSayfa;
    }

    /**
     * Adresi, sayfadaki bağlantıların çözüldüğü biçimde yazar. Tarayıcıda görünen
     * "file:///tmp/site/index.html" adresini URL sınıfı "file:/tmp/site/index.html" diye yazar;
     * bağlantılar da bu biçimde çözüldüğü için başlangıç adresi aynı biçime getirilmezse
     * startsWith tutmaz ve sitenin bütün sayfaları "site dışı" sayılırdı.
     *
     * @param adres kullanıcının verdiği adres
     * @return URL sınıfının yazdığı biçimde adres; adres çözülemiyorsa olduğu gibi
     */
    private static String adresiDuzenle(String adres) {
        try {
            return new URL(adres).toString();
        }
        catch (MalformedURLException ex) {
            // Çözülemeyen adres değiştirilmez; tara() onu açamayınca "açılamadı" diye raporlar.
            return adres;
        }
    }

    /**
     * Siteyi gezer. Slayttaki algoritmanın bu projeye uyarlanmış halidir.
     * AKIŞ:
     *   1) başlangıç adresi bekleyenler listesine eklenir,
     *   2) bekleyenler boşalana ya da gezilen sayısı sınıra ulaşana kadar:
     *      a) bekleyenlerin ilki listeden çıkarılır,
     *      b) daha önce gezilmediyse gezilenlere eklenir ve sayfa okunur,
     *      c) sayfadaki her bağlantı tam adrese çevrilir; kapsam içinde bir sayfaysa ve
     *         gezilmediyse bekleyenlere eklenir,
     *      d) sayfa açılamazsa nedeniyle birlikte "açılamadı" olarak kaydedilir.
     */
    public void tara() {
        sayfalar.clear();
        ArrayList<String> bekleyenler = new ArrayList<String>();
        ArrayList<String> gezilenler = new ArrayList<String>();
        bekleyenler.add(baslangicAdresi);
        while (!bekleyenler.isEmpty() && gezilenler.size() < enFazlaSayfa) {
            String adres = bekleyenler.remove(0);
            if (!gezilenler.contains(adres)) {
                gezilenler.add(adres);
                try {
                    ArrayList<String> baglantilar = baglantilariBul(adres, WebOkuyucu.satirlariOku(adres));
                    sayfalar.add(new TaranmisSayfa(adres, baglantilar));
                    for (int i = 0; i < baglantilar.size(); i++) {
                        String baglanti = baglantilar.get(i);
                        if (kapsamdaMi(baglanti) && sayfaMi(baglanti) && !gezilenler.contains(baglanti)) {
                            bekleyenler.add(baglanti);
                        }
                    }
                }
                catch (FileNotFoundException ex) {
                    sayfalar.add(new TaranmisSayfa(adres, "sayfa bulunamadı"));
                }
                catch (IOException ex) {
                    sayfalar.add(new TaranmisSayfa(adres, "adrese ulaşılamadı"));
                }
            }
        }
    }

    /**
     * Sayfanın satırlarındaki href="..." bağlantılarını bulur ve tam adrese çevirir.
     * Sayfa içi işaretler (#bolum), e-posta (mailto:) ve javascript: bağlantıları atlanır;
     * aynı bağlantı bir kez yazılır.
     * AKIŞ: her satırda indexOf ile "href=\"" aranır; bulunursa sonraki tırnağa kadar olan
     *       kısım bağlantıdır; aramaya o tırnaktan sonra devam edilir.
     *
     * @param sayfaAdresi bağlantıların içinde bulunduğu sayfanın adresi (göreli bağlantılar buna göre çözülür)
     * @param satirlar    sayfanın satırları
     * @return bağlantıların tam adresleri, sayfadaki sırayla
     */
    public static ArrayList<String> baglantilariBul(String sayfaAdresi, ArrayList<String> satirlar) {
        ArrayList<String> baglantilar = new ArrayList<String>();
        for (int i = 0; i < satirlar.size(); i++) {
            String satir = satirlar.get(i);
            int bas = satir.indexOf(HREF);
            while (bas >= 0) {
                int son = satir.indexOf('"', bas + HREF.length());
                if (son < 0) {
                    // Tırnak bu satırda kapanmamış; satırın kalanında bağlantı aranmaz.
                    bas = -1;
                }
                else {
                    String tamAdres = tamAdreseCevir(sayfaAdresi, satir.substring(bas + HREF.length(), son));
                    if (tamAdres != null && !baglantilar.contains(tamAdres)) {
                        baglantilar.add(tamAdres);
                    }
                    bas = satir.indexOf(HREF, son + 1);
                }
            }
        }
        return baglantilar;
    }

    /**
     * Sayfadaki bir bağlantıyı tam adrese çevirir.
     *
     * @param sayfaAdresi bağlantının bulunduğu sayfa
     * @param baglanti    href içindeki yazı, ör. "a.html", "../index.html#ust", "https://..."
     * @return tam adres ("#..." kısmı atılmış); gezilecek bir adres değilse null
     */
    private static String tamAdreseCevir(String sayfaAdresi, String baglanti) {
        String temiz = baglanti.trim();
        if (temiz.isEmpty() || temiz.startsWith("#") || temiz.startsWith("mailto:") || temiz.startsWith("javascript:")) {
            return null;
        }
        // "a.html#bolum" ile "a.html" aynı sayfadır.
        int isaret = temiz.indexOf('#');
        if (isaret >= 0) {
            temiz = temiz.substring(0, isaret);
        }
        try {
            return new URL(new URL(sayfaAdresi), temiz).toString();
        }
        catch (MalformedURLException ex) {
            // Çözülemeyen bağlantı (ör. bilinmeyen şema) atlanır.
            return null;
        }
    }

    /**
     * @param adres bakılacak tam adres
     * @return adres başlangıç adresinin klasörü altındaysa true
     */
    public boolean kapsamdaMi(String adres) {
        return adres.startsWith(kapsam);
    }

    /**
     * Yalnızca HTML sayfaları gezilir; resim, PDF, JAR gibi dosyalar okunmaz.
     *
     * @param adres bakılacak tam adres
     * @return adres ".html", ".htm" ya da "/" ile bitiyorsa true
     */
    private static boolean sayfaMi(String adres) {
        return adres.endsWith(".html") || adres.endsWith(".htm") || adres.endsWith("/");
    }

    /** @return gezilen sayfaların sonuçlarının kopyası, geziliş sırasıyla */
    public ArrayList<TaranmisSayfa> getSayfalar() {
        ArrayList<TaranmisSayfa> kopya = new ArrayList<TaranmisSayfa>();
        for (int i = 0; i < sayfalar.size(); i++) {
            kopya.add(sayfalar.get(i));
        }
        return kopya;
    }

    /** @return açılamayan (kırık bağlantıyla gidilen) sayfaların adresleri */
    public ArrayList<String> acilamayanAdresler() {
        ArrayList<String> adresler = new ArrayList<String>();
        for (int i = 0; i < sayfalar.size(); i++) {
            if (!sayfalar.get(i).isAcildi()) {
                adresler.add(sayfalar.get(i).getAdres());
            }
        }
        return adresler;
    }

    /**
     * Taramanın sonucunu satır satır verir: her sayfa ve altında bağlantıları; site dışı
     * bağlantılar işaretlenir; en sonda özet.
     *
     * @return rapor satırları
     */
    public ArrayList<String> rapor() {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (int i = 0; i < sayfalar.size(); i++) {
            TaranmisSayfa sayfa = sayfalar.get(i);
            satirlar.add((i + 1) + ". " + sayfa);
            ArrayList<String> baglantilar = sayfa.getBaglantilar();
            for (int j = 0; j < baglantilar.size(); j++) {
                String not = "";
                if (!kapsamdaMi(baglantilar.get(j))) {
                    not = "  (site dışı, gezilmedi)";
                }
                satirlar.add("     -> " + baglantilar.get(j) + not);
            }
        }
        satirlar.add("Gezilen sayfa: " + sayfalar.size() + ", açılamayan: " + acilamayanAdresler().size()
                + " (sınır " + enFazlaSayfa + " sayfa)");
        return satirlar;
    }

    /**
     * Siteyi gezip raporu konsola yazar.
     *
     * @param args isteğe bağlı: [0] başlangıç adresi, [1] en fazla sayfa sayısı
     */
    public static void main(String[] args) {
        String adres = SiteDuyurusu.SITE_ADRESI;
        int enFazla = VARSAYILAN_EN_FAZLA_SAYFA;
        if (args.length > 0) {
            adres = args[0];
        }
        if (args.length > 1) {
            try {
                enFazla = Integer.parseInt(args[1]);
            }
            catch (NumberFormatException ex) {
                System.out.println("Sayfa sayısı sayı olmalı; " + enFazla + " kullanılıyor.");
            }
        }
        SiteTarayici tarayici = new SiteTarayici(adres, enFazla);
        tarayici.tara();
        ArrayList<String> rapor = tarayici.rapor();
        for (int i = 0; i < rapor.size(); i++) {
            System.out.println(rapor.get(i));
        }
    }
}

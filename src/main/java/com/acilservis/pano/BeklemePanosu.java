package com.acilservis.pano;

import com.acilservis.istisna.AcilServisHatasi;
import com.acilservis.istisna.VeriDosyasiHatasi;
import com.acilservis.model.Basvuru;
import com.acilservis.model.Triyaj;
import com.acilservis.veri.IslemGunlugu;
import com.acilservis.yonetim.AcilServisYonetimi;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/*
 * DOSYA  : BeklemePanosu.java
 * GÖREVİ : Acil servis bekleme salonunun duvar ekranıdır (Swing penceresi). Muayene
 *          sırasını büyük yazıyla, adları gizleyerek gösterir; üstte saat, renk başına
 *          bekleyen sayıları ve gözlem yatağı doluluğu, sağda tıklanan satırın ayrıntısı vardır.
 *          İki kipi vardır:
 *            Normal  : yalnızca okur. JavaFX uygulamasının veri klasörünü 5 saniyede bir
 *                      okur (KlasorKaynagi); orada kaydedilen hasta burada görünür.
 *            Tanıtım : "tanitim" argümanıyla açılır. Kendi klasörüyle kendi sistemini
 *                      çalıştırır (PanoTanitimi); altta ziyaretçinin kullanacağı düğmeler vardır.
 *          ÇALIŞTIRMA: java ... com.acilservis.Baslatici pano [veri-klasörü]
 *                      java ... com.acilservis.Baslatici pano tanitim [tanıtım-klasörü]
 *                      Sitedeki sayfa: tanitim /files/acil-veri tarayici
 *          Ekran görüntüsü: -Dekran.goruntusu=dosya.png verilirse pano veriyi yükleyip
 *          kendini PNG dosyasına çizer ve kapanır.
 * KAVRAM : Olaya dayalı programlama -> program bir sıra izlemez; düğmeye basılınca,
 *          fareye tıklanınca, tuşa basılınca, zamanlayıcı dolunca ilgili metot çalışır  Slide05 s.5
 * KAVRAM : Olay, olay kaynağı, olay sınıfları (ActionEvent, MouseEvent, KeyEvent, WindowEvent)  Slide05 s.7-10
 * KAVRAM : Yetkilendirme modeli -> kaynak.addXxxListener(dinleyici) ile dinleyici kaydedilir;
 *          olay olunca kaynak, dinleyicinin metodunu çağırır          Slide05 s.11-15
 * KAVRAM : İç sınıf dinleyici -> HastaEkleDinleyicisi, KomutDinleyicisi, PencereDinleyicisi,
 *          SatirTiklamaDinleyicisi, KisayolDinleyicisi; dış sınıfın alanlarına doğrudan erişir  Slide05 s.18-22
 * KAVRAM : Anonim iç sınıf dinleyici -> iki zamanlayıcının ve ekran görüntüsünün dinleyicisi  Slide05 s.23-24
 * KAVRAM : Tek dinleyiciyle olay kaynağını saptama -> KomutDinleyicisi, getSource()  Slide05 s.25
 * KAVRAM : Pencerenin kendisinin dinleyici olması -> "implements ActionListener",
 *          "Örnek hasta ekle" düğmesine addActionListener(this)        Slide05 s.26
 * KAVRAM : Düğmeye basınca metin alanından girdi alma -> HastaEkleDinleyicisi  Slide05 s.4
 *          (§16.7'nin amacı; s.27'deki LoanCalculator örneğinin kodu slaytta yok)
 * KAVRAM : Pencere olayları -> PencereDinleyicisi (WindowListener)    Slide05 s.28
 * KAVRAM : Fare olayları -> SatirTiklamaDinleyicisi (MouseListener)   Slide05 s.29-32
 * KAVRAM : Klavye olayları -> KisayolDinleyicisi (KeyListener)        Slide05 s.33-36
 * KAVRAM : javax.swing.Timer -> saat her saniye, liste her 5 saniyede güncellenir  Slide05 s.37-38
 * KAVRAM : Kalıtım -> JFrame'den türer; super(...) ile üst sınıfın yapıcısı çağrılır  Slide02 s.3-17
 * KAVRAM : Arayüz türünden alan -> "VeriKaynagi kaynak"; instanceof ve casting ile
 *          tanıtım kipi anlaşılır                                       Slide04 s.17-22, Slide02 s.34-37
 * KAVRAM : GregorianCalendar ile saat ve tarih                         Slide04 s.12-16
 * SLAYT DIŞI: BorderLayout, GridLayout, FlowLayout, BorderFactory, SwingConstants, Cursor,
 *          JOptionPane, setExtendedState, BufferedImage ve ImageIO. Slaytlar olayları anlatır,
 *          yerleşim ve görünüm ayrıntısını anlatmaz; ekranı düzenlemek, tarayıcıda konsol
 *          görünmediği için hatayı pencereyle bildirmek ve rapor için ekran görüntüsü
 *          almak bunlarsız yapılamıyor.
 * İLİŞKİ : VeriKaynagi (KlasorKaynagi ya da PanoTanitimi), PanoVerisi, ListePaneli,
 *          SayacKutusu, YatakPaneli, AyrintiPaneli, PanoTemasi; Baslatici "pano" argümanıyla açar.
 * NEDEN  : Bekleme salonunda hasta adları açık yazılmaz (PanoSatiri adları gizler); pano yalnızca
 *          sıra, düzey ve bekleme süresini gösterir.
 */
public class BeklemePanosu extends JFrame implements ActionListener {

    /** Komut satırında tanıtım kipini seçen argüman. */
    public static final String TANITIM_ARGUMANI = "tanitim";

    /** Tanıtımın tarayıcıda açıldığını bildiren üçüncü argüman (bkz. PanoTanitimi NEDEN). */
    public static final String TARAYICI_ARGUMANI = "tarayici";
    /** Tanıtım için klasör verilmezse sistemin geçici klasöründe kullanılan klasörün adı. */
    public static final String TANITIM_KLASORU = "acil-servis-tanitim";
    /** Listenin yeniden okunma aralığı, milisaniye. */
    public static final int YENILEME_ARALIGI_MS = 5000;
    /** Saatin güncellenme aralığı, milisaniye. */
    public static final int SAAT_ARALIGI_MS = 1000;

    private static final String[] AYLAR = {"Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran",
            "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"};
    /** Calendar.DAY_OF_WEEK 1'den (Pazar) başlar; dizi indisi 0'dan başladığı için 1 çıkarılır. */
    private static final String[] GUNLER = {"Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe",
            "Cuma", "Cumartesi"};

    private VeriKaynagi kaynak;
    /** Tanıtım kipinde kaynağın kendisi; normal kipte null. */
    private PanoTanitimi tanitim;
    /** Ekranda gösterilen son veri; ilk okumadan önce null. */
    private PanoVerisi veri;

    private JLabel saatEtiketi;
    private JLabel tarihEtiketi;
    private JLabel durumEtiketi;
    private SayacKutusu kirmiziKutusu;
    private SayacKutusu sariKutusu;
    private SayacKutusu yesilKutusu;
    private SayacKutusu triyajKutusu;
    private ListePaneli listePaneli;
    private YatakPaneli yatakPaneli;
    private AyrintiPaneli ayrintiPaneli;

    // Yalnızca tanıtım kipinde oluşturulur; normal kipte null kalır.
    private JTextField adAlani;
    private JButton hastaEkleDugmesi;
    private JButton ornekDugmesi;
    private JButton cagirDugmesi;
    private JButton sifirlaDugmesi;
    private JLabel sonucEtiketi;

    private Timer saatZamanlayici;
    private Timer yenilemeZamanlayici;

    /**
     * Panoyu kurar ama göstermez (göstermek için goster()).
     * AKIŞ:
     *   1) kaynak saklanır; tanıtım kaynağı ise ayrıca tanitim alanına konur,
     *   2) üst bölüm (başlık, saat, sayaçlar, yatak kutusu), orta bölüm (liste, ayrıntı kartı)
     *      ve alt bölüm (durum satırı; tanıtımda düğmeler) yerleştirilir,
     *   3) dinleyicileriKaydet olay kaynaklarına dinleyicileri bağlar, zamanlayicilariKur
     *      iki zamanlayıcıyı oluşturur,
     *   4) veri ilk kez okunur, saat ilk kez yazılır.
     *
     * @param kaynak panonun verisini verecek nesne
     */
    public BeklemePanosu(VeriKaynagi kaynak) {
        // super: JFrame'in, pencere başlığını alan yapıcısı çağrılır.
        super("Acil Servis · Bekleme Panosu");
        this.kaynak = kaynak;
        // Kaynağın gerçek sınıfı PanoTanitimi mi? Öyleyse onun metotları için dönüştürülür.
        if (kaynak instanceof PanoTanitimi) {
            tanitim = (PanoTanitimi) kaynak;
        }

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1024, 700));
        setLocationRelativeTo(null);

        JPanel kok = new JPanel(new BorderLayout(0, 16));
        kok.setBackground(PanoTemasi.LACIVERT);
        kok.setBorder(BorderFactory.createEmptyBorder(22, 32, 14, 32));
        kok.add(ustBolumOlustur(), BorderLayout.NORTH);
        kok.add(ortaBolumOlustur(), BorderLayout.CENTER);
        kok.add(altBolumOlustur(), BorderLayout.SOUTH);
        setContentPane(kok);

        dinleyicileriKaydet();
        zamanlayicilariKur();
        yenile();
        saatiGuncelle();
    }

    /**
     * Olay kaynaklarına dinleyici nesnelerini kaydeder (yetkilendirme modeli, Slide05 s.11-15):
     * liste paneline fare ve klavye, pencereye klavye ve pencere dinleyicisi; tanıtımda ad
     * alanına da klavye dinleyicisi.
     */
    private void dinleyicileriKaydet() {
        listePaneli.addMouseListener(new SatirTiklamaDinleyicisi());
        KisayolDinleyicisi kisayol = new KisayolDinleyicisi();
        addKeyListener(kisayol);
        listePaneli.addKeyListener(kisayol);
        if (adAlani != null) {
            adAlani.addKeyListener(kisayol);
        }
        addWindowListener(new PencereDinleyicisi());
    }

    /**
     * İki zamanlayıcıyı oluşturur: saniyede bir saati yazan ve 5 saniyede bir veriyi yenileyen.
     * Zamanlayıcılar burada başlatılmaz; goster() pencereyi açınca başlatır.
     */
    private void zamanlayicilariKur() {
        // KAVRAM: javax.swing.Timer (Slide05 s.37-38) ve anonim iç sınıf dinleyici (Slide05 s.23-24).
        // Zamanlayıcı her SAAT_ARALIGI_MS milisaniyede bir ActionEvent üretir; dinleyici, burada
        // yerinde tanımlanan adsız bir sınıfın nesnesidir.
        saatZamanlayici = new Timer(SAAT_ARALIGI_MS, new ActionListener() {
            /**
             * AKIŞ: 1) zamanlayıcı her saniye bu metodu çağırır, 2) saatiGuncelle saat ve tarih
             * etiketlerine o anki zamanı yazar.
             *
             * @param olay zamanlayıcının ürettiği ActionEvent
             */
            @Override
            public void actionPerformed(ActionEvent olay) {
                saatiGuncelle();
            }
        });
        // KAVRAM: anonim iç sınıf dinleyici (Slide05 s.23-24). Normal kipte dosyalar yeniden
        // okunur; tanıtımda bekleme süreleri güncellenir.
        yenilemeZamanlayici = new Timer(YENILEME_ARALIGI_MS, new ActionListener() {
            /**
             * AKIŞ: 1) zamanlayıcı 5 saniyede bir bu metodu çağırır, 2) yenile() veriyi
             * kaynaktan alıp listeyi, sayaçları ve yatak kutusunu yeniden çizer.
             *
             * @param olay zamanlayıcının ürettiği ActionEvent
             */
            @Override
            public void actionPerformed(ActionEvent olay) {
                yenile();
            }
        });
    }

    // ================================================================== ekranın kurulması

    /**
     * Üst bölümü kurar: solda başlık, sağda saat ve tarih; altında dört sayaç kutusu ve
     * gözlem yatağı kutusu.
     *
     * @return üst bölümün paneli
     */
    private JPanel ustBolumOlustur() {
        JLabel ustBaslik = etiketOlustur("ACİL SERVİS", PanoTemasi.yazi(true, 20f), PanoTemasi.BUZ_MAVISI);
        JLabel baslik = etiketOlustur("Muayene Bekleme Sırası", PanoTemasi.yazi(true, 42f), PanoTemasi.BEYAZ);
        JPanel solBaslik = new JPanel(new BorderLayout());
        solBaslik.setOpaque(false);
        solBaslik.add(ustBaslik, BorderLayout.NORTH);
        solBaslik.add(baslik, BorderLayout.CENTER);

        saatEtiketi = etiketOlustur("00:00:00", PanoTemasi.sayi(50f), PanoTemasi.BEYAZ);
        saatEtiketi.setHorizontalAlignment(SwingConstants.RIGHT);
        tarihEtiketi = etiketOlustur(" ", PanoTemasi.yazi(false, 20f), PanoTemasi.BUZ_MAVISI);
        tarihEtiketi.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel sagSaat = new JPanel(new BorderLayout());
        sagSaat.setOpaque(false);
        sagSaat.add(saatEtiketi, BorderLayout.CENTER);
        sagSaat.add(tarihEtiketi, BorderLayout.SOUTH);

        JPanel baslikSatiri = new JPanel(new BorderLayout());
        baslikSatiri.setOpaque(false);
        baslikSatiri.add(solBaslik, BorderLayout.WEST);
        baslikSatiri.add(sagSaat, BorderLayout.EAST);

        // Renkler yalnızca anlam taşır; her kutuda rengin adı da yazar.
        kirmiziKutusu = new SayacKutusu("Kırmızı", PanoTemasi.TRIYAJ_KIRMIZI, PanoTemasi.BEYAZ);
        sariKutusu = new SayacKutusu("Sarı", PanoTemasi.TRIYAJ_SARI, PanoTemasi.LACIVERT);
        yesilKutusu = new SayacKutusu("Yeşil", PanoTemasi.TRIYAJ_YESIL, PanoTemasi.BEYAZ);
        triyajKutusu = new SayacKutusu("Triyaj bekliyor", null, PanoTemasi.BUZ_MAVISI);
        JPanel sayaclar = new JPanel(new GridLayout(1, 4, 18, 0));
        sayaclar.setOpaque(false);
        sayaclar.add(kirmiziKutusu);
        sayaclar.add(sariKutusu);
        sayaclar.add(yesilKutusu);
        sayaclar.add(triyajKutusu);
        // Yatak kutusu sağdaki ayrıntı kartıyla aynı genişlikte, onun hemen üstündedir.
        yatakPaneli = new YatakPaneli();
        JPanel sayacSatiri = new JPanel(new BorderLayout(22, 0));
        sayacSatiri.setOpaque(false);
        sayacSatiri.add(sayaclar, BorderLayout.CENTER);
        sayacSatiri.add(yatakPaneli, BorderLayout.EAST);

        JPanel ust = new JPanel(new BorderLayout(0, 16));
        ust.setOpaque(false);
        ust.add(baslikSatiri, BorderLayout.NORTH);
        ust.add(sayacSatiri, BorderLayout.CENTER);
        return ust;
    }

    /**
     * Orta bölümü kurar: solda bekleme listesi, sağda seçili satırın ayrıntı kartı.
     *
     * @return orta bölümün paneli
     */
    private JPanel ortaBolumOlustur() {
        listePaneli = new ListePaneli();
        ayrintiPaneli = new AyrintiPaneli();
        ayrintiPaneli.setPreferredSize(new Dimension(280, 100));

        JPanel orta = new JPanel(new BorderLayout(22, 0));
        orta.setOpaque(false);
        orta.add(listePaneli, BorderLayout.CENTER);
        orta.add(ayrintiPaneli, BorderLayout.EAST);
        return orta;
    }

    /**
     * Alt bölümü kurar: durum satırı; tanıtım kipinde üstünde ziyaretçi düğmeleri.
     *
     * @return alt bölümün paneli
     */
    private JPanel altBolumOlustur() {
        durumEtiketi = etiketOlustur(" ", PanoTemasi.yazi(false, 17f), PanoTemasi.BUZ_MAVISI);
        // Klasör yolu uzun olabilir; durum satırıyla çakışmasın diye kendi satırındadır.
        JLabel kaynakEtiketi = etiketOlustur(kaynak.aciklama(), PanoTemasi.yazi(false, 14f), PanoTemasi.BUZ_MAVISI);
        JPanel durumSatiri = new JPanel(new BorderLayout(0, 2));
        durumSatiri.setOpaque(false);
        durumSatiri.add(durumEtiketi, BorderLayout.CENTER);
        durumSatiri.add(kaynakEtiketi, BorderLayout.SOUTH);

        JPanel alt = new JPanel(new BorderLayout(0, 10));
        alt.setOpaque(false);
        alt.add(durumSatiri, BorderLayout.SOUTH);
        if (tanitim != null) {
            alt.add(tanitimSeridiOlustur(), BorderLayout.CENTER);
        }
        return alt;
    }

    /**
     * Tanıtım kipindeki açık renkli düğme şeridini kurar ve düğmelerin dinleyicilerini kaydeder.
     * Dört düğmede dinleyicinin dört farklı yazılış biçimi görülür.
     *
     * @return düğme şeridinin paneli
     */
    private JPanel tanitimSeridiOlustur() {
        JLabel adEtiketi = etiketOlustur("Ad Soyad", PanoTemasi.yazi(true, 18f), PanoTemasi.LACIVERT);
        adAlani = new JTextField(12);
        adAlani.setFont(PanoTemasi.yazi(false, 20f));
        adAlani.setForeground(PanoTemasi.LACIVERT);
        adAlani.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PanoTemasi.ACIK_MAVI, 2),
                BorderFactory.createEmptyBorder(4, 10, 2, 10)));

        hastaEkleDugmesi = dugmeOlustur("Hasta ekle", true);
        ornekDugmesi = dugmeOlustur("Örnek hasta ekle", false);
        cagirDugmesi = dugmeOlustur("Sıradakini çağır (F2)", false);
        sifirlaDugmesi = dugmeOlustur("Sıfırla", false);

        // KAVRAM: iç sınıf dinleyici (Slide05 s.18-22). Aynı nesne hem düğmeye hem metin
        // alanına kaydedilir: metin alanında Enter'a basmak da ActionEvent üretir.
        HastaEkleDinleyicisi hastaEkle = new HastaEkleDinleyicisi();
        hastaEkleDugmesi.addActionListener(hastaEkle);
        adAlani.addActionListener(hastaEkle);
        // KAVRAM: pencerenin kendisi dinleyici (Slide05 s.26); actionPerformed bu sınıftadır.
        ornekDugmesi.addActionListener(this);
        // KAVRAM: tek dinleyici, iki kaynak (Slide05 s.25); hangisi olduğunu getSource() söyler.
        KomutDinleyicisi komut = new KomutDinleyicisi();
        cagirDugmesi.addActionListener(komut);
        sifirlaDugmesi.addActionListener(komut);

        JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        dugmeler.setOpaque(false);
        dugmeler.add(adEtiketi);
        dugmeler.add(adAlani);
        dugmeler.add(hastaEkleDugmesi);
        dugmeler.add(ornekDugmesi);
        dugmeler.add(cagirDugmesi);
        dugmeler.add(sifirlaDugmesi);

        sonucEtiketi = etiketOlustur("Bir ad ve soyad yazıp \"Hasta ekle\"ye basın; hasta kayıt ve "
                + "triyajdan sonra listede görünür.", PanoTemasi.yazi(false, 18f), PanoTemasi.LACIVERT);
        sonucEtiketi.setBorder(BorderFactory.createEmptyBorder(10, 4, 0, 0));

        JPanel serit = new JPanel(new BorderLayout());
        serit.setBackground(PanoTemasi.SAYFA_ZEMINI);
        serit.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));
        serit.add(dugmeler, BorderLayout.CENTER);
        serit.add(sonucEtiketi, BorderLayout.SOUTH);
        return serit;
    }

    /**
     * Saydam zeminli, verilen yazı tipi ve renkte etiket oluşturur.
     *
     * @param metin    etiketin yazısı
     * @param yaziTipi yazı tipi
     * @param renk     yazı rengi
     * @return etiket
     */
    private static JLabel etiketOlustur(String metin, Font yaziTipi, Color renk) {
        JLabel etiket = new JLabel(metin);
        etiket.setFont(yaziTipi);
        etiket.setForeground(renk);
        return etiket;
    }

    /**
     * Tanıtım şeridi için düğme oluşturur. Ana düğme mavi zeminli beyaz yazılı; öbürleri
     * beyaz zeminli mavi yazılı ve buz mavisi çerçevelidir.
     * setFocusable(false): düğmeye tıklayınca klavye odağı metin alanında kalır, F2 kısayolu çalışır.
     *
     * @param metin düğmenin yazısı
     * @param ana   true ise ana (birincil) düğme
     * @return düğme
     */
    private static JButton dugmeOlustur(String metin, boolean ana) {
        JButton dugme = new JButton(metin);
        dugme.setFont(PanoTemasi.yazi(true, 18f));
        dugme.setFocusable(false);
        Color cerceve = PanoTemasi.BUZ_MAVISI;
        if (ana) {
            dugme.setBackground(PanoTemasi.MAVI);
            dugme.setForeground(PanoTemasi.BEYAZ);
            cerceve = PanoTemasi.MAVI;
        }
        else {
            dugme.setBackground(PanoTemasi.BEYAZ);
            dugme.setForeground(PanoTemasi.MAVI);
        }
        dugme.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(cerceve, 2),
                BorderFactory.createEmptyBorder(6, 14, 4, 14)));
        return dugme;
    }

    // ================================================================== ekranın güncellenmesi

    /**
     * Pencereyi gösterir ve zamanlayıcıları başlatır. -Dekran.goruntusu verildiyse
     * kısa bir süre sonra ekran görüntüsü alınır.
     */
    public void goster() {
        setVisible(true);
        saatZamanlayici.start();
        yenilemeZamanlayici.start();
        String hedefDosya = System.getProperty("ekran.goruntusu");
        if (hedefDosya != null) {
            ekranGoruntusuPlanla(hedefDosya);
        }
    }

    /**
     * Veriyi kaynaktan yeniden alır ve bütün bölümleri günceller.
     * AKIŞ:
     *   1) kaynak.panoVerisiVer(şimdi): normal kipte KlasorKaynagi dosyaları (değiştiyse)
     *      okur, tanıtımda PanoTanitimi kendi sisteminden listeyi alır,
     *   2) liste, sayaç kutuları ve yatak paneli yeni veriyle yeniden çizilir,
     *   3) seçili satır yeni veride aranır; artık sırada değilse seçim kaldırılır,
     *   4) okuma başarısızsa eski liste ekranda kalır, durum satırı kırmızıyla uyarı gösterir;
     *      okuma başarılı ama bozuk satırlar atlandıysa durum satırı bunu da kırmızıyla söyler.
     */
    private void yenile() {
        try {
            veri = kaynak.panoVerisiVer(new Date());
        }
        catch (AcilServisHatasi ex) {
            listePaneli.setOkumaHatasi(true);
            // Daha önce okunmuş bir liste yoksa "son okunan liste" denmez.
            if (veri == null) {
                durumEtiketi.setText("Uyarı: veriler okunamadı. " + ex.getMessage());
            }
            else {
                durumEtiketi.setText("Uyarı: veriler okunamadı, son okunan liste gösteriliyor. " + ex.getMessage());
            }
            durumEtiketi.setForeground(PanoTemasi.BEYAZ);
            durumEtiketi.setOpaque(true);
            durumEtiketi.setBackground(PanoTemasi.HATA);
            return;
        }
        listePaneli.setVeri(veri);
        yatakPaneli.setVeri(veri);
        kirmiziKutusu.setSayi(veri.getKirmiziSayisi());
        sariKutusu.setSayi(veri.getSariSayisi());
        yesilKutusu.setSayi(veri.getYesilSayisi());
        triyajKutusu.setSayi(veri.getTriyajBekleyenSayisi());

        PanoSatiri secili = veri.protokolIleBul(listePaneli.getSeciliProtokol());
        if (secili == null) {
            listePaneli.setSeciliProtokol(-1);
        }
        ayrintiPaneli.setSatir(secili);

        // Bozuk satırlar atlandıysa liste eksik olabilir; bu, olağan durum satırıyla gizlenmez.
        if (veri.getAtlananSatirSayisi() > 0) {
            durumEtiketi.setText("Uyarı: veri dosyalarında okunamayan " + veri.getAtlananSatirSayisi()
                    + " satır atlandı; liste eksik olabilir. Son yenileme " + saatMetni(veri.getHazirlanmaZamani()));
            durumEtiketi.setForeground(PanoTemasi.BEYAZ);
            durumEtiketi.setOpaque(true);
            durumEtiketi.setBackground(PanoTemasi.HATA);
            return;
        }
        durumEtiketi.setOpaque(false);
        durumEtiketi.setForeground(PanoTemasi.BUZ_MAVISI);
        durumEtiketi.setText("Son yenileme " + saatMetni(veri.getHazirlanmaZamani())
                + "   ·   Liste " + (YENILEME_ARALIGI_MS / 1000) + " saniyede bir yenilenir"
                + "   ·   F5 yenile   ·   F11 ekranı kapla");
    }

    /** Saat etiketini ve tarih etiketini o anki zamanla yazar. */
    private void saatiGuncelle() {
        Date simdi = new Date();
        saatEtiketi.setText(saatMetni(simdi));
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(simdi);
        tarihEtiketi.setText(takvim.get(Calendar.DAY_OF_MONTH) + " " + AYLAR[takvim.get(Calendar.MONTH)]
                + " " + takvim.get(Calendar.YEAR) + ", " + GUNLER[takvim.get(Calendar.DAY_OF_WEEK) - 1]);
    }

    /**
     * @param zaman çevrilecek an
     * @return "ss:dd:sn" biçiminde saat, ör. "09:05:03"
     */
    private static String saatMetni(Date zaman) {
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(zaman);
        return IslemGunlugu.ikiHane(takvim.get(Calendar.HOUR_OF_DAY)) + ":"
                + IslemGunlugu.ikiHane(takvim.get(Calendar.MINUTE)) + ":"
                + IslemGunlugu.ikiHane(takvim.get(Calendar.SECOND));
    }

    /**
     * Tanıtım şeridindeki sonuç etiketine mesaj yazar: başarı mavi, hata kırmızı.
     *
     * @param mesaj   gösterilecek mesaj
     * @param basarili true ise başarı, false ise hata rengi
     */
    private void sonucGoster(String mesaj, boolean basarili) {
        sonucEtiketi.setText(mesaj);
        if (basarili) {
            sonucEtiketi.setForeground(PanoTemasi.MAVI);
        }
        else {
            sonucEtiketi.setForeground(PanoTemasi.HATA);
        }
    }

    /**
     * Pencerenin "ekranı kaplama" durumunu açar ya da kapatır (F11).
     */
    private void ekraniKapla() {
        if (getExtendedState() == JFrame.MAXIMIZED_BOTH) {
            setExtendedState(JFrame.NORMAL);
        }
        else {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
    }

    // ================================================================== tanıtım işlemleri

    /**
     * Sıradaki hastayı muayeneye çağırır ("Sıradakini çağır" düğmesi ve F2 tuşu).
     * AKIŞ:
     *   1) PanoTanitimi.siradakiniCagir -> doktor oturumuyla AcilServisYonetimi.siradakiHastayiCagir,
     *   2) çekirdek sıradaki ilk başvuruyu "muayenede" yapar, dosyalara yazar,
     *   3) sonuç etiketine çağrılan hastanın protokolü ve gizlenmiş adı yazılır,
     *   4) yenile() listeyi yeniden çizer; çağrılan hasta listeden düşer.
     */
    private void siradakiniCagir() {
        try {
            Basvuru cagrilan = tanitim.siradakiniCagir();
            sonucGoster("Protokol " + cagrilan.getProtokolNo() + " ("
                    + PanoVerisi.adiMaskele(cagrilan.getHasta().getAd(), cagrilan.getHasta().getSoyad())
                    + ") muayeneye çağrıldı.", true);
        }
        catch (AcilServisHatasi ex) {
            sonucGoster(ex.getMessage(), false);
        }
        yenile();
    }

    /**
     * Tanıtımı ilk haline döndürür ("Sıfırla" düğmesi).
     * AKIŞ:
     *   1) PanoTanitimi.sifirla tanıtım klasöründeki veri dosyalarını siler,
     *   2) yeni AcilServisYonetimi varsayılan personeli ve örnek hastaları oluşturur,
     *   3) seçim kaldırılır, sonuç yazılır, yenile() listeyi yeniden çizer.
     */
    private void tanitimiSifirla() {
        try {
            tanitim.sifirla();
            listePaneli.setSeciliProtokol(-1);
            sonucGoster("Tanıtım ilk haline döndü; örnek hastalar yeniden eklendi.", true);
        }
        catch (AcilServisHatasi ex) {
            sonucGoster(ex.getMessage(), false);
        }
        yenile();
    }

    /**
     * "Örnek hasta ekle" düğmesinin dinleyicisi. Pencere, ActionListener arayüzünü kendisi
     * uyguladığı için bu metot ActionListener'ın tek metodunun gövdesidir.
     * KAVRAM: pencerenin kendisinin dinleyici olması (Slide05 s.26).
     * AKIŞ:
     *   1) PanoTanitimi.ornekHastaEkle -> OrnekVeriUretici uydurma hasta ve ölçüm üretir,
     *   2) yönetici doktor oturumuyla AcilServisYonetimi.ornekBasvuruEkle başvuruyu ekler,
     *   3) hemşire oturumuyla triyajYap, ölçümlerden gelen öneriyle düzeyi işler,
     *   4) yeni satır seçilir, sonuç yazılır, yenile() listeyi ve sayaçları yeniden çizer.
     *
     * @param olay düğmenin ürettiği olay
     */
    @Override
    public void actionPerformed(ActionEvent olay) {
        try {
            Basvuru basvuru = tanitim.ornekHastaEkle();
            listePaneli.setSeciliProtokol(basvuru.getProtokolNo());
            sonucGoster("Örnek hasta eklendi: protokol " + basvuru.getProtokolNo() + ", "
                    + Triyaj.adiniVer(basvuru.getTriyajKodu()) + ".", true);
        }
        catch (AcilServisHatasi ex) {
            sonucGoster(ex.getMessage(), false);
        }
        yenile();
    }

    // ================================================================== ekran görüntüsü

    /**
     * Veriler yüklenip pencere çizildikten sonra ekran görüntüsü alınmasını planlar.
     *
     * @param hedefDosya yazılacak PNG dosyasının yolu
     */
    private void ekranGoruntusuPlanla(final String hedefDosya) {
        // Anonim iç sınıfın içinden kullanılan parametre sonradan değişmemelidir; final
        // yazılarak bu açıkça gösterilir (YatakDenetleyici.kartDinleyicisiEkle'deki gibi).
        // KAVRAM: anonim iç sınıf dinleyici (Slide05 s.23-24); tek seferlik zamanlayıcı.
        Timer bekleme = new Timer(1500, new ActionListener() {
            /**
             * AKIŞ: 1) 1,5 saniye dolunca bu metot bir kez çalışır, 2) ekranGoruntusuAlVeKapat
             * pencereyi resme çizer, PNG yazar ve programı kapatır.
             *
             * @param olay zamanlayıcının ürettiği ActionEvent
             */
            @Override
            public void actionPerformed(ActionEvent olay) {
                ekranGoruntusuAlVeKapat(hedefDosya);
            }
        });
        bekleme.setRepeats(false);
        bekleme.start();
    }

    /**
     * Pencerenin içeriğini bir resme çizer, PNG olarak yazar ve programı kapatır.
     * Yalnızca rapordaki ekran görüntülerini üretmek için kullanılır.
     *
     * @param hedefDosya yazılacak PNG dosyasının yolu
     */
    private void ekranGoruntusuAlVeKapat(String hedefDosya) {
        JPanel icerik = (JPanel) getContentPane();
        BufferedImage resim = new BufferedImage(icerik.getWidth(), icerik.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = resim.createGraphics();
        // paint(): bileşen, ekran yerine resmin çizim nesnesine çizilir.
        icerik.paint(g2);
        g2.dispose();
        try {
            ImageIO.write(resim, "png", new File(hedefDosya));
            System.out.println("Ekran görüntüsü yazıldı: " + hedefDosya);
        }
        catch (IOException ex) {
            System.out.println("Ekran görüntüsü yazılamadı: " + ex.getMessage());
        }
        finally {
            // Görüntü yazılsa da yazılmasa da program kapanır (Slide03 s.24).
            saatZamanlayici.stop();
            yenilemeZamanlayici.stop();
            dispose();
            System.exit(0);
        }
    }

    // ================================================================== iç sınıf dinleyiciler

    /*
     * İÇ SINIF: "Hasta ekle" düğmesinin ve ad alanının (Enter) dinleyicisi.
     * KAVRAM: iç sınıf dinleyici (Slide05 s.18-22); düğmeye basınca metin alanından girdi alma (Slide05 s.4, §16.7).
     * İç sınıf, dış sınıfın private alanlarına (adAlani, tanitim, listePaneli) doğrudan erişir.
     */
    private class HastaEkleDinleyicisi implements ActionListener {

        /**
         * Metin alanına yazılan adla yeni hasta kaydeder.
         * AKIŞ:
         *   1) adAlani.getText() ile ziyaretçinin yazdığı ad soyad okunur,
         *   2) PanoTanitimi.hastaEkle: rastgele geçerli T.C. no ve şikâyetle
         *      AcilServisYonetimi.hastaKaydet (kayıt görevlisi), sonra rastgele düzeyle
         *      triyajYap (hemşire) çağrılır; Kisi sınıfı ad ve soyadı denetler,
         *   3) başarılıysa alan temizlenir, yeni satır seçilir, sonuç mavi yazılır;
         *      kural dışıysa GecersizVeriHatasi'nın mesajı (alan adıyla) kırmızı yazılır,
         *   4) yenile() listeyi, sayaçları ve ayrıntı kartını yeniden çizer.
         *
         * @param olay düğmenin ya da metin alanının ürettiği olay
         */
        @Override
        public void actionPerformed(ActionEvent olay) {
            String yazilan = adAlani.getText();
            try {
                Basvuru basvuru = tanitim.hastaEkle(yazilan);
                adAlani.setText("");
                listePaneli.setSeciliProtokol(basvuru.getProtokolNo());
                sonucGoster("Kaydedildi: protokol " + basvuru.getProtokolNo() + ", "
                        + PanoVerisi.adiMaskele(basvuru.getHasta().getAd(), basvuru.getHasta().getSoyad())
                        + ", " + Triyaj.adiniVer(basvuru.getTriyajKodu()) + ".", true);
            }
            catch (AcilServisHatasi ex) {
                sonucGoster(ex.getMessage(), false);
            }
            yenile();
        }
    }

    /*
     * İÇ SINIF: "Sıradakini çağır" ve "Sıfırla" düğmelerinin ORTAK dinleyicisi.
     * KAVRAM: tek dinleyiciyle olay kaynağını saptama (Slide05 s.25). İki düğme aynı nesneye
     * kayıtlıdır; hangi düğmeye basıldığını olay nesnesinin getSource() metodu söyler.
     */
    private class KomutDinleyicisi implements ActionListener {

        /**
         * AKIŞ:
         *   1) olay.getSource() olayı üreten düğmeyi verir; "==" ile aynı nesne mi diye bakılır,
         *   2) çağır düğmesiyse siradakiniCagir(), sıfırla düğmesiyse tanitimiSifirla() çalışır
         *      (iki metodun AKIŞ'ı kendi açıklamalarındadır).
         *
         * @param olay düğmelerden birinin ürettiği olay
         */
        @Override
        public void actionPerformed(ActionEvent olay) {
            if (olay.getSource() == cagirDugmesi) {
                siradakiniCagir();
            }
            else if (olay.getSource() == sifirlaDugmesi) {
                tanitimiSifirla();
            }
        }
    }

    /*
     * İÇ SINIF: Pencere olaylarının dinleyicisi.
     * KAVRAM: pencere olayları, WindowListener (Slide05 s.28). Arayüzün yedi metodunun hepsi
     * yazılmak zorundadır; kullanılmayanların gövdesi boştur.
     */
    private class PencereDinleyicisi implements WindowListener {

        /**
         * Pencere açılınca klavye odağı verilir; kısayollar hemen çalışsın.
         *
         * @param olay pencere olayı
         */
        @Override
        public void windowOpened(WindowEvent olay) {
            // AKIŞ: 1) pencere ilk kez görününce çalışır, 2) tanıtımda ad alanı, normal kipte
            //       liste klavye odağını alır.
            if (adAlani != null) {
                adAlani.requestFocusInWindow();
            }
            else {
                listePaneli.requestFocusInWindow();
            }
        }

        /**
         * Kullanıcı pencereyi kapatırken çalışır (pencere henüz kapanmamıştır).
         * AKIŞ:
         *   1) iki zamanlayıcı durdurulur; kapanırken yeniden okuma başlamasın,
         *   2) tanıtım kipinde veriler PanoTanitimi.kaydet ile dosyaya yazılır ve
         *      PanoTanitimi.kapat veri kilidini bırakır; normal kipte pano hiçbir dosyaya
         *      yazmaz ve kilide dokunmaz, kaydedilecek bir şey yoktur,
         *   3) metot bitince JFrame, EXIT_ON_CLOSE ayarı gereği programı kapatır.
         *
         * @param olay pencere olayı
         */
        @Override
        public void windowClosing(WindowEvent olay) {
            saatZamanlayici.stop();
            yenilemeZamanlayici.stop();
            if (tanitim != null) {
                try {
                    tanitim.kaydet();
                }
                catch (VeriDosyasiHatasi ex) {
                    System.out.println("Pano kapanırken veriler kaydedilemedi: " + ex.getMessage());
                }
                // Veri kilidi bırakılır; yoksa tanıtım bir sonraki açılışta klasörü kilitli bulur.
                tanitim.kapat();
            }
        }

        /** @param olay pencere olayı (kullanılmıyor) */
        @Override
        public void windowClosed(WindowEvent olay) {
        }

        /** @param olay pencere olayı (kullanılmıyor) */
        @Override
        public void windowIconified(WindowEvent olay) {
        }

        /** @param olay pencere olayı (kullanılmıyor) */
        @Override
        public void windowDeiconified(WindowEvent olay) {
        }

        /** @param olay pencere olayı (kullanılmıyor) */
        @Override
        public void windowActivated(WindowEvent olay) {
        }

        /** @param olay pencere olayı (kullanılmıyor) */
        @Override
        public void windowDeactivated(WindowEvent olay) {
        }
    }

    /*
     * İÇ SINIF: Bekleme listesine yapılan fare tıklamalarının dinleyicisi.
     * KAVRAM: fare olayları, MouseListener (Slide05 s.29-32). Beş metodun hepsi yazılır.
     */
    private class SatirTiklamaDinleyicisi implements MouseListener {

        /**
         * Tıklanan satırın ayrıntısını sağdaki karta getirir.
         * AKIŞ:
         *   1) olay.getY() tıklanan noktanın yüksekliğini verir,
         *   2) ListePaneli.satirIndisiBul bunun hangi satıra denk geldiğini hesaplar,
         *   3) PanoVerisi.satirVer satırı verir; boş yere tıklandıysa null döner ve seçim kalkar,
         *   4) satır seçilir: ListePaneli onu mavi zeminle, AyrintiPaneli ayrıntısıyla yeniden çizer.
         *
         * @param olay fare olayı
         */
        @Override
        public void mouseClicked(MouseEvent olay) {
            listePaneli.requestFocusInWindow();
            if (veri == null) {
                return;
            }
            int indis = listePaneli.satirIndisiBul(olay.getY());
            PanoSatiri satir = veri.satirVer(indis);
            if (satir == null) {
                listePaneli.setSeciliProtokol(-1);
            }
            else {
                listePaneli.setSeciliProtokol(satir.getProtokolNo());
            }
            ayrintiPaneli.setSatir(satir);
        }

        /** @param olay fare olayı (kullanılmıyor) */
        @Override
        public void mousePressed(MouseEvent olay) {
        }

        /** @param olay fare olayı (kullanılmıyor) */
        @Override
        public void mouseReleased(MouseEvent olay) {
        }

        /**
         * Fare listenin üstüne gelince imleç el işaretine döner; satırların tıklanabildiği belli olur.
         *
         * @param olay fare olayı
         */
        @Override
        public void mouseEntered(MouseEvent olay) {
            // AKIŞ: 1) fare listenin üstüne girer, 2) listenin imleci el işaretine çevrilir.
            listePaneli.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        /**
         * Fare listeden çıkınca imleç olağan haline döner.
         *
         * @param olay fare olayı
         */
        @Override
        public void mouseExited(MouseEvent olay) {
            // AKIŞ: 1) fare listeden çıkar, 2) imleç olağan oka döner.
            listePaneli.setCursor(Cursor.getDefaultCursor());
        }
    }

    /*
     * İÇ SINIF: Klavye kısayollarının dinleyicisi.
     * KAVRAM: klavye olayları, KeyListener (Slide05 s.33-36). Hangi tuşa basıldığını
     * getKeyCode() söyler; tuş kodları KeyEvent sınıfında VK_ ile başlayan sabitlerdir.
     */
    private class KisayolDinleyicisi implements KeyListener {

        /**
         * Kısayol tuşlarını işler.
         * AKIŞ (switch ile tuşa göre):
         *   F2  -> tanıtım kipinde siradakiniCagir() (AcilServisYonetimi.siradakiHastayiCagir),
         *   F5  -> yenile() (normal kipte dosyalar yeniden okunur),
         *   F11 -> ekraniKapla() pencereyi ekranı kaplayacak kadar büyütür ya da eski boyuna döndürür,
         *   Esc -> seçili satır bırakılır, ayrıntı kartı boşalır.
         *
         * @param olay klavye olayı
         */
        @Override
        public void keyPressed(KeyEvent olay) {
            switch (olay.getKeyCode()) {
                case KeyEvent.VK_F2:
                    if (tanitim != null) {
                        siradakiniCagir();
                    }
                    break;
                case KeyEvent.VK_F5:
                    yenile();
                    break;
                case KeyEvent.VK_F11:
                    ekraniKapla();
                    break;
                case KeyEvent.VK_ESCAPE:
                    listePaneli.setSeciliProtokol(-1);
                    ayrintiPaneli.setSatir(null);
                    break;
                default:
                    // Öbür tuşlar (ör. ad alanına yazılan harfler) kısayol değildir.
                    break;
            }
        }

        /** @param olay klavye olayı (kullanılmıyor) */
        @Override
        public void keyReleased(KeyEvent olay) {
        }

        /** @param olay klavye olayı (kullanılmıyor) */
        @Override
        public void keyTyped(KeyEvent olay) {
        }
    }

    // ================================================================== başlatma

    /**
     * Panoyu komut satırı argümanlarına göre açar.
     *   (argüman yok)          -> normal kip, "veri" klasörü
     *   klasör                 -> normal kip, verilen klasör
     *   tanitim                -> tanıtım kipi, geçici klasörde acil-servis-tanitim
     *   tanitim klasör         -> tanıtım kipi, verilen klasör (ör. /files/acil-veri)
     *   tanitim klasör tarayici -> aynısı; açılışta önceki sayfadan kalan veri kilidi silinir
     *
     * @param args komut satırı argümanları
     */
    public static void main(String[] args) {
        VeriKaynagi kaynak;
        if (args.length > 0 && args[0].equals(TANITIM_ARGUMANI)) {
            // SLAYT DIŞI: System.getProperty("java.io.tmpdir") sistemin geçici klasörünü verir.
            File klasor = new File(System.getProperty("java.io.tmpdir"), TANITIM_KLASORU);
            if (args.length > 1) {
                klasor = new File(args[1]);
            }
            PanoTanitimi tanitimKaynagi = new PanoTanitimi(klasor);
            // Sitedeki sayfa üçüncü argüman olarak "tarayici" verir (bkz. PanoTanitimi NEDEN).
            if (args.length > 2 && args[2].equals(TARAYICI_ARGUMANI)) {
                tanitimKaynagi.setOncekiKilidiKaldir(true);
            }
            try {
                tanitimKaynagi.baslat();
            }
            catch (AcilServisHatasi ex) {
                // Tarayıcıda konsol görünmediği için hata bir pencereyle de bildirilir.
                System.out.println("Tanıtım başlatılamadı: " + ex.getMessage());
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Tanıtım başlatılamadı",
                        JOptionPane.ERROR_MESSAGE);
                // Yükleme başarılı olup sonraki adım düştüyse kilit alınmıştır; bırakılır.
                tanitimKaynagi.kapat();
                return;
            }
            // Masaüstünde Ctrl+C ya da Stop ile durdurulursa da kilit bırakılsın.
            if (args.length <= 2) {
                tanitimKaynagi.kapanisKancasiKaydet();
            }
            kaynak = tanitimKaynagi;
        }
        else {
            File klasor = new File(AcilServisYonetimi.VARSAYILAN_KLASOR);
            if (args.length > 0) {
                klasor = new File(args[0]);
            }
            kaynak = new KlasorKaynagi(klasor);
        }
        BeklemePanosu pano = new BeklemePanosu(kaynak);
        pano.goster();
    }
}

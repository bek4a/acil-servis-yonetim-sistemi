package com.acilservis.pano;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import javax.swing.JPanel;

/*
 * DOSYA  : ListePaneli.java
 * GÖREVİ : Bekleme sırasını büyük yazıyla, satır satır çizer: sıra, protokol numarası,
 *          adı gizlenmiş hasta, triyaj şeridi (renk + yazılı ad), bekleme süresi.
 *          Panele sığmayan satırlar için en altta "+ N hasta daha" yazar. Fareyle
 *          tıklanan yerin hangi satır olduğunu da bu sınıf söyler (satirIndisiBul).
 * KAVRAM : Kalıtım -> JPanel'den türer (extends)                        Slide02 s.3
 * KAVRAM : Override -> paintComponent üst sınıftaki metodun yeniden yazılmasıdır;
 *          Swing paneli çizeceği zaman bu gövdeyi çağırır. İlk satırda super ile üst
 *          sınıfın metodu çağrılır, zemin önce onun tarafından boyanır  Slide02 s.20-23
 * KAVRAM : Dinamik bağlama -> repaint() çağrılınca Swing JPanel türünden bir değişkenle
 *          paintComponent'i çağırır; çalışan gövde bu sınıfınkidir       Slide02 s.30-33
 * KAVRAM : Casting -> paintComponent'e gelen Graphics nesnesi gerçekte Graphics2D'dir;
 *          kenar yumuşatma gibi ek metotlar için dönüştürülür           Slide02 s.34-36
 * SLAYT DIŞI: Graphics2D çizim metotları (fillRoundRect, drawString, clipRect, FontMetrics,
 *          RenderingHints).
 *          Slaytlarda çizim yok; panoyu uzaktan okunur kılmanın en sade yolu satırları
 *          kendimiz çizmektir.
 * İLİŞKİ : PanoVerisi ve PanoSatiri (çizilen veri), PanoTemasi (renk ve yazı tipi),
 *          BeklemePanosu (veriyi verir, fare dinleyicisini bu panele ekler).
 * NEDEN  : Satırlar hazır bir tabloyla değil elle çizilir: uzaktan okunacak büyük yazı, renkli
 *          düzey şeridi ve satır yüksekliği tam istenen gibi olsun diye.
 */
public class ListePaneli extends JPanel {

    /** Sütun başlıklarının bulunduğu bandın yüksekliği. */
    public static final int BASLIK_YUKSEKLIGI = 42;
    /** Her hasta satırının yüksekliği. */
    public static final int SATIR_YUKSEKLIGI = 60;
    /** Sol ve sağ kenar boşluğu. */
    private static final int KENAR = 24;
    /** Sütunların sol kenarları: sıra, protokol, hasta adı. */
    private static final int SIRA_X = KENAR;
    private static final int PROTOKOL_X = KENAR + 64;
    private static final int AD_X = KENAR + 190;
    /** Dar pencerede protokol sütunu gösterilmez; ad, sıranın hemen yanından başlar. */
    private static final int DAR_AD_X = KENAR + 64;
    /** Bu genişlikten dar panel "dar" sayılır. */
    private static final int DAR_GENISLIK = 760;
    /** Bekleme sütununun genişliği. */
    private static final int BEKLEME_GENISLIGI = 160;

    private PanoVerisi veri;

    /** Seçili satırın protokol numarası; seçili satır yoksa -1. */
    private int seciliProtokol = -1;

    /** Veri hiç okunamadıysa true; o zaman "okunuyor" yerine "okunamadı" yazılır. */
    private boolean okumaHatasi = false;

    /** Lacivert zeminli, odaklanabilen (klavye kısayolları için) boş panel. */
    public ListePaneli() {
        setBackground(PanoTemasi.LACIVERT);
        setFocusable(true);
    }

    /**
     * Çizilecek veriyi değiştirir ve paneli yeniden çizdirir.
     *
     * @param veri panonun yeni verisi
     */
    public void setVeri(PanoVerisi veri) {
        this.veri = veri;
        okumaHatasi = false;
        // repaint(): "uygun ilk anda yeniden çiz" isteğidir; Swing paintComponent'i kendisi çağırır.
        repaint();
    }

    /**
     * Verinin okunamadığını bildirir. Daha önce okunmuş bir liste varsa o gösterilmeye devam
     * eder; hiç okunmadıysa "okunuyor" yerine "okunamadı" yazılır.
     *
     * @param hata veri okunamadıysa true
     */
    public void setOkumaHatasi(boolean hata) {
        okumaHatasi = hata;
        repaint();
    }

    /** @return seçili satırın protokol numarası; yoksa -1 */
    public int getSeciliProtokol() {
        return seciliProtokol;
    }

    /**
     * @param seciliProtokol vurgulanacak satırın protokol numarası; seçimi kaldırmak için -1
     */
    public void setSeciliProtokol(int seciliProtokol) {
        this.seciliProtokol = seciliProtokol;
        repaint();
    }

    /** @return panelin yüksekliğine sığan satır sayısı (en az 1) */
    public int sigacakSatirSayisi() {
        // En alttaki "+ N hasta daha" yazısı için yarım satırlık yer bırakılır.
        int sigan = (getHeight() - BASLIK_YUKSEKLIGI - SATIR_YUKSEKLIGI / 2) / SATIR_YUKSEKLIGI;
        if (sigan < 1) {
            return 1;
        }
        return sigan;
    }

    /**
     * Farenin tıkladığı yüksekliğin hangi satıra denk geldiğini bulur.
     *
     * @param y panelin üst kenarına göre tıklanan nokta
     * @return satırın indisi (0'dan başlar); başlığa, boş yere ya da görünmeyen bir
     *         satıra denk geliyorsa -1
     */
    public int satirIndisiBul(int y) {
        if (veri == null || y < BASLIK_YUKSEKLIGI) {
            return -1;
        }
        int indis = (y - BASLIK_YUKSEKLIGI) / SATIR_YUKSEKLIGI;
        if (indis >= veri.satirSayisi() || indis >= sigacakSatirSayisi()) {
            return -1;
        }
        return indis;
    }

    /**
     * Paneli çizer. Swing bu metodu panel ilk göründüğünde, boyutu değiştiğinde ve
     * repaint() istendiğinde kendisi çağırır; biz doğrudan çağırmayız.
     * AKIŞ:
     *   1) super.paintComponent zemini lacivert boyar,
     *   2) sütun başlıkları yazılır,
     *   3) veri yoksa ya da liste boşsa ortaya açıklama yazılır,
     *   4) sığan kadar satır çizilir; sığmayanların sayısı en alta yazılır.
     *
     * @param g Swing'in verdiği çizim nesnesi
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Kenar yumuşatma: büyük yazılar ve yuvarlak köşeler tırtıklı görünmesin.
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        basliklariCiz(g2);

        if (veri == null && okumaHatasi) {
            ortayaYaz(g2, "Veriler okunamadı.", "Nedeni aşağıdaki kırmızı uyarı satırında yazıyor.");
            return;
        }
        if (veri == null) {
            ortayaYaz(g2, "Veriler okunuyor…", "");
            return;
        }
        if (veri.satirSayisi() == 0) {
            ortayaYaz(g2, "Şu anda bekleyen hasta yok.",
                    "Kaydı ve triyajı yapılan hastalar burada sırasıyla görünür.");
            return;
        }

        int gosterilecek = veri.satirSayisi();
        if (gosterilecek > sigacakSatirSayisi()) {
            gosterilecek = sigacakSatirSayisi();
        }
        for (int i = 0; i < gosterilecek; i++) {
            satirCiz(g2, veri.satirVer(i), i, BASLIK_YUKSEKLIGI + i * SATIR_YUKSEKLIGI);
        }
        int kalan = veri.satirSayisi() - gosterilecek;
        if (kalan > 0) {
            g2.setFont(PanoTemasi.yazi(false, 20f));
            g2.setColor(PanoTemasi.BUZ_MAVISI);
            int y = BASLIK_YUKSEKLIGI + gosterilecek * SATIR_YUKSEKLIGI + 30;
            g2.drawString("+ " + kalan + " hasta daha sırada", KENAR, y);
        }
    }

    /**
     * Sütun başlıklarını ve altındaki ayırıcı çizgiyi çizer.
     *
     * @param g2 çizim nesnesi
     */
    private void basliklariCiz(Graphics2D g2) {
        int genislik = getWidth();
        g2.setFont(PanoTemasi.yazi(true, 18f));
        g2.setColor(PanoTemasi.BUZ_MAVISI);
        int y = BASLIK_YUKSEKLIGI - 14;
        g2.drawString("SIRA", SIRA_X, y);
        if (!darMi()) {
            g2.drawString("PROTOKOL", PROTOKOL_X, y);
        }
        g2.drawString("HASTA", adX(), y);
        g2.drawString("TRİYAJ", seritX(), y);
        sagaYasliYaz(g2, "BEKLEME", genislik - KENAR, y);
        g2.setColor(PanoTemasi.AYIRICI);
        g2.fillRect(KENAR, BASLIK_YUKSEKLIGI - 2, genislik - 2 * KENAR, 2);
    }

    /**
     * Tek bir hasta satırını çizer.
     *
     * @param g2    çizim nesnesi
     * @param satir çizilecek satırın verisi
     * @param indis satırın listedeki yeri (zemin bandı ve seçim için)
     * @param ust   satırın üst kenarının yüksekliği
     */
    private void satirCiz(Graphics2D g2, PanoSatiri satir, int indis, int ust) {
        int genislik = getWidth();
        boolean secili = satir.getProtokolNo() == seciliProtokol;

        // Zemin: seçili satır mavi, öbürleri birer atlayarak hafif açık bant.
        if (secili) {
            g2.setColor(PanoTemasi.MAVI);
            g2.fillRoundRect(KENAR - 12, ust + 4, genislik - 2 * KENAR + 24, SATIR_YUKSEKLIGI - 8, 14, 14);
        }
        else if (indis % 2 == 0) {
            g2.setColor(PanoTemasi.SATIR_BANDI);
            g2.fillRoundRect(KENAR - 12, ust + 4, genislik - 2 * KENAR + 24, SATIR_YUKSEKLIGI - 8, 14, 14);
        }

        // Yazının taban çizgisi satırın ortasına göre hesaplanır.
        int taban = ust + SATIR_YUKSEKLIGI / 2 + 11;

        // Sıra numarası: triyaj bekleyenin henüz sırası yoktur, kısa çizgi konur.
        g2.setFont(PanoTemasi.sayi(30f));
        g2.setColor(PanoTemasi.BEYAZ);
        if (satir.getSiraNo() == PanoSatiri.SIRA_YOK) {
            g2.setColor(PanoTemasi.BUZ_MAVISI);
            g2.drawString("–", SIRA_X + 6, taban);
        }
        else {
            g2.drawString(String.valueOf(satir.getSiraNo()), SIRA_X, taban);
        }

        // Dar pencerede protokol numarası yalnızca sağdaki ayrıntı kartında görünür.
        if (!darMi()) {
            g2.setFont(PanoTemasi.sayi(26f));
            g2.setColor(PanoTemasi.BUZ_MAVISI);
            if (secili) {
                g2.setColor(PanoTemasi.BEYAZ);
            }
            g2.drawString(String.valueOf(satir.getProtokolNo()), PROTOKOL_X, taban - 1);
        }

        // Ad, şeridin altına taşmasın diye yalnızca kendi sütununa çizilir (kırpma).
        Shape eskiKirpma = g2.getClip();
        g2.clipRect(adX(), ust, seritX() - adX() - 16, SATIR_YUKSEKLIGI);
        g2.setFont(PanoTemasi.yazi(true, 30f));
        g2.setColor(PanoTemasi.BEYAZ);
        g2.drawString(satir.getMaskeliAd(), adX(), taban + 2);
        g2.setClip(eskiKirpma);

        triyajSeridiCiz(g2, satir.getTriyajKodu(), satir.kisaTriyajAdi(),
                seritX(), ust + 12, seritGenisligi(), SATIR_YUKSEKLIGI - 24, 21f);

        g2.setFont(PanoTemasi.sayi(26f));
        g2.setColor(PanoTemasi.BEYAZ);
        sagaYasliYaz(g2, satir.beklemeMetni(), genislik - KENAR, taban - 1);
    }

    /** @return panel dar mı (ör. 1024 piksellik pencere); darsa sütunlar sıkıştırılır */
    private boolean darMi() {
        return getWidth() < DAR_GENISLIK;
    }

    /** @return hasta adı sütununun sol kenarı */
    private int adX() {
        if (darMi()) {
            return DAR_AD_X;
        }
        return AD_X;
    }

    /** @return triyaj şeridinin genişliği; dar pencerede ada yer kalsın diye daralır */
    private int seritGenisligi() {
        if (darMi()) {
            return 160;
        }
        return 200;
    }

    /** @return triyaj şeridinin sol kenarı (bekleme sütununun hemen solunda) */
    private int seritX() {
        return getWidth() - KENAR - BEKLEME_GENISLIGI - seritGenisligi() - 16;
    }

    /**
     * Triyaj düzeyini renkli, yuvarlak köşeli bir şerit ve üstündeki yazılı adıyla çizer.
     * Renk tek başına anlam taşımaz; yazı her zaman vardır. Triyajı yapılmamış başvuru için
     * şerit doldurulmaz, yalnızca çerçevesi çizilir. AyrintiPaneli de bu metodu kullanır.
     *
     * @param g2         çizim nesnesi
     * @param triyajKodu düzeyin kodu
     * @param ad         şeridin üstüne yazılacak ad
     * @param x          sol kenar
     * @param y          üst kenar
     * @param en         genişlik
     * @param boy        yükseklik
     * @param punto      yazının boyutu
     */
    public static void triyajSeridiCiz(Graphics2D g2, int triyajKodu, String ad,
                                       int x, int y, int en, int boy, float punto) {
        Color renk = PanoTemasi.triyajRengi(triyajKodu);
        if (renk != null) {
            g2.setColor(renk);
            g2.fillRoundRect(x, y, en, boy, boy, boy);
        }
        else {
            g2.setColor(PanoTemasi.BUZ_MAVISI);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 1, y + 1, en - 2, boy - 2, boy, boy);
        }
        g2.setFont(PanoTemasi.yazi(true, punto));
        g2.setColor(PanoTemasi.triyajYaziRengi(triyajKodu));
        FontMetrics olcu = g2.getFontMetrics();
        int yaziX = x + (en - olcu.stringWidth(ad)) / 2;
        // Yazıyı dikeyde ortalamak: taban çizgisi = orta + (yükselti - alçalma) / 2
        int yaziY = y + (boy + olcu.getAscent() - olcu.getDescent()) / 2;
        g2.drawString(ad, yaziX, yaziY);
    }

    /**
     * Metni sağ kenarı verilen noktaya gelecek biçimde yazar.
     *
     * @param g2    çizim nesnesi
     * @param metin yazılacak metin
     * @param sag   metnin bitmesi gereken x
     * @param taban yazının taban çizgisi
     */
    private static void sagaYasliYaz(Graphics2D g2, String metin, int sag, int taban) {
        int en = g2.getFontMetrics().stringWidth(metin);
        g2.drawString(metin, sag - en, taban);
    }

    /**
     * Liste boşken panelin ortasına iki satırlık açıklama yazar.
     *
     * @param g2     çizim nesnesi
     * @param baslik büyük yazılacak ilk satır
     * @param alt    küçük yazılacak ikinci satır; boş olabilir
     */
    private void ortayaYaz(Graphics2D g2, String baslik, String alt) {
        int orta = BASLIK_YUKSEKLIGI + (getHeight() - BASLIK_YUKSEKLIGI) / 2;
        g2.setFont(PanoTemasi.yazi(true, 34f));
        g2.setColor(PanoTemasi.BEYAZ);
        int en = g2.getFontMetrics().stringWidth(baslik);
        g2.drawString(baslik, (getWidth() - en) / 2, orta);
        g2.setFont(PanoTemasi.yazi(false, 22f));
        g2.setColor(PanoTemasi.BUZ_MAVISI);
        en = g2.getFontMetrics().stringWidth(alt);
        g2.drawString(alt, (getWidth() - en) / 2, orta + 40);
    }
}

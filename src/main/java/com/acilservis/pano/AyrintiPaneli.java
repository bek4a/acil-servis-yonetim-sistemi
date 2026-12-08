package com.acilservis.pano;

import com.acilservis.model.Triyaj;

import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/*
 * DOSYA  : AyrintiPaneli.java
 * GÖREVİ : Listede tıklanan satırın ayrıntılarını sağ sütunda gösterir: gizlenmiş ad,
 *          protokol, triyaj düzeyinin tam adı, durum, sıradaki yeri, geliş saati ve şekli,
 *          bekleme süresi. Satır seçilmemişse ne yapılacağını yazar.
 * KAVRAM : Kalıtım ve override -> JPanel'den türer, paintComponent yeniden yazılır  Slide02 s.3, s.20-23
 * KAVRAM : null referans -> seçili satır yoksa alan null'dır; çizmeden önce bakılır  Slide01 s.28-31
 * SLAYT DIŞI: Graphics2D çizim metotları (bkz. ListePaneli).
 * İLİŞKİ : PanoSatiri (gösterilen veri), ListePaneli.triyajSeridiCiz (şerit), BeklemePanosu
 *          (fare dinleyicisi tıklanan satırı buraya verir).
 * NEDEN  : Pano herkese açık bir ekrandır; burada da hastanın tam adı, T.C. numarası ve
 *          şikâyeti gösterilmez. PanoSatiri bu bilgileri zaten taşımaz.
 */
public class AyrintiPaneli extends JPanel {

    private static final int KENAR = 22;

    /** Gösterilen satır; seçili satır yoksa null. */
    private PanoSatiri satir;

    /** Lacivert zeminli boş panel. */
    public AyrintiPaneli() {
        setBackground(PanoTemasi.LACIVERT);
    }

    /** @return gösterilen satır; yoksa null */
    public PanoSatiri getSatir() {
        return satir;
    }

    /**
     * @param satir gösterilecek satır; seçimi kaldırmak için null
     */
    public void setSatir(PanoSatiri satir) {
        this.satir = satir;
        repaint();
    }

    /**
     * Kartın çerçevesini ve içindeki bilgileri çizer.
     *
     * @param g Swing'in verdiği çizim nesnesi
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(PanoTemasi.AYIRICI);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);

        g2.setFont(PanoTemasi.yazi(true, 18f));
        g2.setColor(PanoTemasi.BUZ_MAVISI);
        g2.drawString("SEÇİLİ HASTA", KENAR, 38);

        if (satir == null) {
            g2.setFont(PanoTemasi.yazi(false, 21f));
            g2.drawString("Ayrıntı için listeden", KENAR, 84);
            g2.drawString("bir satıra tıklayın.", KENAR, 112);
            return;
        }

        g2.setFont(PanoTemasi.yazi(true, 32f));
        g2.setColor(PanoTemasi.BEYAZ);
        g2.drawString(satir.getMaskeliAd(), KENAR, 86);

        // Şeritte düzeyin tam adı yazar, ör. "Kırmızı (kategori 2)".
        ListePaneli.triyajSeridiCiz(g2, satir.getTriyajKodu(), Triyaj.adiniVer(satir.getTriyajKodu()),
                KENAR, 104, getWidth() - 2 * KENAR, 40, 20f);

        String sira = "Triyaj bekleniyor";
        if (satir.getSiraNo() != PanoSatiri.SIRA_YOK) {
            sira = satir.getSiraNo() + ". sırada";
        }
        int y = 184;
        y = bilgiYaz(g2, "Protokol", String.valueOf(satir.getProtokolNo()), y);
        y = bilgiYaz(g2, "Durum", satir.durumMetni(), y);
        y = bilgiYaz(g2, "Sıra", sira, y);
        y = bilgiYaz(g2, "Geliş", satir.gelisSaatiMetni() + "  ·  " + satir.gelisSekliMetni(), y);
        bilgiYaz(g2, "Bekleme", satir.beklemeMetni(), y);
    }

    /**
     * Bir bilgi satırı yazar: solda küçük, buz mavisi etiket; sağında beyaz değer.
     *
     * @param g2    çizim nesnesi
     * @param etiket bilginin adı
     * @param deger bilginin değeri
     * @param y     yazının taban çizgisi
     * @return bir sonraki satırın taban çizgisi
     */
    private int bilgiYaz(Graphics2D g2, String etiket, String deger, int y) {
        // Alan kalmadıysa yazılmaz; yazı kartın dışına taşmasın.
        if (y > getHeight() - 12) {
            return y;
        }
        g2.setFont(PanoTemasi.yazi(false, 18f));
        g2.setColor(PanoTemasi.BUZ_MAVISI);
        g2.drawString(etiket, KENAR, y);
        g2.setFont(PanoTemasi.yazi(true, 22f));
        g2.setColor(PanoTemasi.BEYAZ);
        g2.drawString(deger, KENAR + 100, y);
        return y + 36;
    }
}

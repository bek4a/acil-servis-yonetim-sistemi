package com.acilservis.pano;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/*
 * DOSYA  : SayacKutusu.java
 * GÖREVİ : Panonun üstündeki sayaç kutularından birini çizer: renkli zemin, üstte yazılı
 *          ad ("Kırmızı", "Sarı", "Yeşil", "Triyaj bekliyor"), altında büyük sayı. Renk tek
 *          başına anlam taşımasın diye ad her zaman yazılır.
 * KAVRAM : Kalıtım -> JPanel'den türer                                   Slide02 s.3
 * KAVRAM : Override -> paintComponent yeniden yazılır, önce super çağrılır  Slide02 s.20-23
 * KAVRAM : Kapsülleme -> sayı yalnızca setSayi ile değişir; setSayi yeniden çizdirir  Slide01 s.47-54
 * SLAYT DIŞI: Graphics2D çizim metotları (bkz. ListePaneli).
 * İLİŞKİ : BeklemePanosu dört kutu oluşturur ve her yenilemede setSayi çağırır; renk ve
 *          yazı tipi PanoTemasi'ndan gelir.
 * NEDEN  : Dört sayaç aynı çizimi kullanır; ayrı bir sınıf olunca kod bir kez yazılır.
 */
public class SayacKutusu extends JPanel {

    private String ad;
    private int sayi;
    /** Kutunun zemin rengi; null ise kutu doldurulmaz, yalnızca çerçevesi çizilir. */
    private Color zemin;
    private Color yaziRengi;

    /**
     * @param ad        sayının altında yazacak ad
     * @param zemin     kutunun rengi; null ise yalnızca çerçeve çizilir
     * @param yaziRengi sayının ve adın rengi
     */
    public SayacKutusu(String ad, Color zemin, Color yaziRengi) {
        this.ad = ad;
        this.zemin = zemin;
        this.yaziRengi = yaziRengi;
        // Kutunun köşeleri yuvarlak; köşelerin dışında panelin kendi zemini görünmesin.
        setOpaque(false);
        setPreferredSize(new Dimension(200, 96));
    }

    /** @return kutuda gösterilen sayı */
    public int getSayi() {
        return sayi;
    }

    /**
     * Sayıyı değiştirir; değiştiyse kutuyu yeniden çizdirir.
     *
     * @param sayi yeni sayı
     */
    public void setSayi(int sayi) {
        if (this.sayi != sayi) {
            this.sayi = sayi;
            repaint();
        }
    }

    /**
     * Kutuyu çizer: yuvarlak köşeli zemin (ya da çerçeve), üstte ad, altında büyük sayı.
     *
     * @param g Swing'in verdiği çizim nesnesi
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int en = getWidth();
        int boy = getHeight();
        if (zemin != null) {
            g2.setColor(zemin);
            g2.fillRoundRect(0, 0, en, boy, 18, 18);
        }
        else {
            g2.setColor(PanoTemasi.BUZ_MAVISI);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, en - 3, boy - 3, 18, 18);
        }

        // Üstte ad, altında büyük sayı. Ad kutuya sığmıyorsa (dar pencere) punto
        // sığana kadar birer birer küçültülür.
        g2.setColor(yaziRengi);
        float punto = 20f;
        g2.setFont(PanoTemasi.yazi(true, punto));
        while (g2.getFontMetrics().stringWidth(ad) > en - 36 && punto > 12f) {
            punto--;
            g2.setFont(PanoTemasi.yazi(true, punto));
        }
        g2.drawString(ad, 18, 32);
        g2.setFont(PanoTemasi.sayi(48f));
        g2.drawString(String.valueOf(sayi), 18, boy - 14);
    }
}

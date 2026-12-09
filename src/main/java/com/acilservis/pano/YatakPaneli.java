package com.acilservis.pano;

import com.acilservis.model.Oran;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/*
 * DOSYA  : YatakPaneli.java
 * GÖREVİ : Sayaç satırının sağındaki gözlem yatağı kutusunu çizer: üstte "Dolu gözlem
 *          yatağı", altında "7/12" ve yanında her yatak için küçük bir kare (dolu kare
 *          açık mavi dolgulu, boş kare yalnızca çerçeveli). Doluluk hem sayıyla hem
 *          dolu/boş biçimiyle anlatılır; renk tek başına anlam taşımaz.
 * KAVRAM : Kalıtım ve override -> JPanel'den türer, paintComponent yeniden yazılır  Slide02 s.3, s.20-23
 * KAVRAM : İç içe for döngüsü -> kareler satır ve sütun olarak dizilir  NYP-hafta1 s.12
 * KAVRAM : Oran sınıfı -> doluluk oranı pay ve payda olarak okunur (çekirdekteki Oran)
 * KAVRAM : while döngüsü -> sayı karelere değene kadar yazı boyutu küçültülür  NYP-hafta1 s.12
 * SLAYT DIŞI: Graphics2D çizim metotları ve FontMetrics (bkz. ListePaneli).
 * İLİŞKİ : PanoVerisi (yatakDoluMu, getYatakDolulugu), PanoTemasi, BeklemePanosu.
 * NEDEN  : Yatak doluluğu sayının yanında karelerle de gösterilir: uzaktan bakan biri yazıyı
 *          okumadan da ne kadar dolu olduğunu görebilsin.
 */
public class YatakPaneli extends JPanel {

    /** Bir satırdaki kare sayısı; 12 yatak 2 satır olur. */
    private static final int SUTUN_SAYISI = 6;
    private static final int KARE = 16;
    private static final int ARALIK = 5;
    private static final int KENAR = 20;
    /** Sayı ile kareler arasında en az bırakılacak boşluk. */
    private static final int SAYI_BOSLUGU = 12;
    /** Sayının yazı boyutu: en büyük ve en küçük değer. */
    private static final float SAYI_BOYUTU = 42f;
    private static final float EN_KUCUK_SAYI_BOYUTU = 24f;

    private PanoVerisi veri;

    /** Saydam zeminli, sayaç kutularıyla aynı yükseklikte panel. */
    public YatakPaneli() {
        setOpaque(false);
        setPreferredSize(new Dimension(280, 96));
    }

    /**
     * @param veri panonun yeni verisi; panel yeniden çizilir
     */
    public void setVeri(PanoVerisi veri) {
        this.veri = veri;
        repaint();
    }

    /**
     * Çerçeveyi, başlığı, "dolu/toplam" sayısını ve yatak karelerini çizer.
     *
     * @param g Swing'in verdiği çizim nesnesi
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(PanoTemasi.BUZ_MAVISI);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);

        g2.setFont(PanoTemasi.yazi(true, 20f));
        g2.drawString("Dolu gözlem yatağı", KENAR, 32);
        if (veri == null) {
            return;
        }

        // Kareler sağ kenara yaslanır.
        int karelerinGenisligi = SUTUN_SAYISI * (KARE + ARALIK) - ARALIK;
        int sol = getWidth() - KENAR - karelerinGenisligi;
        sayiyiCiz(g2, sol);
        kareleriCiz(g2, sol);
    }

    /**
     * "dolu/toplam" sayısını karelerin soluna çizer. En geniş hali ("12/12") ölçülür; sığmazsa yazı
     * boyutu küçültülür. Böylece pay iki haneli olunca son hane karelerin üstüne binmez.
     *
     * @param g2  çizim nesnesi
     * @param sol karelerin başladığı x konumu (sayı bunun soluna sığmalı)
     */
    private void sayiyiCiz(Graphics2D g2, int sol) {
        Oran oran = veri.getYatakDolulugu();
        String enGenisMetin = oran.getPayda() + "/" + oran.getPayda();
        float boyut = SAYI_BOYUTU;
        g2.setFont(PanoTemasi.sayi(boyut));
        FontMetrics olcu = g2.getFontMetrics();
        while (KENAR + olcu.stringWidth(enGenisMetin) + SAYI_BOSLUGU > sol && boyut > EN_KUCUK_SAYI_BOYUTU) {
            boyut = boyut - 2f;
            g2.setFont(PanoTemasi.sayi(boyut));
            olcu = g2.getFontMetrics();
        }
        g2.setColor(PanoTemasi.BEYAZ);
        g2.drawString(oran.getPay() + "/" + oran.getPayda(), KENAR, 82);
    }

    /**
     * Yatak karelerini satır ve sütun olarak çizer: dolu yatak dolu kare, boş yatak çerçeve.
     *
     * @param g2  çizim nesnesi
     * @param sol ilk sütunun x konumu
     */
    private void kareleriCiz(Graphics2D g2, int sol) {
        int ust = 46;
        int satirSayisi = (veri.yatakSayisi() + SUTUN_SAYISI - 1) / SUTUN_SAYISI;
        for (int satir = 0; satir < satirSayisi; satir++) {
            for (int sutun = 0; sutun < SUTUN_SAYISI; sutun++) {
                int indis = satir * SUTUN_SAYISI + sutun;
                if (indis < veri.yatakSayisi()) {
                    int x = sol + sutun * (KARE + ARALIK);
                    int y = ust + satir * (KARE + ARALIK);
                    if (veri.yatakDoluMu(indis)) {
                        // Açık mavi yalnızca zemin olarak kullanılır.
                        g2.setColor(PanoTemasi.ACIK_MAVI);
                        g2.fillRoundRect(x, y, KARE, KARE, 5, 5);
                    }
                    else {
                        g2.setColor(PanoTemasi.BUZ_MAVISI);
                        g2.drawRoundRect(x, y, KARE - 1, KARE - 1, 5, 5);
                    }
                }
            }
        }
    }
}

package com.acilservis.arayuz;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

import java.io.IOException;
import java.util.ArrayList;

/*
 * DOSYA  : YardimPenceresiDenetleyici.java
 * GÖREVİ : Yardım penceresinin (F1) denetleyicisidir. Açık ekranın birkaç cümlelik yardım
 *          metnini ve klavye kısayollarının listesini gösterir. Metni ekranın kendisi verir
 *          (EkranDenetleyici.yardimMetni); bu sınıf yalnızca yazar.
 * KAVRAM : fx:id alanları ve onAction olay metodu                       NYP_JavaFx s.30-35
 * KAVRAM : static metot -> ac() nesne oluşturmadan çağrılır; pencereyi kendisi kurar  Slide01 s.41-43
 * KAVRAM : ArrayList -> kısayolların tuşları ve işleri iki listede, aynı sırada  Slide01 s.81-88
 * KAVRAM : Tür dönüşümü (casting) -> AltPencere denetleyiciyi Object olarak verir   Slide02 s.34-36
 * SLAYT DIŞI: GridPane (nedeni yardim.fxml'de).
 * İLİŞKİ : yardim.fxml (görünüm), AltPencere (pencereyi açar), AnaPencereDenetleyici (F1 ve
 *          "Yardım" düğmesi; metni ve kısayolları verir).
 * NEDEN  : Yardım metni her ekranın kendi sınıfındadır (soyut yardimMetni): ekran değişince
 *          yardımı da aynı dosyada güncellenir; bu pencere metni yalnızca gösterir.
 */
public class YardimPenceresiDenetleyici {

    @FXML
    private Label baslik;

    @FXML
    private Label ekranMetni;

    @FXML
    private GridPane kisayolTablosu;

    /**
     * Yardım penceresini açar ve kullanıcı kapatana kadar bekler (ekran görüntüsü kipinde beklemez).
     * AKIŞ:
     *   1) AltPencere yardim.fxml'i yükler; bu sınıfın bir nesnesi oluşur,
     *   2) başlık, ekranın yardım metni ve kısayol tablosu doldurulur,
     *   3) pencere gösterilir.
     *
     * @param sahipOge   pencerenin üstünde açılacağı ana penceredeki bir öğe
     * @param ekranAdi   açık ekranın menüdeki adı, ör. "Özet"
     * @param metin      ekranın yardım metni; paragraflar "\n\n" ile ayrılır
     * @param tuslar     kısayol tuşları, ör. "Ctrl + 1"
     * @param isler      tuşların işleri, aynı sırada
     */
    public static void ac(Node sahipOge, String ekranAdi, String metin, ArrayList<String> tuslar,
                          ArrayList<String> isler) {
        try {
            AltPencere pencere = new AltPencere("yardim.fxml", "Yardım", sahipOge);
            YardimPenceresiDenetleyici denetleyici = (YardimPenceresiDenetleyici) pencere.getDenetleyici();
            denetleyici.baslik.setText("Yardım: " + ekranAdi);
            denetleyici.ekranMetni.setText(metin);
            denetleyici.kisayollariYaz(tuslar, isler);
            pencere.goster();
        }
        catch (IOException ex) {
            System.out.println("Yardım penceresi açılamadı: " + ex.getMessage());
        }
    }

    /**
     * Kısayolları tabloya yazar: her kısayol bir tuş ("sayi" yazı tipiyle) ve işinden oluşur.
     * Liste uzun olduğu için iki yana bölünür: ilk yarısı sol iki sütuna, kalanı sağ iki sütuna
     * yazılır; böylece pencere 1280x800 ekrana sığar.
     *
     * @param tuslar tuşlar
     * @param isler  işler, aynı sırada
     */
    private void kisayollariYaz(ArrayList<String> tuslar, ArrayList<String> isler) {
        kisayolTablosu.getChildren().clear();
        // Yukarı yuvarlanmış yarı: 15 kısayolda soldaki yanda 8 satır olur.
        int yari = (tuslar.size() + 1) / 2;
        for (int i = 0; i < tuslar.size(); i++) {
            Label tus = new Label(tuslar.get(i));
            tus.getStyleClass().addAll("sayi", "tus-etiketi");
            Label is = new Label(isler.get(i));
            is.setWrapText(true);
            is.setMinHeight(Label.USE_PREF_SIZE);
            int sutun = 0;
            int satir = i;
            if (i >= yari) {
                sutun = 2;
                satir = i - yari;
            }
            kisayolTablosu.add(tus, sutun, satir);
            kisayolTablosu.add(is, sutun + 1, satir);
        }
    }

    /**
     * AKIŞ: "Kapat" düğmesine (Enter ya da Esc) basılınca pencere kapanır.
     * FXML'deki onAction="#onKapatClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onKapatClick() {
        baslik.getScene().getWindow().hide();
    }
}

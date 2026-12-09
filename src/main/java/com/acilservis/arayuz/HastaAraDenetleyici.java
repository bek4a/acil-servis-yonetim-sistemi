package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import com.acilservis.istisna.YetkisizIslemHatasi;
import com.acilservis.model.Hasta;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;

/*
 * DOSYA  : HastaAraDenetleyici.java
 * GÖREVİ : Hasta kayıt ekranındaki "Kayıtlı hasta ara" kartının denetleyicisidir. Ad ve soyadla
 *          kayıtlı hastaları arar, listeler; seçilen hastayı kayıt formuna aktarır.
 * KAVRAM : Aşırı yüklenmiş metot -> hastaAra(ad, soyad); aynı adlı tek parametreli metot T.C.
 *          numarasıyla arar                                Slide02 s.24-26, NYP_Hafta3.1 s.2-5
 * KAVRAM : Nesneyi metoda geçirme -> kayıt ekranı kendini setKayitEkrani ile bu nesneye verir;
 *          bu nesne seçilen hastayı onun hastayiFormaAktar metoduna geçirir  Slide01 s.55-56
 * KAVRAM : Fare olayı (çift tıklama) ve klavye olayı (Enter)            Slide05 s.29-36
 * KAVRAM : Çoklu catch                                                  Slide03 s.18-19
 * SLAYT DIŞI: ListView (nedeni hasta-ara.fxml'de).
 * İLİŞKİ : hasta-ara.fxml (görünüm), KayitDenetleyici (kart onun içine fx:include ile alınır),
 *          AcilServisYonetimi.hastaAra(ad, soyad), Bicim.kimlikNoMetni, EkranDenetleyici.mesajYaz.
 * NEDEN  : Kayıt ekranına kimlik bağlama, alerji durumu ve hasta geçmişi eklenince tek denetleyici
 *          çok büyüyordu. Arama kartı kendi işi olan ayrı bir parça olduğu için ayrı FXML dosyasına
 *          ve bu küçük denetleyiciye alındı. EkranDenetleyici'den türemez: ana pencere onu ekran
 *          olarak açmaz, kendi sonuç etiketi (aramaSonucu) vardır.
 */
public class HastaAraDenetleyici {

    @FXML
    private TextField aramaAd;

    @FXML
    private TextField aramaSoyad;

    @FXML
    private ListView<String> aramaSonuclari;

    @FXML
    private Label aramaSonucu;

    /** Listedeki satırların hastaları, listeyle aynı sırada. */
    private ArrayList<Hasta> bulunanHastalar = new ArrayList<Hasta>();

    /** Seçilen hastanın aktarılacağı kayıt ekranı; KayitDenetleyici.initialize verir. */
    private KayitDenetleyici kayitEkrani;

    /** @param kayitEkrani seçilen hastanın aktarılacağı kayıt ekranı */
    public void setKayitEkrani(KayitDenetleyici kayitEkrani) {
        this.kayitEkrani = kayitEkrani;
    }

    /**
     * AKIŞ: "Ara" düğmesine (ya da arama alanlarında Enter'a) basılınca
     *   1) AcilServisYonetimi.hastaAra(ad, soyad) çağrılır (iki parametreli hali),
     *   2) eşleşen her hasta için listeye iki satırlık bir metin, bulunanHastalar listesine de
     *      hasta nesnesi aynı sırayla eklenir,
     *   3) hiç eşleşme yoksa ne yapılacağı söylenir; ikisi de boşsa (GecersizVeriHatasi)
     *      çekirdeğin mesajı gösterilir ve imleç ad alanına gider.
     * FXML'deki onAction="#onAraClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onAraClick() {
        aramaSonuclari.getItems().clear();
        bulunanHastalar.clear();
        EkranDenetleyici.alanIsaretle(aramaAd, false);
        try {
            ArrayList<Hasta> sonuclar = Oturum.getYonetim().hastaAra(aramaAd.getText(), aramaSoyad.getText());
            for (int i = 0; i < sonuclar.size(); i++) {
                bulunanHastalar.add(sonuclar.get(i));
                aramaSonuclari.getItems().add(aramaSatiri(sonuclar.get(i)));
            }
            if (sonuclar.isEmpty()) {
                EkranDenetleyici.mesajYaz(aramaSonucu, "Eşleşen hasta yok. Yazımı denetleyin ya da hastayı yeni "
                        + "kayıt olarak açın.", true);
            }
            else {
                EkranDenetleyici.mesajYaz(aramaSonucu, sonuclar.size() + " hasta bulundu; seçip forma aktarın.", false);
                aramaSonuclari.getSelectionModel().select(0);
            }
        }
        catch (GecersizVeriHatasi ex) {
            EkranDenetleyici.alanIsaretle(aramaAd, true);
            aramaAd.requestFocus();
            EkranDenetleyici.mesajYaz(aramaSonucu, ex.getMessage() + ".", true);
        }
        catch (YetkisizIslemHatasi ex) {
            EkranDenetleyici.mesajYaz(aramaSonucu, ex.getMessage() + ".", true);
        }
    }

    /**
     * AKIŞ: "Forma aktar" düğmesine basılınca
     *   1) listede seçili satırın sırası alınır; seçim yoksa uyarılır,
     *   2) aynı sıradaki Hasta nesnesi bulunanHastalar listesinden alınır,
     *   3) KayitDenetleyici.hastayiFormaAktar bilgileri forma yazar ve kilitler (kimliği bilinmeyen
     *      hastada forma yazmaz, "Kimlik bağla" penceresini açar).
     * FXML'deki onAction="#onFormaAktarClick" bu metoda bağlıdır.
     */
    @FXML
    protected void onFormaAktarClick() {
        int sira = aramaSonuclari.getSelectionModel().getSelectedIndex();
        // Seçim yoksa getSelectedIndex -1 döndürür; listeye bu indisle erişilmez.
        if (sira < 0 || sira >= bulunanHastalar.size()) {
            EkranDenetleyici.mesajYaz(aramaSonucu, "Önce listeden bir hasta seçin.", true);
            return;
        }
        EkranDenetleyici.mesajYaz(aramaSonucu, "", false);
        kayitEkrani.hastayiFormaAktar(bulunanHastalar.get(sira));
    }

    /**
     * AKIŞ: Sonuç listesine tıklanınca (fare olayı, Slide05 s.29-32) çift tıklamaysa
     * onFormaAktarClick çalışır.
     * FXML'deki onMouseClicked="#onAramaListesiTiklandi" bu metoda bağlıdır.
     *
     * @param olay JavaFX'in verdiği fare olayı
     */
    @FXML
    protected void onAramaListesiTiklandi(MouseEvent olay) {
        if (olay.getClickCount() == 2) {
            onFormaAktarClick();
        }
    }

    /**
     * AKIŞ: Sonuç listesi seçiliyken bir tuşa basılınca (klavye olayı, Slide05 s.33-36) tuş Enter
     * ise olay tüketilir ve onFormaAktarClick çalışır; formu fare kullanmadan doldurmak için.
     * FXML'deki onKeyPressed="#onListeTusaBasildi" bu metoda bağlıdır.
     *
     * @param olay JavaFX'in verdiği klavye olayı
     */
    @FXML
    protected void onListeTusaBasildi(KeyEvent olay) {
        if (olay.getCode() == KeyCode.ENTER) {
            // Tüketilmezse Enter kayıt formunun varsayılan düğmesine (Kaydet) de ulaşırdı.
            olay.consume();
            onFormaAktarClick();
        }
    }

    /**
     * Ekran görüntüsü için arama kutusuna bir ad parçası yazar ve arar.
     *
     * @param adParcasi aranacak ad parçası
     */
    public void ornekAra(String adParcasi) {
        aramaAd.setText(adParcasi);
        onAraClick();
    }

    /**
     * Arama listesinde bir hastanın satırını hazırlar.
     *
     * @param hasta listelenecek hasta
     * @return iki satırlık metin: üstte ad soyad, altta "T.C. 12345678901 · 34 yaş"; kimliği bilinmeyen
     *         hastada üstte "Kimliği bilinmiyor · KB-0001", altta yaklaşık yaş ve notlar
     */
    private static String aramaSatiri(Hasta hasta) {
        // "\n" satır sonudur; liste hücresi metni iki satır halinde gösterir.
        if (!hasta.kimligiBiliniyorMu()) {
            // Kimliği bilinmeyen hastanın yaşı tahmindir: alt satırda "yaklaşık 45 yaş · Erkek · ..." yazar.
            return KayitTriyajYardimcisi.kisaKimlik(hasta) + "\n" + Bicim.kimligiBilinmeyenNotu(hasta);
        }
        String satir = KayitTriyajYardimcisi.kisaKimlik(hasta) + "\n" + Bicim.kimlikNoMetni(hasta);
        int yas = hasta.yasHesapla();
        // yasHesapla, doğum tarihi bilinmiyorsa -1 döndürür; o zaman yaş yazılmaz.
        if (yas >= 0) {
            satir = satir + Bicim.AYRAC + yas + " yaş";
        }
        return satir;
    }
}

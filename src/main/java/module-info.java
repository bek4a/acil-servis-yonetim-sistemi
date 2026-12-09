/*
 * DOSYA  : module-info.java
 * GÖREVİ : Projenin hangi modüllere ihtiyaç duyduğunu ve hangi paketlerini
 *          dışarıya açtığını bildirir.
 * KAVRAM : Modül dosyası -> NYP_JavaFx s.6 ("Eğer yoksa module-info.java ekle")
 */
module com.acilservis {
    // Düğme, etiket, tablo gibi JavaFX kontrolleri
    requires javafx.controls;
    // .fxml dosyalarını yükleyen FXMLLoader
    requires javafx.fxml;
    // Swing ile yazılmış bekleme panosu ve ekran görüntüsünü PNG olarak kaydetmek (ImageIO)
    requires java.desktop;

    // FXMLLoader, denetleyici sınıflardaki @FXML alanlarına erişebilsin diye
    // arayüz paketi javafx.fxml modülüne açılır (labdaki "opens ... to javafx.fxml" satırı).
    opens com.acilservis.arayuz to javafx.fxml;

    // Uygulama sınıfının bulunduğu paket JavaFX'e görünür olmalı
    exports com.acilservis;
}

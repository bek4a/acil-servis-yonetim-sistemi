package com.acilservis.arayuz;

import com.acilservis.istisna.GecersizVeriHatasi;
import javafx.scene.control.DatePicker;
import javafx.util.StringConverter;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/*
 * DOSYA  : TarihCevirici.java
 * GÖREVİ : Doğum tarihi alanlarında (DatePicker) metinle tarih arasında çeviri yapar; ekranda her
 *          bilgisayarda gg.aa.yyyy biçimi kullanılır. Alandaki metni okuyup hatayı alan adıyla
 *          bildirir; modelin Date'i ile DatePicker'ın LocalDate'i arasında dönüşüm yapar.
 * KAVRAM : Kalıtım ve override -> StringConverter'ın toString ve fromString metotları yeniden
 *          yazılır                                                        Slide02 s.21-23
 * KAVRAM : GregorianCalendar ile tarih dönüşümü                          Slide04 s.12-16
 * KAVRAM : NumberFormatException yakalama                                NYP_4 s.5-8
 * KAVRAM : static yardımcı metotlar                                      Slide01 s.41-43
 * SLAYT DIŞI: StringConverter ve LocalDate. DatePicker (NYP_JavaFx s.11) tarihi LocalDate olarak
 *          tutar ve metne çevirmek için bir StringConverter nesnesi ister. Hazır çevirici
 *          bilgisayarın dil ayarına göre biçim seçer (İngilizce sistemde 12/8/2026); kullanıcıya
 *          hep aynı biçim gösterilsin diye kendi çeviricimiz yazıldı. DateTimeException:
 *          31.02.1985 gibi takvimde olmayan gün.
 * İLİŞKİ : KayitDenetleyici (hasta kaydı) ve KimlikBaglaDenetleyici (kimlik bağlama) her doğum
 *          tarihi alanı için bir nesne kurar. Bicim.ikiHane.
 * NEDEN  : DatePicker, çevrilemeyen metni alandan çıkılınca sessizce siler. Bu sınıf o metni
 *          hataliMetin alanında saklar; alaniOku onu geri yazıp hatayı alan adıyla bildirir.
 *          Önceden KayitDenetleyici'nin iç sınıfıydı; kimlik bağlama penceresi de aynı alanı
 *          kullanınca ayrı dosyaya alındı.
 */
public class TarihCevirici extends StringConverter<LocalDate> {

    /** Son çevrilemeyen metin; son çeviri başarılıysa null. */
    private String hataliMetin;

    /**
     * Tarihi ekranda gösterilecek metne çevirir.
     *
     * @param tarih gösterilecek tarih; null olabilir
     * @return "14.03.1985" biçiminde metin; tarih yoksa boş metin
     */
    @Override
    public String toString(LocalDate tarih) {
        if (tarih == null) {
            return "";
        }
        // Takvimden yeni bir tarih seçildiyse önceki hatalı metin artık geçersizdir.
        hataliMetin = null;
        return Bicim.ikiHane(tarih.getDayOfMonth()) + "." + Bicim.ikiHane(tarih.getMonthValue()) + "."
                + tarih.getYear();
    }

    /**
     * Yazılan metni tarihe çevirir. Hata atmaz: çevrilemeyen metin için null döndürür ve metni
     * saklar (DatePicker atılan istisnayı yakalamaz, konsola yazar).
     *
     * @param metin kullanıcının yazdığı metin, ör. "14.03.1985"
     * @return tarih; metin boşsa ya da çevrilemiyorsa null
     */
    @Override
    public LocalDate fromString(String metin) {
        hataliMetin = null;
        if (metin == null || metin.trim().isEmpty()) {
            return null;
        }
        String temiz = metin.trim();
        // split düzenli ifade alır; nokta özel anlamlı olduğu için "\\." yazılır.
        String[] parcalar = temiz.split("\\.");
        if (parcalar.length != 3 || parcalar[2].length() != 4) {
            hataliMetin = temiz;
            return null;
        }
        try {
            return LocalDate.of(Integer.parseInt(parcalar[2]), Integer.parseInt(parcalar[1]),
                    Integer.parseInt(parcalar[0]));
        }
        catch (NumberFormatException ex) {
            // Rakam yerine harf yazılmış (NYP_4 s.7-8)
            hataliMetin = temiz;
            return null;
        }
        catch (DateTimeException ex) {
            // SLAYT DIŞI: DateTimeException (dosya başında); takvimde olmayan gün.
            hataliMetin = temiz;
            return null;
        }
    }

    /**
     * Tarih alanının metnini okur ve modelin kullandığı Date'e çevirir.
     *
     * @param alan okunacak tarih alanı (converter'ı bu nesne olmalı)
     * @return yazılan tarih; alan boşsa null (doğum tarihi bilinmiyor)
     * @throws GecersizVeriHatasi metin gg.aa.yyyy biçiminde gerçek bir tarih değilse (alan "Doğum tarihi")
     */
    public Date alaniOku(DatePicker alan) throws GecersizVeriHatasi {
        String metin = alan.getEditor().getText().trim();
        // DatePicker çevrilemeyen metni alandan çıkılınca siler; saklanan metin geri yazılır ki
        // kullanıcı neyi yanlış yazdığını görsün.
        if (metin.isEmpty() && hataliMetin != null) {
            metin = hataliMetin;
            alan.getEditor().setText(metin);
        }
        LocalDate tarih = fromString(metin);
        if (tarih == null && !metin.isEmpty()) {
            throw new GecersizVeriHatasi("Doğum tarihi", metin,
                    "gg.aa.yyyy biçiminde gerçek bir tarih olmalı (ör. 14.03.1985)");
        }
        if (tarih == null) {
            return null;
        }
        return tariheCevir(tarih);
    }

    /**
     * Tarih alanını boşaltır ve saklanan hatalı metni unutur.
     *
     * @param alan boşaltılacak tarih alanı
     */
    public void alaniTemizle(DatePicker alan) {
        alan.setValue(null);
        alan.getEditor().clear();
        hataliMetin = null;
    }

    /**
     * Tarih alanına modelin tarihini yazar.
     *
     * @param alan  yazılacak tarih alanı
     * @param tarih yazılacak tarih; null ise alan boşalır
     */
    public void alanaYaz(DatePicker alan, Date tarih) {
        alan.setValue(yerelTariheCevir(tarih));
        // Değer değişmediyse (ör. ikisi de boş) DatePicker metni kendisi yenilemez; kullanıcının
        // yazdığı metin kilitli alanda kalmasın diye metin de açıkça yazılır.
        alan.getEditor().setText(toString(alan.getValue()));
        hataliMetin = null;
    }

    /**
     * DatePicker'ın tarihini (LocalDate) modelin kullandığı Date'e çevirir.
     *
     * @param tarih çevrilecek tarih
     * @return aynı günün başlangıcını gösteren Date
     */
    public static Date tariheCevir(LocalDate tarih) {
        // GregorianCalendar'da ay 0'dan başlar (0 = Ocak), LocalDate'te 1'den; 1 çıkarılır.
        GregorianCalendar takvim = new GregorianCalendar(tarih.getYear(), tarih.getMonthValue() - 1,
                tarih.getDayOfMonth());
        return takvim.getTime();
    }

    /**
     * Modelin Date'ini DatePicker'ın kullandığı LocalDate'e çevirir.
     *
     * @param tarih çevrilecek tarih; null olabilir
     * @return aynı gün; tarih null ise null
     */
    public static LocalDate yerelTariheCevir(Date tarih) {
        if (tarih == null) {
            return null;
        }
        GregorianCalendar takvim = new GregorianCalendar();
        takvim.setTime(tarih);
        return LocalDate.of(takvim.get(Calendar.YEAR), takvim.get(Calendar.MONTH) + 1,
                takvim.get(Calendar.DAY_OF_MONTH));
    }
}

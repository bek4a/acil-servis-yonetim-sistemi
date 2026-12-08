# Sitedeki ekran görüntüleri

`docs/index.html` bu klasördeki görüntüleri **sabit dosya adlarıyla** yükler. Bir görüntüyü
yenilemek için yenisini aynı adla bu klasöre koymak yeter; HTML'e dokunmak gerekmez.

| Dosya | İçerik | Boyut |
| --- | --- | --- |
| `uygulama-ozet.png` | JavaFX · Özet ekranı (girişteki büyük görüntü) | 1280 × 800 |
| `uygulama-bekleme-listesi.png` | JavaFX · Bekleme listesi ekranı | 1280 × 800 |
| `uygulama-triyaj.png` | JavaFX · Triyaj ekranı | 1280 × 800 |
| `uygulama-hasta-kayit.png` | JavaFX · Hasta kayıt ekranı | 1280 × 800 |
| `uygulama-giris.png` | JavaFX · Oturum açma ekranı | 1280 × 800 |
| `pano-bekleme-salonu.png` | Swing · Bekleme salonu panosu, tanıtım kipi | 1280 × 782 |

Kurallar:

- Görüntüler 16:10 oranında olmalı (1280 × 800 önerilir). Galeri görüntüyü 16:10 kutuya
  üstten hizalayarak yerleştirir; farklı orandaki bir görüntünün kenarı kırpılabilir.
- Görüntülerde yalnızca uygulamanın ürettiği **uydurma** veri bulunmalı. Gerçek bir kişinin
  adı, T.C. numarası ya da bilgisayardaki klasör yolu (ör. kullanıcı adı içeren yol)
  görünmemeli. Panonun alt satırı veri klasörünün yolunu yazdığı için panonun görüntüsü
  tarayıcıdaki tanıtımdan (`/files/acil-veri`) alındı.
- Uygulamanın ekran görüntüsü kipi (`-Dekran.goruntusu=...`) örnek hastaları o anda gelmiş
  gibi üretir; bu yüzden bütün bekleme süreleri "0 dk" görünür. Sitedeki JavaFX görüntüleri,
  gelişleri son iki buçuk saate yayılmış ve çoğunun triyajı yapılmış aynı örnek veriyle alındı.
  Yenilerken de bekleme sürelerinin gerçekçi göründüğü bir veri kullanın.
- Bir görüntünün içeriği değişirse `index.html` içindeki `alt` metnini de güncelleyin; alt
  metin görüntüyü göremeyen ziyaretçiye ne gösterdiğini anlatır.
- Yeni bir ekran eklemek için hem bu tabloya hem `index.html` başındaki açıklamaya satır ekleyin.

# Sitedeki ekran görüntüleri

`docs/index.html` ve `README.md` bu klasördeki görüntüleri **sabit dosya adlarıyla** yükler.
Bir görüntüyü yenilemek için yenisini aynı adla bu klasöre koymak yeter; görüntünün içeriği
değiştiyse `index.html` içindeki `alt` metnini ve alt yazıyı da güncelleyin.

| Dosya | İçerik | Nasıl alındı | Boyut |
| --- | --- | --- | --- |
| `uygulama-ozet.png` | Özet ekranı, doktor ve yönetici Elif Aydın: renk başına sırada bekleyenler, muayene sırasının ilk beşi, süresi aşılan iki Kırmızı 2 hasta, uzun bekleme kutusu, gözlem yatakları, son 24 saatin sonuçları (girişteki büyük görüntü) | `-Dekran.adi=ozet` | 1280 × 800 |
| `uygulama-triyaj.png` | Triyaj ekranı, hemşire Işıl Şimşek: 112 ile gelen 85 yaşındaki hastada nabız 155; sistemin önerisi Kırmızı 2, altında eşleşen kurallar ve kaynakları (Ek-4 ile proje varsayımı ayrı işaretli) | `-Dekran.adi=triyaj` | 1280 × 800 |
| `uygulama-bekleme-listesi.png` | Bekleme listesi, "Süre hedefi aşıldı" görünümü: Ek-4 süresi aşılan iki Kırmızı 2 hasta, aşım dakikasıyla; altta seçili hastanın kartı (61 yaş) | `-Dekran.adi=bekleme -Dekran.durum=hedef` | 1280 × 800 |
| `uygulama-muayene.png` | Muayene ekranı: çağrılan hastanın kartında lateks alerjisi UYARI bandı, yaş ve kan grubu, gelişten triyaja ve muayeneye geçen süreler, tanı notu, gözlem ve çıkış düğmeleri; sağ üstte "Son değişikliği geri al" (hepsi kaydırmadan görünür) | `-Dekran.adi=muayene -Dekran.durum=alerji` | 1280 × 800 |
| `uygulama-istatistik.png` | İstatistik ekranı, son 24 saat: gelen başvuru, Kırmızı 2 için 10 dakika oranı, saatlere göre gelişler, düzeye göre medyan ve ortalama süreler, sonuçlar | `-Dekran.adi=istatistik` | 1280 × 800 |
| `uygulama-yonetim.png` | Yönetim ekranı, Ayarlar sekmesi: iki yerel ayar (uzun bekleme eşiği 90 dk kaydedilmiş, saklanan yedek sayısı) ve kaynağıyla değiştirilemeyen sayılar | `-Dekran.adi=yonetim -Dekran.durum=ayarlar` | 1280 × 800 |
| `uygulama-hasta-kayit.png` | Hasta kayıt ekranı, kayıt görevlisi Gökhan Yıldız: kayıtta lateks alerjisi olan hasta "Bilinen alerji yok" diye kaydedilince çıkan UYARI bandı; alerji durumu seçenekleri | `-Dekran.adi=kayit -Dekran.durum=kayit-uyarisi` | 1280 × 800 |
| `pano-bekleme-salonu.png` | Swing bekleme salonu panosu, tarayıcıdaki tanıtım (CheerpJ, `/files/acil-veri`): sayaçlar, gözlem yatakları, adları gizlenmiş muayene sırası, seçili hasta kartı, tanıtım düğmeleri | `pano.html` Playwright ile, satır tıklanmış | 1280 × 800 |

Kurallar:

- Görüntüler 16:10 oranında, 1280 × 800 olmalı. Galeri görüntüyü 16:10 kutuya üstten
  hizalayarak yerleştirir.
- Görüntülerde yalnızca uygulamanın ürettiği **uydurma** veri bulunmalı. Gerçek bir kişinin
  adı, T.C. numarası ya da kullanıcı adı içeren bir klasör yolu görünmemeli. Panonun alt
  satırı veri klasörünün yolunu yazdığı için panonun görüntüsü tarayıcıdaki tanıtımdan
  (`/files/acil-veri`) alındı.
- JavaFX görüntüleri ekran görüntüsü kipiyle alınır (`-Dekran.goruntusu=<png> -Dekran.adi=<ekran>`,
  isteğe bağlı `-Dekran.durum=<durum>`). Bu kip geçici bir klasörü sunum verisiyle
  (`AcilServisYonetimi.sunumVerisiOlustur`) doldurur: son altı saate yayılmış 30 başvuru,
  her düzey ve her durumdan örnek, süresi aşılmış iki Kırmızı 2 hasta, kimliği bilinmeyen bir
  hasta, geri dönen hastanın dünkü başvurusu; kimliği bilinen hastaların sabit bir yaşı vardır. Bu yüzden görüntüler her alındığında aynı tabloyu gösterir (saat ve tarih dışında).
  Gerçek `veri` klasörüne dokunulmaz.
- Yeni bir görüntü eklemek için hem bu tabloya hem `index.html` başındaki açıklamaya satır ekleyin.

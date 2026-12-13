# Edge Lab yol haritası

**Referans sürüm 0.4** · [Devam noktası](STATUS.md) · [Tasarım kararları](DESIGN.md) · [Ölçümler](measurements.md)

Sürüm numaraları çalışma sırasını gösterir. Donanım desteği ve test sonuçları kapsamı değiştirebilir. Aşağıdaki hedefler için teslim tarihi belirlenmedi.

## Tamamlanan temel

| Sürüm | Telefonda denenen işlev |
| --- | --- |
| 0.1 | Arka ana kamera, canlı vizör ve sürekli odak |
| 0.2 | Dokunarak ölçüm, AE/AF kilidi, EV sürükleme ve JPEG kaydı |
| 0.3 | 12 MP kare tamponu ve çekim gecikmesi ölçümleri |
| 0.4 | Tek Fotoğraf modu, sahneye göre otomatik seçim ve 11 karar testi |

## Planlanan aşamalar

### 0.5 · Fotoğrafın vizörle tutarlılığı

- Önce [ölçüm planını](STATUS.md) uygula. Loş ve sabit sahnelerde görülen yaklaşık 11/255 parlaklık farkını gün ışığı, iç mekân ve ters ışıkta yeniden ölç.
- Beyaz dengesi, doğal ten tonları, ayrıntı, gölge ve parlak alanları değerlendir. Otomatik HDR ve çok kareli gece çekimi için Camera2 desteğini araştır. Tek kareye uygulanan renk değişikliğini HDR olarak tanımlama.
- Odak çerçevesi ve pozlama göstergesi için kısa etkileşim örnekleri hazırla.
- **Geçiş ölçütü** Aynı sahneye ait örneklerde parlaklık ve renk değişimi, hareket netliği, çekim gecikmesi ve mevcut vizör performansı birlikte raporlanmalı.

### 0.6 · Canlı vizör ve ana arayüz

- 12 MP kayıtla birlikte 60 fps vizörü dene. Yeterli ışıkta akıcılık, loş ortamda ayrıntı ve gürültü dengesini ölç. 30 fps referansını koru.
- Ana yerleşim için birkaç görsel alternatif sun. Seçilen tasarımda açılış, deklanşör, küçük resim ve telefon yönü animasyonlarını çalış.
- **Geçiş ölçütü** Gerçek kare aralıkları, uzun oturumda pil ve sıcaklık, gecikme ve kaçırılan seri dokunuşlar ölçülmeli. Desteklenmeyen kombinasyonlarda kararlı profile dönülmeli.

### 0.7 · Lensler ve yakınlaştırma

- 0,6× ultra geniş erişimini, 1× ana kamerayı ve 2× sensör kırpma seçeneklerini doğrula. 4× ve 8× dijital kadrajları gerçek ayrıntı testine göre değerlendir. Optik kalite sözü verme.
- İki parmakla yakınlaştırma, basılı tutunca açılan kadran, ara değerler ve kontrollü hızlanma. Lens değişiminde kadraj, pozlama, odak ve beyaz dengesi sürekliliğini gözle.
- **Geçiş ölçütü** Kullanılabilir oranları cihazda doğrula. Düğmeler ve kadran aynı oranı göstermeli, kaydedilen kadraj vizörle eşleşmeli.

### 0.8 · Ön kamera

- Doğal cilt dokusu, yüz pozlaması, ters ışık, aynalama tercihi ve desteklenen selfie açıları. Güzellik işlemi ekleme.
- Kamera değiştirme simgesini ve kısa ön/arka geçişini tasarla.
- **Geçiş ölçütü** Aynalama, fotoğraf yönü ve odak davranışını kontrol et. Tekrarlı kamera geçişinde donma veya siyah kare olup olmadığını ölç.

### 0.9 · Video

- Önce 1080p ve 4K için 30 ve 60 fps desteğini kontrol et. Sabitlemenin kırpma etkisini, ses kaydını, HDR video ve kayıt sırasında lens değiştirme desteğini araştır.
- Fotoğraf ile Video arasında kaydırma, kayıt düğmesi dönüşümü ve kayıt süresi. Deklanşöre basılı tutarak video ve kayıt sırasında fotoğraf çekimini dene.
- **Geçiş ölçütü** Vizör ve kaydın kare hızlarını ayrı ölç. Ses eşzamanlılığı, dosya bütünlüğü, ısınma, kesintiler ve mikrofon izni reddi test edilmeli.

### 1.0 · Kararlılık ve kullanım deneyimi

- Kontrolleri ve dokunsal geri bildirimi bütünleştir. Erişilebilirlik, tek elle kullanım, açılış süresi ve pil tüketimini değerlendir.
- **Geçiş ölçütü** Kurulum ve güncelleme, izinler, arka plandan dönüş, düşük depolama, uzun oturum ve seri çekim senaryolarını doğrula. Desteklenen cihaz ve özellikleri açıkça listele.

## Sürümü henüz belirlenmeyenler

- **Öncelikli** Flaş ve otomatik flaş, zamanlayıcı, ızgara, seviye göstergesi, ses tuşuyla çekim.
- **Sonra değerlendir** Seri çekim, hareketli fotoğraf, portre, 4:3 yanında 16:9 ve 1:1 oranları.
- **Düşük öncelik** Ağır çekim ve hızlandırılmış çekim. Kapsamı büyütmeden önce günlük kullanım faydasını değerlendir.

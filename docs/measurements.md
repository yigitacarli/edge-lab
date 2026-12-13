# EdgeCam Lab 0.4 · Galaxy S25 Edge

Hedef, eski EdgeCam’in sevilen vizörünü sade bir arayüzle korumak ve telefonda otomatik test edilebilir hale getirmek. İlk sürüm arka ana kameraya özel. Standart Camera2 kullanır. Kamera dışında izin istemez.

## Kullanım
Vizörde bir noktaya dokununca o bölgeye odaklanır ve ışığı ölçer. 3,5 saniye sonra otomatiğe döner. Artı ve eksi pozlamayı değiştirir. EV değerine dokunmak sıfırlar. Beyaz düğme DCIM/EdgeCamLab dizinine JPEG kaydeder. Arayüz dikeydir. Fotoğraf yönü cihaz sensöründen alınır.

Basılı tutunca odak ve pozlama dengelendiğinde sarı kilit etiketi çıkar. Kilidi kaldırmak için vizöre dokun. Dikey sürükleme pozlamayı değiştirir. Çekim sırasında beyaz dengesi kilidi destekleniyorsa kullanılır.

## 0.4 · Otomatik çekim
Tek Fotoğraf modu var. Hızlı ve Standart seçicisi kaldırıldı. Deklanşöre basıldığında odak ve ışık hazırsa, ISO ile pozlama süresi düşük ışığa işaret ediyorsa ve görüntü en az 650 ms sabit kalmışsa doğrudan fotoğraf isteği gönderilir. Diğer durumlarda, özellikle 1,25 saniyeden kısa aralıklarla yapılan çekimlerde, tampon kareleri tercih edilir. Tampon desteklenmezse doğrudan çekim kullanılabilir.

Loş ortamda önizlemeden yaklaşık 120 ms aralıkla küçük bir örnek alınır. 4×4 piksel ortalamalarıyla oluşturulan 96×72 parlaklık haritasında hem genel değişim hem 8×8 bölgesel farklılıklar aranır. Bu ölçüm kişileri tanımaz. Kamera sarsıntısıyla nesne hareketini ayırt etmez. Örnekler galeriye kaydedilmez. Enerji etkisi henüz ölçülmedi.

### Doğrulama
- S25 Edge üzerinde aynı kamera oturumunda iki çekim yolu da çalıştı. Sabit sahne örneklerinde pozlama başlangıcı +125 ve +137 ms, tampon örneklerinde −1 ve −2 ms ölçüldü. Bu süreler JPEG kaydından ayrıdır. İki sabit çekimde JPEG’in ortalama parlaklığı vizörden yaklaşık 11/255 daha düşüktü. Her sahnede daha iyi görüntü garantisi yoktur.
- Kurulan 0.4 sürümünde vizör 30,01 fps. Odak, basılı tutarak kilit, kilit açma, pozlama ve galeride 12 MP kayıt doğrulandı. Son JPEG 304 ms içinde oluştu.
- AutoDecisionTest.java ile 11 karar senaryosu geçti. Gün ışığı ve kontrollü hareket sentetik girdilerle sınandı. Gerçek ortamda gün ışığı ve hareketli konu keskinliği ayrıca sınanmalı.
- JDK 17 ile proje dizininden karar testini çalıştırmak için önce javac -d . src/AutoDecision.java AutoDecisionTest.java sonra java -cp . com.edgecam.lab.AutoDecisionTest komutlarını kullan.

## Önceki sürümlerin notları
Aşağıdaki 0.3 seçim düğmesi artık yoktur.
### 0.3 · Hızlı ve Standart
Üstteki düğme modu değiştirir. Son seçim kaydedilir. Mod değişince kamera oturumu yeniden kurulur, kilit ve pozlama sıfırlanır. Hızlı varsayılandır. Standart mod düşük ışıkta sabit sahneler için ikinci seçenektir.

Hızlı modda 4000×3000 özel biçimli akıştan en fazla üç son kare uygulama belleğinde tutulur. Kamera sonuçları sensörün zaman damgasıyla eşleştirilir. Çekim komutundan en fazla 15 ms önce pozlanmaya başlayan kare seçilebilir. Yeni dokunma odağında aktif tarama için 125 ms pay vardır. Uygun kare 360 ms içinde bulunamazsa standart çekim denenir. Önizleme oturumu kapandığında bellek tamponları bırakılır. Sürekli 12 MP akışın enerji maliyeti henüz ölçülmedi.

### S25 Edge ölçümleri
Telefon belleğinde, aynı test oturumunda, modlar sırayla denendi. Eşzamanlı veya kontrollü laboratuvar karşılaştırması değildir. Süreler uygulamanın çekim komutuna göredir. Fiziksel dokunma, görsel tepki ve galeriye yazma sürelerini içermez.
- Hızlı, 5 çekim. Pozlama başlangıcı −5, −6, 10, 17, −8 ms. JPEG 293, 290, 311, 315, 288 ms. ISO 1999.
- Standart, 5 dokunuşta 4 tamamlanmış çekim. Meşgulken yeni istek kabul edilmiyor. Pozlama başlangıcı 141, 379, 124, 127 ms. JPEG 882, 1081, 842, 822 ms. ISO 1433–1448.
- Ayrı hızlı dokun-odakla-çek denemesi 171 ms pozlama başlangıcı, 463 ms JPEG. Kilitli çekim 6 ms ve 302 ms.
- Yüklenen sürümde Hızlı mod ile son kayıt 4000×3000, 4.145.972 bayt, başlangıç +10 ms ve JPEG 311 ms. Vizör 30,01 fps. Uygulama arka plandan döndüğünde kamera yeniden açıldı.
- Hareket bulanıklığı ve hareketli konu takibi, gün ışığı, doku, renk ve pil tüketimi ayrıca doğrulanmalı. Bu sürüm hız odaklıdır. Hızlı ve Standart modlarda pozlama yaklaşık 30 ms idi.

## 0.2 ölçümleri ve plan
- Galaxy S25 Edge üzerinde vizör akışı 1440×1080 ve 30,01 fps. Odak, kilit, sürükleme ve otomatiğe dönüş testleri geçti. Dokunulan alanın otomatik modda silindiği doğrulandı.
- Son üç geçici çekimde ortalama parlaklık (0–255) vizör → JPEG değerleri 75,96 → 78,84, 75,79 → 78,49 ve 75,65 → 79,04. Telefonun belleğinde 144×108 boyutuna küçültülen iki görüntüde yaklaşık luma ölçüldü. Kareler eşzamanlı değil. Bu sonuçlar renk doğruluğu ya da farklı ortamlarda eşdeğer görünüm garantisi vermez.
- Hazır odakta ek bekleme yok. Odak veya ışık kararsızsa en fazla 240 ms bekleme hedefleniyor. Son galeri testinde uygulama çekim isteğini hemen gönderdi. Başlangıç bildirimi 321 ms, JPEG verisi 606 ms sonra geldi. Bunlar fiziksel deklanşör gecikmesi ölçümü değildir. 4000×3000 JPEG, MediaStore kaydı tamamlandı.
- Sonraki öncelik hareketli konularda gecikme ve netlik. Ardından gün ışığı, ters ışık ve cilt tonlarını karşılaştır. 60 fps ve diğer lensleri ayrı deneylerde değerlendir. İlk vizör profilini referans olarak koru.
- Bu sürümde video, ön kamera, yüz takibi veya çok kareli gece modu yoktur.

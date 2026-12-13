# Edge Lab · Devam noktası

**13 Aralık 2026 · v0.4 · versionCode 4**

Galaxy S25 Edge üzerinde EdgeCam Lab kurulu. İlk referans uygulama ayrı bir pakettir. Yeni proje kendi kaynaklarından derlenir. Çekim modu seçicisi kaldırıldı. Hedef, tek deklanşör ve doğal, öngörülebilir görüntü.

## Son doğrulama

- 11 sentetik karar testi geçti. Otomatik seçim iki çekim yolunu aynı kamera oturumunda kullandı.
- 1440 × 1080 vizör, yaklaşık 30 fps. Dokunma odağı, kilit açma, pozlama sürükleme ve 12 MP JPEG kaydı denendi.
- Az ışıkta iki sabit çekimde kaydın ortalama parlaklığı vizörden yaklaşık 11/255 daha düşüktü. Bu fark tüm sahneler için geçerli kabul edilmemeli.

## Sıradaki çalışma · 0.5

1. Önce 0.4 referansını koru. Gün ışığı, pencere önü ve iç mekânda aynı sabit kadrajla vizör, JPEG ve otomatik kararın etkisini ölç. Hareketli sahnede netliği ayrıca kontrol et.
2. Her koşulda en az üç eşleştirilmiş örnekle ortalama parlaklık, parlak bölge kaybı, pozlama zamanı ve ISO’yu raporla. Hız için sensör zamanı, JPEG hazır olma ve galeriye yazma sürelerini ayır.
3. Sabit çekimdeki koyulaşma tekrarlanırsa pozlama ve ton eğrisi seçeneklerini karşılaştır. Tek sahneye dayalı sabit telafi uygulama. Vizör hızının ve kilit davranışının korunduğunu ölç.
4. Sonuçları ölçüm raporuna ekle. Görsel kalite kararı için kişisel içerik içermeyen sahneler kullan.

## Yol haritası ve tasarım

[Plan ve geçiş ölçütleri](ROADMAP.md) · [Arayüz ve animasyonlar](DESIGN.md)

0.5 görüntü tutarlılığı → 0.6 vizör ve ana arayüz → 0.7 zoom ve lensler → 0.8 ön kamera → 0.9 video → 1.0 kararlılık. Arayüz ilgili aşamalarda gelişecek. iOS 18 kullanım kolaylığı referans alınacak. Liquid Glass, filtre ve güzellik efektleri kapsam dışında.

## Yeni sohbet için başlangıç

> Edge Lab için AGENTS.md ve docs/STATUS.md dosyalarını oku. Git durumunu kontrol et. Yol haritasındaki sıradaki açık işten devam et. Gerçek cihaz sonuçlarını sentetik testlerden ayır.

Bir aşama bittiğinde buraya doğrulanan sonucu, açık kalan soruyu ve sonraki ilk adımı yaz. Uzun sohbet dökümlerini depoya ekleme.

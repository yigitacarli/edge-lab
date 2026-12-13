# Edge Lab

Galaxy S25 Edge için tek deklanşörlü bir Android kamera uygulaması. Amaç, vizörde görülen ışığı ve kadrajı koruyarak günlük çekimlerde ayar ihtiyacını azaltmak.

**0.4 · Deneysel** · Java 8 kaynak kodu · Camera2 · Android 15 ve üzeri · Samsung SM-S937B üzerinde denendi.

[Proje durumu](docs/STATUS.md) · [Yol haritası](docs/ROADMAP.md) · [Tasarım](docs/DESIGN.md) · [Derleme ve test](docs/DEVELOPMENT.md) · [Ölçümler](docs/measurements.md) · [Sürüm geçmişi](CHANGELOG.md)

## Kullanım

- Odaklamak için vizöre dokun. Odağı ve pozlamayı kilitlemek için basılı tut. Kilidi kaldırmak için tekrar dokun.
- Pozlamayı değiştirmek için dikey sürükle. EV göstergesine dokunarak sıfırla.
- Beyaz düğme 4000 × 3000 JPEG kaydeder. Kayıt dizini `DCIM/EdgeCamLab`.
- Loş ve sabit sahnelerde doğrudan çekim, hareketli veya belirsiz sahnelerde kısa süreli kare tamponu kullanılır. Uygulama çekim başına karar verir.

## Kapsam

Arka ana kamera 1× ve 4:3 fotoğraf modu çalışıyor. Ön kamera, video, diğer lensler, çok kareli gece modu ve 60 fps henüz yok. Başka telefonlarda kamera kimliği, desteklenen çözünürlükler ve sensör yönü doğrulanmadı.

Uygulama yalnızca kamera izni ister. Hareket ölçümü cihazda yapılır. Galerinin bulut eşitleme ayarları ayrıca geçerlidir.

## Geliştirme

Windows PowerShell, JDK 17 ve Android SDK 35 ile proje kökünde çalıştır.

```powershell
.\scripts\test.ps1
.\scripts\build.ps1
```

İlk komut telefonsuz karar testlerini çalıştırır. İkinci komut yerel test anahtarıyla imzalanmış `build/EdgeLab.apk` üretir. Kurulum ayrıntıları ve gerçek cihaz testi için [geliştirme kılavuzunu](docs/DEVELOPMENT.md) kullan.

| Dizin | İçerik |
| --- | --- |
| app | Manifest, simge, kamera arayüzü ve çekim politikası |
| tests | Kamera olmadan çalışan deterministik karar testleri |
| scripts | Derleme, karar testi ve cihaz testi |
| docs | Güncel durum, test koşulları ve teknik ölçümler |

Proje adı Edge Lab. Mevcut kurulumu korumak için uygulama etiketi EdgeCam Lab ve paket kimliği `com.edgecam.lab` olarak kaldı.

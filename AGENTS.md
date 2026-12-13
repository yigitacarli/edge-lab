# Edge Lab çalışma notları

Önce README.md ve docs/STATUS.md dosyalarını, ardından git status ve son commit’i kontrol et. Planlama ve arayüz çalışmalarında docs/ROADMAP.md ve docs/DESIGN.md dosyalarını oku. Yeni kararları ilgili dosyalara işle. Ayrıntılı ölçümler docs/measurements.md içinde. Önceki sohbete ihtiyaç olmadan bu belgelerden devam et.

- Türkçe, kısa ve ölçüm odaklı iletişim kur. Kullanıcıdan tekrarlı test isteme. Mekân veya görsel tercih gerçekten gerekirse tek bir kısa istek yeterli.
- Tek Fotoğraf modunu ve 1440×1080 vizör profilini koru. Teknik çekim modu seçimini kullanıcıya yükleme. Donanım verisi, sentetik test ve varsayımı ayrı belirt.
- Karar mantığı app/src/AutoDecision.java içinde Android bağımsız kalmalı. Kamera, oturum ve arayüz app/src/Main.java içinde.
- Uygulama, test veya derleme değişikliklerinden sonra scripts/test.ps1 ve scripts/build.ps1 çalıştır. Uygun cihaz bağlıysa scripts/device-test.ps1 ile doğrula. Yalnızca belge değiştiğinde bağlantıları ve Git farkını doğrula. Telefon testleri için docs/DEVELOPMENT.md koşullarına bak.
- Uygulama kimliğini ve imzalama anahtarını koru. Telefonda güncellemede sürüm kodunu artır. İmza uyuşmazlığında mevcut kurulumu kaldırma.
- README, CHANGELOG ve docs/STATUS.md dosyalarını ilgili değişikliklerle güncelle. Gelecek testler için yöntem, sayılar ve sınırlamaları kaydet.
- GitHub deposu herkese açıktır. Git farklarını ve izlenen dosyaları gözden geçir. Kişisel görüntü, anahtar, ham günlük, cihaz seri numarası, sohbet dökümü ve eski uygulamadan çıkarılan kodu yayımlama. Kullanıcının yetkilendirdiği güncellemeleri küçük, anlamlı commit’lerle aktar ve uzak dalı doğrula.

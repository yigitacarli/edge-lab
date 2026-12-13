# Edge Lab tasarım kararları

**13 Aralık 2026** · [Yol haritası](ROADMAP.md)

## Amaç

Kullanıcı kamerayı açıp tek elle kadrajını kurabilmeli ve ilk çekime güvenebilmeli. iOS 18 kamera arayüzü erişilebilir kontroller, sade düzen ve kısa tepkiler için referans. Edge Lab kendine özgü ikonlar ve yerleşim kullanabilir. Liquid Glass ile iOS 26 ve 27 görsel dili tercih edilmiyor.

## Yerleşim

- Vizöre mümkün olduğunca geniş alan bırak. Siyah zemin, beyaz simgeler, sarı aktif göstergeler ve gerektiğinde hafif yarı saydam yüzeyler kullan. Kalın cam panellerden ve yoğun bulanıklıktan kaçın.
- Altta beyaz deklanşör, solda son fotoğraf, sağda kamera değiştirme hedefleniyor. Desteklenen yakınlaştırma oranlarını ulaşılabilir yuvarlak düğmelerde göster.
- Tek Fotoğraf modunu koru. Hızlı ve Standart seçicisini geri getirme. ISO ve enstantane kararlarını otomatik ver. Fotoğraf ve Video arasında kaydırma ile geçiş, ikincil araçlara gerektiğinde erişim planla.
- Dokunarak odak, basılı tutarak AE/AF kilidi ve dikey kaydırarak EV ayarı korunmalı. Renk dışında şekil veya metinle de durum bildir.
- Ana arayüz kodlamasından önce birkaç görsel alternatif değerlendir. Aşağıdaki hareketler tasarım hedefleridir.

## Etkileşim ve animasyon

| Olay | Beklenen his ve doğrulama |
| --- | --- |
| Açılış | İlk geçerli kareye hızlı, yumuşak geçiş. Gereksiz bekleme ekleme. |
| Odak ve ışık | Sarı çerçeve küçülerek yerleşir. Kilidi kamera doğrulayınca göster. EV değişimi parmağı takip eder. |
| Zoom | İki parmak veya kadranla kontrollü hızlanma ve yavaşlama. Lens geçişlerinde görüntü sıçramasını azalt. |
| Ön ve arka kamera | Simge kısa bir dönüş yapar. Gerekirse kesintiyi hafif ve kısa bir geçişle ört. |
| Fotoğraf | Dokunuşa anlık tepki, kısa kararma ve hafif titreşim. Küçük resim ancak kayıt başarılıysa güncellenir. |
| Fotoğraf ve Video | Kaydırmayla kadraj ve kontroller birlikte değişir. Kayıt başladığında kırmızı daire yuvarlatılmış kareye dönüşür. |
| Telefon yönü | İlgili simgeler dönerken dokunma hedefleri yerinde kalır. |

Animasyonlar deklanşörü, vizörü veya sonraki hareketi bloke etmemeli. Sistem hareket ve titreşim tercihlerini gözet. Arayüz yenileme hızını kamera kare hızından ayrı ölç.

## Şimdilik kapsam dışında

Renk filtreleri, güzellik ve yüz değiştirme efektleri, AR çıkartmaları, profesyonel manuel mod, RAW, LOG, 8K ve çift kamera kaydı. Yeni bir ihtiyaç doğarsa önceliklerini yeniden konuş.

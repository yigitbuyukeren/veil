![Veil · Nane yeşili, mor ve pembe tül katmanları](https://raw.githubusercontent.com/yigitbuyukeren/yigitbuyukeren/f491e9c452f4cb57c9d64816d7b3a103a3c1ad79/assets/veil.webp)

<p align="center">
  <a href="README.md" lang="en">English</a> · <strong>Türkçe</strong> &nbsp; / &nbsp;
  <a href="docs/veil/DEVELOPMENT_STATUS.md">Durum</a> · <a href="docs/veil/THREAT_MODEL.md">Tehdit modeli</a> · <a href="docs/veil/ANDROID_BUILD.md">Derleme rehberi</a>
</p>

**Veil, SimpleX ağını kullanmak için geliştirilen bağımsız bir Android uygulaması.** SimpleX Chat v7.0.3 tabanlı Veil’de mesaj önizlemelerini ne zaman göstereceğini seçebilir, yerel vekil sunucunun yanıt verip vermediğini görebilirsin.

> [!WARNING]
> **Veil, bağımsız güvenlik denetiminden geçmemiş bir kapalı alfa sürümüdür. Güvenliğinin buna bağlı olduğu durumlarda Veil’e güvenme.**
>
> Henüz herkese açık bir sürüm yok. Sesli ve görüntülü aramalar varsayılan olarak kapalı. Aramaları açarsan **ses ve görüntü Tor dışında taşınır**. Aktarma sunucusu IP adresini ve arama zamanını görebilir.

## Ekranda neler görünür?

Veil’in **Tül** adını taşıyan arayüzünde, mesajın içeriği örtülüyken de hangi sohbetin hangisi olduğunu ayırt edebilirsin. Aşağıdaki etkileşimler Android kodunda yer alıyor. Yeni tasarımın tamamı henüz cihaz üzerinde sınanmadı.

- **İstediğin an önizle.** Gizlenen mesajı okumak için sohbet satırına basılı tut. Parmağını çektiğinde içerik yeniden örtülür. Göz düğmesiyle de önizlemeyi açıp kapatabilirsin.
- **Sohbeti bul.** Geometrik avatarlar kimlikleri ayırt etmeye yardımcı olur. Cihazında her profil için en fazla beş sohbeti sabitleyebilirsin. Sabitlemeler veritabanıyla birlikte dışa aktarılmaz.
- **Bildirim içeriğini seç.** Yeni kurulumlarda ilk ayarlardan sonra mesaj önizlemeleri gizlenir. Mevcut kurulumlarda önceki tercih korunur. Bildirim içeriğini her sohbet için ayrı ayrı da gizleyebilirsin.
- **Sohbet başlat.** Arayüzde davet bağlantısı, QR kodu, kişi doğrulama ve küçük grup sohbetleri için ekranlar bulunur.

[Tasarım sistemi](docs/veil/DESIGN.md) · [Sohbet satırının kodu](apps/multiplatform/common/src/commonMain/kotlin/chat/simplex/common/veil/screens/chatlist/VeilChatRow.kt) · [Varsayılan gizlilik ayarları](docs/veil/PRIVACY_DEFAULTS.md)

## Bağlantı halkası neyi ölçer?

Android’de **Orbot** uygulamasını ayrıca kurup çalıştırman gerekir. Halka, `127.0.0.1:9050` adresindeki yerel SOCKS5 vekil sunucusunun yanıt verip vermediğini kontrol eder. Tek başına bu yanıt, bir Tor devresi kurulduğunu veya mesajın alıcıya ulaştığını göstermez.

| Trafik | Android kodunda tanımlanan kural |
| --- | --- |
| Mesajlar ve dosyalar | Uygulama, aktarma sunucuları için yerel vekil sunucuyu ve onion adreslerini zorunlu tutar. Doğrudan bağlantıya geçişi kapatır. |
| Arama kurulumu | Aramalar açıldığında bağlantı kurmak için gereken sinyaller mesajlaşma çekirdeği üzerinden iletilir. |
| Ses ve görüntü | WebRTC, sesi ve görüntüyü Tor dışında taşır. Uygulama, ICE bağlantılarını yalnızca TURN sunucusu üzerinden kuracak şekilde yapılandırır. Bu davranış henüz gerçek bir aramada doğrulanmadı. |

[Ağ kuralları](apps/multiplatform/common/src/commonMain/kotlin/chat/simplex/common/model/VeilNetworkPolicy.kt) uygulama katmanında uygulanır. Altta SimpleX’in hazır çekirdeği çalışır. Hangi davranışların gözlemlendiğini [ağ testleri tablosunda](docs/veil/NETWORK_EGRESS.md) görebilirsin.

## Neler doğrulandı?

Önceki [emülatör testlerinde](docs/veil/EMULATOR_TESTS.md) davetler ve grup mesajları bilgisayarda çalışan Tor üzerinden denendi. Bu sonuçlar, güncel arayüzün, Orbot’un veya aramaların fiziksel telefonda nasıl davrandığını göstermiyor. Ağ kontrolleri, bağımsız inceleme ve yerel kütüphanelerin lisanslarıyla ilgili konular hâlâ açık. [Yayın raporu](docs/veil/M1_RELEASE_REPORT.md) ve [gizlilik beyanları](docs/veil/PRIVACY_CLAIMS.md) bu sınırları açıklıyor.

## ARM64 için debug APK’sı derleme

Geliştirme için JDK 17, Android SDK 35, Build Tools 35.0.0 ve NDK 23.1.7779620 kullan. SDK yolunu [Android derleme rehberindeki](docs/veil/ANDROID_BUILD.md) gibi ayarla. Ayrıca Bash, oturum açılmış GitHub CLI, GnuPG, `shasum` ve `unzip` gerekir.

```sh
git clone https://github.com/yigitbuyukeren/veil.git
cd veil
bash scripts/ci/fetch-native-libs.sh
cd apps/multiplatform
JAVA_TOOL_OPTIONS="-Duser.language=en -Duser.country=US" ./gradlew assembleFossDebug -Pveil.abis=arm64-v8a
```

Betik, SimpleX APK’sının imzasını ve SHA-256 değerini doğruladıktan sonra [hazır kütüphaneleri](docs/veil/NATIVE_CORE.md) çıkarır. Dil ayarı, Türkçe sistemlerde kaynak adları oluşturulurken görülen hatayı önler.

## Katkı ve lisans

Önce [yol haritasına](docs/veil/ROADMAP.md) ve [katkı rehberine](docs/veil/CONTRIBUTING.md) göz at. Hata bildirimlerine mesajları, davet bağlantılarını veya kişileri tanımlayabilecek bilgileri ekleme. Güvenlik sorunlarını özel olarak bildirmek için [güvenlik politikasını](SECURITY.md) izle.

Veil, [SimpleX Chat v7.0.3](https://github.com/simplex-chat/simplex-chat/tree/v7.0.3) kaynak kodundan türetilmiş bağımsız bir projedir. SimpleX Chat Ltd ile resmî bir bağı yoktur. Şirket Veil’e onay veya destek vermemektedir.

[AGPL-3.0](LICENSE) · [Kaynak ve atıflar](NOTICE) · [Üçüncü taraf lisansları](docs/THIRD_PARTY_NOTICES.md) · [Aktarma sunucularının kullanım koşulları](docs/veil/RELAY_USAGE.md)

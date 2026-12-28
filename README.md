![Veil · Layers of mint, violet and rose](https://raw.githubusercontent.com/yigitbuyukeren/yigitbuyukeren/f491e9c452f4cb57c9d64816d7b3a103a3c1ad79/assets/veil.webp)

<p align="center">
  <strong>English</strong> · <a href="README.tr.md" lang="tr">Türkçe</a> &nbsp; / &nbsp;
  <a href="docs/veil/DEVELOPMENT_STATUS.md">Status</a> · <a href="docs/veil/THREAT_MODEL.md">Threat model</a> · <a href="docs/veil/ANDROID_BUILD.md">Build guide</a>
</p>

**Veil is an app for using the SimpleX network.** This independent Android client builds on SimpleX Chat v7.0.3. It lets you choose when to reveal message previews and shows whether the local proxy is responding.

> [!WARNING]
> **Veil is an unaudited closed alpha. Do not rely on it where your safety depends on it.**
>
> There is no public release. Voice and video calls are off by default. If enabled, **call media travels outside Tor**. The relay can see your IP address and call timing.

## What’s visible on screen

Veil’s interface is called **Tül**, the Turkish word for tulle. It uses layers to keep a conversation recognisable while its contents are covered. These interactions are implemented in the Android code. The full redesign still awaits a device acceptance test.

- **Read a preview on demand.** Press and hold a chat row to reveal a sensitive preview. Release to cover it again, or use the eye button to toggle visibility.
- **Find a conversation.** Geometric avatars distinguish identities. Pin up to five chats per profile on this device. Pins stay out of database exports.
- **Choose what notifications show.** New installations start with message previews hidden after onboarding. Existing installations keep their preference. Individual chats can hide notification content too.
- **Start a conversation.** The interface includes invitation links, QR codes, contact verification and small groups.

Explore the [design system](docs/veil/DESIGN.md), [chat row](apps/multiplatform/common/src/commonMain/kotlin/chat/simplex/common/veil/screens/chatlist/VeilChatRow.kt) and [privacy defaults](docs/veil/PRIVACY_DEFAULTS.md).

## What the connection ring measures

Veil expects **Orbot** to be installed and running separately on Android. The ring checks whether the local SOCKS5 proxy at `127.0.0.1:9050` responds. A response alone cannot confirm a working Tor circuit or delivery to a recipient.

| Traffic | Policy in the Android code |
| --- | --- |
| Messages and files | The app requires the local proxy and onion addresses for relays. It disables direct fallback. |
| Call setup | When calls are enabled, signalling uses the messaging core. |
| Voice and video | WebRTC media uses a separate path outside Tor. The app requests relay-only ICE through TURN. This behaviour still needs verification in a live call. |

The [network policy](apps/multiplatform/common/src/commonMain/kotlin/chat/simplex/common/model/VeilNetworkPolicy.kt) runs in the application layer. The underlying native core is the upstream build. The [network test matrix](docs/veil/NETWORK_EGRESS.md) records what has and hasn’t been observed.

## What’s been tested

Earlier [emulator tests](docs/veil/EMULATOR_TESTS.md) covered invitations and group messaging using Tor on the host computer. They don’t establish how the current interface, Orbot or calls behave on a physical phone. Network checks, independent review and native library licensing questions remain open. See the [release report](docs/veil/M1_RELEASE_REPORT.md) and [privacy claims policy](docs/veil/PRIVACY_CLAIMS.md).

## Build an ARM64 debug APK

For development, use JDK 17, Android SDK 35, Build Tools 35.0.0 and NDK 23.1.7779620. Configure the SDK path as described in the [Android build guide](docs/veil/ANDROID_BUILD.md). You’ll also need Bash, an authenticated GitHub CLI, GnuPG, `shasum` and `unzip`.

```sh
git clone https://github.com/yigitbuyukeren/veil.git
cd veil
bash scripts/ci/fetch-native-libs.sh
cd apps/multiplatform
JAVA_TOOL_OPTIONS="-Duser.language=en -Duser.country=US" ./gradlew assembleFossDebug -Pveil.abis=arm64-v8a
```

The fetch script verifies the upstream APK’s signature and SHA-256 digest before extracting the [prebuilt native libraries](docs/veil/NATIVE_CORE.md). The locale setting avoids a resource naming issue on Turkish systems.

## Contributing and attribution

Start with the [roadmap](docs/veil/ROADMAP.md) and [contribution guide](docs/veil/CONTRIBUTING.md). Keep messages, invitation links and identifying details out of reports. Follow the [security policy](SECURITY.md) for private disclosure.

Veil is an independent fork of [SimpleX Chat v7.0.3](https://github.com/simplex-chat/simplex-chat/tree/v7.0.3). SimpleX Chat Ltd has no affiliation with Veil and does not endorse or support it.

[AGPL-3.0](LICENSE) · [Attribution](NOTICE) · [Third-party licences](docs/THIRD_PARTY_NOTICES.md) · [Relay terms](docs/veil/RELAY_USAGE.md)

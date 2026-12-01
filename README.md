# Lithium Launcher

A Minecraft: Java Edition launcher for ARM64 Android phones, with a new interface.

**Lithium Launcher is a modified version of [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher).** The game engine and most of the code are the work of the PojavLauncher team and its contributors.

> **Not an official Minecraft product.** Not approved by or associated with Mojang or Microsoft. It is also not affiliated with or endorsed by the PojavLauncher team or Ely.by.

## Screenshots

<p align="center">
  <img src="https://raw.githubusercontent.com/exeHorizon423/PojavLauncher/lithium/screens/14_home.png" alt="Home screen" width="24%">
  <img src="https://raw.githubusercontent.com/exeHorizon423/PojavLauncher/lithium/screens/04_add_account.png" alt="Add account" width="24%">
  <img src="https://raw.githubusercontent.com/exeHorizon423/PojavLauncher/lithium/screens/05_elyby_login.png" alt="Ely.by sign-in" width="24%">
  <img src="https://raw.githubusercontent.com/exeHorizon423/PojavLauncher/lithium/screens/12_settings.png" alt="Settings" width="24%">
</p>

<p align="center">
  <img src="https://raw.githubusercontent.com/exeHorizon423/PojavLauncher/lithium/screens/20_land_home.png" alt="Home screen in landscape" width="90%">
</p>

<sub>Captured on an Android emulator with a test offline profile. News images are © Mojang.</sub>

## Important notice: accounts and downloads

**We have not added any bypass.** The account check inherited from PojavLauncher is still in place, and it also applies to Ely.by accounts.

| | Microsoft (owns Minecraft) | Ely.by | Offline |
|---|---|---|---|
| Download Minecraft versions and files | Yes | **No** | **No** |
| Install mod loaders or run a .jar installer | Yes | **No** | **No** |
| Start a version whose files are already downloaded | Yes | Yes | Yes |
| Skin and cape | Upload and change in the launcher | Managed on the Ely.by website | Preview in the launcher only |

- To download Minecraft you must sign in with a **Microsoft account that owns Minecraft: Java Edition**. Buy it from [minecraft.net](https://www.minecraft.net).
- An **Ely.by account is not a Minecraft licence.** Signing in with Ely.by does not unlock downloads.
- A Microsoft account without the game gets Minecraft's demo mode.
- This project does not support piracy. Please do not ask for a way around these checks.

## Features

- New dark interface with Play, Accounts, Skins, Versions and Settings tabs
- Microsoft, Ely.by and offline accounts, with an account manager
- Skin import and preview (Classic and Slim); upload and cape selection for Microsoft accounts
- Ely.by skins in game through authlib-injector
- Installed version management and Minecraft news cards

## Download

[Lithium-Launcher-arm64.apk](https://github.com/exeHorizon423/PojavLauncher/releases/download/lithium-test/Lithium-Launcher-arm64.apk) (test build)

This is a **debug test build**. Game download and launch, successful Microsoft and Ely.by sign-in, skin upload and capes have not been verified by automated tests.

## Privacy

Passwords are sent only to the sign-in service you choose (Microsoft or Ely.by). The Ely.by password is not stored; the launcher keeps the session token on your device.

## Known limitations

- ARM64 only
- Engine supports versions up to the 1.21 snapshots, as in PojavLauncher
- Dark theme only
- In-game touch controls are unchanged from PojavLauncher
- CurseForge is disabled (no API key)

## Building

GitHub Actions builds the APK: see [`.github/workflows/android.yml`](.github/workflows/android.yml) and [`scripts/ci/`](scripts/ci/).

## Credits

- **[PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher)** by PojavLauncherTeam: the base of this project (LGPL-3.0). PojavLauncher has been discontinued; its successor is [Amethyst](https://github.com/AngelAuraMC/Amethyst-Android).
- [Boardwalk](https://github.com/zhuowei/Boardwalk) by zhuowei: the project PojavLauncher grew from.
- [authlib-injector](https://github.com/yushijinhun/authlib-injector) by yushijinhun: Ely.by support in game (AGPL-3.0).
- [Ely.by](https://ely.by): account and skin service.

## Third-party components

* [Boardwalk](https://github.com/zhuowei/Boardwalk) (JVM Launcher): Unknown License/[Apache License 2.0](https://github.com/zhuowei/Boardwalk/blob/master/LICENSE) or GNU GPLv2.
* Android Support Libraries: [Apache License 2.0](https://android.googlesource.com/platform/prebuilts/maven_repo/android/+/master/NOTICE.txt).
* [GL4ES](https://github.com/PojavLauncherTeam/gl4es): [MIT License](https://github.com/ptitSeb/gl4es/blob/master/LICENSE).
* [OpenJDK](https://github.com/PojavLauncherTeam/openjdk-multiarch-jdk8u): [GNU GPLv2 License](https://openjdk.java.net/legal/gplv2+ce.html).
* [LWJGL3](https://github.com/PojavLauncherTeam/lwjgl3): [BSD-3 License](https://github.com/LWJGL/lwjgl3/blob/master/LICENSE.md).
* [LWJGLX](https://github.com/PojavLauncherTeam/lwjglx) (LWJGL2 API compatibility layer for LWJGL3): unknown license.
* [Mesa 3D Graphics Library](https://gitlab.freedesktop.org/mesa/mesa): [MIT License](https://docs.mesa3d.org/license.html).
* [pro-grade](https://github.com/pro-grade/pro-grade) (Java sandboxing security manager): [Apache License 2.0](https://github.com/pro-grade/pro-grade/blob/master/LICENSE.txt).
* [bhook](https://github.com/bytedance/bhook) (Used for exit code trapping): [MIT license](https://github.com/bytedance/bhook/blob/main/LICENSE).
* [libepoxy](https://github.com/anholt/libepoxy): [MIT License](https://github.com/anholt/libepoxy/blob/master/COPYING).
* [virglrenderer](https://github.com/PojavLauncherTeam/virglrenderer): [MIT License](https://gitlab.freedesktop.org/virgl/virglrenderer/-/blob/master/COPYING).
* Thanks to [MCHeads](https://mc-heads.net) for providing Minecraft avatars.

## License

Like PojavLauncher, this project is licensed under [GNU LGPLv3](LICENSE). Bundled third-party components keep their own licences. Minecraft is a trademark of Mojang AB.

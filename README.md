<img src="pkg/files/icon.png" width="88" alt="AA DPI and CarPlay">

# AA DPI & CarPlay

Adjust Android Auto DPI and Apple CarPlay scale independently on a Gen5W head unit. Each tab saves its own value. All controls work by touch, with no keyboard required.

[Download the USB installer](https://github.com/toucheat/nemesis-aa-dpi-carplay/releases/download/v0.2.6/AA-DPI-CarPlay-0.2.6-USB.zip) · [Release notes](https://github.com/toucheat/nemesis-aa-dpi-carplay/releases/tag/v0.2.6)

## Requirements

- [NEMESIS](https://github.com/xwtk/hmg_nemesis) with USB Handler 1.17.4 or later
- [Wireless CarPlay and Improved Android Auto](https://github.com/xwtk/projection.carplay-aa) **1.0.31 or later**. Install Improved before AA DPI & CarPlay.

There is no upper version limit for Improved. LivePatch checks the scaling code during installation, so compatibility depends on the installed firmware and Improved build. AA DPI & CarPlay 0.2.5 passed an in-car test. Version 0.2.6 only updates the Store and app icon.

## Install and adjust

1. While parked, extract the **USB installer** to the root of a USB drive. Check that `NEMESIS.data` and `packages/` are at the top level. GitHub's source archives are for building from source.
2. Install through NEMESIS and restart the head unit.
3. In NEMESIS Manager, open **AA DPI and CarPlay → Launch**.
4. Select a tab, choose a preset or use the adjustment buttons, then tap **Apply** on that tab.

| Setting | Range | Default | After applying |
| --- | --- | --- | --- |
| Android Auto | 90–312 DPI | 240 DPI | Reconnect Android Auto |
| CarPlay | 70–130% | 100% | Restart the head unit |

Presets cover 70%, 80%, 90% and 100%. Use the buttons for the full range, including 90 DPI on Android Auto. Low values can make labels and touch controls very small. Check readability while parked. From 182 DPI, **+5** selects 185 and **+10** selects 190. The **−1** and **+1** buttons fine-tune the value. The interface automatically selects Korean or English from the firmware region.

## Enhanced Phone Projection

EPP 4.x is optional. While this package is installed, its saved sizes take priority over EPP scaling. Other EPP settings remain separate. To return to Improved or EPP scaling, uninstall this package in NEMESIS and restart the head unit.

## Package files

- `toucheat.aa.dpi-0.2.6.zip` is the NEMESIS Store package. Its root descriptor contains the package ID and icon path.
- `AA-DPI-CarPlay-0.2.6-USB.zip` wraps the same package for USB installation.

## Installation fix in 0.2.5

Thanks to [@FuzzyMistborn](https://github.com/FuzzyMistborn) for reporting the 2022 IONIQ 5 installation failure and sharing a working fix in [PR #1](https://github.com/toucheat/nemesis-aa-dpi-carplay/pull/1). If an earlier version reported `unsupported input` even though Improved was already installed, retry with AA DPI & CarPlay 0.2.5 or later. The installer now selects a compatible path automatically and reports which check failed if the input is unsupported.

## How it works

The patcher checks each DEX string table before selecting a path. Installation sets up two symbolic links under `/data/nemesis/epp` (`settingA` and `settingC`) pointing to the app files. Each patch uses its original direct path when possible, or the corresponding link if required for sorted strings. Uninstall removes only links pointing to this app. If neither path fits, installation stops with the failing stage.

NEMESIS applies three LivePatch steps after Improved. The Android Auto patch targets `HKMC_GPM.odex`. The CarPlay patches target `HKMC_DiPO.odex` and `libCarPlayCore.so`. The patch tool writes to NEMESIS output files and leaves the original system files intact. This repository contains no vehicle firmware or Improved binaries.

## Build

On x86-64 Linux, install Java 21 with keytool, Bash, curl, OpenSSL, zip, unzip and sha256sum. Run `./build.sh` from the repository root. The script downloads pinned build tools, checks their hashes, runs the adjustment tests, signs the APK and writes a Store package and a USB installer to `dist/`.

The first build creates a local signing key in `build/key.p12` and a password in `build/pass`. Keep both private and back them up for future builds. A self-signed build cannot update an APK signed with a different key.

## License

Copyright 2026 toucheat. Released under the [GNU Affero General Public License v3.0](LICENSE) (AGPL-3.0-only). This independent add-on uses the scaling features provided by xwtk's Improved package.

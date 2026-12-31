<img src="pkg/files/icon.png" width="88" alt="AA DPI and CarPlay">

# AA DPI & CarPlay

Adjust Android Auto DPI and Apple CarPlay scale independently on a Gen5W head unit. Each tab saves its own value. All controls work by touch, with no keyboard required.

[Download the USB installer](https://github.com/toucheat/nemesis-aa-dpi-carplay/releases/download/v0.2.3/AA-DPI-CarPlay-0.2.3-USB.zip) · [Releases](https://github.com/toucheat/nemesis-aa-dpi-carplay/releases)

## Requirements

- [NEMESIS](https://github.com/xwtk/hmg_nemesis) with USB Handler 1.17.4 or later
- [Wireless CarPlay and Improved Android Auto](https://github.com/xwtk/projection.carplay-aa) 1.0.31, installed first

The LivePatch tools check the layout used by Improved 1.0.31. A change in firmware or a newer Improved build can prevent installation. Version 0.2.3 has been tested locally with extracted scaling logic. In-car compatibility remains unverified.

## Install and adjust

1. While parked, extract the **USB installer** to the root of a USB drive. Check that `NEMESIS.data` and `packages/` are at the top level. GitHub's source archives are for building from source.
2. Install through NEMESIS and restart the head unit.
3. In NEMESIS Manager, open **AA DPI and CarPlay → Launch**.
4. Select a tab, choose a preset or use the adjustment buttons, then tap **Apply** on that tab.

| Setting | Range | Default | After applying |
| --- | --- | --- | --- |
| Android Auto | 168–312 DPI | 240 DPI | Reconnect Android Auto |
| CarPlay | 70–130% | 100% | Restart the head unit |

Presets cover 70%, 80%, 90% and 100%. Use the buttons for intermediate values and larger sizes. From 182 DPI, **+5** selects 185 and **+10** selects 190. The **−1** and **+1** buttons fine-tune the value. The interface automatically selects Korean or English from the firmware region.

## Enhanced Phone Projection

EPP 4.x is optional. While this package is installed, its saved sizes take priority over EPP scaling. Other EPP settings remain separate. To return to Improved or EPP scaling, uninstall this package in NEMESIS and restart the head unit.

## Package files

- `toucheat.aa.dpi-0.2.3.zip` is the NEMESIS Store package. Its root descriptor contains the package ID and icon path.
- `AA-DPI-CarPlay-0.2.3-USB.zip` wraps the same package for USB installation.

## How it works

NEMESIS applies three LivePatch steps after Improved. The Android Auto patch targets `HKMC_GPM.odex`. The CarPlay patches target `HKMC_DiPO.odex` and `libCarPlayCore.so`. The patch tool writes to NEMESIS output files and leaves the original system files intact. This repository contains no vehicle firmware or Improved binaries.

The Android Auto and CarPlay patches replace the string `/data/nemesis/epp/settings` in the patched dex with `/data/nemesis/epp/aadpi.aa` or `/data/nemesis/epp/aadpi.cp`. Those paths sort between the neighbouring strings that Improved 1.0.31 adds, which the tool requires. `scripts/post.sh` links them to the app's `files/d` and `files/c` and `scripts/preun.sh` removes the links.

## Build

On x86-64 Linux, install Java 21 with keytool, Bash, curl, OpenSSL, zip, unzip and sha256sum. Run `./build.sh` from the repository root. The script downloads pinned build tools, checks their hashes, runs the adjustment tests, signs the APK and writes a Store package and a USB installer to `dist/`.

The first build creates a local signing key in `build/key.p12` and a password in `build/pass`. Keep both private and back them up for future builds. A self-signed build cannot update an APK signed with a different key.

## License

Copyright 2026 toucheat. Released under the [GNU Affero General Public License v3.0](LICENSE) (AGPL-3.0-only). This independent add-on uses the scaling features provided by xwtk's Improved package.

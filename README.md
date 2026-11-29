# TulaCape

Client-side Fabric mod that gives a custom cape and elytra texture to members of the **tulagrande** clan.

- Developer: Book434
- Original idea: MrBeax31

## Supported Versions
- `1.21.1`
- `1.21.4`
- `1.21.8`
- `1.21.11`
- `26.1`
- `26.2`
- `26.3`

Requires **Fabric Loader >= 0.16.0** (no Fabric API required).

## Member List
Authorized usernames are read from `members.json` in this repository and cached locally under `config/tulacape-cache.json`. Matching is case-insensitive.

## Building
- Minecraft `1.21.x` (Java 21):
  ```powershell
  .\gradlew :1.21.1:build :1.21.4:build :1.21.8:build :1.21.11:build
  ```
- Minecraft `26.x` (Java 25):
  ```powershell
  .\gradlew :26.1:build :26.2:build :26.3:build
  ```

Compiled jars are output to `build/libs/`.
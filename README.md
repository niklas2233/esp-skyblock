# ESP + PlayerAPI for Minecraft 26.3

Unofficial Fabric 26.3 port of **ESP** 1.2.1 and the library it needs, **PlayerAPI** 2.1.0. Both are client-side.

Original mods by **NoName_**, licensed LGPL-3. The upstream repositories (`noname-mods/ESP`, `noname-mods/PlayerAPI`) are no longer available, so this source was **decompiled from the released 26.2 jars** (Vineflower). Original comments and some local variable names are lost.

## Install

Put the ESP jar in `mods`, along with Fabric API for 26.3. PlayerAPI is bundled inside it, so remove any separate PlayerAPI jar. Needs Fabric Loader 0.19.3+ and Java 25. Open the config with `/esp`.

Highlighting mods can break server rules. Use at your own risk.

## Build

With JDK 25:

```
./gradlew build
```

The mod is written to `esp/build/libs`. A standalone PlayerAPI jar is also written to `playerapi/build/libs`, for other mods that need it.

## Release a new version

1. Set the `esp` version in `build.gradle`, e.g. `1.2.2+26.3`, then commit and push.
2. Push the matching tag: `git tag v1.2.2+26.3 && git push origin v1.2.2+26.3`

The workflow builds the mod and publishes a release with the jar. It fails if the tag and version differ.

## Changes from the 26.2 releases (December 2026)

**ESP:** Minecraft version requirement only.

**PlayerAPI:**
- Key and mouse button codes updated for 26.3's move from GLFW to SDL
- Text input is started when a config text or search field is focused
- Ctrl+A/C/V/X follow the keyboard layout
- Moved to the new `RenderPipeline` package, sign text and item drop APIs
- Wrapped text is drawn line by line, as `textWithWordWrap` was removed

Mods using PlayerAPI's `KEY_*`/`MOUSE_*` events, or storing `@KeyBind` values, now get 26.3's codes (left mouse button is `1`, not `0`).

In both, a few casts were adjusted so the decompiled source compiles.

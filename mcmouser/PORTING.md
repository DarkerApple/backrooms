# Porting McMouser 1.21.9 → 26.2

This directory is a reconstruction of the uploaded `McMouser1.21.9fabric1.0.0.jar`
(which shipped only compiled classes) as a buildable Fabric project retargeted to
the **26.2 "Chaos Cubed"** drop.

I could **not** compile or run this in the porting environment — its network
policy blocks `maven.fabricmc.net`, `meta.fabricmc.net` and Mojang's servers, so
Loom cannot download the game/mappings/API here. Everything below is therefore a
best-effort port for you to build on a networked machine. The **two names flagged
as "verify"** are the only likely failure points; if the build errors, start there.

## What the mod does (recovered from the bytecode)

`@Mixin` into the client mouse handler with three hooks:

| Hook | Original (Yarn) target | Effect |
|------|------------------------|--------|
| `@Redirect` on a `FIELD` get | `InputQuirks.SIMULATE_RIGHT_CLICK_WITH_LONG_LEFT_CLICK` inside `simulateRightClick` | Force it to `false` — disables long-press-to-right-click |
| `@Inject` at `HEAD` | `Mouse.onScroll(long, double, double)` | Capture the horizontal scroll delta into a field |
| `@ModifyVariable` (`ordinal = 1`, `argsOnly = true`, `@At("LOAD")`) | the `deltaY` arg of `onScroll` | On macOS, when `deltaY == 0`, return the captured horizontal delta instead |

The logic is preserved 1:1 from the decompiled `MixinMouse.class`.

## The big change: Yarn → Mojang mappings

Yarn mappings were discontinued (1.21.11 was the last Yarn release), so 26.x mods
build against **Mojang official mappings**. The original jar used Yarn/intermediary
(`Fabric-Mapping-Namespace: intermediary`, a `McMouser-refmap.json`). This port
uses `mappings loom.officialMojangMappings()` in `build.gradle`.

Name changes applied in `MixinMouse.java`:

| Yarn (original) | Mojang (this port) | Confidence |
|-----------------|--------------------|------------|
| `net.minecraft.client.Mouse` | `net.minecraft.client.MouseHandler` | high — stable class |
| `Mouse.onScroll(JDD)V` | `MouseHandler.onScroll(long, double, double)` | high — `onScroll` is the Mojang name |
| `net.minecraft.util.Util` | `net.minecraft.Util` | high |
| `Util.getOperatingSystem()` | `Util.getPlatform()` | high |
| `Util.OperatingSystem.OSX` | `Util.OS.OSX` | high |
| `Mouse.simulateRightClick` (method name) | `MouseHandler.simulateRightClick` | **verify** |
| `net.minecraft.client.input.InputQuirks.SIMULATE_RIGHT_CLICK_WITH_LONG_LEFT_CLICK` | same class/field name kept | **verify** |

### The two "verify" names

`simulateRightClick` and `InputQuirks.SIMULATE_RIGHT_CLICK_WITH_LONG_LEFT_CLICK`
were **new in 1.21.9** (touchscreen input). I kept their Yarn spellings as the
Mojang guess because Yarn usually mirrors Mojang for descriptive constants like
this — but I could not confirm them offline. If the build fails at the mixin /
refmap step, or the redirect reports "target not found", fix them by:

1. After a first `./gradlew build` (or `./gradlew genSources`), open the
   Loom-decompiled Minecraft sources and look at `MouseHandler`:
   - confirm the method that reads the long-press-right-click flag and its name;
   - confirm the class + field that flag lives in.
2. Or use a Mojmap-aware browser such as https://mappings.dev or Linkie
   (set to **Mojang** mappings for 26.2) and search `MouseHandler`,
   `simulateRightClick`, `SIMULATE_RIGHT_CLICK`.
3. Update the `method = "..."` and `@At(target = "...")` strings in
   `MixinMouse.java` accordingly. The Java identifiers `MouseHandler`, `Util`,
   `Util.OS` are checked by the compiler, so those fail loudly if wrong.

## Ecosystem versions (cross-check against the official Fabric 26.2 example mod)

Set in `gradle.properties` / `build.gradle`; I could not reach the Fabric servers
to confirm these resolve, so verify against
<https://fabricmc.net/develop/> for 26.2:

| Thing | Value | Note |
|-------|-------|------|
| `minecraft_version` | `26.2.1` | If Loom can't resolve it (not in Mojang's version manifest yet), use `26.2`. |
| `loader_version` | `0.18.4` | Latest stable line reported for 26.x. |
| `fabric_version` | `0.152.1+26.2` | Fabric API for the 26.2 drop. |
| `fabric-loom` plugin | `1.11-SNAPSHOT` | Needs to be a Loom that supports 26.x; bump if newer. |
| Gradle wrapper | `8.14.3` | Bumped from the 8.8 wrapper reused from the parent repo (too old for Loom 1.11). |
| Java | `21` | 26.x runs on Java 21 (was Java 17 for 1.21.9's toolchain settings). |

`fabric.mod.json` declares `version 26.2.1-fabric-1.0.0`, `depends.minecraft >=26.2`,
`depends.java >=21`.

## Other notes

- The original `fabric.mod.json` referenced `assets/mcmouser/icon.png`, but **no
  such file exists in the jar** — the reference was dangling. It's omitted here;
  drop a 128×128 PNG at `src/main/resources/assets/mcmouser/icon.png` and re-add
  the `"icon"` key if you want one.
- `@Redirect` still works in current Mixin, but if you'd rather use the modern
  MixinExtras style, the field redirect maps cleanly to
  `@ModifyExpressionValue` (MixinExtras is bundled with Fabric Loader).

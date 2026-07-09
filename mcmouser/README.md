# McMouser (Minecraft 26.2 / Fabric)

A tiny **client-side** Fabric mod that fixes two mouse annoyances, aimed mainly
at macOS:

1. **Disables the "long left-click = right-click" input quirk.** Minecraft
   simulates a right click when you hold a left click; this mod turns that off.
2. **Horizontal trackpad scrolling drives the hotbar on macOS.** When a swipe
   comes in as horizontal-only (`deltaY == 0`), the horizontal amount is used so
   the hotbar scrolls like it does elsewhere.

This is a port of the original **McMouser 1.21.9** jar to the **26.2 "Chaos
Cubed"** drop. The functional logic is unchanged; the mixin was migrated from
Yarn to Mojang official mappings (Yarn was discontinued after 1.21.11). See
[`PORTING.md`](PORTING.md) for exactly what changed and what to verify.

- **Minecraft:** 26.2 (runs on all 26.2.x, including 26.2.1)
- **Mod loader:** [Fabric](https://fabricmc.net/)
- **Requires:** [Fabric API](https://modrinth.com/mod/fabric-api) · Java 21

## Building

> You need network access to `maven.fabricmc.net` and Mojang's servers on the
> first build so Loom can download the game, mappings and Fabric API. (The
> environment this was ported in could not reach them, so it has **not** been
> compiled here — build it on a networked machine.)

```bash
cd mcmouser
./gradlew build
```

The finished jar will be at `build/libs/mcmouser-26.2.1-fabric-1.0.0.jar`.

## Installing (for players)

1. Install the **Fabric loader** for Minecraft **26.2**.
2. Download **Fabric API** for 26.2 and drop it in your `mods/` folder.
3. Drop the built `mcmouser-*.jar` in the same `mods/` folder.

Your `mods/` folder:
- **macOS:** `~/Library/Application Support/minecraft/mods`
- **Windows:** `%appdata%\.minecraft\mods`
- **Linux:** `~/.minecraft/mods`

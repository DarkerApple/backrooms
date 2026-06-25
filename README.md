# The Backrooms

A Minecraft mod that drops you out of reality and into the endless, buzzing,
evenly-lit **Backrooms** — six infinite liminal-space dimensions to get lost in.

> **Why this mod exists:** the popular Backrooms mods get their unsettling flat
> lighting from a **shader pack**, and shaders are painful (or impossible) to run
> on many Macs. This mod produces the liminal look a completely different way —
> with **custom dimensions and fog biomes** — so **no shader is required**. It
> looks right on macOS (and everywhere else) out of the box, on integrated GPUs,
> with zero extra setup.

- **Minecraft:** 1.20.1
- **Mod loader:** [Fabric](https://fabricmc.net/)
- **Requires:** [Fabric API](https://modrinth.com/mod/fabric-api) · Java 17

---

## How the "no shader" trick works

The eerie Backrooms feeling normally comes from uniform, sourceless lighting and
heavy colored haze. Instead of a shader, each level here is its **own dimension**
with a custom *dimension type*:

- `ambient_light: 1.0` on the bright levels → everything is evenly, sourcelessly
  lit. No dramatic Minecraft shadows, no day/night — just the flat, wrong glow.
- `has_skylight: false` + nether-style fog → no sun, no moon, no sky. You are
  always *inside*.
- A custom **fog biome** per level tints the haze (sickly yellow for Level 0,
  black for Level !, pale cyan for the Poolrooms, …).

It is all vanilla rendering, so it runs on any machine that can run Minecraft.

---

## The Levels

| Dimension id        | Name                         | Vibe                                                            |
|---------------------|------------------------------|----------------------------------------------------------------|
| `backrooms:level_0` | **Level 0 — The Lobby**      | The classic mono-yellow wallpaper, damp carpet, humming lights |
| `backrooms:level_1` | **Level 1 — Habitable Zone** | Dim concrete rooms and corridors                               |
| `backrooms:level_2` | **Level 2 — Pipe Dreams**    | Near-pitch-black maze of tight tunnels and pipes               |
| `backrooms:level_37`| **Level 37 — The Poolrooms** | Bright white tile, pillars and endless shallow water           |
| `backrooms:level_fun`| **Level Fun =)**            | Garish, colorful party rooms that are somehow worse            |
| `backrooms:level_run`| **Level ! — Run For Your Life** | Long black halls. Keep moving.                            |

Every level is **infinite** and generated deterministically from the world seed,
so the maze tiles together seamlessly no matter how far you wander.

---

## How to play

### Getting in
- **Almond Water** (in the *The Backrooms* creative tab, or craftable — see below):
  drink it in the overworld and you noclip straight into **Level 0**.
- **The classic noclip:** if you get stuck *inside* a wall in the dark for a
  moment or two, reality gives way and you fall into Level 0.
- **Command:** `/backrooms tp level_0` (needs cheats / op level 2).

### Getting around
- **Drink Almond Water inside the Backrooms** to sink one level deeper
  (0 → 1 → 2 → 37 → Fun → ! → back to 0).
- **Break through a level's floor and fall** — you noclip down into the next level.
- `/backrooms tp <level>` to jump to any level, `/backrooms list` to see them all.

### Getting out
- `/backrooms exit` returns you to the overworld spawn.

---

## Building from source

You need a JDK 17 (the bundled Gradle wrapper will fetch a matching toolchain if
you don't have one). From the project root:

```bash
./gradlew build
```

The finished mod jar will be at:

```
build/libs/backrooms-1.0.0.jar
```

> The build downloads Minecraft, the Yarn mappings and Fabric API from
> `maven.fabricmc.net` and Mojang's servers, so the **first** build needs an
> internet connection. (If you are behind a restrictive proxy/firewall, that is
> exactly why this repo ships ready-to-build source rather than a prebuilt jar.)

### Running it in a dev environment

```bash
./gradlew runClient
```

---

## Installing (for players)

1. Install the **Fabric loader** for Minecraft **1.20.1**
   (<https://fabricmc.net/use/installer/>).
2. Download **Fabric API** for 1.20.1 and drop it in your `mods/` folder.
3. Drop `backrooms-1.0.0.jar` in the same `mods/` folder.
4. Launch the **fabric-loader-1.20.1** profile.

Your `mods/` folder is at:
- **macOS:** `~/Library/Application Support/minecraft/mods`
- **Windows:** `%appdata%\.minecraft\mods`
- **Linux:** `~/.minecraft/mods`

---

## Adding your own level

The design is data-driven so new levels are cheap. To add one:

1. Add an enum constant to
   [`BackroomsLevel`](src/main/java/com/backrooms/world/BackroomsLevel.java)
   with its block palette, room height, cell size and `Style`.
2. Add three JSON files (copy an existing level and tweak):
   - `data/backrooms/dimension/<id>.json`
   - `data/backrooms/dimension_type/<id>.json` (set `ambient_light` / fog feel)
   - `data/backrooms/worldgen/biome/<id>.json` (set the fog/sky colors)

That's it — generation, travel order, the command and the "fall deeper" mechanic
all pick it up automatically.

---

## Crafting (optional)

No recipe is registered by default; grab **Almond Water** from the creative tab,
or run `/give @s backrooms:almond_water`. (A recipe is an easy addition under
`data/backrooms/recipe/` if you want one.)

---

## License

[MIT](LICENSE). Built for someone who just wanted to walk the Backrooms on a Mac.

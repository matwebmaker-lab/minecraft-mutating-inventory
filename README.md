# Mutating Items

Architectury mod: items in the player inventory periodically become random items. Configuration is stored as JSON under `config/mutatingitems.json` (same keys on all loaders).

## This repository (reference setup)

- **Minecraft 1.21.1**
- **Loaders:** Fabric and NeoForge (see `gradle.properties` → `enabled_platforms`)
- **Java:** 21

LexForge (MinecraftForge) for 1.21.x is not wired here: `dev.architectury:architectury-forge` is not published for recent game versions on Maven. For **Forge 1.20.x**, use a separate project line with an Architectury template that still publishes `architectury-forge` for that Minecraft version, or depend on LexForge without Architectury’s Forge artifact.

## Building

```bash
./gradlew build
```

Outputs (use the remapped JAR, not `*-sources` or `*-dev-shadow`):

- `fabric/build/libs/mutatingitems-<version>.jar`
- `neoforge/build/libs/mutatingitems-<version>.jar`

## Other Minecraft versions

Ship **one pair of JARs per game version**: change `minecraft_version`, loader versions (`fabric_api_version`, `neoforge_version`, etc.), and `architectury_version` together in `gradle.properties` to match a known working set from the [Architectury API](https://www.curseforge.com/minecraft/mc-mods/architectury-api/files) or [generate.architectury.dev](https://generate.architectury.dev/). Patch updates (for example 1.21.1 vs 1.21.4) usually require bumping those pins and re-running `./gradlew build`.

## Configuration

| Key | Description |
|-----|-------------|
| `mutationIntervalSeconds` | Seconds between mutation ticks |
| `hotbarOnly` | Only slots 0–8 |
| `mutateOffHand` | Also mutate off-hand (slot 40) |
| `enableVisualFeedback` | Particles and sound on the client |
| `respectCreative` | Do not mutate creative players |
| `randomizeStackSize` | Stack size 1..max for rolled items |
| `itemBlacklist` | Extra `namespace:path` IDs to exclude |

Default blacklist includes air, barriers, command blocks, structure void, jigsaw, light, and bedrock.

On Fabric, Mod Menu can open a **Cloth Config** screen that edits the same options and saves the file.

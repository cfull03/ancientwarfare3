# Ancient Warfare 3

NeoForge **1.21.1** port of [Ancient Warfare 2](https://github.com/) (Forge 1.12.2).

Goal: keep gameplay and skins/assets the same as AW2, on NeoForge 1.21.1.

## Project layout

| Path | Purpose |
|------|---------|
| `src/main/java/...` | NeoForge 1.21.1 code (actively ported) |
| `src/main/resources/assets/` | Original AW2 assets (textures, models, sounds, skins) |
| `legacy/src/main/java/...` | Unmodified AW2 logic (Forge 1.12.2) used as the port reference — **not compiled** |

## Modules (same mod ids as AW2)

- `ancientwarfare` — Core
- `ancientwarfareautomation` — Automation
- `ancientwarfarenpc` — NPCs
- `ancientwarfarestructure` — Structures
- `ancientwarfarevehicle` — Vehicles

## Status

**Phase 0 complete:** assets copied, packages prepared, NeoForge multi-mod jar boots, core items registered.

**In progress:** systematic port of systems from `legacy/` into NeoForge APIs (registries, networking, GUIs, entities, world gen, etc.).

## Dev setup

```bash
./gradlew genIntellijRuns   # or use IDE NeoForge import
./gradlew runClient
```

Minecraft 1.21.1 / NeoForge versions are set in `gradle.properties`.

## Port notes

AW2 used Forge 1.12 APIs (`IBlockState`, `NBTTagCompound`, `World`, `@SidedProxy`, CodeChickenLib bakeries, OreDictionary, etc.). Those cannot compile against NeoForge 1.21.1. Porting is done module-by-module from `legacy/` while keeping:

- Original **mod ids** (asset namespaces)
- Original **registry names** where possible
- Original **textures / skin packs / models**

# AW2 → AW3 Porting Guide

## Why sources live under `legacy/`

The pasted AW2 code targets **Forge 1.12.2**. It cannot compile on **NeoForge 1.21.1**
(mappings, registries, networking, rendering, world, NBT, GUIs, and side proxies all changed).

`legacy/` is the behavioral source of truth. New code under `src/main/java` is the NeoForge port.

## Non-negotiables (parity)

1. Keep original **mod ids**: `ancientwarfare`, `ancientwarfareautomation`, `ancientwarfarenpc`, `ancientwarfarestructure`, `ancientwarfarevehicle`
2. Keep original **registry names** when possible (items/blocks/entities)
3. Keep **assets** under the same namespaces (textures, skin packs, sounds, models)
4. Port behavior from `legacy/`, do not invent new mechanics unless required by 1.21 APIs

## Suggested port order

1. **Core** — items, research data, network channel, containers/menus, config
2. **Automation** — torque tiles, warehouses (hardest tile logic)
3. **NPC** — entities, AI, factions, orders
4. **Structure** — templates, gates, world gen
5. **Vehicle** — entities, missiles, input, rendering

## Core status

**Core major stages: done** (including polish: input/scroll packets, manual reload, GUI text inputs, loot/`/awutils`).

## Automation status (current)

**Stage A2 — torque foundation: in progress.** Minimal torque network is registered and
transfers energy in-game. Next = remaining generators / conduits / flywheels, then worksites.

**Done (A1):** `@Mod("ancientwarfareautomation")` entry depending on Core, DeferredRegisters,
`AWAutomationConfig` (NeoForge port of `AWAutomationStatics`).

**Done (A2 — minimal network):**
- Core API: `ITorque` (`ITorqueTile`, `TorqueCell`, `SidedTorqueCell`), minimal
  `BlockRotationHandler` (placement facing)
- Automation: `TorqueTier`, `BlockTorqueBase`, `BlockTorqueTransportShaft` (`torque_shaft` +
  light/medium/heavy tier), `BlockHandCrankedGenerator`, `ItemBlockTorqueTile`,
  `TileTorqueBase` / `TileTorqueSingleCell` / `TileTorqueShaft` (+ L/M/H) /
  `TileHandCrankedGenerator` (IWorkSite CRAFTING — hammer injects energy)
- BlockEntities keep AW2 ids (`torque_shaft_*_tile`, `hand_cranked_generator_tile`)
- Creative tab lists three shaft tiers + hand crank; simple cube models wire existing
  `ancientwarfare:model/automation/*` textures (OBJ/CCL renderers deferred)
- Empty-hand click shows Stored|In|Out|Loss; server tick transfers generator → shaft

**Still to port:** torque conduits/junctions/distributors, other generators (stirling,
waterwheel, windmill), flywheels, RF bridge, animated OBJ renderers, worksites, warehouse,
mailbox, chunk loaders, farm registries, menus/GUIs.

## Core (completed reference)

**Done:** config, owner/teams, items (+ component split), engineering/research stations + BEs,
research JSON loader + saved data + login sync (`PacketResearchInit`) plus incremental
`PacketResearchUpdate` / `PacketResearchStart` (AW2 parity: add/queue/start/finish;
full init still on login and clear/remove/fill), MenuTypes for research station/book/engineering,
research GUIs, engineering station menu (vanilla crafting via extraSlots template matrix),
station tick/queue logic, `/awresearch` command, PacketGui sync,
research crafting recipes (AW2 JSON loader + research-gated matching at engineering station),
vanilla datapack crafting recipes for Core unlock items (`data/ancientwarfare/recipe/`:
stations, research book, manual, gears/bearings/shafts). `steel_ingot` stays research-only
(`research_recipes/core/steel_ingot.json`, research `refining`),
research notes (`ItemResearchNotes` + `AWCoreDataComponents.RESEARCH_NAME`, creative-tab
variants, `addResearchFromNotes` / `addProgressFromNotes`),
hammer/quill item behaviors (`ItemHammer` / `ItemQuill` as tiered tools; minimal `IWorkSite`
on research station; quill right-click injects `ENERGY_PER_WORK_UNIT` into station energy;
hammer work/rotate modes via `HAMMER_WORK_MODE` data component; mode toggle via
`InputHandler` alt-item keybind 1 / `IItemKeyInterface` + `PacketItemInteraction`
(default Z; Shift+use fallback); sneak+scroll wired via `IScrollableItem` +
`PacketItemMouseScroll`),
backpack (`ItemBackpack` + sizes 0–3 → 9/18/27/36 slots via `BACKPACK_SIZE`, inventory in
`BACKPACK_ITEMS` / `ItemContainerContents`, `ItemHandlerBackpack` capability, MenuType +
`GuiBackpack`; research recipe `data` meta applied on craft; creative tab lists all sizes),
Core loot tables (`data/ancientwarfare/loot_table/chests/research_note` + inject tables;
`AWCoreLoot` injects into vanilla dungeon chests; research notes gated by
`INCLUDE_RESEARCH_IN_CHESTS` and use `RESEARCH_NAME` via `set_components`),
manual (`ItemManual` + `ContainerManual` / `GuiManual`, `ManualContentRegistry` loads
`registry/manual/**` JSON via `type: "manual_content"`, chapter TOC + paging UI, first-craft
grant via `WorldData` + `PlayerEvent.ItemCraftedEvent`; engineering SUCCESS crafts also fire
the craft event so the first AW craft from the station grants the manual;
`PacketManualReload` + `RegistryLoader.reload("manual_content")` + `/awutils reloadmanual`;
`ImageButton` / `TextButton` / `TextureData` / JPG `TextureUtils` ported for manual chrome
and illustrations),
info tool (`ItemInfoTool` + `INFO_TOOL_MODE`, INFO/JSON/LOOT_ENTRY dump modes for blocks and
item stacks, MenuType + `GuiInfoTool` / `ContainerInfoTool`, Shift-cycle mode; JSON/loot
clipboard on client),
`/awutils` (`reloadmanual`, `exportentities`, `exportbiomes`, `exportloottables`; block export /
chunk-load helpers deferred).

Core station/item assets cleaned for 1.21.1: `engineering_station` / `research_station`
blockstates use vanilla `variants` + `facing` (from `BlockBaseCore` / `HorizontalDirectionalBlock`);
AW2 `forge_marker` copies under `blockstates/core/` converted; model paths point at
`block/core/*` with existing `textures/blocks/core/*`; Core item models use
`minecraft:item/generated` / `handheld` parents.

**Deferred (non-blocking for Core completeness):** datapack conversion of research_recipes,
Structure/NPC faction chest loot (still under legacy `assets/.../loot_tables/`),
`/awutils exportblocks` + `loadChunks`.
Full Automation `IWorkSite` (upgrades, worker energy, torque) is Automation-module work.

## Common API migrations

| Forge 1.12.2 | NeoForge 1.21.1 |
|---|---|
| `net.minecraftforge.*` | `net.neoforged.*` |
| `@Mod` + `FMLPreInitializationEvent` | `@Mod` constructor + `IEventBus` |
| `RegistryEvent.Register` / `IForgeRegistry` | `DeferredRegister` / `RegisterEvent` |
| `CreativeTabs` | `CreativeModeTab` + `DeferredRegister` |
| `World` / `WorldServer` | `Level` / `ServerLevel` |
| `EntityPlayer` | `Player` / `ServerPlayer` |
| `IBlockState` | `BlockState` |
| `NBTTagCompound` | `CompoundTag` |
| `TileEntity` | `BlockEntity` |
| `Container` / `GuiContainer` | `AbstractContainerMenu` / `AbstractContainerScreen` |
| `SimpleNetworkWrapper` packets | NeoForge `Payload` / `PayloadRegistrar` |
| `@SidedProxy` | `DistExecutor` / separate `@Mod(dist=CLIENT)` |
| OreDictionary | item tags (`data/.../tags/item`) |
| `.lang` files | `en_us.json` (already converted) |
| CodeChickenLib bakeries | vanilla/NeoForge model loaders or custom Bakery port |

## Optional AW2 dependencies (deferred)

Do **not** block the core port on these; gate behind optional compat later:

- CodeChickenLib (used heavily for OBJ/baked models)
- RedstoneFlux
- FTBLib
- JEI
- AgriCraft / InfinityLib
- Electroblob's Wizardry

## How to port a class

1. Find the class in `legacy/src/main/java/...`
2. Recreate it under the same package in `src/main/java/...`
3. Replace 1.12 APIs using the table above
4. Register through DeferredRegisters attached in the module `@Mod` constructor
5. Verify asset paths still resolve (`ancientwarfare:...`)
6. Compile with `./gradlew compileJava`, then smoke-test in `runClient`

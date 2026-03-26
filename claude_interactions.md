# Shulkerite Mod — Design Document

## Project Setup
- **Mod name:** Shulkerite-mod
- **Mod ID:** `shulkeritemod`
- **Minecraft version:** 1.21.11 (Mounts of Mayhem release)
- **Mod loader:** NeoForge (ModDevGradle)
- **NeoForge version:** 21.11.38-beta
- **Java version:** 21
- **Base:** NeoForge 1.21.11 ModDevGradle MDK

---

## Shulkerite Ore

- Spawns in **The End** dimension only
- Spawns in the ground **under End Cities**, within 5 chunks of the base of an End City (does not require the End City structure directly above)
- Each End City has **1–3 veins** of Shulkerite ore
- When multiple veins spawn under the same End City, they are **separated by at least 1 empty chunk**
- **Normal mining:** drops Raw Shulkerite chunks
- **Silk Touch:** drops the ore block itself

---

## Items

### Raw Shulkerite
- Drops from Shulkerite Ore (normal mining)
- Appearance: like Raw Copper, but the brown/copper color is **black** and the greenish color is **purple**
- Used as:
  - Input for the Crystal Extractor
  - Ingredient in the Shulkerite Upgrade Template recipe

### Crushed Shulkerite Crystal
- Output of the Crystal Extractor
- Appearance: like Redstone dust/powder, but **purple-black** colored
- Used as:
  - Smithing ingredient to upgrade Netherite gear → Shulkerite gear

### Shulkerite Upgrade Template
- Found in **End City chests**
- Also craftable (3×3 Crafting Table):
  ```
  D D D
  D S D
  D E D
  ```
  D = Diamond (×7), S = Raw Shulkerite (×1), E = End Stone (×1)
- Used as:
  - Smithing template to upgrade Netherite gear → Shulkerite gear

---

## Crystal Extractor (Block)

A player-powered ore processing machine.

### Structure
- Occupies **2 block spaces** (like a bed): main body block + crank block in an adjacent space
- Cannot be placed if the adjacent crank space is occupied
- Breaking either block destroys both and drops all contents

### Crank Mechanic
- Target the **crank block** with the crosshair and press **Interact** (right-click) once to begin cranking
- Cranking continues as long as the player's crosshair remains on the crank block
- Cranking **stops** the moment the player's crosshair moves away from the crank block
- Progress is **retained** when cranking stops — it does not reset

### GUI (accessed via main body block)
- **Input slot:** Raw Shulkerite chunks
- **Output slot:** Crushed Shulkerite Crystal
- **Progress bar:** shows current grinding progress

### Processing
- **Duration:** 100 ticks (5 seconds) of continuous cranking per Raw Shulkerite chunk
- **Output:** 1 Crushed Shulkerite Crystal per Raw Shulkerite chunk

---

## Shulkerite Gear

All Netherite armor, weapon, and tool types have a Shulkerite-tier upgrade.

### Upgrade Recipe (Smithing Table)
- **Input:** Netherite [item] + Shulkerite Upgrade Template + Crushed Shulkerite Crystal
- **Output:** Shulkerite [item]
- Covers: Helmet, Chestplate, Leggings, Boots, Sword, Pickaxe, Axe, Shovel, Hoe

### Stats (vs. Netherite)

| Stat | Netherite | Shulkerite |
|---|---|---|
| Armor (full set) | 20 | 22 |
| Armor Toughness | 4 | 5 |
| Knockback Resistance | 1.0 | 1.0 |
| Sword attack damage | 8 | 10 |
| Tool durability | ~2031 | ~3000 |
| Armor durability | 481–592 | ~750–900 |

### Special Abilities

#### Armor
- **Void damage resistance** — wearing **any** Shulkerite armor piece grants immunity to void damage
- **Levitation immunity** (full set bonus) — wearing all four Shulkerite armor pieces prevents Shulker Bullets from applying the Levitation effect; other sources of levitation are unaffected

#### Sword
- **Levitation on hit** — striking a mob or player applies Levitation IV for 2 seconds, launching them high enough to take fall damage on landing

#### Tools (all) — Endermite Repellent
- Endermites do not aggro the player while any Shulkerite tool is held in the **main hand or off-hand**

#### Pickaxe — Vein Mine
- Breaking any ore or stone-type block (including Diorite, Granite, Andesite, Deepslate, etc.) mines the entire connected deposit of the same block type in one swing

#### Shovel — Gravel Vein Mine
- Breaking a gravel block mines the entire connected gravel deposit in one swing
- Does **not** apply to dirt, grass, sand, or other shovel-mined blocks — gravel only

#### Axe — Tree Fell
- Breaking a log block mines all connected logs of the same wood type in one swing

#### Hoe — Leaf Clear
- Breaking a leaf block mines all connected leaves of the same leaf type in one swing

---

## Shulkerite Bucket

A bucket variant with extended reach.

- Crafting (Crafting Table):
  ```
  _ S _
  C B C
  _ C _
  ```
  S = Shulker Shell, B = Iron Bucket, C = Crushed Shulkerite Crystal
- Functions identically to a regular bucket (pick up/place water, lava, milk, etc.)
- **Extended reach:** can place water or lava source blocks at up to **20 blocks** distance (vanilla default is ~5 blocks/arm reach)

---

## Shulk Splash Potion

A thrown potion with a teleportation area-of-effect.

- Crafting (Brewing Stand): Crushed Shulkerite Crystal (ingredient) + Splash Potion (Water Bottle with Gunpowder) → Shulk Splash Potion
- Thrown like a Splash Potion
- On landing, creates an AoE at the impact point
- **Effect:** any mob or dropped item entity within the AoE is teleported to the **thrower's feet**

---

## Implementation Status

- [x] Project scaffolded (NeoForge MDK, git initialized)
- [x] Rename package/mod ID from `examplemod` → `shulkeritemod`
- [x] Shulkerite Ore block + world generation
- [x] Raw Shulkerite item
- [x] Shulkerite Ore + Raw Shulkerite textures (run `generate_textures.py` to produce PNGs)
- [x] Creative mode tab (shows Shulkerite Ore and Raw Shulkerite)
- [ ] Crushed Shulkerite Crystal item
- [ ] Shulkerite Upgrade Template item + crafting recipe
- [ ] Crystal Extractor block (two-block, crank mechanic, GUI, block entity)
- [ ] Shulkerite gear (armor + tools/weapons) + smithing recipes
- [ ] Shulkerite Bucket item + crafting recipe
- [ ] Shulk Splash Potion item + crafting recipe + throw mechanic
- [ ] Remaining textures (Crushed Shulkerite Crystal, Upgrade Template, Crystal Extractor, all gear, bucket, potion)
- [ ] End City chest loot table (Shulkerite Upgrade Template)

---

## NeoForge 1.21.11 API Notes (lessons learned)

These are quirks of this specific MC/NeoForge version discovered during development. Check these before writing new code.

- **Block registration:** use `BLOCKS.registerBlock(name, props -> new MyBlock(props), BlockBehaviour.Properties.of()...)` — `BlockBehaviour.Properties` requires `.setId()` which `registerBlock` handles automatically. Do NOT use plain `BLOCKS.register(name, () -> new MyBlock(...))`.
- **Item registration:** use `ITEMS.registerItem(name, props -> new MyItem(props))` or `ITEMS.registerSimpleItem(name, props)` — same `setId` requirement. Plain `ITEMS.register(name, () -> new MyItem(new Item.Properties()))` will fail.
- **Block items:** use `ITEMS.registerItem("name", props -> new BlockItem(ModBlocks.BLOCK.get(), props))` — the `ModBlocks.BLOCK.get()` inside the lambda is lazy (safe); calling it eagerly causes "unbound value" error.
- **Event bus:** only call `NeoForge.EVENT_BUS.register(this)` if the class contains at least one `@SubscribeEvent` method.
- **RegistryAccess:** use `level.registryAccess().lookup(Registries.X).flatMap(reg -> reg.get(key)).map(Holder::value)` — `registryOrThrow()` and `registry()` do not exist.
- **WorldGenLevel:** does not expose `structureManager()` or `getMinSection()`/`getMaxSection()`. Cast to a concrete type or access chunk data via `level.getChunk(x, z, ChunkStatus.STRUCTURE_STARTS, false)` and `chunk.getStartForStructure(structure)`.
- **Item models (1.21.4+ change):** items need BOTH `assets/namespace/models/item/<name>.json` (geometry) AND `assets/namespace/items/<name>.json` (new dispatch format). The `items/` format is: `{"model": {"type": "minecraft:model", "model": "namespace:item/name"}}`.
- **Placement modifiers:** register via `DeferredRegister.create(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, MODID)`. Type lambda: `() -> () -> MyModifier.CODEC`.

---

## File Map (key source files)

```
src/main/java/com/example/shulkeritemod/
  ShulkeriteMod.java              — mod entry point, wires all DeferredRegisters to event bus
  ModBlocks.java                  — block registrations
  ModItems.java                   — item registrations + creative tab
  Config.java                     — MDK config scaffolding (unused, harmless)
  block/
    ShulkeriteOreBlock.java       — extends DropExperienceBlock (3–7 XP)
  worldgen/
    ModPlacementModifiers.java    — registers NearEndCity + ExactEndCity modifier types
    placement/
      NearEndCityPlacementModifier.java   — passes if any chunk within 5-chunk radius has End City
      ExactEndCityPlacementModifier.java  — passes only if THIS chunk has End City start

src/main/resources/
  assets/shulkeritemod/
    blockstates/shulkerite_ore.json
    models/block/shulkerite_ore.json
    models/item/shulkerite_ore.json      — block item geometry (references block model)
    models/item/raw_shulkerite.json      — item geometry (parent: item/generated)
    items/shulkerite_ore.json            — 1.21.4+ item model dispatch
    items/raw_shulkerite.json            — 1.21.4+ item model dispatch
    textures/block/shulkerite_ore.png    — generated by generate_textures.py
    textures/item/raw_shulkerite.png     — generated by generate_textures.py
    lang/en_us.json
  data/shulkeritemod/
    worldgen/configured_feature/shulkerite_ore.json   — ore vein shape (size 5, targets end_stone)
    worldgen/placed_feature/shulkerite_ore_base.json  — 1 guaranteed vein, exact End City chunk
    worldgen/placed_feature/shulkerite_ore.json       — 0–2 extra veins, 5-chunk radius, rarity=2
    neoforge/biome_modifier/add_shulkerite_ore.json   — adds both placed features to End biomes
    loot_table/blocks/shulkerite_ore.json             — silk touch → ore block, else raw shulkerite
  data/minecraft/tags/block/
    mineable/pickaxe.json
    needs_diamond_tool.json

generate_textures.py   — stdlib-only PNG generator; re-run whenever texture changes are needed
```

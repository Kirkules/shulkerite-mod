# Shulkerite Mod — CLAUDE.md

Quick-start context for continuing work on this NeoForge Minecraft mod.

---

## Project Summary

A custom NeoForge mod adding **Shulkerite** — an End-dimension ore and material chain with unique abilities.

- **Mod ID:** `shulkeritemod`
- **Package:** `com.example.shulkeritemod`
- **MC version:** 1.21.11 (NeoForge 21.11.38-beta)
- **Java:** 21, ModDevGradle
- **Full design spec:** `claude_interactions.md` in the repo root

The mod adds an ore found only under End Cities, a processing chain (Raw Shulkerite → Crystal Extractor → Crushed Shulkerite Crystal), an upgrade template, and a full gear set (armor, sword, pickaxe, shovel, axe, hoe, bucket, splash potion).

---

## Current Focus

**Completed:**
- `ShulkeriteOreBlock` — block, world gen, loot table, creative tab
- `RAW_SHULKERITE` item — registered, textured
- Texture generator (`generate_textures.py`) — pure Python, no external deps, supports RGB and RGBA output

**In progress / next up:**
1. `CRUSHED_SHULKERITE_CRYSTAL` item — texture exists (`textures/item/crushed_shulkerite_crystal.png`), needs:
   - Java registration in `ModItems.java`
   - `models/item/crushed_shulkerite_crystal.json`
   - `items/crushed_shulkerite_crystal.json`
   - Entry in `en_us.json` and creative tab
2. **Crystal Extractor** — 2-block structure (main body + crank), player-cranked, 100-tick process
3. **Shulkerite Upgrade Template** — found in End City chests OR crafted
4. Full gear chain (armor, sword, tools, bucket, potion)

---

## Tech Stack and Architecture

| Layer | Detail |
|---|---|
| MC version | 1.21.11 |
| Mod loader | NeoForge 21.11.38-beta |
| Build | ModDevGradle, Gradle 9.2.1 |
| Mappings | Parchment 1.21.11 / 2025.12.20 |
| Java | 21 |
| Data pack format | 1.21.4+ (singular `loot_table`, `items/` for item defs) |

**Registration pattern:** `DeferredRegister` for blocks, items, creative tabs, and custom placement modifier types. All registers are wired in `ShulkeriteMod` constructor via `register(modEventBus)`.

---

## Key Files

```
ShulkeriteMod.java          — @Mod entry point; wires all DeferredRegisters
ModBlocks.java              — Block registrations (DeferredBlock)
ModItems.java               — Item registrations + creative tab
ShulkeriteModClient.java    — Client-side setup (@Mod dist=CLIENT)
Config.java                 — Common config (TOML)

block/ShulkeriteOreBlock.java           — Extends DropExperienceBlock
worldgen/ModPlacementModifiers.java     — Registers custom placement modifier types
worldgen/placement/NearEndCityPlacementModifier.java   — Passes if within ~5 chunks of an End City
worldgen/placement/ExactEndCityPlacementModifier.java  — Passes at the exact End City footprint

generate_textures.py        — Generates all mod PNGs (run: python3 generate_textures.py)
claude_interactions.md      — Full design document (stats, abilities, crafting, mechanics)
```

---

## Resource Hierarchy

All paths are under `src/main/resources/`.

### Assets (`assets/shulkeritemod/`)

```
blockstates/<block>.json
    → model: "shulkeritemod:block/<block>"

models/block/<block>.json
    → parent: "minecraft:block/cube_all"
    → textures.all: "shulkeritemod:block/<block>"

models/item/<item>.json
    → parent: "minecraft:item/generated"  (for flat items)
    → textures.layer0: "shulkeritemod:item/<item>"

items/<item>.json                         ← NeoForge 1.21.4+ format — REQUIRED
    → { "model": { "type": "minecraft:model", "model": "shulkeritemod:item/<item>" } }

textures/block/<block>.png
textures/item/<item>.png

lang/en_us.json
    → "block.shulkeritemod.<block>": "Display Name"
    → "item.shulkeritemod.<item>": "Display Name"
    → "itemGroup.shulkeritemod": "Shulkerite"
```

For **block items** the `items/<block>.json` can point directly to the block model:
```json
{ "model": { "type": "minecraft:model", "model": "shulkeritemod:block/<block>" } }
```

### Data (`data/`)

```
shulkeritemod/loot_table/blocks/<block>.json     ← singular "loot_table" (1.21.4+)
shulkeritemod/worldgen/configured_feature/<name>.json
shulkeritemod/worldgen/placed_feature/<name>.json
shulkeritemod/neoforge/biome_modifier/<name>.json

minecraft/tags/block/mineable/pickaxe.json       ← add shulkerite_ore here
minecraft/tags/block/needs_diamond_tool.json     ← add shulkerite_ore here
```

---

## Known Issues and Current TODOs

### Fixed bugs (for reference)
- **Loot table silk touch condition** — In MC 1.21.2+, enchantment checks in `match_tool`
  must use `"predicates": { "minecraft:enchantments": [...] }` NOT bare `"enchantments": [...]`.
  Bare format is silently ignored (empty predicate = always true → ore always dropped the block).

### Outstanding TODOs
- [ ] Register `CRUSHED_SHULKERITE_CRYSTAL` item + JSON assets + lang entry
- [ ] Crystal Extractor block (2-block multiblock, custom right-click crank logic)
- [ ] Shulkerite Upgrade Template item + End City chest loot injection + crafting recipe
- [ ] Smithing table upgrade recipe: Raw + Template + Netherite → Shulkerite
- [ ] Full armor set with `minecraft:enchantable` and ability hooks
- [ ] Sword (Levitation IV on hit), tools (vein mine, tree fell, etc.)
- [ ] Shulkerite Bucket (extended range fluid placement)
- [ ] Shulk Splash Potion (AoE teleport to thrower)
- [ ] Two crafting recipes still TBD: Shulkerite Bucket, Shulk Splash Potion

---

## Design Choices

### Ore generation
Two placed features share one configured feature (`shulkeritemod:shulkerite_ore`):
- `shulkerite_ore_base` — count=1, `exact_end_city` modifier (guaranteed spawn at city)
- `shulkerite_ore` — count=2, rarity 1/2, `near_end_city` modifier (within ~5 chunks)

Vein size=5, targets `minecraft:end_stone`, Y range −5 to +8 (relative to End surface).

### Ore stats
- Strength 4.5 / blast resistance 1200 (harder than obsidian to explode)
- Requires diamond-tier tool, mineable by pickaxe
- Drops 3–7 XP, Raw Shulkerite × (1 + Fortune bonus), or block with Silk Touch

### Crystal Extractor
- 2-block structure (like a bed): main body + crank block placed adjacent
- Player right-clicks crank to start; stops when crosshair leaves crank block
- 100 ticks (5 s) to process one Raw Shulkerite → Crushed Shulkerite Crystal

### Gear stats (target)
| Slot | Armor | Toughness | KBR | Durability |
|---|---|---|---|---|
| Full set | 22 total | 5 | 1.0 | ~750–900 each |
| Sword | — | — | — | ~3000 |
| Tools | — | — | — | ~3000 |

Abilities: void damage immunity (any piece); Shulker Bullet levitation immunity (full set);
sword applies Levitation IV for 2 s on hit; all tools repel endermites while held.
Pickaxe vein-mines ores + stone types; Shovel vein-mines gravel; Axe fells connected logs;
Hoe clears connected leaves.

### Texture generation
All textures are hand-authored pixel grids in `generate_textures.py` using pure Python
(stdlib only — `struct`, `zlib`, `os`). Two output functions:
- `write_texture()` — RGB PNG (opaque, used for block textures)
- `write_texture_rgba()` — RGBA PNG (with transparency, used for item textures)

`crushed_shulkerite_crystal.png` uses the exact pixel layout of vanilla `raw_copper.png`
(decoded index grid hard-coded in the script) with palette remapped green→black, copper→purple.

### Finding vanilla MC textures
The Minecraft resource jar is at:
```
build/moddev/artifacts/neoforge-21.11.38-beta-client-extra-aka-minecraft-resources.jar
```
List contents:  `unzip -l <jar> | grep <name>`
Extract a file: `unzip -p <jar> assets/minecraft/textures/item/raw_copper.png > /tmp/out.png`

The jar contains all vanilla `assets/minecraft/textures/` (blocks, items, etc.) and
`data/minecraft/` (loot tables, recipes, advancements, tags).

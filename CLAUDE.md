# Shulkerite Mod — CLAUDE.md

Quick-start context for continuing work on this NeoForge Minecraft mod.

---

## Project Summary

A custom NeoForge mod adding **Shulkerite** — an End-dimension ore and material chain with unique abilities.

- **Mod ID:** `shulkeritemod`
- **Package:** `com.example.shulkeritemod`
- **MC version:** 1.21.11 (NeoForge 21.11.38-beta)
- **Java:** 21, ModDevGradle

---

## Implementation Status

- [x] Shulkerite Ore block + world gen (spawns under End Cities)
- [x] Raw Shulkerite item
- [x] Crushed Shulkerite Crystal item
- [x] Crystal Extractor block (2-block structure, crank mechanic, GUI, BER crank animation, sounds)
- [ ] Shulkerite Upgrade Template item + crafting recipe + End City chest loot
- [ ] Shulkerite gear — armor (helmet, chestplate, leggings, boots)
- [ ] Shulkerite gear — sword, pickaxe, axe, shovel, hoe
- [ ] Shulkerite Bucket
- [ ] Shulk Splash Potion
- [ ] Smithing table upgrade recipes (Netherite → Shulkerite, needs Template + Crystal)
- [ ] Remaining textures (Upgrade Template, all gear, bucket, potion)
- [ ] End City chest loot table injection

---

## Full Design Spec

### Shulkerite Ore

- Spawns in **The End** only, under End Cities
- **Guaranteed vein** within 3 blocks of the base of every End City
- **0–2 additional veins** (each 50% chance) within 1 chunk of the city
- Vein size: 5 blocks, targets `minecraft:end_stone`
- **Normal mining:** drops Raw Shulkerite (Fortune-affected); **Silk Touch:** ore block
- Drops 3–7 XP, requires diamond-tier pickaxe

### Items

- **Raw Shulkerite** — drops from ore, input for Crystal Extractor, ingredient in Upgrade Template recipe
- **Crushed Shulkerite Crystal** — output of Crystal Extractor; smithing ingredient
- **Shulkerite Upgrade Template** — End City chest loot (not yet); also craftable:
  ```
  D D D        D = Diamond ×7
  D S D        S = Raw Shulkerite ×1
  D E D        E = End Stone ×1
  ```

### Crystal Extractor (Block) — FULLY IMPLEMENTED

2-block structure: **main body** (right-click to open GUI) + **crank block** (right-click to crank), placed to the player's right automatically. Breaking either removes both and drops contents.

**Crank mechanic:** cranking continues while crosshair is on the crank block (server-side `player.pick()` check). Progress retained on stop. 100 ticks = 1 crystal.

**GUI:** Input slot (Raw Shulkerite), Output slot (Crushed Shulkerite Crystal), progress arrow.

**Animation:** BER (`CrystalExtractorBlockEntityRenderer`) renders the crank block with rotation via render-state pattern. Crank block has `RenderShape.INVISIBLE` so BER always owns its rendering.

**Sounds:** rolling-minecart sound every 20 ticks + wood-hit every 8 ticks (random pitch) while cranking; chime on crystal completion.

### Shulkerite Gear

All Netherite armor/tool types upgraded via Smithing Table (Netherite + Upgrade Template + Crystal).

| Stat | Netherite | Shulkerite |
|---|---|---|
| Armor (full set) | 20 | 22 |
| Armor Toughness | 4 | 5 |
| Sword attack damage | 8 | 10 |
| Tool durability | ~2031 | ~3000 |
| Armor durability | 481–592 | ~750–900 |

**Armor:** Void damage immunity (any piece); Levitation immunity from Shulker Bullets (full set)

**Sword:** Levitation IV for 2 s on hit

**All tools:** Endermite Repellent (no aggro while held)

**Pickaxe:** Vein Mine (ores + stone types); **Shovel:** Gravel Vein Mine; **Axe:** Tree Fell; **Hoe:** Leaf Clear

### Shulkerite Bucket
```
_ S _        S = Shulker Shell, B = Iron Bucket, C = Crushed Shulkerite Crystal
C B C
_ C _
```
Extended reach: places water/lava at up to 20 blocks (vanilla ≈ 5).

### Shulk Splash Potion

Brewed: Crushed Shulkerite Crystal + Splash Water Bottle. On impact: teleports all mobs/dropped items within AoE to thrower's feet.

---

## Tech Stack

| Layer | Detail |
|---|---|
| MC version | 1.21.11 |
| Mod loader | NeoForge 21.11.38-beta |
| Build | ModDevGradle, Gradle 9.2.1 |
| Mappings | Parchment 1.21.11 / 2025.12.20 |
| Java | 21 |
| Data pack format | 1.21.4+ (singular `loot_table`, `items/` for item defs) |

**Registration pattern:** `DeferredRegister` for blocks, items, creative tabs, block entity types, menu types, sound events, and placement modifiers. All wired in `ShulkeriteMod` constructor.

---

## Key Files

```
ShulkeriteMod.java                    — @Mod entry point; wires all DeferredRegisters
ModBlocks.java                        — Block registrations
ModItems.java                         — Item registrations + creative tab
ModBlockEntityTypes.java              — BlockEntityType registrations
ModMenuTypes.java                     — MenuType registrations
ModSounds.java                        — SoundEvent registrations (SOUND_EVENTS DeferredRegister)
ShulkeriteModClient.java              — Client: screen + BER registration

block/ShulkeriteOreBlock.java               — Extends DropExperienceBlock (3–7 XP)
block/CrystalExtractorBlock.java            — BaseEntityBlock; places crank in setPlacedBy
block/CrystalExtractorCrankBlock.java       — Plain Block; RenderShape.INVISIBLE; useWithoutItem starts cranking
block/entity/CrystalExtractorBlockEntity.java — 2-slot container, 100-tick processing, sound, client sync
menu/CrystalExtractorMenu.java              — AbstractContainerMenu (2 block slots + 36 player)
client/screen/CrystalExtractorScreen.java   — GUI: background + progress arrow
client/CrystalExtractorRenderState.java     — Render state (crank block, light, offset, axis, angle)
client/CrystalExtractorBlockEntityRenderer.java — BER: renders rotating crank block via submitBlock

worldgen/ModPlacementModifiers.java
worldgen/placement/ExactEndCityPlacementModifier.java  — places ore at End City base ±3 Y
worldgen/placement/NearEndCityPlacementModifier.java   — passes if End City within 1 chunk

generate_textures.py   — stdlib-only PNG generator; run to rebuild all textures
assets/shulkeritemod/sounds.json  — maps sound event IDs to vanilla sound refs
```

---

## Resource Hierarchy

All paths under `src/main/resources/`.

### Assets (`assets/shulkeritemod/`)

```
blockstates/<block>.json        → model variants per facing
models/block/<block>.json       → block geometry + texture refs
models/item/<item>.json         → item geometry
items/<item>.json               → 1.21.4+ item model dispatch (REQUIRED for all items)
textures/block/<block>.png
textures/item/<item>.png
textures/gui/crystal_extractor.png  → 256×182: panel (176×166) + arrow strip (16px below)
sounds.json                     → sound event → vanilla sound mappings
lang/en_us.json
```

**`items/<item>.json` format:**
```json
{ "model": { "type": "minecraft:model", "model": "shulkeritemod:item/<item>" } }
```

### Data (`data/`)

```
shulkeritemod/loot_table/blocks/<block>.json     ← singular "loot_table" (1.21.4+)
shulkeritemod/worldgen/configured_feature/shulkerite_ore.json
shulkeritemod/worldgen/placed_feature/shulkerite_ore_base.json
shulkeritemod/worldgen/placed_feature/shulkerite_ore.json
shulkeritemod/neoforge/biome_modifier/add_shulkerite_ore.json
data/minecraft/tags/block/mineable/pickaxe.json
data/minecraft/tags/block/needs_diamond_tool.json
```

---

## NeoForge 1.21.11 API Notes

- **`ResourceLocation` → `Identifier`** — `net.minecraft.resources.Identifier`; use `Identifier.fromNamespaceAndPath(ns, path)`.
- **`DirectionProperty` removed** — use `EnumProperty<Direction>`; `BlockStateProperties.HORIZONTAL_FACING` returns `EnumProperty<Direction>`.
- **`level.isClientSide`** is private — use `level.isClientSide()` (method call).
- **`playerWillDestroy`** returns `BlockState` (not `void`); must `return super.playerWillDestroy(...)`.
- **`createMenu` override** is 2-arg `(int id, Inventory playerInv)` — no `Player` parameter.
- **Block registration:** `BLOCKS.registerBlock(name, props -> new MyBlock(props), BlockBehaviour.Properties.of()...)`.
- **Item registration:** `ITEMS.registerItem(name, props -> ...)` or `ITEMS.registerSimpleItem(name, Item.Properties::new)` (Supplier, not instance).
- **BlockEntityType:** `new BlockEntityType<>(MyBlockEntity::new, ModBlocks.MY_BLOCK.get())` — Builder removed.
- **MenuType:** `new MenuType<>(MyMenu::new, FeatureFlags.DEFAULT_FLAGS)`.
- **Screen registration:** `RegisterMenuScreensEvent` on mod bus (`@EventBusSubscriber(Dist.CLIENT)`).
- **BER registration:** `EntityRenderersEvent.RegisterRenderers` → `event.registerBlockEntityRenderer(type, ctor)`.
- **BER render-state pattern:** implement `createRenderState()`, `extractRenderState(BE, RS, partialTick, ...)`, `submit(RS, PoseStack, SubmitNodeCollector, CameraRenderState)`. Use `nodeCollector.submitBlock(poseStack, blockState, lightCoords, overlay, -1)` to render a block model.
- **`@OnlyIn` annotation** — do NOT use; NeoForge 1.21.11 no longer strips members at runtime, triggers a warning. Client classes in client-only packages don't need it.
- **Block entity serialization:** `loadAdditional(ValueInput)` / `saveAdditional(ValueOutput)` at `net.minecraft.world.level.storage` (vanilla, not NeoForge). `ContainerHelper.saveAllItems/loadAllItems` still works.
- **GuiGraphics.blit:** requires `RenderPipelines.GUI_TEXTURED` as first arg + explicit texture dimensions at end: `blit(pipeline, texture, x, y, u, v, w, h, texW, texH)`.
- **Sound registration:** `DeferredRegister<SoundEvent>` with `SoundEvent.createVariableRangeEvent(id)`. Define mappings in `assets/<modid>/sounds.json` using `"type": "event"` for vanilla sound refs.
- **Player block reach:** `player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE)`.
- **`playerWillDestroy` vs `onRemove`:** use `playerWillDestroy` for inventory drops + multi-block cleanup; `onRemove` for redstone side-effects only.
- **Loot table silk touch condition:** use `"predicates": { "minecraft:enchantments": [...] }` (bare `"enchantments"` is silently ignored since 1.21.2).
- **Ore Y placement in The End:** derive from `start.getBoundingBox().minY() - (2–5)` — absolute Y values land in the void.

---

## Finding Vanilla MC Textures

```
build/moddev/artifacts/neoforge-21.11.38-beta-client-extra-aka-minecraft-resources.jar
```
List: `unzip -l <jar> | grep <name>`
Extract: `unzip -p <jar> assets/minecraft/textures/item/raw_copper.png > /tmp/out.png`

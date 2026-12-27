# Project plan

## Goal

Bright blocks hurt some players' eyes, mainly on Hypixel SkyBlock in the Crystal Hollows. The mod
darkens any chosen block, with a brightness slider per block, live and without a resource pack.

It is visual only. It gives no gameplay advantage. Version 1 covers placed blocks only: no
inventory icons, lava, water, chests or banners. Signs and beds work, because Minecraft 26.2 draws
them as normal block models.

## Decisions (settled, don't reopen)

| Date | Decision | Why |
|---|---|---|
| 2026-12-27 | Wrap baked block models in Fabric's last wrapping phase and multiply quad colours | Vanilla tint only reaches faces with a tint index. Sodium and Fabric's own renderer both call `emitQuads`, and Catharsis swaps models at an earlier stage |
| 2026-12-27 | No Sodium mixin | The Fabric route covers Sodium; a mixin would break on Sodium updates |
| 2026-12-27 | Settings screen from Minecraft's own widgets | No extra library to install |
| 2026-12-27 | Only placed blocks are darkened, never blocks in the inventory or hand | Item icons should keep their normal colours |
| 2026-12-27 | Presets are groups that stay together, with their own slider. Darkness comes from the block's own value, else its preset, else the global slider | A whole area can be set at once, and single blocks still adjusted |
| 2026-12-27 | SkyBlock area presets are built before free block adding | The mod is mainly for Hypixel SkyBlock |
| 2026-12-27 | Defaults: gold block 60%, global 45% | Matches the fixed levels of the resource pack it replaces |

## Stages

Each stage ends in a working, tested state before the next one starts.

- [x] Stage 1: proof. Gold block fixed at 60% darker, with and without Sodium, checked in the game
- [x] Stage 2: config file, darkness rules (block, preset, global) and ID validation, with unit tests
- [x] Stage 3a, first priority: settings screen with the Hypixel SkyBlock area presets, a slider per
  preset, and a switch and slider for each block inside. Plus master on/off key and client command
- [x] Stage 3b, second: adding any block by ID or by looking at it, the general presets, optional
  Mod Menu button
- [ ] Stage 4: in-game checklist passed, first release

## Presets

The SkyBlock area presets are the main feature. Adding any single block by ID comes second, but
stays part of version 1. A preset adds a ready list of blocks as a group:

- The group has one slider for all its blocks and an on/off switch. Presets are always listed.
- Each block inside can get its own value or be switched off.
- Hypixel SkyBlock areas: Mines of Divan, Crystal Hollows, The End, Crimson Isle, Dwarven Mines,
  Glacite.
- General: bricks and stone, light sources, stained glass, wool/concrete/terracotta.
- The area lists hold the blocks that can be mined there, from SkyHanni's `OreBlock.kt`. Open: the
  decorative blocks of each area. They have to be checked in the game, not guessed.
- If a block is in several active presets, the darkest wins. A block under "My blocks" always wins.

## Ideas

Unsorted wishes from the owner. Don't build these without asking.

- Lava and water: fluids don't use block models; they need Fabric's fluid rendering API.
- Chests, banners and the text on signs: drawn by their own renderers, so each needs its own hook.


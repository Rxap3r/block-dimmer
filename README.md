# Block Dimmer

A client-side Fabric mod for Minecraft Java 26.2 that darkens blocks you choose, for people whose
eyes hurt from bright blocks.

- **Presets for Hypixel SkyBlock areas** (Mines of Divan, Crystal Hollows, The End, Crimson Isle,
  Dwarven Mines, Glacite), with one slider per area and a slider and switch for each block inside.
  They cover the blocks you can mine there, not yet the decoration.
- **Any other block**, added by ID or by looking at it.
- Darkness from 0 to 90%. Changes show at once, without reloading resource packs.
- Only placed blocks change. Items in your inventory and hand keep their normal colours.
- Works with and without [Sodium](https://modrinth.com/mod/sodium).
- Visual only: it sends nothing to the server and gives no gameplay advantage.

Water, lava, chests and banners can't be darkened yet. Light sources look darker, but still light up
their surroundings.

## Use

| | |
|---|---|
| <kbd>K</kbd> or `/blockdimmer` | Open the settings (also in Mod Menu) |
| <kbd>J</kbd> or `/blockdimmer toggle` | Turn all darkening on or off |
| <kbd>H</kbd> or `/blockdimmer add <id>` | Add the block you look at, or a block by ID |

You can change the keys in Minecraft's controls. A block uses its own value if it has one, otherwise
its preset's, otherwise the global one. Blocks under "My blocks" win over presets. If two active
presets share a block, the darker one counts.

The settings are saved in `config/block-dimmer.json`. If that file is damaged, the mod starts with
its defaults and keeps the damaged file as `block-dimmer.json.broken`.

## Install

Needs Minecraft 26.2, Fabric Loader and Fabric API. Put the jar into the `mods` folder.

## Build

Needs Java 25. The jar lands in `build/libs/`.

```bash
./gradlew build
```

## Credits

The block lists of the SkyBlock areas are based on the ore data of
[SkyHanni](https://github.com/hannibal002/SkyHanni).

# Block Dimmer

A client-side Fabric mod for Minecraft Java 26.2 that darkens blocks you choose, for people whose
eyes hurt from bright blocks.

**Early proof version:** gold blocks are fixed at 60% darker. The settings screen, the per-block
sliders and the presets come next.

- Only placed blocks change. Items in your inventory and hand keep their normal colours.
- Works with and without [Sodium](https://modrinth.com/mod/sodium).
- Visual only: it sends nothing to the server and gives no gameplay advantage.

## Install

Needs Minecraft 26.2, Fabric Loader and Fabric API. Put the jar into the `mods` folder.

## Build

Needs Java 25. The jar lands in `build/libs/`.

```bash
./gradlew build
```

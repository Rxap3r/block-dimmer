# Architecture

Which file does what, for finding things quickly. Update it when files move.

| File or folder | Purpose |
|---|---|
| `gradle.properties` | The only place for the mod, Minecraft, Fabric, Sodium and Loom versions |
| `src/main/java/.../BlockDimmerClient.java` | Start of the mod: registers the model wrapper, loads the settings |
| `src/main/java/.../BlockDimmer.java` | Current settings; `commit()` shows and saves a change |
| `src/main/java/.../ChunkRefresh.java` | Redraws only the parts of the world that contain a changed block |
| `src/main/java/.../Controls.java` | Keys and the `/blockdimmer` command |
| `src/main/java/.../BlockLookup.java` | Finds blocks by ID and knows which can be darkened |
| `src/main/java/.../ModMenuEntry.java` | Settings button in Mod Menu |
| `src/main/java/.../config/` | Settings, JSON file, presets, ID check. No Minecraft classes, so easy to test |
| `src/main/java/.../screen/` | Settings screens |
| `src/main/java/.../DimmedBlockStateModel.java` | Wraps a block model and darkens its quads |
| `src/main/java/.../DarknessTable.java` | Which block is darkened by how much |
| `src/main/java/.../DimColor.java` | The colour calculation |
| `src/test/` | Unit tests |
| `src/gametest/` | Starts the real game, uses the screens and keys, and compares brightness |

## Cloud environment

The environment `block-dimmer` allows the Fabric, Mojang and Modrinth download sites. It has no
variables or keys. The build needs Java 25, which the container does not include.

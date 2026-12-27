# Architecture

Which file does what, for finding things quickly. Update it when files move.

| File or folder | Purpose |
|---|---|
| `gradle.properties` | The only place for the mod, Minecraft, Fabric, Sodium and Loom versions |
| `src/main/java/.../BlockDimmerClient.java` | Start of the mod: registers the model wrapper |
| `src/main/java/.../DimmedBlockStateModel.java` | Wraps a block model and darkens its quads |
| `src/main/java/.../DarknessTable.java` | Which block is darkened by how much |
| `src/main/java/.../DimColor.java` | The colour calculation |
| `src/test/` | Unit tests |
| `src/gametest/` | Starts the real game and compares the brightness of a gold block |

## Cloud environment

The environment `block-dimmer` allows the Fabric, Mojang and Modrinth download sites. It has no
variables or keys. The build needs Java 25, which the container does not include.

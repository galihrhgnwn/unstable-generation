# Unstable Generation (Fabric Port)

A port of **Unstable Generation** by Tsunddere, a fancy world-generation mod that replicates the iconic landscape progression of the Unstable SMP. This repository builds the mod for Minecraft **1.21.11 through 26.4** on the **Fabric** loader.

<img src="docs/images/amplified.webp" alt="The Amplified biome, 62,000 blocks away" width="100%" />

## Supported Minecraft versions

| Minecraft | Fabric API (tested) | Build |
| --- | --- | --- |
| 1.21.11 | 0.141.7+1.21.11 | `-Pminecraft_version=1.21.11` |
| 26.1 | 0.155.5+26.1.2 | `-Pminecraft_version=26.1` |
| 26.2 | 0.161.2+26.2 | `-Pminecraft_version=26.2` |
| 26.3 | 0.170.0+26.3 | `-Pminecraft_version=26.3` |
| 26.4 | 0.170.0+26.4.1 | `-Pminecraft_version=26.4` |

Need the next Minecraft version? Just add a row to the CI matrix in `.github/workflows/build.yml` and build with the matching Fabric API version.

> Releases are published for 1.21.11, 26.1, 26.2, 26.3, and 26.4.

## Version support pipeline

Each supported Minecraft version compiles against its own source tree selected in `build.gradle`; the CI matrix builds all of them on every push and attaches the JARs to the release.

```mermaid
flowchart LR
    subgraph Trees [Source trees]
        T1[src/main/java]
        T2[src/mojang/java]
        T3[src/mojang26/java]
        T4[src/mojang26_3/java]
        T5[src/mojang26_4/java]
    end
    subgraph MC [Minecraft versions]
        P1[1.21.11]
        P2[26.1]
        P3[26.2]
        P4[26.3]
        P5[26.4]
    end
    subgraph Out [Built JARs]
        O1[1.21.11 jar]
        O2[26.1 jar]
        O3[26.2 jar]
        O4[26.3 jar]
        O5[26.4 jar]
    end
    T1 --> P1 --> O1
    T2 --> P2 --> O2
    T3 --> P3 --> O3
    T4 --> P4 --> O4
    T5 --> P5 --> O5
    CI[GitHub Actions build matrix] --> O1
    CI --> O2
    CI --> O3
    CI --> O4
    CI --> O5
    O1 --> REL[Release assets]
    O2 --> REL
    O3 --> REL
    O4 --> REL
    O5 --> REL
```

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.16.6 or newer (0.20.1 recommended).
2. Drop the JAR for your Minecraft version into the `mods/` folder.
3. Requires [Fabric API](https://modrinth.com/mod/fabric-api) and Java 21+.
4. Start the game. Worlds generate with the Unstable terrain progression.

> If Farlands or custom terrain fail to generate, remove other world-generation mods to avoid layout conflicts.

## Features & Biomes

### The Overworld
| Biome | Screenshot |
| --- | --- |
| The Amplified (62,000 blocks away) | ![The Amplified](docs/images/amplified.webp) |
| The Great Sea (300,000 blocks away) | ![The Great Sea](docs/images/great-sea.webp) |
| The Mist (-100,000 blocks away) | ![The Mist](docs/images/mist.webp) |

### The Farlands
| Variant | Screenshot |
| --- | --- |
| Normal | ![Farlands](docs/images/farlands.webp) |
| Floating | ![Floating Farlands](docs/images/floating-farlands.webp) |
| Spikes | ![Farlands Spikes](docs/images/farlands-spikes.webp) |
| Repeating | ![Repeating Farlands](docs/images/repeating-farlands.webp) |
| Cherry | ![Farlands Cherry](docs/images/farlands-cherry.webp) |
| Grasshills | ![Farlands Grasshills](docs/images/farlands-grasshills.webp) |
| Sandhills | ![Farlands Sandhills](docs/images/farlands-sandhills.webp) |
| Sand | ![Farlands Sand](docs/images/farlands-sand.webp) |
| Grasschunks | ![Farlands Grasschunks](docs/images/farlands-grasschunks.webp) |
| Chunks | ![Farlands Chunks](docs/images/farlands-chunks.webp) |
| Decay | ![Farlands Decay](docs/images/farlands-decay.webp) |
| Grid | ![Farlands Grids](docs/images/farlands-grids.webp) |

### The Underworld
![Underworld](docs/images/underworld.webp)

### The Spokelands
| Variant | Screenshot |
| --- | --- |
| Normal | ![Flowerfield](docs/images/flowerfield.webp) |
| Flowerfield | ![Flowerfield](docs/images/flowerfield.webp) |
| Wartsfield | ![Wartsfield](docs/images/wartsfield.webp) |
| Waveylands | ![Waveylands](docs/images/warp-forest.webp) |
| Darkforest | ![Darkforest](docs/images/rainbow-forest.webp) |
| Fibers | ![Fibers](docs/images/fibers.webp) |
| Bridges | ![Bridges](docs/images/bridges.webp) |
| Rainbow | ![Rainbow Forest](docs/images/rainbow-forest.webp) |
| Ravenger | ![Ravenger](docs/images/ravenger.webp) |
| Warpforest | ![Warp Forest](docs/images/warp-forest.webp) |

## Commands

### World & Dimension Navigation
| Category | Commands |
| :--- | :--- |
| **Farlands Generation** | `/farlands normal` · `/farlands negative` · `/farlands spikes` · `/farlands cherry` · `/farlands grasshills` · `/farlands sandhills` · `/farlands sand` · `/farlands grasschunks` · `/farlands chunks` · `/farlands decay` · `/farlands grids` · `/farlands floating` · `/farlands repeating` |
| **Overworld Biomes** | `/amplified` · `/greatsea start` · `/greatsea end` · `/mist` |
| **The Underworld** | `/underworld` |
| **The Spokelands** | `/spokelands` · `/spokelands normal` · `/spokelands flowerfield` · `/spokelands wartsfield` · `/spokelands waveylands` · `/spokelands darkforest` · `/spokelands fibers` · `/spokelands bridges` · `/spokelands rainbow` · `/spokelands ravenger` · `/spokelands warpforest` |

### Server & Gameplay Utilities
- `/unstable utility enderchest_wipe`
- `/unstable utility mobs_spawn_farlands`
- `/unstable utility firework_farlands`
- `/unstable utility ancient_debris`
- `/unstable utility netherportal_farlands`
- `/unstable utility remove_villages`
- `/unstable utility remove_ominousvaults`

## Building from source

Requirements: JDK 21+ and an internet connection.

```bash
./gradlew build --no-daemon -Pminecraft_version=1.21.11 -Pfabric_api_version=0.141.7+1.21.11
```

The JAR is written to `build/libs/`. To build for another version, use the matching `minecraft_version` and `fabric_api_version` from the table above.

The GitHub Actions workflow builds every supported version on every push; the resulting JARs are uploaded as workflow artifacts.

## Credits

- **Tsunddere** — original author of Unstable Generation ([Modrinth](https://modrinth.com/mod/unstable-generation)).
- **[galihrhgnwn](https://github.com/galihrhgnwn)** — porting, multi-version build, and this repository.
- All screenshots belong to the original author.

This is a fan project, unaffiliated with Unstable Events, the Unstable SMP, or Mojang.

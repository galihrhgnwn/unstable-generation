# Changelog

All notable changes to this project are documented here. Format based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0.7] - 2026-12-20

Initial release of the port of **Unstable Generation** to modern Minecraft
(Fabric). Original mod and developer credit go to **Tsunddere**
(Modrinth: `unstable-generation`).

### Added

- Full source port of the original 1.0.7 feature set:
  - Great Sea
  - Spokelands
  - Cherry Farlands
  - Amplified terrain
  - Terraced terrain
  - Warp and Rainbow forests
  - Slanted/bucket-surface density functions
  - All associated commands (see README)
- Build matrix for Minecraft 1.21.11, 26.1, and 26.2 (Fabric).
- CI on GitHub Actions building each version in the matrix.
- Per-version releases with compiled JAR + sources JAR.

### Notes

- 1.21.11 uses the Yarn-mapped source tree; 26.x use generated Mojang-mapped
  trees selected per version in `build.gradle`.
- 26.3 and 26.4 are not yet shipped: Minecraft 26.3 rewrote the density
  function API (sampler/interval model), and the custom density functions are
  being ported to it.

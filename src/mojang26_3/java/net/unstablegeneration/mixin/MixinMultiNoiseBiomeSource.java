/*
 * Mixin for MultiNoiseBiomeSource on Minecraft 26.3.
 * 26.3 removed the getNoiseBiome(int, int, int, Climate.Sampler) overload;
 * biome lookup now flows through BiomeResolver instances created by
 * createResolver / createResolverForChunk. This mixin wraps those resolvers
 * so the Unstable terrain overrides still apply.
 */
package net.unstablegeneration.mixin;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MultiNoiseBiomeSource.class)
public class MixinMultiNoiseBiomeSource {
    private Holder<Biome> unstableGen$oceanBiomeId = null;
    private Holder<Biome> unstableGen$beachBiomeId = null;
    private Holder<Biome> unstableGen$plainsBiomeId = null;
    private Holder<Biome> unstableGen$badlandsBiomeId = null;
    private boolean unstableGen$biomesInited = false;
    private boolean unstableGen$isNether = false;

    @Inject(method = "createResolver(Lnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/world/level/biome/BiomeResolver;", at = @At("RETURN"), cancellable = true)
    private void unstableGen$wrapBiomeResolver(Climate.Sampler noise, CallbackInfoReturnable<BiomeResolver> cir) {
        BiomeResolver original = cir.getReturnValue();
        cir.setReturnValue((x, y, z) -> {
            Holder<Biome> resolved = original.getNoiseBiome(x, y, z);
            Holder<Biome> override = this.unstableGen$resolveOverride(x, y, z);
            return override != null ? override : resolved;
        });
    }

    @Inject(method = "createResolverForChunk(Lnet/minecraft/world/level/biome/Climate$Sampler;IIIIII)Lnet/minecraft/world/level/biome/BiomeResolver;", at = @At("RETURN"), cancellable = true)
    private void unstableGen$wrapBiomeResolverForChunk(Climate.Sampler noise, int minX, int minZ, int minY, int maxX, int maxZ, int maxY, CallbackInfoReturnable<BiomeResolver> cir) {
        BiomeResolver original = cir.getReturnValue();
        cir.setReturnValue((x, y, z) -> {
            Holder<Biome> resolved = original.getNoiseBiome(x, y, z);
            Holder<Biome> override = this.unstableGen$resolveOverride(x, y, z);
            return override != null ? override : resolved;
        });
    }

    private Holder<Biome> unstableGen$resolveOverride(int x, int y, int z) {
        int realX = x << 2;
        int realZ = z << 2;

        if (!this.unstableGen$biomesInited) {
            MultiNoiseBiomeSource source = (MultiNoiseBiomeSource) (Object) this;
            for (Holder<?> entry : source.possibleBiomes()) {
                if (!entry.unwrapKey().isPresent()) {
                    continue;
                }
                String path = entry.unwrapKey().get().identifier().getPath();
                if (path.equals("deep_lukewarm_ocean")) {
                    this.unstableGen$oceanBiomeId = (Holder<Biome>) entry;
                } else if (path.equals("desert")) {
                    this.unstableGen$beachBiomeId = (Holder<Biome>) entry;
                } else if (path.equals("nether_wastes")) {
                    this.unstableGen$isNether = true;
                } else if (path.equals("plains")) {
                    this.unstableGen$plainsBiomeId = (Holder<Biome>) entry;
                } else if (path.equals("badlands")) {
                    this.unstableGen$badlandsBiomeId = (Holder<Biome>) entry;
                }
            }
            if (this.unstableGen$oceanBiomeId != null && this.unstableGen$beachBiomeId != null) {
                this.unstableGen$biomesInited = true;
            }
        }

        if (this.unstableGen$isNether && y <= -25) {
            if (UnstableGenerationMod.UNDERWORLD_BIOME != null) {
                double oakNoise = GreatSeaTerrain.noise2D((double) realX / 300.0, (double) realZ / 300.0, 9999L);
                if (oakNoise > 0.65 && UnstableGenerationMod.UNDERWORLD_OAK_BIOME != null) {
                    return UnstableGenerationMod.UNDERWORLD_OAK_BIOME;
                }
                return UnstableGenerationMod.UNDERWORLD_BIOME;
            }
            return null;
        }

        if (realZ <= -17550000) {
            return UnstableGenerationMod.SNOWY_BIOME;
        }

        if (realZ >= 12550000 && realZ < 12600000) {
            if (this.unstableGen$plainsBiomeId != null) {
                return this.unstableGen$plainsBiomeId;
            }
            return UnstableGenerationMod.PLAINS_BIOME;
        }

        if (realZ >= 12600000 && realZ < 12620000) {
            if (this.unstableGen$badlandsBiomeId != null) {
                return this.unstableGen$badlandsBiomeId;
            }
            return null;
        }

        if (realZ >= 12620000 && realZ < 12670000 && UnstableGenerationMod.WARPED_FOREST_BIOME != null) {
            return UnstableGenerationMod.WARPED_FOREST_BIOME;
        }

        if (realX >= 12650000 && realX < 12802100) {
            if (realX >= 12801940) {
                return this.unstableGen$oceanBiomeId;
            }
            List<Holder<Biome>> pool = UnstableGenerationMod.CHUNKLANDS_BIOMES;
            if (!pool.isEmpty()) {
                int cx = Math.floorDiv(realX, 16);
                if (realX >= 12800000) {
                    cx = 799999;
                }
                int cz = Math.floorDiv(realZ, 16);
                long h = (long) cx * 2654435761L ^ (long) cz * 2246822519L;
                h ^= h >>> 17;
                h *= -4658895280553007687L;
                h ^= h >>> 31;
                h *= -7723592293110705685L;
                h ^= h >>> 33;
                int idx = (int) (Math.abs(h) % (long) pool.size());
                return pool.get(idx);
            }
            return null;
        }

        if (realX >= 12600000 && realX < 12650000) {
            return UnstableGenerationMod.CHERRY_BIOME;
        }

        if (realX >= 12575000 && realX < 12580000) {
            return UnstableGenerationMod.SNOWY_BIOME;
        }

        if (realX >= 12580000 && realX < 12600000) {
            boolean inValley = Math.abs(realZ) < 64;
            int realY = y << 2;
            if (inValley || realY < 250) {
                return UnstableGenerationMod.PLAINS_BIOME;
            }
            int cz = Math.floorDiv(realZ, 16);
            long hz = (long) cz * 2654435761L;
            hz ^= hz >>> 17;
            hz *= -4658895280553007687L;
            hz ^= hz >>> 31;
            hz *= -7723592293110705685L;
            hz ^= hz >>> 33;
            int slot = (int) (Math.abs(hz) % 5L);
            switch (slot) {
                case 0:
                    return this.unstableGen$byName("birch_forest");
                case 1:
                    return UnstableGenerationMod.CHERRY_BIOME;
                case 2:
                    return this.unstableGen$byName("dark_forest");
                case 3:
                    return UnstableGenerationMod.PLAINS_BIOME;
                default:
                    return UnstableGenerationMod.SNOWY_BIOME;
            }
        }

        if (realX >= 12570000 && realX < 12573000) {
            int bx = Math.floorDiv(realX, 48);
            int bz = Math.floorDiv(realZ, 48);
            long worldSeed = UnstableGenerationMod.CACHED_SERVER != null ? UnstableGenerationMod.CACHED_SERVER.overworld().getSeed() : 0L;
            long h = (long) bx * 3121L ^ (long) bz * 1111L ^ worldSeed;
            int slot = (int) (Math.abs(h) % 8L);
            String target = switch (slot) {
                case 0 -> "birch_forest";
                case 1 -> "forest";
                case 2 -> "taiga";
                case 3 -> "cherry_grove";
                case 4 -> "dark_forest";
                case 5 -> "meadow";
                case 6 -> "grove";
                default -> "plains";
            };
            Holder<Biome> found = this.unstableGen$byName(target);
            if (found != null) {
                return found;
            }
            return UnstableGenerationMod.PLAINS_BIOME;
        }

        if (realX >= 12550821 && realX < 12600000) {
            return UnstableGenerationMod.PLAINS_BIOME;
        }

        if (realX >= 12802100 || realZ >= 17550821) {
            return UnstableGenerationMod.PLAINS_BIOME;
        }

        if (realX >= -605000 && realX <= -595000) {
            return UnstableGenerationMod.SNOWY_BIOME;
        }

        if (realZ >= -200000 && realZ <= -100000) {
            return UnstableGenerationMod.SNOWY_BIOME;
        }

        boolean inOcean = (double) realX < -250821.0 && (double) realX > -1000000.0
                && (double) realZ > -350000.0 && (double) realZ < 350000.0;
        if (inOcean) {
            return this.unstableGen$oceanBiomeId;
        }

        boolean inZDonutRange = (double) realZ >= -350821.0 && (double) realZ <= 350821.0;
        boolean inXDonutRange = (double) realX >= -1000821.0 && (double) realX <= -250000.0;
        boolean isXBeach = inXDonutRange && inZDonutRange
                && ((double) realX >= -250821.0 || (double) realX <= -1000000.0);
        boolean isZBeach = inXDonutRange && inZDonutRange
                && ((double) realZ <= -350000.0 || (double) realZ >= 350000.0);
        if (isXBeach || isZBeach) {
            if (this.unstableGen$beachBiomeId != null) {
                return this.unstableGen$beachBiomeId;
            }
            return UnstableGenerationMod.DESERT_BIOME;
        }

        return null;
    }

    private Holder<Biome> unstableGen$byName(String target) {
        MultiNoiseBiomeSource src = (MultiNoiseBiomeSource) (Object) this;
        for (Holder<?> entry : src.possibleBiomes()) {
            if (!entry.unwrapKey().isPresent()) {
                continue;
            }
            if (entry.unwrapKey().get().identifier().getPath().equals(target)) {
                return (Holder<Biome>) entry;
            }
        }
        return null;
    }
}

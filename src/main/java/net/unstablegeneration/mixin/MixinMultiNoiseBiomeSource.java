/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.registry.RegistryKey
 *  net.minecraft.registry.entry.RegistryEntry
 *  net.minecraft.world.biome.Biome
 *  net.minecraft.world.biome.source.MultiNoiseBiomeSource
 *  net.minecraft.world.biome.source.util.MultiNoiseUtil$MultiNoiseSampler
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import java.util.List;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.MultiNoiseBiomeSource;
import net.minecraft.world.biome.source.util.MultiNoiseUtil;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MultiNoiseBiomeSource.class})
public class MixinMultiNoiseBiomeSource {
    private RegistryEntry<Biome> unstableGen$oceanBiomeId = null;
    private RegistryEntry<Biome> unstableGen$beachBiomeId = null;
    private RegistryEntry<Biome> unstableGen$plainsBiomeId = null;
    private RegistryEntry<Biome> unstableGen$badlandsBiomeId = null;
    private boolean unstableGen$biomesInited = false;
    private boolean unstableGen$isNether = false;

    private static boolean isOceanOrRiverPath(String path) {
        return path.equals("ocean") || path.equals("deep_ocean") || path.equals("cold_ocean") || path.equals("deep_cold_ocean") || path.equals("lukewarm_ocean") || path.equals("deep_lukewarm_ocean") || path.equals("warm_ocean") || path.equals("frozen_ocean") || path.equals("deep_frozen_ocean") || path.equals("river") || path.equals("frozen_river");
    }

    @Inject(method={"method_38109"}, at={@At(value="RETURN")}, cancellable=true)
    private void unstableGen$overrideBiome(int x, int y, int z, MultiNoiseUtil.MultiNoiseSampler noise, CallbackInfoReturnable<RegistryEntry<Biome>> cir) {
        boolean isZBeach;
        boolean inOcean;
        String path;
        MultiNoiseBiomeSource source;
        int realX = x << 2;
        int realZ = z << 2;
        if (realX < -285000 || !this.unstableGen$biomesInited) {
            // empty if block
        }
        if (!this.unstableGen$biomesInited) {
            source = (MultiNoiseBiomeSource)this;
            for (RegistryEntry b : source.method_28443()) {
                if (!b.method_40230().isPresent()) continue;
                path = ((RegistryKey)b.method_40230().get()).method_29177().method_12832();
                if (path.equals("deep_lukewarm_ocean")) {
                    this.unstableGen$oceanBiomeId = b;
                }
                if (path.equals("desert")) {
                    this.unstableGen$beachBiomeId = b;
                }
                if (path.equals("nether_wastes")) {
                    this.unstableGen$isNether = true;
                }
                if (path.equals("plains")) {
                    this.unstableGen$plainsBiomeId = b;
                }
                if (!path.equals("badlands")) continue;
                this.unstableGen$badlandsBiomeId = b;
            }
            if (this.unstableGen$oceanBiomeId != null && this.unstableGen$beachBiomeId != null) {
                this.unstableGen$biomesInited = true;
            }
        }
        if (this.unstableGen$isNether && y <= -25) {
            if (UnstableGenerationMod.UNDERWORLD_BIOME != null) {
                double oakNoise = GreatSeaTerrain.noise2D((double)realX / 300.0, (double)realZ / 300.0, 9999L);
                if (oakNoise > 0.65 && UnstableGenerationMod.UNDERWORLD_OAK_BIOME != null) {
                    cir.setReturnValue(UnstableGenerationMod.UNDERWORLD_OAK_BIOME);
                } else {
                    cir.setReturnValue(UnstableGenerationMod.UNDERWORLD_BIOME);
                }
            }
            return;
        }
        if (realZ <= -17550000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }
        if (realZ >= 12550000 && realZ < 12600000) {
            if (this.unstableGen$plainsBiomeId != null) {
                cir.setReturnValue(this.unstableGen$plainsBiomeId);
            } else if (UnstableGenerationMod.PLAINS_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
            }
            return;
        }
        if (realZ >= 12600000 && realZ < 12620000) {
            if (this.unstableGen$badlandsBiomeId == null) {
                source = (MultiNoiseBiomeSource)this;
                for (RegistryEntry b : source.method_28443()) {
                    if (!b.method_40230().isPresent() || !(path = ((RegistryKey)b.method_40230().get()).method_29177().method_12832()).equals("badlands")) continue;
                    this.unstableGen$badlandsBiomeId = b;
                }
            }
            if (this.unstableGen$badlandsBiomeId != null) {
                cir.setReturnValue(this.unstableGen$badlandsBiomeId);
                return;
            }
        }
        if (realZ >= 12620000 && realZ < 12670000 && UnstableGenerationMod.WARPED_FOREST_BIOME != null) {
            cir.setReturnValue(UnstableGenerationMod.WARPED_FOREST_BIOME);
            return;
        }
        if (realX >= 12650000 && realX < 12802100) {
            if (realX >= 12801940) {
                if (this.unstableGen$oceanBiomeId != null) {
                    cir.setReturnValue(this.unstableGen$oceanBiomeId);
                }
                return;
            }
            List<RegistryEntry<Biome>> pool = UnstableGenerationMod.CHUNKLANDS_BIOMES;
            if (!pool.isEmpty()) {
                int cx = Math.floorDiv(realX, 16);
                if (realX >= 12800000) {
                    cx = 799999;
                }
                int cz = Math.floorDiv(realZ, 16);
                long h = (long)cx * 2654435761L ^ (long)cz * 2246822519L;
                h ^= h >>> 17;
                h *= -4658895280553007687L;
                h ^= h >>> 31;
                h *= -7723592293110705685L;
                h ^= h >>> 33;
                int idx = (int)(Math.abs(h) % (long)pool.size());
                cir.setReturnValue(pool.get(idx));
            }
            return;
        }
        if (realX >= 12600000 && realX < 12650000) {
            if (UnstableGenerationMod.CHERRY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.CHERRY_BIOME);
            }
            return;
        }
        if (realX >= 12575000 && realX < 12580000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }
        if (realX >= 12580000 && realX < 12600000) {
            boolean inValley = Math.abs(realZ) < 64;
            int realY = y << 2;
            if (inValley || realY < 250) {
                if (UnstableGenerationMod.PLAINS_BIOME != null) {
                    cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
                }
            } else {
                int cz = Math.floorDiv(realZ, 16);
                long hz = (long)cz * 2654435761L;
                hz ^= hz >>> 17;
                hz *= -4658895280553007687L;
                hz ^= hz >>> 31;
                hz *= -7723592293110705685L;
                hz ^= hz >>> 33;
                int slot = (int)(Math.abs(hz) % 5L);
                RegistryEntry bm = null;
                block0 : switch (slot) {
                    case 0: 
                    case 2: {
                        String target = slot == 0 ? "birch_forest" : "dark_forest";
                        MultiNoiseBiomeSource src = (MultiNoiseBiomeSource)this;
                        for (RegistryEntry b : src.method_28443()) {
                            if (!b.method_40230().isPresent() || !((RegistryKey)b.method_40230().get()).method_29177().method_12832().equals(target)) continue;
                            bm = b;
                            break block0;
                        }
                        break;
                    }
                    case 1: {
                        bm = UnstableGenerationMod.CHERRY_BIOME;
                        break;
                    }
                    case 3: {
                        bm = UnstableGenerationMod.PLAINS_BIOME;
                        break;
                    }
                    default: {
                        bm = UnstableGenerationMod.SNOWY_BIOME;
                    }
                }
                if (bm != null) {
                    cir.setReturnValue(bm);
                }
            }
            return;
        }
        if (realX >= 12570000 && realX < 12573000) {
            int bx = Math.floorDiv(realX, 48);
            int bz = Math.floorDiv(realZ, 48);
            long worldSeed = UnstableGenerationMod.CACHED_SERVER != null ? UnstableGenerationMod.CACHED_SERVER.method_30002().method_8412() : 0L;
            long h = (long)bx * 3121L ^ (long)bz * 1111L ^ worldSeed;
            int slot = (int)(Math.abs(h) % 8L);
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
            MultiNoiseBiomeSource src = (MultiNoiseBiomeSource)this;
            for (RegistryEntry b : src.method_28443()) {
                if (!b.method_40230().isPresent() || !((RegistryKey)b.method_40230().get()).method_29177().method_12832().equals(target)) continue;
                cir.setReturnValue((Object)b);
                return;
            }
            if (UnstableGenerationMod.PLAINS_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
                return;
            }
        }
        if (realX >= 12550821 && realX < 12600000) {
            if (UnstableGenerationMod.PLAINS_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
            }
            return;
        }
        if (realX >= 12802100 || realZ >= 17550821) {
            if (UnstableGenerationMod.PLAINS_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.PLAINS_BIOME);
            }
            return;
        }
        if (realX >= -605000 && realX <= -595000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }
        if (realZ >= -200000 && realZ <= -100000) {
            if (UnstableGenerationMod.SNOWY_BIOME != null) {
                cir.setReturnValue(UnstableGenerationMod.SNOWY_BIOME);
            }
            return;
        }
        boolean bl = inOcean = (double)realX < -250821.0 && (double)realX > -1000000.0 && (double)realZ > -350000.0 && (double)realZ < 350000.0;
        if (inOcean) {
            RegistryEntry<Biome> o;
            if (this.unstableGen$oceanBiomeId == null) {
                MultiNoiseBiomeSource source2 = (MultiNoiseBiomeSource)this;
                for (RegistryEntry b : source2.method_28443()) {
                    String path2;
                    if (!b.method_40230().isPresent() || !(path2 = ((RegistryKey)b.method_40230().get()).method_29177().method_12832()).equals("deep_lukewarm_ocean")) continue;
                    this.unstableGen$oceanBiomeId = b;
                }
            }
            if ((o = this.unstableGen$oceanBiomeId) != null) {
                cir.setReturnValue(o);
            }
            return;
        }
        boolean inZDonutRange = (double)realZ >= -350821.0 && (double)realZ <= 350821.0;
        boolean inXDonutRange = (double)realX >= -1000821.0 && (double)realX <= -250000.0;
        boolean isXBeach = inXDonutRange && inZDonutRange && ((double)realX >= -250821.0 || (double)realX <= -1000000.0);
        boolean bl2 = isZBeach = inXDonutRange && inZDonutRange && ((double)realZ <= -350000.0 || (double)realZ >= 350000.0);
        if (isXBeach || isZBeach) {
            RegistryEntry<Biome> b;
            if (this.unstableGen$beachBiomeId == null) {
                MultiNoiseBiomeSource source3 = (MultiNoiseBiomeSource)this;
                for (RegistryEntry b2 : source3.method_28443()) {
                    String path3;
                    if (!b2.method_40230().isPresent() || !(path3 = ((RegistryKey)b2.method_40230().get()).method_29177().method_12832()).equals("desert")) continue;
                    this.unstableGen$beachBiomeId = b2;
                }
            }
            RegistryEntry<Biome> registryEntry = b = this.unstableGen$beachBiomeId != null ? this.unstableGen$beachBiomeId : UnstableGenerationMod.DESERT_BIOME;
            if (b != null) {
                cir.setReturnValue(b);
            }
            return;
        }
    }
}


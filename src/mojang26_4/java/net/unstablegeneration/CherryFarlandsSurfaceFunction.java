/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.MapCodec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.util.KeyDispatchDataCodec
 *  net.minecraft.world.level.levelgen.DensityFunction
 *  net.minecraft.world.level.levelgen.DensityFunction$ContextProvider
 *  net.minecraft.world.level.levelgen.DensityFunction$FunctionContext
 *  net.minecraft.world.level.levelgen.DensityFunction$Visitor
 */
package net.unstablegeneration;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public record CherryFarlandsSurfaceFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<CherryFarlandsSurfaceFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.CODEC.fieldOf("input").forGetter(CherryFarlandsSurfaceFunction::input)).apply(instance, CherryFarlandsSurfaceFunction::new));

    public DensitySampler compileSampler(DensityFunction.CompileContext context) {
        DensitySampler input = this.input.compileSampler(context);
        return new DensitySampler() {
            @Override
            public void sampleVolume(SamplerContext ctx, DensityBuffer outputBuffer, DensityVolume volume) {
                for (int z = 0; z < volume.sizeZ(); ++z) {
                    int blockZ = volume.blockZ(z);
                    for (int x = 0; x < volume.sizeX(); ++x) {
                        int blockX = volume.blockX(x);
                        for (int y = 0; y < volume.sizeY(); ++y) {
                            outputBuffer.set(volume.indexUnchecked(x, y, z), this.sampleValue(ctx, blockX, volume.blockY(y), blockZ));
                        }
                    }
                }
            }
            @Override
            public float sampleValue(SamplerContext ctx, int blockX, int blockY, int blockZ) {
                return (float)CherryFarlandsSurfaceFunction.this.computeValue(ctx, input, blockX, blockY, blockZ);
            }
        };
    }

    private double computeValue(SamplerContext context, DensitySampler input, int blockX, int blockY, int blockZ) {
        int x = blockX;
        int z = blockZ;
        if (x >= 12575000 && x < 12580000) {
            return this.getSpikesHeight(x, z);
        }
        if (x >= 12600000 && x < 12630000) {
            return this.getCherryHeight(x, z);
        }
        if (x >= 12630000 && x < 12640000) {
            return this.getGrasshillsHeight(x, z);
        }
        if (x >= 12640000 && x < 12642000) {
            return this.getSandhillsHeight(x, z);
        }
        if (x >= 12642000 && x < 12650000) {
            return input.sampleValue(context, blockX, blockY, blockZ);
        }
        if (x >= 12650000 && x < 12800000) {
            return this.getChunklandsHeight(x, z);
        }
        if (x >= 12800000 && x < 12802100) {
            return this.getDecayFarlandsBaseHeight(x, z);
        }
        if (x >= 12802100) {
            return -64.0;
        }
        return input.sampleValue(context, blockX, blockY, blockZ);
    }

    private static long chunkHash(int cx, int cz) {
        long h = (long)cx * 2654435761L ^ (long)cz * 2246822519L;
        h ^= h >>> 17;
        h *= -4658895280553007687L;
        h ^= h >>> 31;
        return (h *= -7723592293110705685L) ^ h >>> 33;
    }

    private static double getChunkPillarTop(int cx, int cz) {
        long h = CherryFarlandsSurfaceFunction.chunkHash(cx, cz);
        double t = (double)(h & Integer.MAX_VALUE) / 2.147483647E9;
        return 200.0 + t * 30.0;
    }

    private double getChunklandsHeight(int x, int z) {
        int cx = Math.floorDiv(x, 16);
        int cz = Math.floorDiv(z, 16);
        double pillarTop = CherryFarlandsSurfaceFunction.getChunkPillarTop(cx, cz);
        long h = CherryFarlandsSurfaceFunction.chunkHash(cx, cz);
        double rand1 = (double)(h & 0xFFFFL) / 65535.0;
        double rand2 = (double)(h >> 16 & 0xFFFFL) / 65535.0;
        double rand3 = (double)(h >> 32 & 0xFFFFL) / 65535.0;
        double rand4 = (double)(h >> 48 & 0xFFFFL) / 65535.0;
        double f1 = 0.04 + rand1 * 0.06;
        double a1 = 4.0 + rand2 * 15.0;
        double f2 = 0.15 + rand3 * 0.1;
        double a2 = 1.0 + rand4 * 5.0;
        double px1 = rand2 * 100.0;
        double pz1 = rand3 * 100.0;
        double px2 = rand4 * 100.0;
        double pz2 = rand1 * 100.0;
        double noise = a1 * Math.sin(((double)x + px1) * f1) * Math.cos(((double)z + pz1) * f1) + a2 * Math.sin(((double)x + px2) * f2) * Math.cos(((double)z + pz2) * f2);
        int archetype = (int)(rand1 * 5.0);
        switch (archetype) {
            case 0: {
                noise *= 0.3;
                break;
            }
            case 1: {
                noise *= 2.5;
                noise += 5.0;
                break;
            }
            case 2: {
                noise = -Math.abs(noise) * 2.0;
                break;
            }
            case 3: {
                noise *= 1.2;
                break;
            }
            case 4: {
                double f3 = 0.4 + rand1 * 0.2;
                double a3 = 3.0 + rand2 * 3.0;
                noise += a3 * Math.sin(((double)x + px1) * f3) * Math.cos(((double)z + pz1) * f3);
            }
        }
        return pillarTop + noise;
    }

    private double getCherryHeight(int x, int z) {
        double warp1X = Math.sin((double)z * 0.07) * 9.0 + Math.cos((double)z * 0.031) * 5.0;
        double warp1Z = Math.cos((double)x * 0.07) * 9.0 + Math.sin((double)x * 0.031) * 5.0;
        double warp2X = Math.sin(((double)z + warp1Z) * 0.19) * 4.5;
        double warp2Z = Math.cos(((double)x + warp1X) * 0.19) * 4.5;
        double dx = (double)x + warp1X + warp2X;
        double dz = (double)z + warp1Z + warp2Z;
        double platformSize = 5.0;
        double cellX = Math.floor(dx / platformSize) * platformSize;
        double cellZ = Math.floor(dz / platformSize) * platformSize;
        double nx = cellX * 0.018;
        double nz = cellZ * 0.018;
        double e = 1.0 * Math.sin(nx * 1.0) * Math.cos(nz * 1.0) + 0.6 * Math.sin(nx * 2.3 + 1.7) * Math.cos(nz * 2.3 + 1.7) + 0.35 * Math.sin(nx * 5.1 + 0.9) * Math.cos(nz * 5.1 + 0.9) + 0.2 * Math.sin(nx * 9.7 + 2.3) * Math.cos(nz * 9.7 + 2.3);
        double height = 82.0 + (e /= 2.15) * 45.0;
        double progress = Math.max(0.0, Math.min(1.0, (double)(x - 12600000) / 100000.0));
        height += progress * 130.0;
        int stepSize = 6;
        height = Math.floor(height / (double)stepSize) * (double)stepSize;
        return height;
    }

    private double getGrasshillsHeight(int x, int z) {
        double hills = Math.abs(Math.sin((double)x * 0.08) * Math.cos((double)z * 0.08)) * 80.0 + Math.abs(Math.sin((double)x * 0.15 + 2.0) * Math.cos((double)z * 0.15 + 1.0)) * 40.0;
        return 65.0 + hills;
    }

    private double getSandhillsHeight(int x, int z) {
        double hills = Math.abs(Math.sin((double)x * 0.06) * Math.cos((double)z * 0.06)) * 70.0 + Math.abs(Math.sin((double)x * 0.12 + 1.5) * Math.cos((double)z * 0.12 + 0.5)) * 30.0;
        return 65.0 + hills;
    }

    private double getSpikesHeight(int x, int z) {
        double floorNoise = Math.sin((double)x * 0.05) * Math.cos((double)z * 0.05) * 2.0;
        double floorHeight = 64.0 + floorNoise;
        double spikeNoiseX = Math.sin((double)x * 0.2);
        double spikeNoiseZ = Math.cos((double)z * 0.2);
        double spikeIntensity = Math.pow((spikeNoiseX * spikeNoiseZ + 1.0) / 2.0, 15.0);
        return floorHeight + spikeIntensity * 250.0;
    }

    private double getDecayFarlandsBaseHeight(int x, int z) {
        int chunkX = 799999;
        int chunkZ = Math.floorDiv(z, 16);
        int localZ = z - chunkZ * 16;
        int patternZ = Math.floorMod(chunkZ, 3);
        int repeatedX = 12799984 + (x & 0xF);
        double terrainNoise = 8.0 * Math.sin((double)repeatedX * 0.1) * Math.cos((double)z * 0.1) + 4.0 * Math.sin((double)repeatedX * 0.3) * Math.cos((double)z * 0.3);
        double baseHeight = CherryFarlandsSurfaceFunction.getChunkPillarTop(chunkX, chunkZ);
        if (patternZ == 0) {
            baseHeight += terrainNoise;
        } else if (patternZ == 1) {
            baseHeight += terrainNoise;
        } else if (patternZ == 2) {
            double slopeDrop = (double)(15 - localZ) * 2.5;
            baseHeight = baseHeight - slopeDrop + terrainNoise;
        }
        return baseHeight;
    }


    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction input = rule.rewrite(this.input);
        if (input == this.input) {
            return this;
        }
        return new CherryFarlandsSurfaceFunction(input);
    }


    public Interval range() {
        return this.input.range();
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    public MapCodec<CherryFarlandsSurfaceFunction> codec() {
        return CODEC;
    }
}


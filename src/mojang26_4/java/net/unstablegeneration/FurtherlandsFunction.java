/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.util.KeyDispatchDataCodec
 *  net.minecraft.world.level.levelgen.DensityFunction
 *  net.minecraft.world.level.levelgen.DensityFunction$FunctionContext
 *  net.minecraft.world.level.levelgen.DensityFunction$SimpleFunction
 */
package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public record FurtherlandsFunction() implements DensityFunction
{
    public static final MapCodec<FurtherlandsFunction> AXIS_VALUE_CODEC = MapCodec.unit(new FurtherlandsFunction());

    public DensitySampler compileSampler(DensityFunction.CompileContext context) {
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
                return (float)FurtherlandsFunction.this.computeValue(ctx, blockX, blockY, blockZ);
            }
        };
    }

    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return this;
    }

    private double computeValue(SamplerContext context, int blockX, int blockY, int blockZ) {
        int x = blockX;
        int y = blockY;
        int z = blockZ;
        if (z > -17550000) {
            return 0.0;
        }
        double floorDensity = (65.0 - (double)y) * 100000.0;
        double stepHash = Math.sin((double)x * 0.08) + Math.cos((double)z * 0.08) + Math.sin((double)(x + z) * 0.05);
        if (stepHash > 1.5) {
            floorDensity += 100000.0;
        } else if (stepHash > 0.5) {
            floorDensity += 50000.0;
        }
        if (y < 60) {
            return 100000.0;
        }
        int cellWidth = 22;
        int cellX = Math.floorDiv(x, cellWidth);
        int cellZ = Math.floorDiv(z, cellWidth);
        double maxNoise = -10.0;
        double globalWarp = Math.sin((double)x * 0.12) + Math.cos((double)z * 0.14) + Math.sin((double)(x + z) * 0.05);
        for (int cx = -1; cx <= 1; ++cx) {
            for (int cz = -1; cz <= 1; ++cz) {
                double steepness;
                int nX = cellX + cx;
                int nZ = cellZ + cz;
                long cellSeed = (long)nX * 341873128712L ^ (long)nZ * 132897987541L;
                cellSeed = cellSeed * cellSeed * 682348342L + cellSeed * 11L;
                long terrainSeed = cellSeed ^ 0x7D18EL;
                int targetX = nX * cellWidth + Math.abs((int)(cellSeed % (long)(cellWidth - 4))) + 2;
                int targetZ = nZ * cellWidth + Math.abs((int)((cellSeed >> 16) % (long)(cellWidth - 4))) + 2;
                double distance = Math.sqrt((x - targetX) * (x - targetX) + (z - targetZ) * (z - targetZ));
                double targetHash = Math.abs((double)(terrainSeed % 10000L) / 10000.0);
                double bulk = 3.5 + targetHash * 2.0;
                double noise = bulk - distance * (steepness = 0.35 + targetHash * 0.25) + globalWarp * 0.7;
                if (!(noise > maxNoise)) continue;
                maxNoise = noise;
            }
        }
        double threshold = 0.0 + (Math.max((double)y, 65.0) - 65.0) / 25.0;
        if (maxNoise > threshold) {
            return 100000.0;
        }
        if (floorDensity < 0.0) {
            return -100000.0;
        }
        return floorDensity;
    }

    public MapCodec<FurtherlandsFunction> codec() {
        return AXIS_VALUE_CODEC;
    }


    public Interval range() {
        return Interval.of(-10000.0F, 10000.0F);
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }
}


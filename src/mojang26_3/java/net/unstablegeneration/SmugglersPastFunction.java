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

public record SmugglersPastFunction() implements DensityFunction
{
    public static final MapCodec<SmugglersPastFunction> AXIS_VALUE_CODEC = MapCodec.unit(new SmugglersPastFunction());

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
                return (float)SmugglersPastFunction.this.computeValue(ctx, blockX, blockY, blockZ);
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
        return 0.0;
    }

    public MapCodec<SmugglersPastFunction> codec() {
        return AXIS_VALUE_CODEC;
    }


    public Interval range() {
        return Interval.of(0.0F, 1000.0F);
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.NO_AXES;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.MapCodec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.util.KeyDispatchDataCodec
 *  net.minecraft.world.level.levelgen.DensityFunction
 *  net.minecraft.world.level.levelgen.DensityFunction$FunctionContext
 *  net.minecraft.world.level.levelgen.DensityFunction$SimpleFunction
 */
package net.unstablegeneration;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

public record BeyondFarlandsCheck(int radius) implements DensityFunction
{
    public static final MapCodec<BeyondFarlandsCheck> AXIS_VALUE_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("radius").forGetter(BeyondFarlandsCheck::radius)).apply(instance, BeyondFarlandsCheck::new));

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
                return (float)BeyondFarlandsCheck.this.computeValue(ctx, blockX, blockY, blockZ);
            }
        };
    }

    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return this;
    }

    private double computeValue(SamplerContext context, int blockX, int blockY, int blockZ) {
        if (blockX >= this.radius || blockZ >= this.radius) {
            return -1.0;
        }
        return 0.0;
    }

    public MapCodec<BeyondFarlandsCheck> codec() {
        return AXIS_VALUE_CODEC;
    }


    public Interval range() {
        return Interval.of(-1.0F, 1.0F);
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }
}


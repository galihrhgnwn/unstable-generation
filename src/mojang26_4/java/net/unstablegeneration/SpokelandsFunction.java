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
import net.unstablegeneration.SpokelandsSurfaceFunction;

public record SpokelandsFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<SpokelandsFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.CODEC.fieldOf("input").forGetter(SpokelandsFunction::input)).apply(instance, SpokelandsFunction::new));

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
                return (float)SpokelandsFunction.this.computeValue(ctx, input, blockX, blockY, blockZ);
            }
        };
    }

    private double computeValue(SamplerContext context, DensitySampler input, int blockX, int blockY, int blockZ) {
        int x = blockX;
        int y = blockY;
        int z = blockZ;
        if (z >= 12552000 && z < 12555000) {
            return this.getFlowerfieldDensity(x, y, z);
        }
        if (z >= 12555000 && z < 12556000) {
            return input.sampleValue(context, blockX, blockY, blockZ);
        }
        if (z >= 12556000 && z < 12558000) {
            return this.getWartsfieldDensity(x, y, z);
        }
        if (z >= 12558000 && z < 12600000) {
            if (z < 12559000) {
                if (z < 12558200) {
                    double targetHeight = SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(x, z);
                    return (targetHeight - (double)y) * 2.0;
                }
                return SpokelandsSurfaceFunction.getWaveylandsDensity(x, y, z);
            }
            double largeHills = Math.sin((double)x * 0.015) * Math.sin((double)z * 0.015) * 8.0;
            double mediumHills = Math.sin((double)x * 0.04) * Math.cos((double)z * 0.04) * 4.0;
            double smallHills = Math.cos((double)x * 0.08) * Math.sin((double)z * 0.08) * 1.5;
            double targetHeight = 62.0 + largeHills + mediumHills + smallHills;
            return (targetHeight - (double)y) * 2.0;
        }
        return input.sampleValue(context, blockX, blockY, blockZ);
    }

    private double getFlowerfieldDensity(int x, int y, int z) {
        double targetHeight = SpokelandsSurfaceFunction.getFlowerfieldSurfaceHeight(x, z);
        return (targetHeight - (double)y) * 2.0;
    }

    private double getWartsfieldDensity(int x, int y, int z) {
        double targetHeight = SpokelandsSurfaceFunction.getWartsfieldSurfaceHeight(x, z);
        if (z >= 12557800) {
            double blend = (double)(z - 12557800) / 200.0;
            double waveHeight = SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(x, z);
            targetHeight = targetHeight * (1.0 - blend) + waveHeight * blend;
        }
        return (targetHeight - (double)y) * 2.0;
    }


    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction input = rule.rewrite(this.input);
        if (input == this.input) {
            return this;
        }
        return new SpokelandsFunction(input);
    }


    public Interval range() {
        return Interval.of(-2000.0F, this.input.range().max() + 2000.0F);
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    public MapCodec<SpokelandsFunction> codec() {
        return CODEC;
    }
}


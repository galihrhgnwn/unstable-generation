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

public record TerracedDensityFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<TerracedDensityFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.CODEC.fieldOf("input").forGetter(TerracedDensityFunction::input)).apply(instance, TerracedDensityFunction::new));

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
                return (float)TerracedDensityFunction.this.computeValue(ctx, input, blockX, blockY, blockZ);
            }
        };
    }

    private double computeValue(SamplerContext context, DensitySampler input, int blockX, int blockY, int blockZ) {
        double val = input.sampleValue(context, blockX, blockY, blockZ);
        double regionNoise = Math.sin((double)blockX / 600.0) * Math.cos((double)blockZ / 600.0);
        if (regionNoise > 0.3) {
            double stepSize = 0.08;
            double stepped = Math.floor(val / stepSize) * stepSize;
            double intensity = Math.min(1.0, (regionNoise - 0.3) * 2.5);
            return val * (1.0 - intensity) + stepped * intensity;
        }
        return val;
    }


    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction input = rule.rewrite(this.input);
        if (input == this.input) {
            return this;
        }
        return new TerracedDensityFunction(input);
    }


    public Interval range() {
        return this.input.range();
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    public MapCodec<TerracedDensityFunction> codec() {
        return CODEC;
    }
}


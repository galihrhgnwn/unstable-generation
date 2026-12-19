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

public record AmplifiedSwitchFunction(DensityFunction normal, DensityFunction amplified) implements DensityFunction
{
    public static final MapCodec<AmplifiedSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.CODEC.fieldOf("normal").forGetter(AmplifiedSwitchFunction::normal), DensityFunction.CODEC.fieldOf("amplified").forGetter(AmplifiedSwitchFunction::amplified)).apply(instance, AmplifiedSwitchFunction::new));

    public DensitySampler compileSampler(DensityFunction.CompileContext context) {
        DensitySampler normal = this.normal.compileSampler(context);
        DensitySampler amplified = this.amplified.compileSampler(context);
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
                return (float)AmplifiedSwitchFunction.this.computeValue(ctx, normal, amplified, blockX, blockY, blockZ);
            }
        };
    }

    private double computeValue(SamplerContext context, DensitySampler normal, DensitySampler amplified, int blockX, int blockY, int blockZ) {
        double x = blockX;
        if (x >= 62000.0 && x <= 1000000.0 && (!(x >= 700000.0) || !(x <= 720000.0))) {
            return amplified.sampleValue(context, blockX, blockY, blockZ);
        }
        return normal.sampleValue(context, blockX, blockY, blockZ);
    }


    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction normal = rule.rewrite(this.normal);
        DensityFunction amplified = rule.rewrite(this.amplified);
        if (normal == this.normal && amplified == this.amplified) {
            return this;
        }
        return new AmplifiedSwitchFunction(normal, amplified);
    }


    public Interval range() {
        return Interval.encapsulating(this.normal.range(), this.amplified.range());
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    public MapCodec<AmplifiedSwitchFunction> codec() {
        return CODEC;
    }
}


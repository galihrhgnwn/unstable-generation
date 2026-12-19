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
import net.unstablegeneration.GreatSeaTerrain;

public record GreatSeaSwitchFunction(DensityFunction normal) implements DensityFunction
{
    public static final MapCodec<GreatSeaSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.CODEC.fieldOf("normal").forGetter(GreatSeaSwitchFunction::normal)).apply(instance, GreatSeaSwitchFunction::new));

    public DensitySampler compileSampler(DensityFunction.CompileContext context) {
        DensitySampler input = this.normal.compileSampler(context);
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
                return (float)GreatSeaSwitchFunction.this.computeValue(ctx, input, blockX, blockY, blockZ);
            }
        };
    }

    private double computeValue(SamplerContext context, DensitySampler input, int blockX, int blockY, int blockZ) {
        boolean inOcean;
        double x = blockX;
        double y = blockY;
        double z = blockZ;
        double val = input.sampleValue(context, blockX, blockY, blockZ);
        if (!GreatSeaTerrain.inGreatSeaZone(x, z)) {
            return val;
        }
        boolean bl = inOcean = x < -250821.0 && x > -1000000.0 && z > -350000.0 && z < 350000.0;
        if (inOcean) {
            double floorNoise = GreatSeaTerrain.noise2D(x / 200.0, z / 150.0, 9001L) * 4.0 + GreatSeaTerrain.noise2D(x / 80.0, z / 60.0, 9002L) * 2.0;
            double floorY = 37.0 + floorNoise;
            return (floorY - y) * 0.1;
        }
        double targetHeight = GreatSeaTerrain.computeHeight(x, z);
        double beachDensity = (targetHeight - y) * 0.05;
        double blend = GreatSeaTerrain.inlandBlendFactor(x, z);
        return val * (1.0 - blend) + beachDensity * blend;
    }


    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        DensityFunction input = rule.rewrite(this.normal);
        if (input == this.normal) {
            return this;
        }
        return new GreatSeaSwitchFunction(input);
    }


    public Interval range() {
        return Interval.of(-1.0F, 1.0F);
    }

    public @DensityFunction.Axes int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    public MapCodec<GreatSeaSwitchFunction> codec() {
        return CODEC;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.MapCodec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.util.dynamic.CodecHolder
 *  net.minecraft.world.gen.densityfunction.DensityFunction
 *  net.minecraft.world.gen.densityfunction.DensityFunction$DensityFunctionVisitor
 *  net.minecraft.world.gen.densityfunction.DensityFunction$EachApplier
 *  net.minecraft.world.gen.densityfunction.DensityFunction$NoisePos
 */
package net.unstablegeneration;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;
import net.unstablegeneration.SpokelandsSurfaceFunction;

public record SpokelandsFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<SpokelandsFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(SpokelandsFunction::input)).apply(instance, SpokelandsFunction::new));
    public static final CodecHolder<SpokelandsFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    public double sample(DensityFunction.NoisePos pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();
        if (z >= 12552000 && z < 12555000) {
            return this.getFlowerfieldDensity(x, y, z);
        }
        if (z >= 12555000 && z < 12556000) {
            return this.input.sample(pos);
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
        return this.input.sample(pos);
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

    public void fill(double[] densities, DensityFunction.EachApplier applier) {
        applier.fill(densities, (DensityFunction)this);
    }

    public DensityFunction apply(DensityFunction.DensityFunctionVisitor visitor) {
        return visitor.apply((DensityFunction)new SpokelandsFunction(this.input.apply(visitor)));
    }

    public double minValue() {
        return -2000.0;
    }

    public double maxValue() {
        return this.input.maxValue() + 2000.0;
    }

    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}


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
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.unstablegeneration.SpokelandsSurfaceFunction;

public record SpokelandsFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<SpokelandsFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(SpokelandsFunction::input)).apply(instance, SpokelandsFunction::new));
    public static final KeyDispatchDataCodec<SpokelandsFunction> CODEC_HOLDER = KeyDispatchDataCodec.of(CODEC);

    public double compute(DensityFunction.FunctionContext pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();
        if (z >= 12552000 && z < 12555000) {
            return this.getFlowerfieldDensity(x, y, z);
        }
        if (z >= 12555000 && z < 12556000) {
            return this.input.compute(pos);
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
        return this.input.compute(pos);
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

    public void fillArray(double[] densities, DensityFunction.ContextProvider applier) {
        applier.fillAllDirectly(densities, (DensityFunction)this);
    }

    public DensityFunction mapAll(DensityFunction.Visitor visitor) {
        return visitor.apply((DensityFunction)new SpokelandsFunction(this.input.mapAll(visitor)));
    }

    public double minValue() {
        return -2000.0;
    }

    public double maxValue() {
        return this.input.maxValue() + 2000.0;
    }

    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC_HOLDER;
    }
}


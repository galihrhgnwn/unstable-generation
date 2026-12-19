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
    public static final MapCodec<SpokelandsFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.field_37059.fieldOf("input").forGetter(SpokelandsFunction::input)).apply((Applicative)instance, SpokelandsFunction::new));
    public static final CodecHolder<SpokelandsFunction> CODEC_HOLDER = CodecHolder.method_42116(CODEC);

    public double method_40464(DensityFunction.NoisePos pos) {
        int x = pos.comp_371();
        int y = pos.comp_372();
        int z = pos.comp_373();
        if (z >= 12552000 && z < 12555000) {
            return this.getFlowerfieldDensity(x, y, z);
        }
        if (z >= 12555000 && z < 12556000) {
            return this.input.method_40464(pos);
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
        return this.input.method_40464(pos);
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

    public void method_40470(double[] densities, DensityFunction.EachApplier applier) {
        applier.method_40478(densities, (DensityFunction)this);
    }

    public DensityFunction method_40469(DensityFunction.DensityFunctionVisitor visitor) {
        return visitor.apply((DensityFunction)new SpokelandsFunction(this.input.method_40469(visitor)));
    }

    public double comp_377() {
        return -2000.0;
    }

    public double comp_378() {
        return this.input.comp_378() + 2000.0;
    }

    public CodecHolder<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }
}


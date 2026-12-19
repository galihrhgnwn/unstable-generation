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

public record SpokelandsSurfaceFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<SpokelandsSurfaceFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.field_37059.fieldOf("input").forGetter(SpokelandsSurfaceFunction::input)).apply((Applicative)instance, SpokelandsSurfaceFunction::new));
    public static final CodecHolder<SpokelandsSurfaceFunction> CODEC_HOLDER = CodecHolder.method_42116(CODEC);

    public double method_40464(DensityFunction.NoisePos pos) {
        int x = pos.comp_371();
        int y = pos.comp_372();
        int z = pos.comp_373();
        if (z >= 12552000 && z < 12555000) {
            return this.getFlowerfieldSurface(x, z);
        }
        if (z >= 12555000 && z < 12556000) {
            return this.input.method_40464(pos);
        }
        if (z >= 12556000 && z < 12558000) {
            if (z >= 12557800) {
                double blend = (double)(z - 12557800) / 200.0;
                double wartsHeight = SpokelandsSurfaceFunction.getWartsfieldSurfaceHeight(x, z);
                double waveHeight = SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(x, z);
                return wartsHeight * (1.0 - blend) + waveHeight * blend;
            }
            return SpokelandsSurfaceFunction.getWartsfieldSurfaceHeight(x, z);
        }
        if (z >= 12558000 && z < 12600000) {
            if (z < 12558200) {
                return SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(x, z);
            }
            return 62.0;
        }
        return this.input.method_40464(pos);
    }

    public static double getFlowerfieldBaseHeight(int x, int z) {
        double bulkyHills1 = Math.sin((double)x * 0.01) * Math.sin((double)z * 0.01) * 16.0;
        double bulkyHills2 = Math.cos((double)x * 0.02) * Math.cos((double)z * 0.02) * 8.0;
        double mediumHills = Math.sin((double)x * 0.035 + 1.0) * Math.cos((double)z * 0.035 + 2.0) * 5.0;
        double smallHills = Math.cos((double)x * 0.07) * Math.sin((double)z * 0.07) * 2.0;
        double ridges = Math.sin((double)x * 0.1) * Math.cos((double)z * 0.1) * 0.5;
        double baseHeight = 75.0 + bulkyHills1 + bulkyHills2 + mediumHills + smallHills + ridges;
        double blendZ = (double)(z - 12552000) / 200.0;
        if (blendZ < 1.0) {
            blendZ = Math.max(0.0, blendZ);
            baseHeight = 65.0 * (1.0 - blendZ) + baseHeight * blendZ;
        }
        return baseHeight;
    }

    public static double getFlowerfieldSurfaceHeight(int x, int z) {
        double baseHeight = SpokelandsSurfaceFunction.getFlowerfieldBaseHeight(x, z);
        double mountainHeight = 0.0;
        double absX = Math.abs(x);
        if (absX > 150.0) {
            double dist = absX - 220.0;
            double mountainNoise = Math.sin((double)x * 0.03) * Math.cos((double)z * 0.03) * 25.0 + Math.cos((double)x * 0.07) * Math.sin((double)z * 0.07) * 10.0;
            double shape = Math.exp(-Math.pow(dist / 35.0, 2.0));
            mountainHeight = shape * 110.0 + mountainNoise * shape;
            mountainHeight = Math.max(0.0, mountainHeight);
        }
        return baseHeight + mountainHeight;
    }

    private double getFlowerfieldSurface(int x, int z) {
        return SpokelandsSurfaceFunction.getFlowerfieldSurfaceHeight(x, z);
    }

    public static double getWartsfieldSurfaceHeight(int x, int z) {
        double largeHills = Math.sin((double)x * 0.01) * Math.sin((double)z * 0.01) * 20.0;
        double mediumHills = Math.sin((double)x * 0.03 + 1.0) * Math.cos((double)z * 0.03 + 2.0) * 10.0;
        double smallHills = Math.cos((double)x * 0.06) * Math.sin((double)z * 0.06) * 5.0;
        double ridges = Math.sin((double)x * 0.1) * Math.cos((double)z * 0.1) * 2.0;
        double targetHeight = 75.0 + largeHills + mediumHills + smallHills + ridges;
        double blend = (double)(z - 12556000) / 200.0;
        if (blend < 1.0) {
            blend = Math.max(0.0, blend);
            double farlandsEdgeHeight = 100.0;
            targetHeight = farlandsEdgeHeight * (1.0 - blend) + targetHeight * blend;
        }
        return targetHeight;
    }

    public static double getWaveylandsEntranceHeight(int x, int z) {
        double targetHeight;
        double largeHills = Math.sin((double)x * 0.015) * Math.sin((double)z * 0.015) * 8.0;
        double mediumHills = Math.sin((double)x * 0.04) * Math.cos((double)z * 0.04) * 4.0;
        double smallHills = Math.cos((double)x * 0.08) * Math.sin((double)z * 0.08) * 1.5;
        double progress = (double)(z - 12558000) / 200.0;
        if (progress < 1.0) {
            progress = Math.max(0.0, progress);
            double base = 65.0 * (1.0 - progress) + 62.0 * progress;
            double amp = Math.sin(progress * Math.PI);
            targetHeight = base + (largeHills + mediumHills + smallHills) * amp;
        } else {
            targetHeight = 62.0;
        }
        return targetHeight;
    }

    public static boolean isWaveylandsRibbon(int x, int y, int z) {
        if (y < 60 || y > 300) {
            return false;
        }
        double Sy = 32.0;
        double Sz = 48.0;
        double Sx = 48.0;
        double closestY_A = (double)Math.round((double)y / Sy) * Sy;
        double closestZ_A = (double)Math.round((double)z / Sz) * Sz;
        double closestX_A = (double)Math.round((double)x / Sx) * Sx;
        double waveY_EW_A = closestY_A + Math.sin((double)x * 0.05) * 12.0;
        double waveY_NS_A = closestY_A + Math.sin((double)z * 0.05) * 12.0;
        boolean inEW_A = Math.abs((double)z - closestZ_A) <= 7.0 && (long)y == Math.round(waveY_EW_A);
        boolean inNS_A = Math.abs((double)x - closestX_A) <= 7.0 && (long)y == Math.round(waveY_NS_A);
        boolean inA = inEW_A || inNS_A;
        double closestY_B = (double)Math.round((double)(y - 16) / Sy) * Sy + 16.0;
        double closestZ_B = (double)Math.round((double)(z - 24) / Sz) * Sz + 24.0;
        double closestX_B = (double)Math.round((double)(x - 24) / Sx) * Sx + 24.0;
        double waveY_EW_B = closestY_B + Math.sin((double)x * 0.05 + Math.PI) * 12.0;
        double waveY_NS_B = closestY_B + Math.sin((double)z * 0.05 + Math.PI) * 12.0;
        boolean inEW_B = Math.abs((double)z - closestZ_B) <= 7.0 && (long)y == Math.round(waveY_EW_B);
        boolean inNS_B = Math.abs((double)x - closestX_B) <= 7.0 && (long)y == Math.round(waveY_NS_B);
        boolean inB = inEW_B || inNS_B;
        return inA || inB;
    }

    public static double getWaveylandsDensity(int x, int y, int z) {
        if (y <= 62) {
            return (double)(62 - y) * 2.0;
        }
        if (y > 300) {
            return -2.0;
        }
        if (SpokelandsSurfaceFunction.isWaveylandsRibbon(x, y, z)) {
            return 2.0;
        }
        return -2.0;
    }

    public void method_40470(double[] densities, DensityFunction.EachApplier applier) {
        applier.method_40478(densities, (DensityFunction)this);
    }

    public DensityFunction method_40469(DensityFunction.DensityFunctionVisitor visitor) {
        return visitor.apply((DensityFunction)new SpokelandsSurfaceFunction(this.input.method_40469(visitor)));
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


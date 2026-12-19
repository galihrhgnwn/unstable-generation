/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.util.dynamic.CodecHolder
 *  net.minecraft.world.gen.densityfunction.DensityFunction
 *  net.minecraft.world.gen.densityfunction.DensityFunction$Base
 *  net.minecraft.world.gen.densityfunction.DensityFunction$NoisePos
 */
package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record SmugglersPastFunction() implements DensityFunction.Base
{
    public static final MapCodec<SmugglersPastFunction> AXIS_VALUE_CODEC = MapCodec.unit((Object)new SmugglersPastFunction());
    public static final CodecHolder<SmugglersPastFunction> CODEC_HOLDER = CodecHolder.method_42116(AXIS_VALUE_CODEC);

    public double method_40464(DensityFunction.NoisePos pos) {
        int x = pos.comp_371();
        int y = pos.comp_372();
        int z = pos.comp_373();
        return 0.0;
    }

    public CodecHolder<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }

    public double comp_377() {
        return 0.0;
    }

    public double comp_378() {
        return 1000.0;
    }
}


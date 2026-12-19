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
    public static final MapCodec<SmugglersPastFunction> AXIS_VALUE_CODEC = MapCodec.unit(new SmugglersPastFunction());
    public static final CodecHolder<SmugglersPastFunction> CODEC_HOLDER = CodecHolder.of(AXIS_VALUE_CODEC);

    public double sample(DensityFunction.NoisePos pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();
        return 0.0;
    }

    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }

    public double minValue() {
        return 0.0;
    }

    public double maxValue() {
        return 1000.0;
    }
}


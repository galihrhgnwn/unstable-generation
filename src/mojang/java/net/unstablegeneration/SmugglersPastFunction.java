/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.util.KeyDispatchDataCodec
 *  net.minecraft.world.level.levelgen.DensityFunction
 *  net.minecraft.world.level.levelgen.DensityFunction$FunctionContext
 *  net.minecraft.world.level.levelgen.DensityFunction$SimpleFunction
 */
package net.unstablegeneration;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

public record SmugglersPastFunction() implements DensityFunction.SimpleFunction
{
    public static final MapCodec<SmugglersPastFunction> AXIS_VALUE_CODEC = MapCodec.unit(new SmugglersPastFunction());
    public static final KeyDispatchDataCodec<SmugglersPastFunction> CODEC_HOLDER = KeyDispatchDataCodec.of(AXIS_VALUE_CODEC);

    public double compute(DensityFunction.FunctionContext pos) {
        int x = pos.blockX();
        int y = pos.blockY();
        int z = pos.blockZ();
        return 0.0;
    }

    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC_HOLDER;
    }

    public double minValue() {
        return 0.0;
    }

    public double maxValue() {
        return 1000.0;
    }
}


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
    public static final MapCodec<SmugglersPastFunction> AXIS_VALUE_CODEC = MapCodec.unit((Object)new SmugglersPastFunction());
    public static final KeyDispatchDataCodec<SmugglersPastFunction> CODEC_HOLDER = KeyDispatchDataCodec.method_42116(AXIS_VALUE_CODEC);

    public double method_40464(DensityFunction.FunctionContext pos) {
        int x = pos.comp_371();
        int y = pos.comp_372();
        int z = pos.comp_373();
        return 0.0;
    }

    public KeyDispatchDataCodec<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }

    public double comp_377() {
        return 0.0;
    }

    public double comp_378() {
        return 1000.0;
    }
}


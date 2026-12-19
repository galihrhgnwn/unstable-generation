/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.MapCodec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.util.KeyDispatchDataCodec
 *  net.minecraft.world.level.levelgen.DensityFunction
 *  net.minecraft.world.level.levelgen.DensityFunction$FunctionContext
 *  net.minecraft.world.level.levelgen.DensityFunction$SimpleFunction
 */
package net.unstablegeneration;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

public record BeyondFarlandsCheck(int radius) implements DensityFunction.SimpleFunction
{
    public static final MapCodec<BeyondFarlandsCheck> AXIS_VALUE_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)Codec.INT.fieldOf("radius").forGetter(BeyondFarlandsCheck::radius)).apply((Applicative)instance, BeyondFarlandsCheck::new));
    public static final KeyDispatchDataCodec<BeyondFarlandsCheck> CODEC_HOLDER = KeyDispatchDataCodec.method_42116(AXIS_VALUE_CODEC);

    public double method_40464(DensityFunction.FunctionContext pos) {
        if (pos.comp_371() >= this.radius || pos.comp_373() >= this.radius) {
            return -1.0;
        }
        return 0.0;
    }

    public KeyDispatchDataCodec<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }

    public double comp_377() {
        return -1.0;
    }

    public double comp_378() {
        return 1.0;
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.MapCodec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.util.dynamic.CodecHolder
 *  net.minecraft.world.gen.densityfunction.DensityFunction
 *  net.minecraft.world.gen.densityfunction.DensityFunction$Base
 *  net.minecraft.world.gen.densityfunction.DensityFunction$NoisePos
 */
package net.unstablegeneration;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.dynamic.CodecHolder;
import net.minecraft.world.gen.densityfunction.DensityFunction;

public record RadiusCheck(int radius) implements DensityFunction.Base
{
    public static final MapCodec<RadiusCheck> AXIS_VALUE_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.fieldOf("radius").forGetter(RadiusCheck::radius)).apply(instance, RadiusCheck::new));
    public static final CodecHolder<RadiusCheck> CODEC_HOLDER = CodecHolder.of(AXIS_VALUE_CODEC);

    public double sample(DensityFunction.NoisePos pos) {
        return Math.max(Math.abs(pos.blockX()), Math.abs(pos.blockZ())) >= this.radius ? 1.0 : 0.0;
    }

    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }

    public double minValue() {
        return 0.0;
    }

    public double maxValue() {
        return 1.0;
    }
}


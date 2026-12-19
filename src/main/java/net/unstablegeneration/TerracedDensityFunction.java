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

public record TerracedDensityFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<TerracedDensityFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.FUNCTION_CODEC.fieldOf("input").forGetter(TerracedDensityFunction::input)).apply(instance, TerracedDensityFunction::new));
    public static final CodecHolder<TerracedDensityFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    public double sample(DensityFunction.NoisePos pos) {
        double val = this.input.sample(pos);
        double regionNoise = Math.sin((double)pos.blockX() / 600.0) * Math.cos((double)pos.blockZ() / 600.0);
        if (regionNoise > 0.3) {
            double stepSize = 0.08;
            double stepped = Math.floor(val / stepSize) * stepSize;
            double intensity = Math.min(1.0, (regionNoise - 0.3) * 2.5);
            return val * (1.0 - intensity) + stepped * intensity;
        }
        return val;
    }

    public void fill(double[] densities, DensityFunction.EachApplier applier) {
        applier.fill(densities, (DensityFunction)this);
    }

    public DensityFunction apply(DensityFunction.DensityFunctionVisitor visitor) {
        return visitor.apply((DensityFunction)new TerracedDensityFunction(this.input.apply(visitor)));
    }

    public double minValue() {
        return this.input.minValue();
    }

    public double maxValue() {
        return this.input.maxValue();
    }

    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}


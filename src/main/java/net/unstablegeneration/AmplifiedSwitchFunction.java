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

public record AmplifiedSwitchFunction(DensityFunction normal, DensityFunction amplified) implements DensityFunction
{
    public static final MapCodec<AmplifiedSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.FUNCTION_CODEC.fieldOf("normal").forGetter(AmplifiedSwitchFunction::normal), DensityFunction.FUNCTION_CODEC.fieldOf("amplified").forGetter(AmplifiedSwitchFunction::amplified)).apply(instance, AmplifiedSwitchFunction::new));
    public static final CodecHolder<AmplifiedSwitchFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    public double sample(DensityFunction.NoisePos pos) {
        double x = pos.blockX();
        if (x >= 62000.0 && x <= 1000000.0 && (!(x >= 700000.0) || !(x <= 720000.0))) {
            return this.amplified.sample(pos);
        }
        return this.normal.sample(pos);
    }

    public void fill(double[] densities, DensityFunction.EachApplier applier) {
        applier.fill(densities, (DensityFunction)this);
    }

    public DensityFunction apply(DensityFunction.DensityFunctionVisitor visitor) {
        return visitor.apply((DensityFunction)new AmplifiedSwitchFunction(this.normal.apply(visitor), this.amplified.apply(visitor)));
    }

    public double minValue() {
        return Math.min(this.normal.minValue(), this.amplified.minValue());
    }

    public double maxValue() {
        return Math.max(this.normal.maxValue(), this.amplified.maxValue());
    }

    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}


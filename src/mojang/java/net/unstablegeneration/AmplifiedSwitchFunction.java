/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.MapCodec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.util.KeyDispatchDataCodec
 *  net.minecraft.world.level.levelgen.DensityFunction
 *  net.minecraft.world.level.levelgen.DensityFunction$ContextProvider
 *  net.minecraft.world.level.levelgen.DensityFunction$FunctionContext
 *  net.minecraft.world.level.levelgen.DensityFunction$Visitor
 */
package net.unstablegeneration;

import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

public record AmplifiedSwitchFunction(DensityFunction normal, DensityFunction amplified) implements DensityFunction
{
    public static final MapCodec<AmplifiedSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("normal").forGetter(AmplifiedSwitchFunction::normal), (App)DensityFunction.HOLDER_HELPER_CODEC.fieldOf("amplified").forGetter(AmplifiedSwitchFunction::amplified)).apply(instance, AmplifiedSwitchFunction::new));
    public static final KeyDispatchDataCodec<AmplifiedSwitchFunction> CODEC_HOLDER = KeyDispatchDataCodec.of(CODEC);

    public double compute(DensityFunction.FunctionContext pos) {
        double x = pos.blockX();
        if (x >= 62000.0 && x <= 1000000.0 && (!(x >= 700000.0) || !(x <= 720000.0))) {
            return this.amplified.compute(pos);
        }
        return this.normal.compute(pos);
    }

    public void fillArray(double[] densities, DensityFunction.ContextProvider applier) {
        applier.fillAllDirectly(densities, (DensityFunction)this);
    }

    public DensityFunction mapAll(DensityFunction.Visitor visitor) {
        return visitor.apply((DensityFunction)new AmplifiedSwitchFunction(this.normal.mapAll(visitor), this.amplified.mapAll(visitor)));
    }

    public double minValue() {
        return Math.min(this.normal.minValue(), this.amplified.minValue());
    }

    public double maxValue() {
        return Math.max(this.normal.maxValue(), this.amplified.maxValue());
    }

    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC_HOLDER;
    }
}


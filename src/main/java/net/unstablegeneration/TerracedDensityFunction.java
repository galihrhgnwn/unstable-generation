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

public record TerracedDensityFunction(DensityFunction input) implements DensityFunction
{
    public static final MapCodec<TerracedDensityFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.field_37059.fieldOf("input").forGetter(TerracedDensityFunction::input)).apply((Applicative)instance, TerracedDensityFunction::new));
    public static final KeyDispatchDataCodec<TerracedDensityFunction> CODEC_HOLDER = KeyDispatchDataCodec.method_42116(CODEC);

    public double method_40464(DensityFunction.FunctionContext pos) {
        double val = this.input.method_40464(pos);
        double regionNoise = Math.sin((double)pos.comp_371() / 600.0) * Math.cos((double)pos.comp_373() / 600.0);
        if (regionNoise > 0.3) {
            double stepSize = 0.08;
            double stepped = Math.floor(val / stepSize) * stepSize;
            double intensity = Math.min(1.0, (regionNoise - 0.3) * 2.5);
            return val * (1.0 - intensity) + stepped * intensity;
        }
        return val;
    }

    public void method_40470(double[] densities, DensityFunction.ContextProvider applier) {
        applier.method_40478(densities, (DensityFunction)this);
    }

    public DensityFunction method_40469(DensityFunction.Visitor visitor) {
        return visitor.apply((DensityFunction)new TerracedDensityFunction(this.input.method_40469(visitor)));
    }

    public double comp_377() {
        return this.input.comp_377();
    }

    public double comp_378() {
        return this.input.comp_378();
    }

    public KeyDispatchDataCodec<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }
}


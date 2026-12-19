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
    public static final MapCodec<AmplifiedSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.field_37059.fieldOf("normal").forGetter(AmplifiedSwitchFunction::normal), (App)DensityFunction.field_37059.fieldOf("amplified").forGetter(AmplifiedSwitchFunction::amplified)).apply((Applicative)instance, AmplifiedSwitchFunction::new));
    public static final KeyDispatchDataCodec<AmplifiedSwitchFunction> CODEC_HOLDER = KeyDispatchDataCodec.method_42116(CODEC);

    public double method_40464(DensityFunction.FunctionContext pos) {
        double x = pos.comp_371();
        if (x >= 62000.0 && x <= 1000000.0 && (!(x >= 700000.0) || !(x <= 720000.0))) {
            return this.amplified.method_40464(pos);
        }
        return this.normal.method_40464(pos);
    }

    public void method_40470(double[] densities, DensityFunction.ContextProvider applier) {
        applier.method_40478(densities, (DensityFunction)this);
    }

    public DensityFunction method_40469(DensityFunction.Visitor visitor) {
        return visitor.apply((DensityFunction)new AmplifiedSwitchFunction(this.normal.method_40469(visitor), this.amplified.method_40469(visitor)));
    }

    public double comp_377() {
        return Math.min(this.normal.comp_377(), this.amplified.comp_377());
    }

    public double comp_378() {
        return Math.max(this.normal.comp_378(), this.amplified.comp_378());
    }

    public KeyDispatchDataCodec<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }
}


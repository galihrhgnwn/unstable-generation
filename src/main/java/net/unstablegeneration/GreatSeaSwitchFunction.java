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
import net.unstablegeneration.GreatSeaTerrain;

public record GreatSeaSwitchFunction(DensityFunction normal) implements DensityFunction
{
    public static final MapCodec<GreatSeaSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.field_37059.fieldOf("normal").forGetter(GreatSeaSwitchFunction::normal)).apply((Applicative)instance, GreatSeaSwitchFunction::new));
    public static final KeyDispatchDataCodec<GreatSeaSwitchFunction> CODEC_HOLDER = KeyDispatchDataCodec.method_42116(CODEC);

    public double method_40464(DensityFunction.FunctionContext pos) {
        boolean inOcean;
        double x = pos.comp_371();
        double y = pos.comp_372();
        double z = pos.comp_373();
        double val = this.normal.method_40464(pos);
        if (!GreatSeaTerrain.inGreatSeaZone(x, z)) {
            return val;
        }
        boolean bl = inOcean = x < -250821.0 && x > -1000000.0 && z > -350000.0 && z < 350000.0;
        if (inOcean) {
            double floorNoise = GreatSeaTerrain.noise2D(x / 200.0, z / 150.0, 9001L) * 4.0 + GreatSeaTerrain.noise2D(x / 80.0, z / 60.0, 9002L) * 2.0;
            double floorY = 37.0 + floorNoise;
            return (floorY - y) * 0.1;
        }
        double targetHeight = GreatSeaTerrain.computeHeight(x, z);
        double beachDensity = (targetHeight - y) * 0.05;
        double blend = GreatSeaTerrain.inlandBlendFactor(x, z);
        return val * (1.0 - blend) + beachDensity * blend;
    }

    public void method_40470(double[] densities, DensityFunction.ContextProvider applier) {
        applier.method_40478(densities, (DensityFunction)this);
    }

    public DensityFunction method_40469(DensityFunction.Visitor visitor) {
        return visitor.apply((DensityFunction)new GreatSeaSwitchFunction(this.normal.method_40469(visitor)));
    }

    public double comp_377() {
        return -1.0;
    }

    public double comp_378() {
        return 1.0;
    }

    public KeyDispatchDataCodec<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }
}


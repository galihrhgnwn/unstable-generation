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
import net.unstablegeneration.GreatSeaTerrain;

public record GreatSeaSwitchFunction(DensityFunction normal) implements DensityFunction
{
    public static final MapCodec<GreatSeaSwitchFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group((App)DensityFunction.field_37059.fieldOf("normal").forGetter(GreatSeaSwitchFunction::normal)).apply((Applicative)instance, GreatSeaSwitchFunction::new));
    public static final CodecHolder<GreatSeaSwitchFunction> CODEC_HOLDER = CodecHolder.method_42116(CODEC);

    public double method_40464(DensityFunction.NoisePos pos) {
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

    public void method_40470(double[] densities, DensityFunction.EachApplier applier) {
        applier.method_40478(densities, (DensityFunction)this);
    }

    public DensityFunction method_40469(DensityFunction.DensityFunctionVisitor visitor) {
        return visitor.apply((DensityFunction)new GreatSeaSwitchFunction(this.normal.method_40469(visitor)));
    }

    public double comp_377() {
        return -1.0;
    }

    public double comp_378() {
        return 1.0;
    }

    public CodecHolder<? extends DensityFunction> method_41062() {
        return CODEC_HOLDER;
    }
}


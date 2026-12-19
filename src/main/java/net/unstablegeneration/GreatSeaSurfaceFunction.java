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

public record GreatSeaSurfaceFunction(DensityFunction normalLevel) implements DensityFunction
{
    public static final MapCodec<GreatSeaSurfaceFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(DensityFunction.FUNCTION_CODEC.fieldOf("normal").forGetter(GreatSeaSurfaceFunction::normalLevel)).apply(instance, GreatSeaSurfaceFunction::new));
    public static final CodecHolder<GreatSeaSurfaceFunction> CODEC_HOLDER = CodecHolder.of(CODEC);

    public double sample(DensityFunction.NoisePos pos) {
        boolean inOcean;
        double x = pos.blockX();
        double z = pos.blockZ();
        double val = this.normalLevel.sample(pos);
        if (!GreatSeaTerrain.inGreatSeaZone(x, z)) {
            return val;
        }
        boolean bl = inOcean = x < -250821.0 && x > -1000000.0 && z > -350000.0 && z < 350000.0;
        if (inOcean) {
            double floorNoise = GreatSeaTerrain.noise2D(x / 200.0, z / 150.0, 9001L) * 4.0 + GreatSeaTerrain.noise2D(x / 80.0, z / 60.0, 9002L) * 2.0;
            return 37.0 + floorNoise;
        }
        double targetHeight = GreatSeaTerrain.computeHeight(x, z);
        double blend = GreatSeaTerrain.inlandBlendFactor(x, z);
        return val * (1.0 - blend) + targetHeight * blend;
    }

    public void fill(double[] densities, DensityFunction.EachApplier applier) {
        applier.fill(densities, (DensityFunction)this);
    }

    public DensityFunction apply(DensityFunction.DensityFunctionVisitor visitor) {
        return visitor.apply((DensityFunction)new GreatSeaSurfaceFunction(this.normalLevel.apply(visitor)));
    }

    public double minValue() {
        return -64.0;
    }

    public double maxValue() {
        return 320.0;
    }

    public CodecHolder<? extends DensityFunction> getCodecHolder() {
        return CODEC_HOLDER;
    }
}


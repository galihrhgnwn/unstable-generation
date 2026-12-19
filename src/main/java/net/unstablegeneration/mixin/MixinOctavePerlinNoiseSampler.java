/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyReturnValue
 *  com.llamalad7.mixinextras.sugar.Local
 *  net.minecraft.util.math.noise.OctavePerlinNoiseSampler
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package net.unstablegeneration.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.math.noise.OctavePerlinNoiseSampler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={OctavePerlinNoiseSampler.class})
public class MixinOctavePerlinNoiseSampler {
    @ModifyReturnValue(method={"maintainPrecision"}, at={@At(value="RETURN")})
    private static double revertPrecisionFix(double original, @Local(argsOnly=true) double value) {
        if (value < -2.147483647E9) {
            return -value;
        }
        return value;
    }
}


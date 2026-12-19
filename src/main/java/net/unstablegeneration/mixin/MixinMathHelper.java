/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MathHelper.class})
public class MixinMathHelper {
    @Inject(method={"method_15350"}, at={@At(value="HEAD")}, cancellable=true)
    private static void unclampCoordinateLimits(double value, double min, double max, CallbackInfoReturnable<Double> cir) {
        if (max == 2.9999999E7 || max == 3.0E7 || max == 2.9999999E7 || max == 3.0E7) {
            cir.setReturnValue((Object)value);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.world.border.WorldBorder
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.world.border.WorldBorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={WorldBorder.class})
public class MixinWorldBorder {
    @Inject(method={"getDistanceInsideBorder"}, at={@At(value="HEAD")}, cancellable=true)
    private void disableBorderDistance(double x, double z, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(2.9999999E7);
    }

    @Inject(method={"getDistanceInsideBorder"}, at={@At(value="HEAD")}, cancellable=true)
    private void disableBorderDistanceEntity(Entity entity, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(2.9999999E7);
    }

    @Inject(method={"contains"}, at={@At(value="HEAD")}, cancellable=true)
    private void disableBorderContains(double x, double z, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }
}


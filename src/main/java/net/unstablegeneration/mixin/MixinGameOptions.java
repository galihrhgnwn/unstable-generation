/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.Options
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Options.class})
public class MixinGameOptions {
    @Inject(method={"method_38521"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$clampFogHorizonForMist(CallbackInfoReturnable<Integer> cir) {
        double z;
        Minecraft client = Minecraft.method_1551();
        if (client.field_1724 != null && (z = client.field_1724.method_23321()) >= -200000.0 && z <= -100000.0) {
            cir.setReturnValue(MistConfig.mistChunks);
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.option.GameOptions
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={GameOptions.class})
public class MixinGameOptions {
    @Inject(method={"method_38521"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$clampFogHorizonForMist(CallbackInfoReturnable<Integer> cir) {
        double z;
        MinecraftClient client = MinecraftClient.method_1551();
        if (client.field_1724 != null && (z = client.field_1724.method_23321()) >= -200000.0 && z <= -100000.0) {
            cir.setReturnValue((Object)MistConfig.mistChunks);
        }
    }
}


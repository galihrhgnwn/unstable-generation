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
    @Inject(method={"getClampedViewDistance"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$clampFogHorizonForMist(CallbackInfoReturnable<Integer> cir) {
        double z;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && (z = client.player.getZ()) >= -200000.0 && z <= -100000.0) {
            cir.setReturnValue(MistConfig.mistChunks);
        }
    }
}


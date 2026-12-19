/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.inventory.EnderChestInventory
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={PlayerEntity.class})
public class MixinEnderChest {
    @Inject(method={"method_7274"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$overrideEnderChest(CallbackInfoReturnable<EnderChestInventory> cir) {
        PlayerEntity player;
        if (UnstableConfig.getInstance().enderchestWipe && (Math.abs((player = (PlayerEntity)this).method_23317()) >= 1.2550821E7 || Math.abs(player.method_23321()) >= 1.2550821E7)) {
            cir.setReturnValue((Object)new EnderChestInventory());
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.inventory.PlayerEnderChestContainer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Player.class})
public class MixinEnderChest {
    @Inject(method={"method_7274"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$overrideEnderChest(CallbackInfoReturnable<PlayerEnderChestContainer> cir) {
        Player player;
        if (UnstableConfig.getInstance().enderchestWipe && (Math.abs((player = (Player)(Object)this).method_23317()) >= 1.2550821E7 || Math.abs(player.method_23321()) >= 1.2550821E7)) {
            cir.setReturnValue(new PlayerEnderChestContainer());
        }
    }
}


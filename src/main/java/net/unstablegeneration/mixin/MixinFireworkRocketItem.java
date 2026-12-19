/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.FireworkRocketItem
 *  net.minecraft.world.item.context.UseOnContext
 *  net.minecraft.world.level.Level
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={FireworkRocketItem.class})
public class MixinFireworkRocketItem {
    @Inject(method={"method_7836"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$cancelFireworkUse(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!UnstableConfig.getInstance().fireworkFarlands && (Math.abs(user.method_23317()) >= 1.2550821E7 || Math.abs(user.method_23321()) >= 1.2550821E7)) {
            cir.setReturnValue(InteractionResult.field_5811);
        }
    }

    @Inject(method={"method_7884"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$cancelFireworkUseOnBlock(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        Player user;
        if (!UnstableConfig.getInstance().fireworkFarlands && (user = context.method_8036()) != null && (Math.abs(user.method_23317()) >= 1.2550821E7 || Math.abs(user.method_23321()) >= 1.2550821E7)) {
            cir.setReturnValue(InteractionResult.field_5811);
        }
    }
}


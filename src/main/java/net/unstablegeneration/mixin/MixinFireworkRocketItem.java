/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.FireworkRocketItem
 *  net.minecraft.item.ItemUsageContext
 *  net.minecraft.util.ActionResult
 *  net.minecraft.util.Hand
 *  net.minecraft.world.World
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={FireworkRocketItem.class})
public class MixinFireworkRocketItem {
    @Inject(method={"method_7836"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$cancelFireworkUse(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (!UnstableConfig.getInstance().fireworkFarlands && (Math.abs(user.method_23317()) >= 1.2550821E7 || Math.abs(user.method_23321()) >= 1.2550821E7)) {
            cir.setReturnValue((Object)ActionResult.field_5811);
        }
    }

    @Inject(method={"method_7884"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$cancelFireworkUseOnBlock(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        PlayerEntity user;
        if (!UnstableConfig.getInstance().fireworkFarlands && (user = context.method_8036()) != null && (Math.abs(user.method_23317()) >= 1.2550821E7 || Math.abs(user.method_23321()) >= 1.2550821E7)) {
            cir.setReturnValue((Object)ActionResult.field_5811);
        }
    }
}


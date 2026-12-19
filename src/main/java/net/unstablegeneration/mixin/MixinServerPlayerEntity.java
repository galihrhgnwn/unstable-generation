/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.network.ServerPlayerEntity
 *  net.minecraft.server.network.ServerPlayerInteractionManager
 *  net.minecraft.world.GameMode
 *  net.minecraft.world.World
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ServerPlayerEntity.class})
public class MixinServerPlayerEntity {
    @Shadow
    public ServerPlayerInteractionManager interactionManager;
    @Unique
    private boolean unstableGen$wasInUnderworld = false;
    @Shadow
    private int viewDistance;

    @Inject(method={"getViewDistance"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$overrideViewDistanceInMist(CallbackInfoReturnable<Integer> cir) {
        ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;
        double z = player.getZ();
        if (z >= -200000.0 && z <= -100000.0) {
            cir.setReturnValue(MistConfig.mistChunks);
        }
    }

    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void unstableGen$tickUnderworldGamemode(CallbackInfo ci) {
        boolean inUnderworld;
        ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;
        if (this.interactionManager.isCreative() || player.isSpectator()) {
            return;
        }
        boolean isNether = player.getEntityWorld().getRegistryKey() == World.NETHER;
        boolean bl = inUnderworld = isNether && player.getY() <= -100.0;
        if (inUnderworld) {
            if (this.interactionManager.getGameMode() != GameMode.ADVENTURE) {
                player.changeGameMode(GameMode.ADVENTURE);
            }
            this.unstableGen$wasInUnderworld = true;
        } else if (this.unstableGen$wasInUnderworld) {
            if (this.interactionManager.getGameMode() == GameMode.ADVENTURE) {
                player.changeGameMode(GameMode.SURVIVAL);
            }
            this.unstableGen$wasInUnderworld = false;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.server.level.ServerPlayerGameMode
 *  net.minecraft.world.level.GameType
 *  net.minecraft.world.level.Level
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ServerPlayer.class})
public class MixinServerPlayerEntity {
    @Shadow
    public ServerPlayerGameMode gameMode;
    @Unique
    private boolean unstableGen$wasInUnderworld = false;
    @Shadow
    private int requestedViewDistance;

    @Inject(method={"requestedViewDistance"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$overrideViewDistanceInMist(CallbackInfoReturnable<Integer> cir) {
        ServerPlayer player = (ServerPlayer)(Object)this;
        double z = player.getZ();
        if (z >= -200000.0 && z <= -100000.0) {
            cir.setReturnValue(MistConfig.mistChunks);
        }
    }

    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void unstableGen$tickUnderworldGamemode(CallbackInfo ci) {
        boolean inUnderworld;
        ServerPlayer player = (ServerPlayer)(Object)this;
        if (this.gameMode.isCreative() || player.isSpectator()) {
            return;
        }
        boolean isNether = player.level().dimension() == Level.NETHER;
        boolean bl = inUnderworld = isNether && player.getY() <= -100.0;
        if (inUnderworld) {
            if (this.gameMode.getGameModeForPlayer() != GameType.ADVENTURE) {
                player.setGameMode(GameType.ADVENTURE);
            }
            this.unstableGen$wasInUnderworld = true;
        } else if (this.unstableGen$wasInUnderworld) {
            if (this.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) {
                player.setGameMode(GameType.SURVIVAL);
            }
            this.unstableGen$wasInUnderworld = false;
        }
    }
}


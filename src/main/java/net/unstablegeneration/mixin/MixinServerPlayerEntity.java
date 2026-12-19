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
    public ServerPlayerGameMode field_13974;
    @Unique
    private boolean unstableGen$wasInUnderworld = false;
    @Shadow
    private int field_44990;

    @Inject(method={"method_52371"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$overrideViewDistanceInMist(CallbackInfoReturnable<Integer> cir) {
        ServerPlayer player = (ServerPlayer)(Object)this;
        double z = player.method_23321();
        if (z >= -200000.0 && z <= -100000.0) {
            cir.setReturnValue(MistConfig.mistChunks);
        }
    }

    @Inject(method={"method_5773"}, at={@At(value="TAIL")})
    private void unstableGen$tickUnderworldGamemode(CallbackInfo ci) {
        boolean inUnderworld;
        ServerPlayer player = (ServerPlayer)(Object)this;
        if (this.field_13974.method_14268() || player.method_7325()) {
            return;
        }
        boolean isNether = player.method_51469().method_27983() == Level.field_25180;
        boolean bl = inUnderworld = isNether && player.method_23318() <= -100.0;
        if (inUnderworld) {
            if (this.field_13974.method_14257() != GameType.field_9216) {
                player.method_7336(GameType.field_9216);
            }
            this.unstableGen$wasInUnderworld = true;
        } else if (this.unstableGen$wasInUnderworld) {
            if (this.field_13974.method_14257() == GameType.field_9216) {
                player.method_7336(GameType.field_9215);
            }
            this.unstableGen$wasInUnderworld = false;
        }
    }
}


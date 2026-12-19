/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientboundGameEventPacket
 *  net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntitySpawnReason
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.monster.Ravager
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.phys.AABB
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.unstablegeneration.mixin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Player.class})
public class MixinPlayerEntityTick {
    @Unique
    private static final Map<UUID, Float> unstableGen$mistGradient = new HashMap<UUID, Float>();
    @Unique
    private static final float FADE_STEP = 0.02f;
    @Unique
    private static final Map<UUID, Boolean> unstableGen$lastMistState = new HashMap<UUID, Boolean>();

    @Inject(method={"method_5773"}, at={@At(value="HEAD")})
    private void unstableGen$onPlayerTick(CallbackInfo ci) {
        Player player = (Player)(Object)this;
        if (!player.method_73183().method_8608() && player instanceof ServerPlayer) {
            AABB box;
            List ravagers;
            ServerLevel world;
            boolean isFading;
            float targetGradient;
            UUID uuid;
            boolean lastInMist;
            ServerPlayer serverPlayer = (ServerPlayer)player;
            double z = player.method_23321();
            boolean inMist = z >= -200000.0 && z <= -100000.0;
            if (inMist != (lastInMist = unstableGen$lastMistState.getOrDefault(uuid = player.method_5667(), false).booleanValue())) {
                unstableGen$lastMistState.put(uuid, inMist);
                int targetDistance = inMist ? MistConfig.mistChunks : serverPlayer.method_52371();
                serverPlayer.field_13987.method_14364((Packet)new ClientboundSetChunkCacheRadiusPacket(targetDistance));
            }
            float prevGradient = unstableGen$mistGradient.getOrDefault(uuid, Float.valueOf(0.0f)).floatValue();
            float f = targetGradient = inMist ? 1.0f : 0.0f;
            float newGradient = prevGradient < targetGradient ? Math.min(prevGradient + 0.02f, targetGradient) : (prevGradient > targetGradient ? Math.max(prevGradient - 0.02f, targetGradient) : prevGradient);
            unstableGen$mistGradient.put(uuid, Float.valueOf(newGradient));
            boolean fogActive = newGradient > 0.001f;
            boolean bl = isFading = Math.abs(newGradient - prevGradient) > 1.0E-4f;
            if (fogActive) {
                if (isFading || player.field_6012 % 20 == 0) {
                    serverPlayer.field_13987.method_14364((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.field_25646, 0.0f));
                    serverPlayer.field_13987.method_14364((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.field_25652, newGradient));
                }
            } else if (isFading) {
                ServerLevel serverWorld;
                Level level = player.method_73183();
                if (level instanceof ServerLevel && !(serverWorld = (ServerLevel)level).method_8419()) {
                    serverPlayer.field_13987.method_14364((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.field_25647, 0.0f));
                    serverPlayer.field_13987.method_14364((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.field_25652, newGradient));
                }
                if ((level = player.method_73183()) instanceof ServerLevel && !(serverWorld = (ServerLevel)level).method_8419()) {
                    serverPlayer.field_13987.method_14364((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.field_25647, 0.0f));
                    serverPlayer.field_13987.method_14364((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.field_25652, 0.0f));
                }
            }
            if (player.field_6012 % 100 == 0 && player.method_23321() >= 1.26E7 && player.method_23321() < 1.262E7 && (world = (ServerLevel)player.method_73183()).method_8409().method_43057() < 0.1f && (ravagers = world.method_8390(Ravager.class, box = new AABB(player.method_23317() - 64.0, player.method_23318() - 48.0, player.method_23321() - 64.0, player.method_23317() + 64.0, player.method_23318() + 48.0, player.method_23321() + 64.0), entity -> true)).size() < 2) {
                Ravager ravager;
                int rz;
                double targetHeight;
                int ry;
                int rx;
                BlockPos spawnPos;
                int distanceX = world.method_8409().method_39332(32, 54);
                int distanceZ = world.method_8409().method_39332(32, 54);
                if (world.method_8409().method_43056()) {
                    distanceX = -distanceX;
                }
                if (world.method_8409().method_43056()) {
                    distanceZ = -distanceZ;
                }
                if (world.method_8320(spawnPos = new BlockPos(rx = (int)player.method_23317() + distanceX, (ry = (int)Math.round(targetHeight = MixinPlayerEntityTick.unstableGen$getRavengerHeight(rx, rz = (int)player.method_23321() + distanceZ))) + 1, rz)).method_26215() && world.method_8320(spawnPos.method_10084()).method_26215() && (ravager = new Ravager(EntityType.field_6134, (Level)world)) != null) {
                    ravager.method_5808((double)rx + 0.5, (double)(ry + 1), (double)rz + 0.5, world.method_8409().method_43057() * 360.0f, 0.0f);
                    ravager.method_5943((ServerLevelAccessor)world, world.method_8404(spawnPos), EntitySpawnReason.field_16459, null);
                    world.method_8649((Entity)ravager);
                }
            }
        }
    }

    private static double unstableGen$getRavengerHeight(int gx, int gz) {
        double largeHills = Math.sin((double)gx * 0.01) * Math.sin((double)gz * 0.01) * 22.0;
        double mediumHills = Math.sin((double)gx * 0.03 + 1.0) * Math.cos((double)gz * 0.03 + 2.0) * 8.0;
        double smallHills = Math.cos((double)gx * 0.07) * Math.sin((double)gz * 0.07) * 2.0;
        return 80.0 + largeHills + mediumHills + smallHills;
    }
}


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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

@Mixin(value={Player.class})
public class MixinPlayerEntityTick {
    @Unique
    private static final Map<UUID, Float> unstableGen$mistGradient = new HashMap<UUID, Float>();
    @Unique
    private static final float FADE_STEP = 0.02f;
    @Unique
    private static final Map<UUID, Boolean> unstableGen$lastMistState = new HashMap<UUID, Boolean>();

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void unstableGen$onPlayerTick(CallbackInfo ci) {
        Player player = (Player)(Object)this;
        if (!player.level().isClientSide() && player instanceof ServerPlayer) {
            AABB box;
            List ravagers;
            ServerLevel world;
            boolean isFading;
            float targetGradient;
            UUID uuid;
            boolean lastInMist;
            ServerPlayer serverPlayer = (ServerPlayer)player;
            double z = player.getZ();
            boolean inMist = z >= -200000.0 && z <= -100000.0;
            if (inMist != (lastInMist = unstableGen$lastMistState.getOrDefault(uuid = player.getUUID(), false).booleanValue())) {
                unstableGen$lastMistState.put(uuid, inMist);
                int targetDistance = inMist ? MistConfig.mistChunks : serverPlayer.requestedViewDistance();
                serverPlayer.connection.send((Packet)new ClientboundSetChunkCacheRadiusPacket(targetDistance));
            }
            float prevGradient = unstableGen$mistGradient.getOrDefault(uuid, Float.valueOf(0.0f)).floatValue();
            float f = targetGradient = inMist ? 1.0f : 0.0f;
            float newGradient = prevGradient < targetGradient ? Math.min(prevGradient + 0.02f, targetGradient) : (prevGradient > targetGradient ? Math.max(prevGradient - 0.02f, targetGradient) : prevGradient);
            unstableGen$mistGradient.put(uuid, Float.valueOf(newGradient));
            boolean fogActive = newGradient > 0.001f;
            boolean bl = isFading = Math.abs(newGradient - prevGradient) > 1.0E-4f;
            if (fogActive) {
                if (isFading || player.tickCount % 20 == 0) {
                    serverPlayer.connection.send((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0f));
                    serverPlayer.connection.send((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, newGradient));
                }
            } else if (isFading) {
                ServerLevel serverWorld;
                Level level = player.level();
                if (level instanceof ServerLevel && !(serverWorld = (ServerLevel)level).isRaining()) {
                    serverPlayer.connection.send((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0f));
                    serverPlayer.connection.send((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, newGradient));
                }
                if ((level = player.level()) instanceof ServerLevel && !(serverWorld = (ServerLevel)level).isRaining()) {
                    serverPlayer.connection.send((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0f));
                    serverPlayer.connection.send((Packet)new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, 0.0f));
                }
            }
            if (player.tickCount % 100 == 0 && player.getZ() >= 1.26E7 && player.getZ() < 1.262E7 && (world = (ServerLevel)player.level()).getRandom().nextFloat() < 0.1f && (ravagers = world.getEntitiesOfClass(Ravager.class, box = new AABB(player.getX() - 64.0, player.getY() - 48.0, player.getZ() - 64.0, player.getX() + 64.0, player.getY() + 48.0, player.getZ() + 64.0), entity -> true)).size() < 2) {
                Ravager ravager;
                int rz;
                double targetHeight;
                int ry;
                int rx;
                BlockPos spawnPos;
                int distanceX = world.getRandom().nextIntBetweenInclusive(32, 54);
                int distanceZ = world.getRandom().nextIntBetweenInclusive(32, 54);
                if (world.getRandom().nextBoolean()) {
                    distanceX = -distanceX;
                }
                if (world.getRandom().nextBoolean()) {
                    distanceZ = -distanceZ;
                }
                if (world.getBlockState(spawnPos = new BlockPos(rx = (int)player.getX() + distanceX, (ry = (int)Math.round(targetHeight = MixinPlayerEntityTick.unstableGen$getRavengerHeight(rx, rz = (int)player.getZ() + distanceZ))) + 1, rz)).isAir() && world.getBlockState(spawnPos.above()).isAir() && (ravager = new Ravager((EntityType<Ravager>) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("ravager")), (Level)world)) != null) {
                    ravager.snapTo((double)rx + 0.5, (double)(ry + 1), (double)rz + 0.5, world.getRandom().nextFloat() * 360.0f, 0.0f);
                    ravager.finalizeSpawn((ServerLevelAccessor)world, world.getCurrentDifficultyAt(spawnPos), EntitySpawnReason.NATURAL, null);
                    world.addFreshEntity((Entity)ravager);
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

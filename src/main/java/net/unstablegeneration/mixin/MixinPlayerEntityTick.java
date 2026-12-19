/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityType
 *  net.minecraft.entity.SpawnReason
 *  net.minecraft.entity.mob.RavagerEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.s2c.play.ChunkLoadDistanceS2CPacket
 *  net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket
 *  net.minecraft.server.network.ServerPlayerEntity
 *  net.minecraft.server.world.ServerWorld
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.world.ServerWorldAccess
 *  net.minecraft.world.World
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.RavagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChunkLoadDistanceS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.unstablegeneration.MistConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntity.class})
public class MixinPlayerEntityTick {
    @Unique
    private static final Map<UUID, Float> unstableGen$mistGradient = new HashMap<UUID, Float>();
    @Unique
    private static final float FADE_STEP = 0.02f;
    @Unique
    private static final Map<UUID, Boolean> unstableGen$lastMistState = new HashMap<UUID, Boolean>();

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void unstableGen$onPlayerTick(CallbackInfo ci) {
        PlayerEntity player = (PlayerEntity)(Object)this;
        if (!player.getEntityWorld().isClient() && player instanceof ServerPlayerEntity) {
            Box box;
            List ravagers;
            ServerWorld world;
            boolean isFading;
            float targetGradient;
            UUID uuid;
            boolean lastInMist;
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity)player;
            double z = player.getZ();
            boolean inMist = z >= -200000.0 && z <= -100000.0;
            if (inMist != (lastInMist = unstableGen$lastMistState.getOrDefault(uuid = player.getUuid(), false).booleanValue())) {
                unstableGen$lastMistState.put(uuid, inMist);
                int targetDistance = inMist ? MistConfig.mistChunks : serverPlayer.getViewDistance();
                serverPlayer.networkHandler.sendPacket((Packet)new ChunkLoadDistanceS2CPacket(targetDistance));
            }
            float prevGradient = unstableGen$mistGradient.getOrDefault(uuid, Float.valueOf(0.0f)).floatValue();
            float f = targetGradient = inMist ? 1.0f : 0.0f;
            float newGradient = prevGradient < targetGradient ? Math.min(prevGradient + 0.02f, targetGradient) : (prevGradient > targetGradient ? Math.max(prevGradient - 0.02f, targetGradient) : prevGradient);
            unstableGen$mistGradient.put(uuid, Float.valueOf(newGradient));
            boolean fogActive = newGradient > 0.001f;
            boolean bl = isFading = Math.abs(newGradient - prevGradient) > 1.0E-4f;
            if (fogActive) {
                if (isFading || player.age % 20 == 0) {
                    serverPlayer.networkHandler.sendPacket((Packet)new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_STARTED, 0.0f));
                    serverPlayer.networkHandler.sendPacket((Packet)new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED, newGradient));
                }
            } else if (isFading) {
                ServerWorld serverWorld;
                World world2 = player.getEntityWorld();
                if (world2 instanceof ServerWorld && !(serverWorld = (ServerWorld)world2).isRaining()) {
                    serverPlayer.networkHandler.sendPacket((Packet)new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_STOPPED, 0.0f));
                    serverPlayer.networkHandler.sendPacket((Packet)new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED, newGradient));
                }
                if ((world2 = player.getEntityWorld()) instanceof ServerWorld && !(serverWorld = (ServerWorld)world2).isRaining()) {
                    serverPlayer.networkHandler.sendPacket((Packet)new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_STOPPED, 0.0f));
                    serverPlayer.networkHandler.sendPacket((Packet)new GameStateChangeS2CPacket(GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED, 0.0f));
                }
            }
            if (player.age % 100 == 0 && player.getZ() >= 1.26E7 && player.getZ() < 1.262E7 && (world = (ServerWorld)player.getEntityWorld()).getRandom().nextFloat() < 0.1f && (ravagers = world.getEntitiesByClass(RavagerEntity.class, box = new Box(player.getX() - 64.0, player.getY() - 48.0, player.getZ() - 64.0, player.getX() + 64.0, player.getY() + 48.0, player.getZ() + 64.0), entity -> true)).size() < 2) {
                RavagerEntity ravager;
                int rz;
                double targetHeight;
                int ry;
                int rx;
                BlockPos spawnPos;
                int distanceX = world.getRandom().nextBetween(32, 54);
                int distanceZ = world.getRandom().nextBetween(32, 54);
                if (world.getRandom().nextBoolean()) {
                    distanceX = -distanceX;
                }
                if (world.getRandom().nextBoolean()) {
                    distanceZ = -distanceZ;
                }
                if (world.getBlockState(spawnPos = new BlockPos(rx = (int)player.getX() + distanceX, (ry = (int)Math.round(targetHeight = MixinPlayerEntityTick.unstableGen$getRavengerHeight(rx, rz = (int)player.getZ() + distanceZ))) + 1, rz)).isAir() && world.getBlockState(spawnPos.up()).isAir() && (ravager = new RavagerEntity(EntityType.RAVAGER, (World)world)) != null) {
                    ravager.refreshPositionAndAngles((double)rx + 0.5, (double)(ry + 1), (double)rz + 0.5, world.getRandom().nextFloat() * 360.0f, 0.0f);
                    ravager.initialize((ServerWorldAccess)world, world.getLocalDifficulty(spawnPos), SpawnReason.NATURAL, null);
                    world.spawnEntity((Entity)ravager);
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


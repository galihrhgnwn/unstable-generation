/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.damage.DamageSource
 *  net.minecraft.particle.ParticleEffect
 *  net.minecraft.particle.ParticleTypes
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.network.ServerPlayerEntity
 *  net.minecraft.server.world.ServerWorld
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.sound.SoundEvents
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import java.util.Collections;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntity.class})
public class MixinLivingEntity {
    @Inject(method={"tryUseDeathProtector"}, at={@At(value="RETURN")})
    private void unstableGen$onTryUseTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayerEntity player;
        UUID uuid;
        LivingEntity entity;
        if (((Boolean)cir.getReturnValue()).booleanValue() && (entity = (LivingEntity)(Object)this) instanceof ServerPlayerEntity && UnstableGenerationMod.TOTEM_STASIS_MAP.containsKey(uuid = (player = (ServerPlayerEntity)entity).getUuid())) {
            ServerWorld targetWorld;
            UnstableGenerationMod.StasisLocation loc = UnstableGenerationMod.TOTEM_STASIS_MAP.remove(uuid);
            MinecraftServer server = UnstableGenerationMod.CACHED_SERVER;
            ServerWorld originWorld = player.getEntityWorld();
            ServerWorld serverWorld = targetWorld = server != null ? server.getWorld(loc.worldKey) : null;
            if (targetWorld != null) {
                double ox = player.getX();
                double oy = player.getY();
                double oz = player.getZ();
                originWorld.playSound(null, ox, oy, oz, SoundEvents.ENTITY_PLAYER_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.0f);
                originWorld.spawnParticles((ParticleEffect)ParticleTypes.PORTAL, ox, oy + player.getRandom().nextDouble() * 2.0, oz, 32, 0.5, 0.5, 0.5, 0.05);
                player.teleport(targetWorld, loc.x, loc.y, loc.z, Collections.emptySet(), loc.yaw, loc.pitch, false);
                targetWorld.playSound(null, loc.x, loc.y, loc.z, SoundEvents.ENTITY_PLAYER_TELEPORT, SoundCategory.PLAYERS, 1.0f, 1.0f);
                targetWorld.spawnParticles((ParticleEffect)ParticleTypes.PORTAL, loc.x, loc.y + player.getRandom().nextDouble() * 2.0, loc.z, 32, 0.5, 0.5, 0.5, 0.05);
            }
        }
    }
}


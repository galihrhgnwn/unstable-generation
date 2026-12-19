/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.LivingEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import java.util.Collections;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LivingEntity.class})
public class MixinLivingEntity {
    @Inject(method={"method_6095"}, at={@At(value="RETURN")})
    private void unstableGen$onTryUseTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        ServerPlayer player;
        UUID uuid;
        LivingEntity entity;
        if (((Boolean)cir.getReturnValue()).booleanValue() && (entity = (LivingEntity)(Object)this) instanceof ServerPlayer && UnstableGenerationMod.TOTEM_STASIS_MAP.containsKey(uuid = (player = (ServerPlayer)entity).method_5667())) {
            ServerLevel targetWorld;
            UnstableGenerationMod.StasisLocation loc = UnstableGenerationMod.TOTEM_STASIS_MAP.remove(uuid);
            MinecraftServer server = UnstableGenerationMod.CACHED_SERVER;
            ServerLevel originWorld = player.method_51469();
            ServerLevel serverLevel = targetWorld = server != null ? server.method_3847(loc.worldKey) : null;
            if (targetWorld != null) {
                double ox = player.method_23317();
                double oy = player.method_23318();
                double oz = player.method_23321();
                originWorld.method_43128(null, ox, oy, oz, SoundEvents.field_46945, SoundSource.field_15248, 1.0f, 1.0f);
                originWorld.method_65096((ParticleOptions)ParticleTypes.field_11214, ox, oy + player.method_59922().method_43058() * 2.0, oz, 32, 0.5, 0.5, 0.5, 0.05);
                player.method_48105(targetWorld, loc.x, loc.y, loc.z, Collections.emptySet(), loc.yaw, loc.pitch, false);
                targetWorld.method_43128(null, loc.x, loc.y, loc.z, SoundEvents.field_46945, SoundSource.field_15248, 1.0f, 1.0f);
                targetWorld.method_65096((ParticleOptions)ParticleTypes.field_11214, loc.x, loc.y + player.method_59922().method_43058() * 2.0, loc.z, 32, 0.5, 0.5, 0.5, 0.05);
            }
        }
    }
}


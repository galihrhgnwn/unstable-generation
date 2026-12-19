/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.mob.MobEntity
 *  net.minecraft.entity.mob.RavagerEntity
 *  net.minecraft.entity.passive.TameableEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.unstablegeneration.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.RavagerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Entity.class})
public class MixinMobEntity {
    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void unstableGen$cancelFarlandsSpawns(CallbackInfo ci) {
        MobEntity mob;
        Entity entity = (Entity)(Object)this;
        if (!entity.getEntityWorld().isClient() && !UnstableConfig.getInstance().mobsSpawnFarlands && entity instanceof MobEntity && (Math.abs((mob = (MobEntity)entity).getX()) >= 1.255E7 || Math.abs(mob.getZ()) >= 1.255E7 || mob.getEntityWorld().getDimension().coordinateScale() == 8.0 && mob.getY() <= -100.0)) {
            boolean isTamed;
            boolean bl = isTamed = mob instanceof TameableEntity && ((TameableEntity)mob).isTamed();
            if (!(mob.hasCustomName() || isTamed || mob.isLeashed() || mob instanceof RavagerEntity && Math.abs(mob.getZ()) >= 1.26E7)) {
                mob.discard();
            }
        }
    }
}


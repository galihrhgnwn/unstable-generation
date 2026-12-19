/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.TamableAnimal
 *  net.minecraft.world.entity.monster.Ravager
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.unstablegeneration.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Ravager;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Entity.class})
public class MixinMobEntity {
    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void unstableGen$cancelFarlandsSpawns(CallbackInfo ci) {
        Mob mob;
        Entity entity = (Entity)(Object)this;
        if (!entity.level().isClientSide() && !UnstableConfig.getInstance().mobsSpawnFarlands && entity instanceof Mob && (Math.abs((mob = (Mob)entity).getX()) >= 1.255E7 || Math.abs(mob.getZ()) >= 1.255E7 || mob.level().dimensionType().coordinateScale() == 8.0 && mob.getY() <= -100.0)) {
            boolean isTamed;
            boolean bl = isTamed = mob instanceof TamableAnimal && ((TamableAnimal)mob).isTame();
            if (!(mob.hasCustomName() || isTamed || mob.isLeashed() || mob instanceof Ravager && Math.abs(mob.getZ()) >= 1.26E7)) {
                mob.discard();
            }
        }
    }
}


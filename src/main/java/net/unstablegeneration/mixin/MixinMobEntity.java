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
    @Inject(method={"method_5773"}, at={@At(value="HEAD")})
    private void unstableGen$cancelFarlandsSpawns(CallbackInfo ci) {
        MobEntity mob;
        Entity entity = (Entity)this;
        if (!entity.method_73183().method_8608() && !UnstableConfig.getInstance().mobsSpawnFarlands && entity instanceof MobEntity && (Math.abs((mob = (MobEntity)entity).method_23317()) >= 1.255E7 || Math.abs(mob.method_23321()) >= 1.255E7 || mob.method_73183().method_8597().comp_646() == 8.0 && mob.method_23318() <= -100.0)) {
            boolean isTamed;
            boolean bl = isTamed = mob instanceof TameableEntity && ((TameableEntity)mob).method_6181();
            if (!(mob.method_16914() || isTamed || mob.method_60953() || mob instanceof RavagerEntity && Math.abs(mob.method_23321()) >= 1.26E7)) {
                mob.method_31472();
            }
        }
    }
}


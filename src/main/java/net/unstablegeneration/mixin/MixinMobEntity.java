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
    @Inject(method={"method_5773"}, at={@At(value="HEAD")})
    private void unstableGen$cancelFarlandsSpawns(CallbackInfo ci) {
        Mob mob;
        Entity entity = (Entity)(Object)this;
        if (!entity.method_73183().method_8608() && !UnstableConfig.getInstance().mobsSpawnFarlands && entity instanceof Mob && (Math.abs((mob = (Mob)entity).method_23317()) >= 1.255E7 || Math.abs(mob.method_23321()) >= 1.255E7 || mob.method_73183().method_8597().comp_646() == 8.0 && mob.method_23318() <= -100.0)) {
            boolean isTamed;
            boolean bl = isTamed = mob instanceof TamableAnimal && ((TamableAnimal)mob).method_6181();
            if (!(mob.method_16914() || isTamed || mob.method_60953() || mob instanceof Ravager && Math.abs(mob.method_23321()) >= 1.26E7)) {
                mob.method_31472();
            }
        }
    }
}


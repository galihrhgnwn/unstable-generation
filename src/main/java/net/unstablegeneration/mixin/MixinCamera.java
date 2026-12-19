/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.enums.CameraSubmersionType
 *  net.minecraft.client.render.Camera
 *  net.minecraft.entity.Entity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Camera.class})
public class MixinCamera {
    @Inject(method={"method_19334"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$overrideSubmersion(CallbackInfoReturnable<CameraSubmersionType> cir) {
        double z;
        Camera camera = (Camera)this;
        Entity entity = camera.method_19331();
        if (entity != null && (z = entity.method_23321()) >= -200000.0 && z <= -100000.0) {
            cir.setReturnValue((Object)CameraSubmersionType.field_27888);
        }
    }
}


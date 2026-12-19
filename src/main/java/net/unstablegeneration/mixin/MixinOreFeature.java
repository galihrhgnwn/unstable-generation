/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Blocks
 *  net.minecraft.world.gen.feature.OreFeature
 *  net.minecraft.world.gen.feature.OreFeatureConfig
 *  net.minecraft.world.gen.feature.OreFeatureConfig$Target
 *  net.minecraft.world.gen.feature.util.FeatureContext
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import net.minecraft.block.Blocks;
import net.minecraft.world.gen.feature.OreFeature;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.feature.util.FeatureContext;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={OreFeature.class})
public class MixinOreFeature {
    @Inject(method={"method_13151"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$cancelAncientDebris(FeatureContext<OreFeatureConfig> context, CallbackInfoReturnable<Boolean> cir) {
        if (!UnstableConfig.getInstance().ancientDebris) {
            for (OreFeatureConfig.Target target : ((OreFeatureConfig)context.method_33656()).field_29063) {
                if (!target.field_29069.method_27852(Blocks.field_22109)) continue;
                cir.setReturnValue((Object)false);
                return;
            }
        }
    }
}


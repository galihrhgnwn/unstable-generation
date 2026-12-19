/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.world.WorldAccess
 *  net.minecraft.world.dimension.NetherPortal
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import java.util.Optional;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.dimension.NetherPortal;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={NetherPortal.class})
public class MixinNetherPortal {
    @Inject(method={"method_30485"}, at={@At(value="HEAD")}, cancellable=true)
    private static void unstableGen$preventChunklandsPortals(WorldAccess world, BlockPos pos, Direction.Axis axis, CallbackInfoReturnable<Optional<NetherPortal>> cir) {
        if (!UnstableConfig.getInstance().netherportalFarlands && pos.method_10260() >= 12650000 && pos.method_10260() < 12700000) {
            cir.setReturnValue(Optional.empty());
            return;
        }
    }
}


/*
 * Adapted for Minecraft 26.3+: OreFeature.place now takes the world gen
 * level, chunk generator, random source and block position directly instead
 * of a FeaturePlaceContext; target states are exposed by AbstractOreFeature.
 */
package net.unstablegeneration.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.AbstractOreFeature;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.unstablegeneration.UnstableConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={OreFeature.class})
public class MixinOreFeature {
    @Inject(method="place(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Z", at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$cancelAncientDebris(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!UnstableConfig.getInstance().ancientDebris) {
            for (BlockReplacement target : ((AbstractOreFeature)(Object)this).targetStates()) {
                if (target.state().is(Blocks.ANCIENT_DEBRIS)) {
                    cir.setReturnValue(false);
                    return;
                }
            }
        }
    }
}

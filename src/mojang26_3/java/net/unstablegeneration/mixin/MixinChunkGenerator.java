/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Holder
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.StructureManager
 *  net.minecraft.world.level.WorldGenLevel
 *  net.minecraft.world.level.biome.BiomeSource
 *  net.minecraft.world.level.biome.MultiNoiseBiomeSource
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.DoublePlantBlock
 *  net.minecraft.world.level.block.StairBlock
 *  net.minecraft.world.level.block.VegetationBlock
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.DoubleBlockHalf
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.chunk.ChunkAccess
 *  net.minecraft.world.level.chunk.ChunkGenerator
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.level.levelgen.structure.Structure
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.unstablegeneration.mixin;

import java.util.Collections;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.SpokelandsBridgesTerrain;
import net.unstablegeneration.SpokelandsSurfaceFunction;
import net.unstablegeneration.UnstableConfig;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.item.DyeColor;

@Mixin(value={ChunkGenerator.class}, priority=1001)
public class MixinChunkGenerator {
    private static final ConcurrentHashMap<Integer, BlockState[]> unstableGen$decaySourceCache = new ConcurrentHashMap();
    @Unique
    private Boolean unstableGen$isNether = null;

    private boolean unstableGen$isExposedToAir(ChunkAccess chunk, WorldGenLevel world, int gx, int gy, int gz, int topY) {
        if (gy >= topY) {
            return true;
        }
        int startX = chunk.getPos().getMinBlockX();
        int startZ = chunk.getPos().getMinBlockZ();
        int localX = gx - startX;
        int localZ = gz - startZ;
        BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
        if (chunk.getBlockState((BlockPos)checkPos.set(gx, gy + 1, gz)).isAir()) {
            return true;
        }
        try {
            if (localZ > 0 ? chunk.getBlockState((BlockPos)checkPos.set(gx, gy, gz - 1)).isAir() : world.getBlockState((BlockPos)checkPos.set(gx, gy, gz - 1)).isAir()) {
                return true;
            }
            if (localZ < 15 ? chunk.getBlockState((BlockPos)checkPos.set(gx, gy, gz + 1)).isAir() : world.getBlockState((BlockPos)checkPos.set(gx, gy, gz + 1)).isAir()) {
                return true;
            }
            if (localX < 15 ? chunk.getBlockState((BlockPos)checkPos.set(gx + 1, gy, gz)).isAir() : world.getBlockState((BlockPos)checkPos.set(gx + 1, gy, gz)).isAir()) {
                return true;
            }
            if (localX > 0 ? chunk.getBlockState((BlockPos)checkPos.set(gx - 1, gy, gz)).isAir() : world.getBlockState((BlockPos)checkPos.set(gx - 1, gy, gz)).isAir()) {
                return true;
            }
        }
        catch (Exception e) {
            return false;
        }
        return false;
    }

    @Unique
    private boolean isNetherGenerator() {
        if (this.unstableGen$isNether == null) {
            this.unstableGen$isNether = false;
            BiomeSource source = ((ChunkGenerator)(Object)(Object)this).getBiomeSource();
            if (source instanceof MultiNoiseBiomeSource) {
                MultiNoiseBiomeSource multi = (MultiNoiseBiomeSource)source;
                for (Holder b : multi.possibleBiomes()) {
                    if (!b.unwrapKey().isPresent() || !((ResourceKey)b.unwrapKey().get()).identifier().getPath().equals("nether_wastes")) continue;
                    this.unstableGen$isNether = true;
                    break;
                }
            }
        }
        return this.unstableGen$isNether;
    }

    @Inject(method={"applyBiomeDecoration"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$removeFurtherlandsFeatures(WorldGenLevel world, ChunkAccess chunk, StructureManager structureAccessor, CallbackInfo ci) {
        boolean hasWarpforest;
        int startZ = chunk.getPos().getMinBlockZ();
        long worldSeed = world.getSeed();
        boolean hasFlowerfield = startZ + 15 >= 12552000 && startZ < 12555000;
        boolean hasWartsfield = startZ + 15 >= 12556000 && startZ < 12558000;
        boolean hasWaveylands = startZ + 15 >= 12558000 && startZ < 12600000;
        boolean hasRavenger = startZ + 15 >= 12600000 && startZ < 12620000;
        boolean bl = hasWarpforest = startZ + 15 >= 12620000 && startZ < 12670000;
        if (hasFlowerfield || hasWartsfield || hasWaveylands || hasRavenger || hasWarpforest) {
            int botY = chunk.getMinY();
            int topY = botY + chunk.getHeight() - 1;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int x = 0; x < 16; ++x) {
                int gx = chunk.getPos().getMinBlockX() + x;
                for (int z = 0; z < 16; ++z) {
                    int gz = startZ + z;
                    if (gz >= 12552000 && gz < 12555000) {
                        double baseHeight = SpokelandsSurfaceFunction.getFlowerfieldBaseHeight(gx, gz);
                        double targetHeight = SpokelandsSurfaceFunction.getFlowerfieldSurfaceHeight(gx, gz);
                        int groundY = (int)Math.round(targetHeight);
                        boolean isMountain = targetHeight - baseHeight > 3.0;
                        for (int y = topY; y >= botY; --y) {
                            pos.set(x, y, z);
                            if (y > groundY) {
                                if (y == groundY + 1 && !isMountain) {
                                    long flowerHash = (long)gx * 31298711L ^ (long)gz * 116129781L;
                                    double frand = (double)(Math.abs(flowerHash) % 100L) / 100.0;
                                    if (frand < 0.75) {
                                        BlockState flower = frand < 0.25 ? Blocks.OXEYE_DAISY.defaultBlockState() : (frand < 0.5 ? Blocks.ALLIUM.defaultBlockState() : Blocks.DANDELION.defaultBlockState());
                                        chunk.setBlockState((BlockPos)pos, flower, 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                    continue;
                                }
                                chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                continue;
                            }
                            if (y == groundY) {
                                chunk.setBlockState((BlockPos)pos, Blocks.MOSS_BLOCK.defaultBlockState(), 0);
                                continue;
                            }
                            if (isMountain) {
                                if (y >= groundY - 15) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y >= botY + 5) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                                    continue;
                                }
                                chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                                continue;
                            }
                            if (y >= groundY - 3) {
                                chunk.setBlockState((BlockPos)pos, Blocks.DIRT.defaultBlockState(), 0);
                                continue;
                            }
                            if (y >= botY + 5) {
                                chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                                continue;
                            }
                            chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                        }
                    } else if (gz >= 12556000 && gz < 12558000) {
                        for (int y = topY; y >= botY; --y) {
                            pos.set(x, y, z);
                            BlockState treeState = MixinChunkGenerator.unstableGen$getWartsfieldTreeBlock(world, worldSeed, gx, y, gz);
                            if (treeState == null) continue;
                            chunk.setBlockState((BlockPos)pos, treeState, 0);
                        }
                    } else if (gz >= 12558000 && gz < 12600000) {
                        if (gz >= 12580000 && gz < 12590000) {
                            int dist = 12590000 - gz;
                            int wallY = -999;
                            if (dist > 0 && dist <= 25) {
                                wallY = (int)Math.round(MixinChunkGenerator.unstableGen$getRainbowHeight(gx, 12590000));
                            }
                            SpokelandsBridgesTerrain.ColumnState columnState = SpokelandsBridgesTerrain.getColumnState(gx, gz);
                            boolean[] wallLedgeCache = null;
                            if (dist > 0 && dist <= 25) {
                                wallLedgeCache = new boolean[topY - botY + 2];
                                int cx = Math.floorDiv(gx, 16);
                                int cyStart = Math.floorDiv(botY, 16);
                                int cyEnd = Math.floorDiv(wallY, 16);
                                for (int dx = -1; dx <= 1; ++dx) {
                                    int cellX = cx + dx;
                                    for (int cellY = cyStart - 1; cellY <= cyEnd + 1; ++cellY) {
                                        long cellHash = (long)cellX * 73856093L ^ (long)cellY * 19349663L ^ 0x270FL;
                                        Random lr = new Random(cellHash);
                                        int numLedgesInCell = 1 + lr.nextInt(3);
                                        for (int l = 0; l < numLedgesInCell; ++l) {
                                            int ledgeX = cellX * 16 + lr.nextInt(16);
                                            int ledgeTopY = cellY * 16 + lr.nextInt(16);
                                            if (ledgeTopY > wallY) continue;
                                            double bWidth = 3.0 + lr.nextDouble() * 6.0;
                                            double bDepth = 2.0 + lr.nextDouble() * 6.0;
                                            double bCorner = Math.min(bWidth, bDepth) * 0.5;
                                            double bBot = (double)ledgeTopY - (4.0 + lr.nextDouble() * 8.0);
                                            double ledgeCenterZ = 1.259E7;
                                            double dxDist = Math.abs((double)gx + 0.5 - (double)ledgeX);
                                            double dzDist = Math.abs((double)gz + 0.5 - ledgeCenterZ);
                                            if (!(dxDist < bWidth) || !(dzDist < bDepth)) continue;
                                            int startY = (int)Math.floor(bBot);
                                            int endY = ledgeTopY;
                                            if (startY < botY) {
                                                startY = botY;
                                            }
                                            if (endY > topY) {
                                                endY = topY;
                                            }
                                            for (int y = startY; y <= endY; ++y) {
                                                double currentW = bWidth;
                                                double currentD = bDepth;
                                                double drop = (double)y - bBot;
                                                double currentCorner = bCorner;
                                                if (drop < 5.0) {
                                                    double shrink = (5.0 - drop) * 0.7;
                                                    currentW = Math.max(0.5, currentW - shrink);
                                                    currentD = Math.max(0.5, currentD - shrink);
                                                    currentCorner = Math.min(currentW, currentD) * 0.5;
                                                }
                                                if (!(dxDist < currentW) || !(dzDist < currentD)) continue;
                                                double innerW = Math.max(0.0, currentW - currentCorner);
                                                double innerD = Math.max(0.0, currentD - currentCorner);
                                                if (dxDist > innerW && dzDist > innerD) {
                                                    double cdx2 = dxDist - innerW;
                                                    double cdz2 = dzDist - innerD;
                                                    if (!(cdx2 * cdx2 + cdz2 * cdz2 <= currentCorner * currentCorner)) continue;
                                                    wallLedgeCache[y - botY] = true;
                                                    continue;
                                                }
                                                wallLedgeCache[y - botY] = true;
                                            }
                                        }
                                    }
                                }
                                for (int y = botY; y <= wallY && y <= topY; ++y) {
                                    double smoothBulge = Math.sin((double)gx * 0.05) * 3.0 + Math.sin((double)y * 0.05) * 3.0 + Math.cos((double)(gx + y) * 0.03) * 4.0;
                                    if (!((double)dist <= smoothBulge)) continue;
                                    wallLedgeCache[y - botY] = true;
                                }
                            }
                            for (int y = topY; y >= botY; --y) {
                                boolean inLedge;
                                pos.set(x, y, z);
                                if (dist > 0 && dist <= 25 && y <= wallY && (inLedge = wallLedgeCache[y - botY])) {
                                    boolean blockAbove = false;
                                    if (y + 1 <= wallY && y + 1 - botY < wallLedgeCache.length) {
                                        blockAbove = wallLedgeCache[y + 1 - botY];
                                    }
                                    if (!blockAbove) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                                        continue;
                                    }
                                    if (y >= wallY - 3) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.DIRT.defaultBlockState(), 0);
                                        continue;
                                    }
                                    boolean deep = y < 0;
                                    long oreHash = (long)gx * 31298711L ^ (long)y * 999983L ^ (long)gz * 116129781L;
                                    long oreVal = Math.abs(oreHash) % 1000L;
                                    BlockState state = oreVal < 15L ? (deep ? Blocks.DEEPSLATE_COAL_ORE.defaultBlockState() : Blocks.COAL_ORE.defaultBlockState()) : (oreVal < 25L ? (deep ? Blocks.DEEPSLATE_IRON_ORE.defaultBlockState() : Blocks.IRON_ORE.defaultBlockState()) : (oreVal < 33L ? (deep ? Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState() : Blocks.COPPER_ORE.defaultBlockState()) : (oreVal < 37L ? (deep ? Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState() : Blocks.GOLD_ORE.defaultBlockState()) : (oreVal < 42L ? (deep ? Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState() : Blocks.REDSTONE_ORE.defaultBlockState()) : (oreVal < 44L ? (deep ? Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState() : Blocks.LAPIS_ORE.defaultBlockState()) : (oreVal < 46L && y < 16 ? (deep ? Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState()) : (deep ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState())))))));
                                    chunk.setBlockState((BlockPos)pos, state, 0);
                                    continue;
                                }
                                SpokelandsBridgesTerrain.generateBlock(chunk, pos, gx, y, gz, botY, topY, columnState);
                            }
                            continue;
                        }
                        if (gz >= 12590000 && gz < 12600000) {
                            double targetHeight = MixinChunkGenerator.unstableGen$getRainbowHeight(gx, gz);
                            int groundY = (int)Math.round(targetHeight);
                            for (int y = topY; y >= botY; --y) {
                                BlockState treeState;
                                pos.set(x, y, z);
                                BlockState blockState = treeState = gz < 12599970 ? MixinChunkGenerator.unstableGen$getRainbowTreeBlock(gx, y, gz, topY) : null;
                                if (treeState != null && y >= groundY) {
                                    chunk.setBlockState((BlockPos)pos, treeState, 0);
                                    continue;
                                }
                                if (y > groundY) {
                                    if (y == groundY + 1) {
                                        long flowerHash = (long)gx * 31298711L ^ (long)gz * 116129781L;
                                        double frand = (double)(Math.abs(flowerHash) % 100L) / 100.0;
                                        if (frand < 0.65) {
                                            if (frand < 0.4) {
                                                int flowerChoice = (int)(Math.abs(flowerHash) % 6L);
                                                BlockState flower = flowerChoice == 0 ? Blocks.ALLIUM.defaultBlockState() : (flowerChoice == 1 ? Blocks.TORCHFLOWER.defaultBlockState() : (flowerChoice == 2 ? Blocks.DANDELION.defaultBlockState() : (flowerChoice == 3 ? Blocks.POPPY.defaultBlockState() : (flowerChoice == 4 ? Blocks.OXEYE_DAISY.defaultBlockState() : Blocks.CORNFLOWER.defaultBlockState()))));
                                                chunk.setBlockState((BlockPos)pos, flower, 0);
                                                continue;
                                            }
                                            chunk.setBlockState((BlockPos)pos, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y == groundY) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y >= groundY - 3) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.DIRT.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y >= botY + 5) {
                                    boolean deep = y < 0;
                                    long oreHash = (long)gx * 31298711L ^ (long)y * 999983L ^ (long)gz * 116129781L;
                                    long oreVal = Math.abs(oreHash) % 1000L;
                                    BlockState state = oreVal < 15L ? (deep ? Blocks.DEEPSLATE_COAL_ORE.defaultBlockState() : Blocks.COAL_ORE.defaultBlockState()) : (oreVal < 25L ? (deep ? Blocks.DEEPSLATE_IRON_ORE.defaultBlockState() : Blocks.IRON_ORE.defaultBlockState()) : (oreVal < 33L ? (deep ? Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState() : Blocks.COPPER_ORE.defaultBlockState()) : (oreVal < 37L ? (deep ? Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState() : Blocks.GOLD_ORE.defaultBlockState()) : (oreVal < 42L ? (deep ? Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState() : Blocks.REDSTONE_ORE.defaultBlockState()) : (oreVal < 44L ? (deep ? Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState() : Blocks.LAPIS_ORE.defaultBlockState()) : (oreVal < 46L && y < 16 ? (deep ? Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState()) : (deep ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState())))))));
                                    chunk.setBlockState((BlockPos)pos, state, 0);
                                    continue;
                                }
                                chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                            }
                            continue;
                        }
                        if (gz < 12558200) {
                            double targetHeight = SpokelandsSurfaceFunction.getWaveylandsEntranceHeight(gx, gz);
                            int groundY = (int)Math.round(targetHeight);
                            for (int y = topY; y >= botY; --y) {
                                pos.set(x, y, z);
                                if (y > groundY) {
                                    if (y == groundY + 1) {
                                        long grassHash = (long)gx * 31298711L ^ (long)gz * 116129781L;
                                        double grand = (double)(Math.abs(grassHash) % 100L) / 100.0;
                                        if (grand < 0.6) {
                                            if (grand < 0.2) {
                                                chunk.setBlockState((BlockPos)pos, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                                continue;
                                            }
                                            if (y + 1 <= topY) {
                                                chunk.setBlockState((BlockPos)pos, (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.LOWER), 0);
                                                BlockPos above = pos.above();
                                                chunk.setBlockState(above, (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.UPPER), 0);
                                                continue;
                                            }
                                            chunk.setBlockState((BlockPos)pos, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y == groundY) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y >= groundY - 15) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.DIRT.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y >= botY + 5) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                                    continue;
                                }
                                chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                            }
                        } else if (gz < 12559000) {
                            int ribbonMin = 62;
                            int ribbonMax = Math.min(topY + 2, 300);
                            boolean[] ribbon = new boolean[ribbonMax - ribbonMin + 1];
                            for (int ry = ribbonMin; ry <= ribbonMax; ++ry) {
                                ribbon[ry - ribbonMin] = SpokelandsSurfaceFunction.isWaveylandsRibbon(gx, ry, gz);
                            }
                            for (int y = topY; y >= botY; --y) {
                                boolean inRibbon;
                                pos.set(x, y, z);
                                if (y <= 62) {
                                    if (y == 62) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                                        long grassHash = (long)gx * 31298711L ^ (long)gz * 116129781L;
                                        double grand = (double)(Math.abs(grassHash) % 100L) / 100.0;
                                        if (!(grand < 0.6)) continue;
                                        BlockPos above = pos.above();
                                        if (grand < 0.2) {
                                            chunk.setBlockState(above, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        if (above.getY() + 1 <= topY) {
                                            chunk.setBlockState(above, (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.LOWER), 0);
                                            chunk.setBlockState(above.above(), (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.UPPER), 0);
                                            continue;
                                        }
                                        chunk.setBlockState(above, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                        continue;
                                    }
                                    if (y >= 59) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.DIRT.defaultBlockState(), 0);
                                        continue;
                                    }
                                    if (y >= botY + 5) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                                    continue;
                                }
                                int ri = y - ribbonMin;
                                boolean bl2 = inRibbon = ri >= 0 && ri < ribbon.length && ribbon[ri];
                                if (inRibbon) {
                                    boolean hasAbove2;
                                    boolean hasAbove;
                                    boolean bl3 = hasAbove = ri + 1 < ribbon.length && ribbon[ri + 1];
                                    if (!hasAbove) {
                                        double mossNoise = GreatSeaTerrain.noise2D((double)gx * 0.03, (double)gz * 0.03, 987654L);
                                        if (mossNoise > 0.25) {
                                            chunk.setBlockState((BlockPos)pos, Blocks.MOSS_BLOCK.defaultBlockState(), 0);
                                        } else {
                                            chunk.setBlockState((BlockPos)pos, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                                        }
                                        long grassHash = (long)gx * 31298711L ^ (long)gz * 116129781L ^ (long)y * 987123L;
                                        double grand = (double)(Math.abs(grassHash) % 100L) / 100.0;
                                        if (!(grand < 0.6)) continue;
                                        BlockPos above = pos.above();
                                        if (grand < 0.2) {
                                            if (!chunk.getBlockState(above).isAir()) continue;
                                            chunk.setBlockState(above, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        if (above.getY() + 1 <= topY && chunk.getBlockState(above).isAir() && chunk.getBlockState(above.above()).isAir()) {
                                            chunk.setBlockState(above, (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.LOWER), 0);
                                            chunk.setBlockState(above.above(), (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.UPPER), 0);
                                            continue;
                                        }
                                        if (!chunk.getBlockState(above).isAir()) continue;
                                        chunk.setBlockState(above, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                        continue;
                                    }
                                    boolean bl4 = hasAbove2 = ri + 2 < ribbon.length && ribbon[ri + 2];
                                    if (!hasAbove2) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.DIRT.defaultBlockState(), 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                                    continue;
                                }
                                BlockState bs = chunk.getBlockState((BlockPos)pos);
                                if (bs.is(Blocks.SHORT_GRASS) || bs.is(Blocks.TALL_GRASS)) continue;
                                chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            }
                        } else {
                            double largeHills = Math.sin((double)gx * 0.015) * Math.sin((double)gz * 0.015) * 8.0;
                            double mediumHills = Math.sin((double)gx * 0.04) * Math.cos((double)gz * 0.04) * 4.0;
                            double smallHills = Math.cos((double)gx * 0.08) * Math.sin((double)gz * 0.08) * 1.5;
                            double targetHeight = 62.0 + largeHills + mediumHills + smallHills;
                            int groundY = (int)Math.round(targetHeight);
                            double largeEntrance = Math.sin(0.0) * Math.sin(188392.5) * 8.0;
                            double mediumEntrance = Math.sin(0.0) * Math.cos(502380.0) * 4.0;
                            double smallEntrance = Math.cos(0.0) * Math.sin(1004760.0) * 1.5;
                            int entranceY = (int)Math.round(62.0 + largeEntrance + mediumEntrance + smallEntrance);
                            boolean inOuterWall = gx >= -1 && gx <= 3 && gz >= 12559499 && gz <= 12559503;
                            boolean inInterior = gx >= 0 && gx <= 2 && gz >= 12559500 && gz <= 12559502;
                            for (int y = topY; y >= botY; --y) {
                                pos.set(x, y, z);
                                if (inOuterWall && y >= -63 && y <= topY) {
                                    if (y > entranceY) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                        continue;
                                    }
                                    if (y == entranceY) {
                                        if (gx == 0 && gz == 12559500) {
                                            chunk.setBlockState((BlockPos)pos, Blocks.PALE_OAK_TRAPDOOR.defaultBlockState(), 0);
                                            continue;
                                        }
                                        chunk.setBlockState((BlockPos)pos, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                                        continue;
                                    }
                                    if (y >= entranceY - 2) {
                                        if (inInterior) {
                                            boolean inPillar;
                                            boolean bl5 = inPillar = gx == 1 && gz == 12559501;
                                            if (inPillar) {
                                                chunk.setBlockState((BlockPos)pos, Blocks.STONE_BRICKS.defaultBlockState(), 0);
                                                continue;
                                            }
                                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                            continue;
                                        }
                                        chunk.setBlockState((BlockPos)pos, Blocks.STONE_BRICKS.defaultBlockState(), 0);
                                        continue;
                                    }
                                    if (inInterior) {
                                        boolean inPillar;
                                        if (y == -63) {
                                            chunk.setBlockState((BlockPos)pos, Blocks.STONE_BRICKS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        boolean bl6 = inPillar = gx == 1 && gz == 12559501;
                                        if (inPillar) {
                                            chunk.setBlockState((BlockPos)pos, Blocks.STONE_BRICKS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        int i = -1;
                                        Direction dir = null;
                                        if (gz == 12559500) {
                                            if (gx == 0) {
                                                i = 0;
                                                dir = Direction.WEST;
                                            } else if (gx == 1) {
                                                i = 1;
                                                dir = Direction.WEST;
                                            } else if (gx == 2) {
                                                i = 2;
                                                dir = Direction.NORTH;
                                            }
                                        } else if (gx == 2) {
                                            if (gz == 12559501) {
                                                i = 3;
                                                dir = Direction.NORTH;
                                            } else if (gz == 12559502) {
                                                i = 4;
                                                dir = Direction.EAST;
                                            }
                                        } else if (gz == 12559502) {
                                            if (gx == 1) {
                                                i = 5;
                                                dir = Direction.EAST;
                                            } else if (gx == 0) {
                                                i = 6;
                                                dir = Direction.SOUTH;
                                            }
                                        } else if (gx == 0 && gz == 12559501) {
                                            i = 7;
                                            dir = Direction.SOUTH;
                                        }
                                        if (i != -1) {
                                            int stepsFromTop = entranceY - 3 - y;
                                            int posInLoop = (stepsFromTop % 8 + 8) % 8;
                                            if (posInLoop == i) {
                                                chunk.setBlockState((BlockPos)pos, (BlockState)Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue((Property)StairBlock.FACING, (Comparable)dir), 0);
                                                continue;
                                            }
                                            if (i % 2 == 1 && posInLoop == (i + 1) % 8) {
                                                chunk.setBlockState((BlockPos)pos, Blocks.STONE_BRICKS.defaultBlockState(), 0);
                                                continue;
                                            }
                                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                            continue;
                                        }
                                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                        continue;
                                    }
                                    if (gx == 0 && gz == 12559503 && (y == -62 || y == -61)) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.STONE_BRICKS.defaultBlockState(), 0);
                                    continue;
                                }
                                if (gz >= 12559000 && gz < 12570000 && y >= -63 && y <= 40) {
                                    double n2;
                                    double n1;
                                    double combined;
                                    double distToDoor = Math.sqrt(Math.pow(gx - 0, 2.0) + Math.pow(gz - 12559503, 2.0));
                                    int localFloorY = -63;
                                    if (distToDoor > 6.0) {
                                        double n22;
                                        double n12 = GreatSeaTerrain.noise2D((double)gx * 0.02, (double)gz * 0.02, 12345L);
                                        combined = (n12 + 0.5) * 4.0 + (n22 = GreatSeaTerrain.noise2D((double)gx * 0.08, (double)gz * 0.08, 54321L)) * 1.5;
                                        if (combined > 0.0) {
                                            localFloorY = -63 + (int)Math.round(combined);
                                        }
                                    } else if (distToDoor > 3.0 && (combined = ((n1 = GreatSeaTerrain.noise2D((double)gx * 0.02, (double)gz * 0.02, 12345L)) + 0.5) * 4.0 + (n2 = GreatSeaTerrain.noise2D((double)gx * 0.08, (double)gz * 0.08, 54321L)) * 1.5) > 0.0) {
                                        double blend = (distToDoor - 3.0) / 3.0;
                                        localFloorY = -63 + (int)Math.round(combined * blend);
                                    }
                                    if (y <= localFloorY) {
                                        double mixNoise;
                                        if (y == localFloorY) {
                                            mixNoise = GreatSeaTerrain.noise2D((double)gx * 0.1, (double)gz * 0.1, 54321L);
                                            if (mixNoise > -0.2) {
                                                chunk.setBlockState((BlockPos)pos, Blocks.MUD.defaultBlockState(), 0);
                                                continue;
                                            }
                                            if (mixNoise > -0.5) {
                                                chunk.setBlockState((BlockPos)pos, Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(), 0);
                                                continue;
                                            }
                                            chunk.setBlockState((BlockPos)pos, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        mixNoise = GreatSeaTerrain.noise2D((double)gx * 0.1, (double)gz * 0.1, 12345L);
                                        if (mixNoise > 0.0) {
                                            chunk.setBlockState((BlockPos)pos, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        chunk.setBlockState((BlockPos)pos, Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(), 0);
                                        continue;
                                    }
                                    double freq = 0.012;
                                    double n13 = GreatSeaTerrain.noise3D((double)gx * freq, (double)y * freq, (double)gz * freq, 123L);
                                    double n23 = GreatSeaTerrain.noise3D((double)gx * freq, (double)y * freq, (double)gz * freq, 456L);
                                    double distSq1 = n13 * n13 + n23 * n23;
                                    double n3 = GreatSeaTerrain.noise3D((double)gx * freq, (double)y * freq, (double)gz * freq, 111L);
                                    double n4 = GreatSeaTerrain.noise3D((double)gx * freq, (double)y * freq, (double)gz * freq, 222L);
                                    double distSq2 = n3 * n3 + n4 * n4;
                                    double thickNoise = GreatSeaTerrain.noise3D((double)gx * 0.01, (double)y * 0.01, (double)gz * 0.01, 789L);
                                    double threshold = 0.0069 + thickNoise * 0.0035;
                                    if ((distSq1 < threshold || distSq2 < threshold) && distToDoor > 4.0) {
                                        double blockNoise = GreatSeaTerrain.noise3D((double)gx * 0.1, (double)y * 0.1, (double)gz * 0.1, 999L);
                                        BlockState nState = blockNoise > 0.4 ? Blocks.MUD.defaultBlockState() : (blockNoise > 0.1 ? Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState() : (blockNoise > -0.2 ? Blocks.DEEPSLATE_BRICKS.defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState()));
                                        chunk.setBlockState((BlockPos)pos, nState, 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                    continue;
                                }
                                BlockState treeState = MixinChunkGenerator.unstableGen$getDarkforestTreeBlock(world, worldSeed, gx, y, gz);
                                if (treeState != null && y >= groundY) {
                                    chunk.setBlockState((BlockPos)pos, treeState, 0);
                                    continue;
                                }
                                if (y > groundY) {
                                    if (y == groundY + 1) {
                                        long grassHash = (long)gx * 31298711L ^ (long)gz * 116129781L;
                                        double grand = (double)(Math.abs(grassHash) % 100L) / 100.0;
                                        if (grand < 0.6) {
                                            if (grand < 0.2) {
                                                chunk.setBlockState((BlockPos)pos, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                                continue;
                                            }
                                            if (y + 1 <= topY) {
                                                chunk.setBlockState((BlockPos)pos, (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.LOWER), 0);
                                                BlockPos above = pos.above();
                                                chunk.setBlockState(above, (BlockState)Blocks.TALL_GRASS.defaultBlockState().setValue((Property)DoublePlantBlock.HALF, (Comparable)DoubleBlockHalf.UPPER), 0);
                                                continue;
                                            }
                                            chunk.setBlockState((BlockPos)pos, Blocks.SHORT_GRASS.defaultBlockState(), 0);
                                            continue;
                                        }
                                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                        continue;
                                    }
                                    chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y == groundY) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y >= groundY - 15) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.DIRT.defaultBlockState(), 0);
                                    continue;
                                }
                                if (y >= botY + 5) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                                    continue;
                                }
                                chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                            }
                        }
                    }
                    if (gz >= 12600000 && gz < 12620000) {
                        double targetHeight = MixinChunkGenerator.unstableGen$getRavengerHeight(gx, gz);
                        int groundY = (int)Math.round(targetHeight);
                        double mountainTopY = MixinChunkGenerator.unstableGen$getMountainHeight(gx, gz);
                        for (int y = topY; y >= botY; --y) {
                            pos.set(x, y, z);
                            if (gz >= 12600700 && gz <= 12600900) {
                                double fade = 1.0;
                                if (gz < 12600750) {
                                    fade = (double)(gz - 12600700) / 50.0;
                                } else if (gz > 12600850) {
                                    fade = (double)(12600900 - gz) / 50.0;
                                }
                                if (fade > 0.0) {
                                    double targetRoofY = Math.min(265.0, (double)topY - 15.0);
                                    double roofBase = targetRoofY + Math.sin((double)gx * 0.06) * Math.cos((double)gz * 0.06) * 10.0 + Math.cos((double)gx * 0.03) * 6.0;
                                    double thickness = (6.0 + Math.sin((double)gx * 0.04) * 3.0) * fade;
                                    int rLow = (int)Math.round(roofBase - thickness / 2.0);
                                    int rHigh = (int)Math.round(roofBase + thickness / 2.0);
                                    if (y >= rLow && y <= rHigh) {
                                        chunk.setBlockState((BlockPos)pos, Blocks.RED_SANDSTONE.defaultBlockState(), 0);
                                        continue;
                                    }
                                }
                            }
                            if (mountainTopY > 0.0 && y >= groundY && (double)y <= mountainTopY) {
                                chunk.setBlockState((BlockPos)pos, MixinChunkGenerator.unstableGen$getMountainBlock(gx, y, gz), 0);
                                continue;
                            }
                            if (y > groundY) {
                                chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                continue;
                            }
                            if (y == groundY) {
                                long surfaceHash = (long)gx * 739391L ^ (long)gz * 91873111L;
                                if (Math.abs(surfaceHash) % 2L == 0L) {
                                    chunk.setBlockState((BlockPos)pos, Blocks.RED_SAND.defaultBlockState(), 0);
                                    continue;
                                }
                                chunk.setBlockState((BlockPos)pos, Blocks.RED_SANDSTONE.defaultBlockState(), 0);
                                continue;
                            }
                            if (y >= groundY - 4) {
                                chunk.setBlockState((BlockPos)pos, Blocks.RED_SANDSTONE.defaultBlockState(), 0);
                                continue;
                            }
                            if (y >= botY + 5) {
                                boolean deep = y < 0;
                                long oreHash = (long)gx * 31298711L ^ (long)y * 999983L ^ (long)gz * 116129781L;
                                long oreVal = Math.abs(oreHash) % 1000L;
                                BlockState state = oreVal < 15L ? (deep ? Blocks.DEEPSLATE_COAL_ORE.defaultBlockState() : Blocks.COAL_ORE.defaultBlockState()) : (oreVal < 25L ? (deep ? Blocks.DEEPSLATE_IRON_ORE.defaultBlockState() : Blocks.IRON_ORE.defaultBlockState()) : (oreVal < 33L ? (deep ? Blocks.DEEPSLATE_COPPER_ORE.defaultBlockState() : Blocks.COPPER_ORE.defaultBlockState()) : (oreVal < 37L ? (deep ? Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState() : Blocks.GOLD_ORE.defaultBlockState()) : (oreVal < 42L ? (deep ? Blocks.DEEPSLATE_REDSTONE_ORE.defaultBlockState() : Blocks.REDSTONE_ORE.defaultBlockState()) : (oreVal < 44L ? (deep ? Blocks.DEEPSLATE_LAPIS_ORE.defaultBlockState() : Blocks.LAPIS_ORE.defaultBlockState()) : (oreVal < 46L && y < 16 ? (deep ? Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState() : Blocks.DIAMOND_ORE.defaultBlockState()) : (deep ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState())))))));
                                chunk.setBlockState((BlockPos)pos, state, 0);
                                continue;
                            }
                            chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                        }
                    }
                    if (gz < 12620000 || gz >= 12670000) continue;
                    double targetHeight = MixinChunkGenerator.unstableGen$getWarpforestHeight(gx, gz);
                    int groundY = (int)Math.round(targetHeight);
                    for (int y = topY; y >= botY; --y) {
                        pos.set(x, y, z);
                        BlockState treeState = MixinChunkGenerator.unstableGen$getWarpforestTreeBlock(worldSeed, gx, y, gz);
                        if (treeState != null) {
                            chunk.setBlockState((BlockPos)pos, treeState, 0);
                            continue;
                        }
                        if (y > groundY) {
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            continue;
                        }
                        if (y == groundY) {
                            BlockState groundDecor = MixinChunkGenerator.unstableGen$getWarpforestGroundBlock(worldSeed, gx, gz);
                            if (groundDecor != null) {
                                chunk.setBlockState((BlockPos)pos, groundDecor, 0);
                                continue;
                            }
                            chunk.setBlockState((BlockPos)pos, Blocks.WARPED_NYLIUM.defaultBlockState(), 0);
                            long plantHash = worldSeed ^ (long)gx * 739391L ^ (long)gz * 91873111L;
                            double prand = (double)(Math.abs(plantHash) % 100L) / 100.0;
                            if (!(prand < 0.12) || MixinChunkGenerator.unstableGen$getWarpforestTreeBlock(worldSeed, gx, y + 1, gz) != null) continue;
                            pos.set(x, y + 1, z);
                            if (prand < 0.08) {
                                chunk.setBlockState((BlockPos)pos, Blocks.WARPED_ROOTS.defaultBlockState(), 0);
                                continue;
                            }
                            chunk.setBlockState((BlockPos)pos, Blocks.WARPED_FUNGUS.defaultBlockState(), 0);
                            continue;
                        }
                        if (y >= groundY - 4) {
                            chunk.setBlockState((BlockPos)pos, Blocks.NETHERRACK.defaultBlockState(), 0);
                            continue;
                        }
                        if (y >= botY + 5) {
                            chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                            continue;
                        }
                        chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                    }
                }
            }
            BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
            for (int x = 0; x < 16; ++x) {
                int gx = chunk.getPos().getMinBlockX() + x;
                for (int z = 0; z < 16; ++z) {
                    int gz = startZ + z;
                    if (gz < 12558000 || gz >= 12600000 || gz >= 12580000 && gz < 12600000) continue;
                    for (int y = topY; y >= botY; --y) {
                        pos2.set(x, y, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pos2);
                        if (!bs.is(Blocks.DIRT) && !bs.is(Blocks.STONE) || !this.unstableGen$isExposedToAir(chunk, world, gx, y, gz, topY)) continue;
                        chunk.setBlockState((BlockPos)pos2, Blocks.GRASS_BLOCK.defaultBlockState(), 0);
                    }
                }
            }
            if (startZ + 15 >= 12580000 && startZ < 12590000) {
                SpokelandsBridgesTerrain.generateHouses(world, chunk);
            }
            ci.cancel();
            return;
        }
        if (startZ + 15 >= 12552000 && startZ < 12670000 && (startZ + 15 < 12556000 || startZ >= 12558000)) {
            ci.cancel();
            return;
        }
        if (chunk.getPos().getMinBlockX() >= 12575000 && chunk.getPos().getMinBlockX() < 12580000) {
            int botY = chunk.getMinY();
            int topY = botY + chunk.getHeight() - 1;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    boolean isExposed = true;
                    for (int y = topY; y >= botY; --y) {
                        pos.set(x, y, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        if (bs.is(Blocks.WATER) || bs.is(Blocks.LAVA)) {
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            bs = Blocks.AIR.defaultBlockState();
                        }
                        if (bs.isAir() || bs.getBlock() instanceof VegetationBlock) {
                            if (!isExposed) {
                                chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                                continue;
                            }
                            isExposed = true;
                            if (bs.isAir()) continue;
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            continue;
                        }
                        if (isExposed) {
                            chunk.setBlockState((BlockPos)pos, Blocks.SNOW_BLOCK.defaultBlockState(), 0);
                            isExposed = false;
                            continue;
                        }
                        chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                    }
                }
            }
            ci.cancel();
        }
        if (chunk.getPos().getMinBlockX() >= 12630000 && chunk.getPos().getMinBlockX() < 12650000) {
            ci.cancel();
        }
        if (chunk.getPos().getMinBlockX() >= 12800902) {
            int startX = chunk.getPos().getMinBlockX();
            if (startX == 12803488 && startZ == 17550816) {
                UnstableGenerationMod.SERVER_TASKS.offer(() -> {
                    ServerLevel w;
                    MinecraftServer server = UnstableGenerationMod.CACHED_SERVER;
                    if (server != null && (w = server.getLevel(Level.OVERWORLD)) != null) {
                        String cmd = "place structure minecraft:desert_pyramid 12803498 102 17550821";
                        try {
                            server.getCommands().getDispatcher().execute(cmd, server.createCommandSourceStack().withLevel(w).withSuppressedOutput());
                        }
                        catch (Exception e) {
                            UnstableGenerationMod.LOGGER.error("Failed to place pyramid at 12803498 102 17550821", (Throwable)e);
                        }
                    }
                });
            }
            if (startX >= 12801940) {
                int botY = chunk.getMinY();
                int topY = botY + chunk.getHeight() - 1;
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                for (int x = 0; x < 16; ++x) {
                    BlockState bs;
                    int y;
                    int z;
                    int gx = startX + x;
                    if (gx >= 12802100) {
                        for (z = 0; z < 16; ++z) {
                            for (y = botY; y <= topY; ++y) {
                                pos.set(x, y, z);
                                bs = chunk.getBlockState((BlockPos)pos);
                                if (!bs.is(Blocks.WATER) && !bs.is(Blocks.LAVA)) continue;
                                chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            }
                        }
                        continue;
                    }
                    for (z = 0; z < 16; ++z) {
                        for (y = botY; y <= topY; ++y) {
                            pos.set(x, y, z);
                            bs = chunk.getBlockState((BlockPos)pos);
                            if (y >= 60 && y <= 62) {
                                if (bs.is(Blocks.WATER)) continue;
                                chunk.setBlockState((BlockPos)pos, Blocks.WATER.defaultBlockState(), 0);
                                continue;
                            }
                            if (bs.isAir()) continue;
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                        }
                    }
                }
            }
            ci.cancel();
        }
    }

    @Inject(method={"applyBiomeDecoration"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$removeConfigStructures(WorldGenLevel world, ChunkAccess chunk, StructureManager structureAccessor, CallbackInfo ci) {
        int startZ = chunk.getPos().getMinBlockZ();
        if (startZ + 15 >= 12580000 && startZ < 12590000) {
            return;
        }
        UnstableConfig cfg = UnstableConfig.getInstance();
        if (!cfg.removeVillages) {
            return;
        }
        boolean shouldWipe = false;
        for (Map.Entry entry : chunk.getAllStarts().entrySet()) {
            Structure structure = (Structure)entry.getKey();
            String id = BuiltInRegistries.STRUCTURE_TYPE.getKey(structure.type()).toString();
            if (!cfg.removeVillages || !id.contains("village")) continue;
            shouldWipe = true;
            break;
        }
        if (shouldWipe) {
            chunk.setAllStarts(Collections.emptyMap());
            chunk.setAllReferences(Collections.emptyMap());
        }
    }

    @Inject(method={"applyBiomeDecoration"}, at={@At(value="RETURN")})
    private void unstableGen$vaultCleanup(WorldGenLevel world, ChunkAccess chunk, StructureManager structureAccessor, CallbackInfo ci) {
        UnstableConfig cfg = UnstableConfig.getInstance();
        if (!cfg.removeOminousVaults && !cfg.removeVaults) {
            return;
        }
        int botY = chunk.getMinY();
        int topY = botY + chunk.getHeight() - 1;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; ++x) {
            for (int z = 0; z < 16; ++z) {
                for (int y = botY; y <= topY; ++y) {
                    pos.set(x, y, z);
                    BlockState bs = chunk.getBlockState((BlockPos)pos);
                    if (!bs.is(Blocks.VAULT)) continue;
                    boolean isOminous = bs.toString().contains("ominous=true");
                    if (cfg.removeVaults) {
                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                        continue;
                    }
                    if (!cfg.removeOminousVaults || !isOminous) continue;
                    chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                }
            }
        }
    }

    @Inject(method={"applyBiomeDecoration"}, at={@At(value="HEAD")}, cancellable=true)
    private void unstableGen$beachStructureCleanup(WorldGenLevel world, ChunkAccess chunk, StructureManager structureAccessor, CallbackInfo ci) {
        boolean isSpokelandsBridges;
        int startX = chunk.getPos().getMinBlockX();
        int startZ = chunk.getPos().getMinBlockZ();
        boolean inXDonut = (double)startX >= -1000821.0 && (double)startX <= -250000.0;
        boolean inZDonut = (double)startZ >= -350821.0 && (double)startZ <= 350821.0;
        boolean isXBeach = inXDonut && inZDonut && ((double)startX >= -250821.0 || (double)startX <= -1000000.0);
        boolean isZBeach = inXDonut && inZDonut && ((double)startZ <= -350000.0 || (double)startZ >= 350000.0);
        boolean isRepeatingFarlands = startX >= 12580000 && startX < 12600000;
        boolean isSpokelands = startZ + 15 >= 12552000 && startZ < 12600000;
        boolean bl = isSpokelandsBridges = startZ + 15 >= 12580000 && startZ < 12590000;
        if (isXBeach || isZBeach || isRepeatingFarlands || isSpokelands && !isSpokelandsBridges) {
            chunk.setAllStarts(Collections.emptyMap());
            chunk.setAllReferences(Collections.emptyMap());
        }
    }

    @Inject(method={"applyBiomeDecoration"}, at={@At(value="RETURN")})
    private void unstableGen$farlandsPostFeatureCleanup(WorldGenLevel world, ChunkAccess chunk, StructureManager structureAccessor, CallbackInfo ci) {
        int x;
        int gz;
        int z;
        int x2;
        BlockPos.MutableBlockPos pos;
        int startX = chunk.getPos().getMinBlockX();
        int startZ = chunk.getPos().getMinBlockZ();
        int botY = chunk.getMinY();
        int topY = botY + chunk.getHeight() - 1;
        if (botY <= -100) {
            pos = new BlockPos.MutableBlockPos();
            for (x2 = 0; x2 < 16; ++x2) {
                int gx = startX + x2;
                for (z = 0; z < 16; ++z) {
                    int y;
                    gz = startZ + z;
                    double soulNoise = GreatSeaTerrain.noise2D((double)gx / 30.0, (double)gz / 30.0, 4444L);
                    boolean soul = soulNoise > 0.65;
                    BlockState base = soul ? Blocks.SOUL_SAND.defaultBlockState() : Blocks.MUD.defaultBlockState();
                    for (y = botY; y <= -508; ++y) {
                        pos.set(x2, y, z);
                        if (chunk.getBlockState((BlockPos)pos).is(Blocks.BEDROCK)) continue;
                        chunk.setBlockState((BlockPos)pos, Blocks.BEDROCK.defaultBlockState(), 0);
                    }
                    for (y = -507; y <= -480; ++y) {
                        pos.set(x2, y, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        if (!bs.isAir() && !bs.is(Blocks.LAVA) && !bs.is(Blocks.WATER)) continue;
                        chunk.setBlockState((BlockPos)pos, base, 0);
                    }
                }
            }
        }
        if (startX == 12799984) {
            int cz = Math.floorDiv(startZ, 16);
            BlockState[] cache = new BlockState[256 * chunk.getHeight()];
            BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
            for (x = 0; x < 16; ++x) {
                for (int z2 = 0; z2 < 16; ++z2) {
                    for (int y = botY; y <= topY; ++y) {
                        pos2.set(x, y, z2);
                        int idx = x | z2 << 4 | y - botY << 8;
                        cache[idx] = chunk.getBlockState((BlockPos)pos2);
                    }
                }
            }
            unstableGen$decaySourceCache.put(cz, cache);
        }
        if (startX >= 12800000 && startX < 12802000) {
            pos = new BlockPos.MutableBlockPos();
            int cz = Math.floorDiv(startZ, 16);
            BlockState[] cache = unstableGen$decaySourceCache.get(cz);
            if (cache == null && startX >= 12800800) {
                long deadline = System.currentTimeMillis() + 2000L;
                while (cache == null && System.currentTimeMillis() < deadline) {
                    try {
                        Thread.sleep(10L);
                    }
                    catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    cache = unstableGen$decaySourceCache.get(cz);
                }
            }
            for (x = 0; x < 16; ++x) {
                int gx = startX + x;
                int srcGx = 12799984 + x;
                for (int z3 = 0; z3 < 16; ++z3) {
                    int gz2 = startZ + z3;
                    double fadeAlpha = ((double)gx - 1.28008E7) / 1200.0;
                    fadeAlpha = Math.max(0.0, Math.min(1.0, fadeAlpha));
                    double cellSizeD = Math.pow(32.0, fadeAlpha);
                    int cellSize = Math.max(1, (int)cellSizeD);
                    double steepness = fadeAlpha * fadeAlpha * 2.5;
                    int fallbackSurfY = -999;
                    BlockState topBlock = Blocks.GRASS_BLOCK.defaultBlockState();
                    BlockState fillBlock = Blocks.STONE.defaultBlockState();
                    if (cache == null) {
                        int czDecay = Math.floorDiv(gz2, 16);
                        long hd = 0x78B5A92462B4FL ^ (long)czDecay * 2246822519L;
                        hd ^= hd >>> 17;
                        hd *= -4658895280553007687L;
                        hd ^= hd >>> 31;
                        hd *= -7723592293110705685L;
                        hd ^= hd >>> 33;
                        double tH = (double)(hd & Integer.MAX_VALUE) / 2.147483647E9;
                        double pillarTop = 200.0 + tH * 30.0;
                        double rand1 = (double)(hd & 0xFFFFL) / 65535.0;
                        double rand2 = (double)(hd >> 16 & 0xFFFFL) / 65535.0;
                        double rand3 = (double)(hd >> 32 & 0xFFFFL) / 65535.0;
                        double rand4 = (double)(hd >> 48 & 0xFFFFL) / 65535.0;
                        double f1 = 0.04 + rand1 * 0.06;
                        double a1 = 4.0 + rand2 * 15.0;
                        double f2 = 0.15 + rand3 * 0.1;
                        double a2 = 1.0 + rand4 * 5.0;
                        double px1 = rand2 * 100.0;
                        double pz1 = rand3 * 100.0;
                        double px2 = rand4 * 100.0;
                        double pz2 = rand1 * 100.0;
                        double tNoise = a1 * Math.sin(((double)srcGx + px1) * f1) * Math.cos(((double)gz2 + pz1) * f1) + a2 * Math.sin(((double)srcGx + px2) * f2) * Math.cos(((double)gz2 + pz2) * f2);
                        int archetype = (int)(rand1 * 5.0);
                        if (archetype == 0) {
                            tNoise *= 0.3;
                        } else if (archetype == 1) {
                            tNoise = tNoise * 2.5 + 5.0;
                        } else if (archetype == 2) {
                            tNoise = -Math.abs(tNoise) * 2.0;
                        } else if (archetype == 3) {
                            tNoise *= 1.2;
                        } else {
                            double f3 = 0.4 + rand1 * 0.2;
                            double a3 = 3.0 + rand2 * 3.0;
                            tNoise += a3 * Math.sin(((double)srcGx + px1) * f3) * Math.cos(((double)gz2 + pz1) * f3);
                        }
                        double terrainHeight = pillarTop + tNoise;
                        int patternZ = Math.floorMod(czDecay, 3);
                        if (patternZ == 2) {
                            int localZ = gz2 - czDecay * 16;
                            terrainHeight -= (double)(15 - localZ) * 2.5;
                        }
                        fallbackSurfY = (int)terrainHeight;
                        int biomeIdx = (int)(Math.abs(hd) % 20L);
                        if (biomeIdx == 8) {
                            topBlock = Blocks.SAND.defaultBlockState();
                            fillBlock = Blocks.SANDSTONE.defaultBlockState();
                        } else if (biomeIdx == 9 || biomeIdx == 19) {
                            topBlock = Blocks.RED_SAND.defaultBlockState();
                            fillBlock = Blocks.TERRACOTTA.defaultBlockState();
                        } else if (biomeIdx == 5 || biomeIdx == 6) {
                            topBlock = Blocks.SNOW_BLOCK.defaultBlockState();
                        } else if (biomeIdx == 17) {
                            topBlock = Blocks.MYCELIUM.defaultBlockState();
                        }
                    }
                    for (int y = botY; y <= topY; ++y) {
                        double rand;
                        BlockState srcBs;
                        pos.set(x, y, z3);
                        if (cache != null) {
                            int idx = x | z3 << 4 | y - botY << 8;
                            srcBs = cache[idx];
                        } else {
                            srcBs = y <= fallbackSurfY ? (y == fallbackSurfY ? topBlock : (y >= fallbackSurfY - 4 ? fillBlock : Blocks.STONE.defaultBlockState())) : Blocks.AIR.defaultBlockState();
                        }
                        if (srcBs == null) {
                            srcBs = Blocks.AIR.defaultBlockState();
                        }
                        if (srcBs.is(Blocks.LAVA)) {
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            continue;
                        }
                        if (srcBs.isAir()) {
                            if (chunk.getBlockState((BlockPos)pos).isAir()) continue;
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            continue;
                        }
                        int modX = Math.floorMod(gx, cellSize);
                        int modZ = Math.floorMod(gz2, cellSize);
                        int modY = Math.floorMod(y, cellSize);
                        int distX = Math.min(modX, cellSize - modX);
                        int distZ = Math.min(modZ, cellSize - modZ);
                        int distY = Math.min(modY, cellSize - modY);
                        int chebDist = Math.max(distX, Math.max(distY, distZ));
                        double survivalProb = Math.max(0.0, 1.0 - (double)chebDist * steepness);
                        long bh = (long)gx * 73856093L ^ (long)y * 19349663L ^ (long)gz2 * 83492791L;
                        bh ^= bh >>> 16;
                        bh *= 2246822507L;
                        bh ^= bh >>> 13;
                        bh *= 3266489909L;
                        if ((rand = (double)((bh ^= bh >>> 16) & Integer.MAX_VALUE) / 2.147483647E9) >= survivalProb) {
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            continue;
                        }
                        chunk.setBlockState((BlockPos)pos, srcBs, 0);
                    }
                }
            }
        }
        if (startX >= 12580000 && startX < 12600000) {
            pos = new BlockPos.MutableBlockPos();
            for (x2 = 0; x2 < 16; ++x2) {
                for (int z4 = 0; z4 < 16; ++z4) {
                    int y;
                    int gz3 = startZ + z4;
                    boolean inValley = Math.abs(gz3) < 64;
                    int surfY = inValley ? 246 : 256;
                    for (y = botY; y <= surfY; ++y) {
                        pos.set(x2, y, z4);
                        if (!chunk.getBlockState((BlockPos)pos).isAir()) continue;
                        BlockState fill = y < surfY - 3 ? Blocks.STONE.defaultBlockState() : (y < surfY ? Blocks.DIRT.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState());
                        chunk.setBlockState((BlockPos)pos, fill, 0);
                    }
                    for (y = surfY + 1; y <= topY; ++y) {
                        pos.set(x2, y, z4);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        if (bs.isAir() || bs.is(Blocks.BIRCH_LEAVES) || bs.is(Blocks.CHERRY_LEAVES) || bs.is(Blocks.DARK_OAK_LEAVES) || bs.is(Blocks.OAK_LEAVES) || bs.is(Blocks.SPRUCE_LEAVES) || bs.is(Blocks.BIRCH_LOG) || bs.is(Blocks.CHERRY_LOG) || bs.is(Blocks.DARK_OAK_LOG) || bs.is(Blocks.OAK_LOG) || bs.is(Blocks.SPRUCE_LOG) || bs.is(Blocks.SNOW)) continue;
                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                    }
                }
            }
        }
        if ((double)startX < -249500.0 && (double)startX >= -1001321.0) {
            pos = new BlockPos.MutableBlockPos();
            for (x2 = 0; x2 < 16; ++x2) {
                int gx = startX + x2;
                for (z = 0; z < 16; ++z) {
                    int y;
                    boolean shouldFillWater;
                    boolean inZDonut;
                    gz = startZ + z;
                    boolean inXDonut = (double)gx >= -1000821.0 && (double)gx <= -250000.0;
                    boolean bl = inZDonut = (double)gz >= -350821.0 && (double)gz <= 350821.0;
                    if (!inXDonut || !inZDonut) continue;
                    boolean inOcean = (double)gx < -250821.0 && (double)gx > -1000000.0 && (double)gz > -350000.0 && (double)gz < 350000.0;
                    boolean inXBeach = inZDonut && ((double)gx >= -250821.0 || (double)gx <= -1000000.0);
                    boolean inZBeach = inXDonut && ((double)gz <= -350000.0 || (double)gz >= 350000.0);
                    boolean onBeach = inXBeach || inZBeach;
                    boolean betweenPeaks = (double)gx <= -250335.5 && (double)gx >= -1000485.5 && (double)gz > -350000.0 && (double)gz < 350000.0;
                    boolean betweenNSPeaks = (double)gz >= -350485.5 && (double)gz <= 350485.5 && (double)gx < -250821.0 && (double)gx > -1000000.0;
                    boolean bl2 = shouldFillWater = !(!betweenPeaks && !betweenNSPeaks || !inOcean && !inZBeach && !inXBeach);
                    if (shouldFillWater) {
                        for (y = botY; y <= 125; ++y) {
                            pos.set(x2, y, z);
                            BlockState bs = chunk.getBlockState((BlockPos)pos);
                            if (bs.is(Blocks.GLOW_LICHEN) || bs.is(Blocks.SCULK) || bs.is(Blocks.SCULK_VEIN) || bs.is(Blocks.DRIPSTONE_BLOCK) || bs.is(Blocks.POINTED_DRIPSTONE) || bs.is(Blocks.CAVE_VINES) || bs.is(Blocks.CAVE_VINES_PLANT) || bs.is(Blocks.SPORE_BLOSSOM) || bs.is(Blocks.AMETHYST_CLUSTER) || bs.is(Blocks.SMALL_AMETHYST_BUD) || bs.is(Blocks.MEDIUM_AMETHYST_BUD) || bs.is(Blocks.LARGE_AMETHYST_BUD) || bs.is(Blocks.BUDDING_AMETHYST) || bs.is(Blocks.AMETHYST_BLOCK) || bs.is(Blocks.CALCITE) || bs.is(Blocks.SMOOTH_BASALT) || bs.is(Blocks.SPAWNER) || bs.is(Blocks.BIG_DRIPLEAF) || bs.is(Blocks.SMALL_DRIPLEAF)) {
                                chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                                bs = Blocks.AIR.defaultBlockState();
                            }
                            if (!bs.isAir() && !bs.is(Blocks.LAVA)) continue;
                            chunk.setBlockState((BlockPos)pos, Blocks.WATER.defaultBlockState(), 0);
                        }
                    }
                    for (y = botY; y <= topY; ++y) {
                        pos.set(x2, y, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        if (!bs.is(Blocks.GLOW_LICHEN) && !bs.is(Blocks.SCULK) && !bs.is(Blocks.SCULK_VEIN) && !bs.is(Blocks.DRIPSTONE_BLOCK) && !bs.is(Blocks.POINTED_DRIPSTONE) && !bs.is(Blocks.CAVE_VINES) && !bs.is(Blocks.CAVE_VINES_PLANT) && !bs.is(Blocks.SPORE_BLOSSOM) && !bs.is(Blocks.AMETHYST_CLUSTER) && !bs.is(Blocks.SMALL_AMETHYST_BUD) && !bs.is(Blocks.MEDIUM_AMETHYST_BUD) && !bs.is(Blocks.LARGE_AMETHYST_BUD) && !bs.is(Blocks.BUDDING_AMETHYST) && !bs.is(Blocks.AMETHYST_BLOCK) && !bs.is(Blocks.CALCITE) && !bs.is(Blocks.SMOOTH_BASALT) && !bs.is(Blocks.SPAWNER) && !bs.is(Blocks.BIG_DRIPLEAF) && !bs.is(Blocks.SMALL_DRIPLEAF)) continue;
                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                    }
                    if (!onBeach) continue;
                    boolean hitSurface = false;
                    for (int y2 = 160; y2 >= botY; --y2) {
                        BlockState emptyState;
                        pos.set(x2, y2, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        boolean isUnderwater = shouldFillWater && y2 <= 125;
                        BlockState blockState = emptyState = isUnderwater ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                        if (bs.getBlock() instanceof VegetationBlock || bs.is(Blocks.CACTUS) || bs.is(Blocks.SUGAR_CANE)) {
                            if (bs.is(Blocks.DEAD_BUSH)) {
                                boolean isOceanSide = shouldFillWater;
                                if (!isOceanSide && !(Math.random() > 0.15)) continue;
                                chunk.setBlockState((BlockPos)pos, emptyState, 0);
                                continue;
                            }
                            chunk.setBlockState((BlockPos)pos, emptyState, 0);
                            continue;
                        }
                        if (bs.is(Blocks.GRASS_BLOCK) || bs.is(Blocks.DIRT) || bs.is(Blocks.GRAVEL)) {
                            chunk.setBlockState((BlockPos)pos, Blocks.SAND.defaultBlockState(), 0);
                        }
                        if (!(bs.isAir() || bs.is(Blocks.WATER) || bs.getBlock() instanceof VegetationBlock)) {
                            hitSurface = true;
                        }
                        if (!hitSurface || !bs.isAir() && !bs.is(Blocks.LAVA) && !bs.is(Blocks.WATER)) continue;
                        chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                    }
                }
            }
        }
        if (Math.max(Math.abs(startX), Math.abs(startZ)) >= 12550000) {
            pos = new BlockPos.MutableBlockPos();
            for (x2 = 0; x2 < 16; ++x2) {
                for (int z5 = 0; z5 < 16; ++z5) {
                    int gx = startX + x2;
                    gz = startZ + z5;
                    if (Math.max(Math.abs(gx), Math.abs(gz)) < 12550821 || gx >= 12801940 && gx < 12802100) continue;
                    for (int y = botY; y <= topY; ++y) {
                        pos.set(x2, y, z5);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        if (bs.is(Blocks.WATER) || bs.is(Blocks.LAVA)) {
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            bs = Blocks.AIR.defaultBlockState();
                        }
                        if (!bs.is(Blocks.GLOW_LICHEN) && !bs.is(Blocks.SCULK) && !bs.is(Blocks.SCULK_VEIN) && !bs.is(Blocks.DRIPSTONE_BLOCK) && !bs.is(Blocks.POINTED_DRIPSTONE) && !bs.is(Blocks.CAVE_VINES) && !bs.is(Blocks.CAVE_VINES_PLANT) && !bs.is(Blocks.SPORE_BLOSSOM) && !bs.is(Blocks.AMETHYST_CLUSTER) && !bs.is(Blocks.SMALL_AMETHYST_BUD) && !bs.is(Blocks.MEDIUM_AMETHYST_BUD) && !bs.is(Blocks.LARGE_AMETHYST_BUD) && !bs.is(Blocks.BUDDING_AMETHYST) && !bs.is(Blocks.AMETHYST_BLOCK) && !bs.is(Blocks.CALCITE) && !bs.is(Blocks.SMOOTH_BASALT) && !bs.is(Blocks.SPAWNER) && !bs.is(Blocks.BIG_DRIPLEAF) && !bs.is(Blocks.SMALL_DRIPLEAF)) continue;
                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                    }
                }
            }
        }
        if (startX >= 12600000 && startX < 12630000) {
            pos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos nPos = new BlockPos.MutableBlockPos();
            for (int x3 = 0; x3 < 16; ++x3) {
                for (z = 0; z < 16; ++z) {
                    for (int y = botY; y <= topY; ++y) {
                        pos.set(x3, y, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        if (!bs.is(Blocks.DIRT) && !bs.is(Blocks.GRASS_BLOCK)) continue;
                        boolean isExposed = false;
                        if (x3 > 0) {
                            nPos.set(x3 - 1, y, z);
                            if (chunk.getBlockState((BlockPos)nPos).isAir()) {
                                isExposed = true;
                            }
                        } else {
                            isExposed = true;
                        }
                        if (!isExposed && x3 < 15) {
                            nPos.set(x3 + 1, y, z);
                            if (chunk.getBlockState((BlockPos)nPos).isAir()) {
                                isExposed = true;
                            }
                        } else if (x3 == 15) {
                            isExposed = true;
                        }
                        if (!isExposed && z > 0) {
                            nPos.set(x3, y, z - 1);
                            if (chunk.getBlockState((BlockPos)nPos).isAir()) {
                                isExposed = true;
                            }
                        } else if (z == 0) {
                            isExposed = true;
                        }
                        if (!isExposed && z < 15) {
                            nPos.set(x3, y, z + 1);
                            if (chunk.getBlockState((BlockPos)nPos).isAir()) {
                                isExposed = true;
                            }
                        } else if (z == 15) {
                            isExposed = true;
                        }
                        if (!isExposed) continue;
                        chunk.setBlockState((BlockPos)pos, Blocks.STONE.defaultBlockState(), 0);
                    }
                }
            }
        }
        if (startX >= 12570000 && startX < 12573000) {
            pos = new BlockPos.MutableBlockPos();
            for (int x4 = 0; x4 < 16; ++x4) {
                int gx = startX + x4;
                for (z = 0; z < 16; ++z) {
                    gz = startZ + z;
                    for (int y = botY; y <= topY; ++y) {
                        boolean isVegetationOrStructure;
                        double n1 = GreatSeaTerrain.noise2D((double)gx * 0.005, (double)gz * 0.005, 9999L);
                        double n2 = GreatSeaTerrain.noise2D((double)gx * 0.02, (double)gz * 0.02, 8888L);
                        double h = 75.0 + n1 * 40.0 + n2 * 10.0;
                        if (y <= -50) {
                            pos.set(x4, y, z);
                            if (chunk.getBlockState((BlockPos)pos).isAir()) continue;
                            chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                            continue;
                        }
                        double m1 = GreatSeaTerrain.noise2D((double)gx * 0.01, (double)gz * 0.01, 7777L);
                        double m2 = GreatSeaTerrain.noise2D((double)gx * 0.02, (double)y * 0.05, 6666L);
                        double m3 = GreatSeaTerrain.noise2D((double)gz * 0.02, (double)y * 0.05, 5555L);
                        double mask = m1 + m2 + m3;
                        if (!((double)y > h) && !(mask <= 0.4)) continue;
                        pos.set(x4, y, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pos);
                        boolean bl = isVegetationOrStructure = bs.is(Blocks.GRASS_BLOCK) || bs.is(Blocks.DIRT) || bs.is(BlockTags.LOGS) || bs.is(BlockTags.LEAVES) || bs.is(BlockTags.PLANKS) || bs.is(BlockTags.WOODEN_FENCES) || bs.is(Blocks.RAIL) || bs.is(Blocks.COBWEB) || bs.is(Blocks.SNOW);
                        if (bs.isAir() || bs.is(Blocks.WATER) || isVegetationOrStructure) continue;
                        chunk.setBlockState((BlockPos)pos, Blocks.AIR.defaultBlockState(), 0);
                    }
                }
            }
        }
    }

    private static BlockState unstableGen$getRainbowTreeBlock(int gx, int y, int gz, int topY) {
        int cellX = Math.floorDiv(gx, 13);
        int cellZ = Math.floorDiv(gz, 13);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                long leafHash;
                double leafNoise;
                long treeSeed;
                Random tr;
                BlockState state;
                int cx = cellX + dx;
                int cz = cellZ + dz;
                long cellSeed = (long)cx * 73856093L ^ (long)cz * 19349663L ^ 0x15B3L;
                Random rand = new Random(cellSeed);
                if (!(rand.nextDouble() < 0.95)) continue;
                int tcX = cx * 13 + 2 + rand.nextInt(9);
                int tcZ = cz * 13 + 2 + rand.nextInt(9);
                int dxDist = Math.abs(gx - tcX);
                int dzDist = Math.abs(gz - tcZ);
                if (dxDist > 60 || dzDist > 60) continue;
                int tcY = (int)Math.round(MixinChunkGenerator.unstableGen$getRainbowHeight(tcX, tcZ));
                int treeType = rand.nextInt(7);
                int variant = treeType == 2 ? rand.nextInt(2) : rand.nextInt(3);
                int H = 22 + rand.nextInt(10);
                if (treeType == 0) {
                    int n = H = variant == 0 ? 15 + rand.nextInt(5) : 24 + rand.nextInt(8);
                }
                if (treeType == 1) {
                    int n = H = variant == 1 ? 35 + rand.nextInt(10) : 25 + rand.nextInt(8);
                }
                if (treeType == 2) {
                    H = 25 + rand.nextInt(10);
                }
                if (treeType == 3) {
                    int n = H = variant == 2 ? 15 + rand.nextInt(5) : 20 + rand.nextInt(8);
                }
                if (treeType == 4) {
                    int n = H = variant == 2 ? 35 + rand.nextInt(15) : 30 + rand.nextInt(15);
                }
                if (treeType == 5) {
                    int n = H = variant == 2 ? 45 + rand.nextInt(10) : 32 + rand.nextInt(12);
                }
                if (treeType == 6) {
                    int n = H = variant == 1 ? 28 + rand.nextInt(10) : 20 + rand.nextInt(8);
                }
                if (y < tcY - 5 || y > tcY + H + 20 || (state = MixinChunkGenerator.unstableGen$getDetailedBlock(tr = new Random(treeSeed = (long)tcX * 31298711L ^ (long)tcZ * 116129781L ^ cellSeed), treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise = (double)(Math.abs(leafHash = (long)gx * 19349663L ^ (long)y * 83492791L ^ (long)gz * 73856093L) % 100L) / 100.0, treeSeed)) == null) continue;
                return state;
            }
        }
        return null;
    }

    private static int unstableGen$getTreeCenters(int treeType, int variant, int tcX, int tcY, int tcZ, int H, int targetY, Random tr, double[] outX, double[] outZ, double[] outRad) {
        int count;
        block26: {
            block31: {
                block30: {
                    block29: {
                        block28: {
                            block27: {
                                double slantX;
                                block25: {
                                    int capOffset;
                                    int n = capOffset = treeType == 4 ? 10 : 3;
                                    if (targetY > tcY + H - capOffset) {
                                        return 0;
                                    }
                                    count = 0;
                                    if (treeType != 0) break block25;
                                    if (variant == 1) {
                                        for (int b = 0; b < 4; ++b) {
                                            double angle = (double)b * Math.PI / 2.0;
                                            double spread = (double)(targetY - tcY) * 0.25;
                                            if (spread < 0.0) {
                                                spread = 0.0;
                                            }
                                            outX[count] = (double)tcX + Math.cos(angle) * spread;
                                            outZ[count] = (double)tcZ + Math.sin(angle) * spread;
                                            outRad[count] = 0.32;
                                            ++count;
                                        }
                                    } else if (variant == 0) {
                                        outX[count] = tcX;
                                        outZ[count] = tcZ;
                                        outRad[count] = 0.4;
                                        ++count;
                                    } else {
                                        int splitY = tcY + 8;
                                        if (targetY <= splitY) {
                                            outX[count] = tcX;
                                            outZ[count] = tcZ;
                                            outRad[count] = 0.4;
                                            ++count;
                                        } else {
                                            for (int b = 0; b < 6; ++b) {
                                                double angle = (double)b * Math.PI / 3.0 + tr.nextDouble() * 0.2;
                                                double bHeight = H - 8;
                                                double spreadMax = bHeight * 0.8;
                                                double progress = (double)(targetY - splitY) / (double)(H - 8);
                                                if (progress > 1.0) {
                                                    progress = 1.0;
                                                }
                                                if (!(progress >= 0.0)) continue;
                                                outX[count] = (double)tcX + Math.cos(angle) * spreadMax * progress;
                                                outZ[count] = (double)tcZ + Math.sin(angle) * spreadMax * progress;
                                                outRad[count] = 0.22;
                                                ++count;
                                            }
                                        }
                                    }
                                    break block26;
                                }
                                if (treeType != 1) break block27;
                                double progress = (double)(targetY - tcY) / (double)H;
                                double curveOffset = Math.sin(progress * Math.PI) * 2.5;
                                slantX = variant == 0 ? -3.0 : (variant == 2 ? 3.0 : 1.5);
                                double slantZ = variant == 0 ? 3.0 : (variant == 2 ? -3.0 : -1.5);
                                outX[count] = (double)tcX + progress * slantX + curveOffset;
                                outZ[count] = (double)tcZ + progress * slantZ - curveOffset;
                                outRad[count] = 0.32;
                                ++count;
                                break block26;
                            }
                            if (treeType != 2) break block28;
                            int numBoughs = variant == 1 ? 2 : (variant == 0 ? 6 : 4);
                            double spreadMax = (double)H * (variant == 1 ? 0.8 : 0.5);
                            for (int b = 0; b < numBoughs; ++b) {
                                double progress;
                                double angle = (double)b * Math.PI * 2.0 / (double)numBoughs + tr.nextDouble() * 0.1;
                                if (variant == 2) {
                                    progress = (double)(targetY - tcY) / (double)H;
                                    double spiralAngle = angle + (double)(targetY - tcY) * 0.06;
                                    double spiralSpread = Math.pow(progress, 1.2) * spreadMax;
                                    outX[count] = (double)tcX + Math.cos(spiralAngle) * spiralSpread;
                                    outZ[count] = (double)tcZ + Math.sin(spiralAngle) * spiralSpread;
                                    outRad[count] = 0.32;
                                    ++count;
                                    continue;
                                }
                                progress = (double)(targetY - tcY) / (double)H;
                                if (!(progress >= 0.0)) continue;
                                outX[count] = (double)tcX + Math.cos(angle) * spreadMax * Math.pow(progress, 0.7);
                                outZ[count] = (double)tcZ + Math.sin(angle) * spreadMax * Math.pow(progress, 0.7);
                                outRad[count] = 0.3 * (1.0 - progress * 0.5);
                                ++count;
                            }
                            break block26;
                        }
                        if (treeType != 3) break block29;
                        int splitY = tcY + H / 3;
                        double progress = (double)(targetY - tcY) / (double)H;
                        double bendMax = variant == 2 ? 8.0 : 4.0;
                        double slantX = tr.nextBoolean() ? 1.0 : -1.0;
                        double slantZ = tr.nextBoolean() ? 1.0 : -1.0;
                        double progressSplit = (double)(splitY - tcY) / (double)H;
                        double splitX = (double)tcX + Math.sin(progressSplit * 2.0 * Math.PI) * bendMax * 0.5 * slantX;
                        double splitZ = (double)tcZ + (1.0 - Math.cos(progressSplit * 1.5 * Math.PI)) * bendMax * 0.5 * slantZ;
                        if (targetY <= splitY) {
                            outX[count] = (double)tcX + Math.sin(progress * 2.0 * Math.PI) * bendMax * 0.5 * slantX;
                            outZ[count] = (double)tcZ + (1.0 - Math.cos(progress * 1.5 * Math.PI)) * bendMax * 0.5 * slantZ;
                            outRad[count] = 0.35;
                            ++count;
                        } else {
                            int numBranches = variant == 1 ? 2 : 1;
                            double progressAbove = (double)(targetY - splitY) / (double)(H - splitY);
                            for (int b = 0; b < numBranches; ++b) {
                                double mul = b == 1 ? -1.0 : 1.0;
                                outX[count] = splitX + Math.sin(progressAbove * 0.5 * Math.PI) * bendMax * 0.8 * slantX * mul;
                                outZ[count] = splitZ + progressAbove * bendMax * 0.8 * slantZ * mul;
                                outRad[count] = 0.26;
                                ++count;
                            }
                        }
                        break block26;
                    }
                    if (treeType != 4) break block30;
                    int numSpires = variant == 2 ? 2 : 1;
                    for (int s = 0; s < numSpires; ++s) {
                        int btcX = tcX + (s == 1 ? 4 : 0);
                        int btcZ = tcZ + (s == 1 ? 4 : 0);
                        double progress = (double)(targetY - tcY) / (double)H;
                        double slantX = variant == 1 ? 4.0 : 0.0;
                        double slantZ = variant == 1 ? 4.0 : 0.0;
                        outX[count] = (double)btcX + slantX * progress;
                        outZ[count] = (double)btcZ + slantZ * progress;
                        outRad[count] = targetY >= tcY + H - 6 ? 0.22 : 0.35;
                        ++count;
                    }
                    break block26;
                }
                if (treeType != 5) break block31;
                if (variant == 2) {
                    double progress = (double)(targetY - tcY) / (double)H;
                    outX[count] = (double)tcX + Math.cos(progress * Math.PI) * 6.0;
                    outZ[count] = tcZ;
                    outRad[count] = 0.35;
                    ++count;
                } else {
                    int numCanopies = variant == 1 ? 3 : 1;
                    for (int c = 0; c < numCanopies; ++c) {
                        double cx = tcX + (variant == 1 ? (c == 0 ? 0 : (c == 1 ? 5 : -5)) : 0);
                        double cz = tcZ + (variant == 1 ? (c == 0 ? -5 : (c == 1 ? 3 : 3)) : 0);
                        outX[count] = cx;
                        outZ[count] = cz;
                        outRad[count] = 0.35;
                        ++count;
                    }
                }
                break block26;
            }
            if (treeType != 6) break block26;
            int splitY = tcY + H / 3;
            if (targetY <= splitY) {
                outX[count] = tcX;
                outZ[count] = tcZ;
                outRad[count] = 0.32;
                ++count;
            } else {
                for (int b = 0; b < 3; ++b) {
                    double progress;
                    int bTopY = tcY + H - b * 3;
                    if (targetY > bTopY) continue;
                    double angle = variant == 2 ? 0.5 + tr.nextDouble() * 0.3 : (double)b * 2.0943951023931953 + tr.nextDouble() * 0.2;
                    double spreadMax = 8.0 + tr.nextDouble() * 2.0;
                    if (variant == 1) {
                        angle = b % 2 == 0 ? 0.0 : Math.PI;
                        spreadMax = 5.0;
                    }
                    if ((progress = (double)(targetY - splitY) / (double)(bTopY - splitY)) > 1.0) {
                        progress = 1.0;
                    }
                    outX[count] = (double)tcX + Math.cos(angle) * spreadMax * progress;
                    outZ[count] = (double)tcZ + Math.sin(angle) * spreadMax * progress;
                    outRad[count] = 0.22;
                    ++count;
                }
            }
        }
        return count;
    }

    private static boolean unstableGen$isLeafBlock(int treeType, int variant, int tcX, int tcY, int tcZ, int H, int gx, int y, int gz, double leafNoise, long treeSeed) {
        block28: {
            Random tr;
            block31: {
                block30: {
                    block29: {
                        double cdz;
                        double cdy;
                        double cdx;
                        double slantX;
                        block27: {
                            tr = new Random(treeSeed);
                            if (treeType != 0) break block27;
                            if (variant == 1) {
                                for (int b = 0; b < 4; ++b) {
                                    double cdz2;
                                    double cdx2;
                                    double angle = (double)b * Math.PI / 2.0;
                                    double spread = (double)H * 0.25;
                                    int endX = tcX + (int)Math.round(Math.cos(angle) * spread);
                                    int endZ = tcZ + (int)Math.round(Math.sin(angle) * spread);
                                    if (y < tcY + H - 2 || y > tcY + H + 2 || !((cdx2 = (double)(gx - endX)) * cdx2 + (cdz2 = (double)(gz - endZ)) * cdz2 <= 25.0 + leafNoise * 10.0)) continue;
                                    return true;
                                }
                            } else if (variant == 0) {
                                double cdz3;
                                double cdx3;
                                if (y >= tcY + H && y <= tcY + H + 2 && (cdx3 = (double)(gx - tcX)) * cdx3 + (cdz3 = (double)(gz - tcZ)) * cdz3 <= 100.0 + leafNoise * 20.0) {
                                    return true;
                                }
                            } else {
                                double cdz4;
                                double cdy2;
                                double cdx4;
                                int splitY = tcY + 8;
                                for (int b = 0; b < 6; ++b) {
                                    double cdz5;
                                    double cdy3;
                                    double cdx5;
                                    double angle = (double)b * Math.PI / 3.0 + tr.nextDouble() * 0.5;
                                    double bHeight = H - 8;
                                    double spreadMax = bHeight * 0.8;
                                    int endX = tcX + (int)Math.round(Math.cos(angle) * spreadMax);
                                    int endZ = tcZ + (int)Math.round(Math.sin(angle) * spreadMax);
                                    int endY = tcY + H;
                                    if (y < endY - 2 || y > endY + 4 || !((cdx5 = (double)(gx - endX)) * cdx5 + (cdy3 = (double)(y - endY)) * cdy3 * 1.5 + (cdz5 = (double)(gz - endZ)) * cdz5 <= 35.0 + leafNoise * 10.0)) continue;
                                    return true;
                                }
                                if (y >= tcY + H - 2 && y <= tcY + H + 6 && (cdx4 = (double)(gx - tcX)) * cdx4 + (cdy2 = (double)(y - (tcY + H))) * cdy2 * 2.0 + (cdz4 = (double)(gz - tcZ)) * cdz4 <= 50.0 + leafNoise * 15.0) {
                                    return true;
                                }
                            }
                            break block28;
                        }
                        if (treeType != 1) break block29;
                        double progress = (double)(H - 3) / (double)H;
                        double curveOffset = Math.sin(progress * Math.PI) * 2.5;
                        slantX = variant == 0 ? -3.0 : (variant == 2 ? 3.0 : 1.5);
                        double slantZ = variant == 0 ? 3.0 : (variant == 2 ? -3.0 : -1.5);
                        int endX = (int)Math.round((double)tcX + progress * slantX + curveOffset);
                        int endZ = (int)Math.round((double)tcZ + progress * slantZ - curveOffset);
                        if (y >= tcY + H - 3 && y <= tcY + H + 4 && (cdx = (double)(gx - endX)) * cdx + (cdy = (double)(y - (tcY + H))) * cdy * 1.5 + (cdz = (double)(gz - endZ)) * cdz <= 35.0 + leafNoise * 15.0) {
                            return true;
                        }
                        break block28;
                    }
                    if (treeType != 2) break block30;
                    int numBoughs = variant == 1 ? 2 : (variant == 0 ? 6 : 4);
                    double spreadMax = (double)H * (variant == 1 ? 0.8 : 0.5);
                    for (int b = 0; b < numBoughs; ++b) {
                        double cdz;
                        double cdy;
                        double cdx;
                        double angle = (double)b * Math.PI * 2.0 / (double)numBoughs + tr.nextDouble() * 0.3;
                        int endX = tcX + (int)Math.round(Math.cos(angle) * spreadMax);
                        int endZ = tcZ + (int)Math.round(Math.sin(angle) * spreadMax);
                        if (variant == 2) {
                            double spiralAngle = angle + (double)H * 0.2;
                            double spiralSpread = spreadMax;
                            endX = tcX + (int)Math.round(Math.cos(spiralAngle) * spiralSpread);
                            endZ = tcZ + (int)Math.round(Math.sin(spiralAngle) * spiralSpread);
                        }
                        if (y >= tcY + H - 2 && y <= tcY + H + 4 && (cdx = (double)(gx - endX)) * cdx + (cdy = (double)(y - (tcY + H))) * cdy * 2.0 + (cdz = (double)(gz - endZ)) * cdz <= 20.0 + leafNoise * 8.0) {
                            return true;
                        }
                        if (variant == 2) continue;
                        for (int py = tcY + H / 3; py <= tcY + H - 4; py += 5) {
                            double pdz;
                            double pdy;
                            double pdx;
                            long plateHash = (long)py * 1337L ^ (long)tcX * 73L ^ (long)b * 91L;
                            Random pr = new Random(plateHash);
                            if (!(pr.nextDouble() < 0.8)) continue;
                            double pProg = (double)(py - tcY) / (double)H;
                            int px = tcX + (int)Math.round(Math.cos(angle) * spreadMax * Math.pow(pProg, 0.7));
                            int pz = tcZ + (int)Math.round(Math.sin(angle) * spreadMax * Math.pow(pProg, 0.7));
                            if (y < py - 1 || y > py + 1 || !((pdx = (double)(gx - px)) * pdx + (pdy = (double)(y - py)) * pdy * 3.0 + (pdz = (double)(gz - pz)) * pdz <= 15.0 + pr.nextDouble() * 10.0)) continue;
                            return true;
                        }
                    }
                    break block28;
                }
                if (treeType != 3) break block31;
                if (y < tcY + H / 3 || y > tcY + H + 4) break block28;
                double[] activeX = new double[12];
                double[] activeZ = new double[12];
                double[] activeRad = new double[12];
                int checkY = Math.min(y, tcY + H - 3);
                int numCenters = MixinChunkGenerator.unstableGen$getTreeCenters(treeType, variant, tcX, tcY, tcZ, H, checkY, new Random(treeSeed), activeX, activeZ, activeRad);
                for (int i = 0; i < numCenters; ++i) {
                    double dx = (double)gx - activeX[i];
                    double dz = (double)gz - activeZ[i];
                    double leafRadius = 4.2 + leafNoise * 3.0;
                    if (!(dx * dx + dz * dz <= leafRadius * leafRadius)) continue;
                    return true;
                }
                break block28;
            }
            if (treeType == 4) {
                int numSpires = variant == 2 ? 2 : 1;
                for (int s = 0; s < numSpires; ++s) {
                    double cdz;
                    double cdx;
                    int btcX = tcX + (s == 1 ? 4 : 0);
                    int btcZ = tcZ + (s == 1 ? 4 : 0);
                    int slantX = variant == 1 ? 4 : 0;
                    int slantZ = variant == 1 ? 4 : 0;
                    int canopyStart = tcY + H / 3;
                    int canopyTop = tcY + H + 4;
                    if (y < canopyStart || y > canopyTop) continue;
                    double progressC = (double)(y - canopyStart) / (double)(canopyTop - canopyStart);
                    double progressT = (double)(y - tcY) / (double)H;
                    int curX = btcX + (int)Math.round((double)slantX * progressT);
                    int curZ = btcZ + (int)Math.round((double)slantZ * progressT);
                    double radius = 8.5 * (1.0 - progressC);
                    double layerMod = Math.abs(Math.sin((double)(y - tcY) * 1.5)) * 1.5;
                    if ((radius -= layerMod) < 0.5) {
                        radius = 0.5;
                    }
                    if (!((cdx = (double)gx - ((double)curX + 0.5)) * cdx + (cdz = (double)gz - ((double)curZ + 0.5)) * cdz <= radius * radius)) continue;
                    return true;
                }
            } else if (treeType == 5) {
                if (variant == 2) {
                    double cdz;
                    double cdy;
                    double cdx;
                    int curX = tcX - 10;
                    if (y >= tcY + H - 2 && y <= tcY + H + 4 && (cdx = (double)(gx - curX)) * cdx + (cdy = (double)(y - (tcY + H))) * cdy * 2.0 + (cdz = (double)(gz - tcZ)) * cdz <= 60.0 + leafNoise * 20.0) {
                        return true;
                    }
                } else {
                    int numCanopies = variant == 1 ? 3 : 1;
                    for (int c = 0; c < numCanopies; ++c) {
                        double cdz;
                        double cdy;
                        double cdx;
                        int canopyX = tcX + (variant == 1 ? (c == 0 ? 0 : (c == 1 ? 5 : -5)) : 0);
                        int canopyZ = tcZ + (variant == 1 ? (c == 0 ? -5 : (c == 1 ? 3 : 3)) : 0);
                        if (y < tcY + H || y > tcY + H + 8 || !((cdx = (double)(gx - canopyX)) * cdx + (cdy = (double)(y - (tcY + H))) * cdy * 2.0 + (cdz = (double)(gz - canopyZ)) * cdz <= 60.0 + leafNoise * 20.0)) continue;
                        return true;
                    }
                }
            } else if (treeType == 6) {
                int splitY = tcY + H / 3;
                for (int b = 0; b < 3; ++b) {
                    double cdz;
                    double cdx;
                    int bTopY = tcY + H - b * 3;
                    double angle = variant == 2 ? 0.5 + tr.nextDouble() * 0.3 : (double)b * 2.0943951023931953 + tr.nextDouble() * 0.2;
                    double spreadMax = 8.0 + tr.nextDouble() * 2.0;
                    if (variant == 1) {
                        angle = b % 2 == 0 ? 0.0 : Math.PI;
                        spreadMax = 5.0;
                    }
                    int bEndX = tcX + (int)Math.round(Math.cos(angle) * spreadMax);
                    int bEndZ = tcZ + (int)Math.round(Math.sin(angle) * spreadMax);
                    if (y < bTopY - 1 || y > bTopY + 1 || !((cdx = (double)(gx - bEndX)) * cdx + (cdz = (double)(gz - bEndZ)) * cdz <= 25.0 + leafNoise * 10.0)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private static BlockState unstableGen$getDetailedBlock(Random tr, int treeType, int variant, int tcX, int tcY, int tcZ, int H, int gx, int y, int gz, double leafNoise, long treeSeed) {
        double roll;
        Random lr = new Random(treeSeed ^ (long)gx * 31298711L ^ (long)y * 999983L ^ (long)gz * 116129781L);
        boolean isLeaf = MixinChunkGenerator.unstableGen$isLeafBlock(treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise, treeSeed);
        double[] activeX = new double[12];
        double[] activeZ = new double[12];
        double[] activeRad = new double[12];
        int numCenters = MixinChunkGenerator.unstableGen$getTreeCenters(treeType, variant, tcX, tcY, tcZ, H, y, new Random(treeSeed), activeX, activeZ, activeRad);
        boolean inTrunkCore = false;
        boolean inTrunkShell = false;
        boolean inTrunkOuter = false;
        double closestDx = 0.0;
        double closestDz = 0.0;
        for (int i = 0; i < numCenters; ++i) {
            double dx = (double)gx - activeX[i];
            double dz = (double)gz - activeZ[i];
            double distSq = dx * dx + dz * dz;
            double rad = activeRad[i];
            if (distSq <= rad * rad) {
                inTrunkCore = true;
                closestDx = dx;
                closestDz = dz;
                continue;
            }
            if (distSq <= (rad + 0.6) * (rad + 0.6)) {
                inTrunkShell = true;
                closestDx = dx;
                closestDz = dz;
                continue;
            }
            if (!(distSq <= (rad + 1.2) * (rad + 1.2))) continue;
            inTrunkOuter = true;
            closestDx = dx;
            closestDz = dz;
        }
        Direction dir = Direction.NORTH;
        int dxInt = (int)Math.round(closestDx);
        int dzInt = (int)Math.round(closestDz);
        if (Math.abs(dxInt) > Math.abs(dzInt)) {
            dir = dxInt > 0 ? Direction.EAST : Direction.WEST;
        } else {
            Direction direction = dir = dzInt > 0 ? Direction.SOUTH : Direction.NORTH;
        }
        if (inTrunkCore) {
            roll = lr.nextDouble();
            if (treeType == 0) {
                if (roll < 0.6) {
                    return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.DARK_OAK_LOG.defaultBlockState();
                }
                return Blocks.DARK_OAK_WOOD.defaultBlockState();
            }
            if (treeType == 1) {
                if (roll < 0.6) {
                    return Blocks.STRIPPED_PALE_OAK_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.PALE_OAK_LOG.defaultBlockState();
                }
                return Blocks.PALE_OAK_WOOD.defaultBlockState();
            }
            if (treeType == 2) {
                if (roll < 0.6) {
                    return Blocks.STRIPPED_BIRCH_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.BIRCH_LOG.defaultBlockState();
                }
                return Blocks.BIRCH_WOOD.defaultBlockState();
            }
            if (treeType == 3) {
                if (roll < 0.6) {
                    return Blocks.STRIPPED_CHERRY_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.CHERRY_LOG.defaultBlockState();
                }
                return Blocks.CHERRY_WOOD.defaultBlockState();
            }
            if (treeType == 4) {
                if (roll < 0.6) {
                    return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.SPRUCE_LOG.defaultBlockState();
                }
                return Blocks.SPRUCE_WOOD.defaultBlockState();
            }
            if (treeType == 5) {
                if (roll < 0.6) {
                    return Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.JUNGLE_LOG.defaultBlockState();
                }
                return Blocks.JUNGLE_WOOD.defaultBlockState();
            }
            if (roll < 0.6) {
                return Blocks.STRIPPED_ACACIA_LOG.defaultBlockState();
            }
            if (roll < 0.85) {
                return Blocks.ACACIA_LOG.defaultBlockState();
            }
            return Blocks.ACACIA_WOOD.defaultBlockState();
        }
        if (inTrunkShell) {
            roll = lr.nextDouble();
            if (treeType == 0) {
                if (y <= tcY + 2) {
                    if (roll < 0.15) {
                        return (BlockState)Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (roll < 0.25) {
                        return Blocks.MANGROVE_ROOTS.defaultBlockState();
                    }
                    if (roll < 0.35) {
                        return Blocks.DARK_OAK_SLAB.defaultBlockState();
                    }
                    if (roll < 0.45) {
                        return Blocks.MOSS_BLOCK.defaultBlockState();
                    }
                    return roll < 0.75 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : Blocks.DARK_OAK_LOG.defaultBlockState();
                }
                if (roll < 0.04) {
                    return (BlockState)Blocks.DARK_OAK_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.08) {
                    return Blocks.DARK_OAK_SLAB.defaultBlockState();
                }
                if (roll < 0.12) {
                    return (BlockState)Blocks.DARK_OAK_TRAPDOOR.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.15) {
                    return Blocks.DARK_OAK_BUTTON.defaultBlockState();
                }
                if (roll < 0.55) {
                    return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.DARK_OAK_LOG.defaultBlockState();
                }
                return Blocks.DARK_OAK_WOOD.defaultBlockState();
            }
            if (treeType == 1) {
                if (y <= tcY + 2) {
                    if (roll < 0.15) {
                        return (BlockState)Blocks.PALE_OAK_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (roll < 0.3) {
                        return Blocks.PALE_OAK_SLAB.defaultBlockState();
                    }
                    return roll < 0.7 ? Blocks.STRIPPED_PALE_OAK_LOG.defaultBlockState() : Blocks.PALE_OAK_LOG.defaultBlockState();
                }
                if (roll < 0.04) {
                    return (BlockState)Blocks.PALE_OAK_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.08) {
                    return Blocks.PALE_OAK_SLAB.defaultBlockState();
                }
                if (roll < 0.12) {
                    return (BlockState)Blocks.PALE_OAK_TRAPDOOR.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.15) {
                    return Blocks.PALE_OAK_BUTTON.defaultBlockState();
                }
                if (roll < 0.55) {
                    return Blocks.STRIPPED_PALE_OAK_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.PALE_OAK_LOG.defaultBlockState();
                }
                return Blocks.PALE_OAK_WOOD.defaultBlockState();
            }
            if (treeType == 2) {
                if (y <= tcY + 2) {
                    if (roll < 0.15) {
                        return (BlockState)Blocks.BIRCH_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (roll < 0.3) {
                        return Blocks.BIRCH_SLAB.defaultBlockState();
                    }
                    return roll < 0.7 ? Blocks.STRIPPED_BIRCH_LOG.defaultBlockState() : Blocks.BIRCH_LOG.defaultBlockState();
                }
                if (roll < 0.04) {
                    return (BlockState)Blocks.BIRCH_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.08) {
                    return Blocks.BIRCH_SLAB.defaultBlockState();
                }
                if (roll < 0.12) {
                    return (BlockState)Blocks.BIRCH_TRAPDOOR.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.15) {
                    return Blocks.BIRCH_BUTTON.defaultBlockState();
                }
                if (roll < 0.55) {
                    return Blocks.STRIPPED_BIRCH_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.BIRCH_LOG.defaultBlockState();
                }
                return Blocks.BIRCH_WOOD.defaultBlockState();
            }
            if (treeType == 3) {
                if (y <= tcY + 2) {
                    if (roll < 0.15) {
                        return (BlockState)Blocks.CHERRY_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (roll < 0.3) {
                        return Blocks.CHERRY_SLAB.defaultBlockState();
                    }
                    return roll < 0.7 ? Blocks.STRIPPED_CHERRY_LOG.defaultBlockState() : Blocks.CHERRY_LOG.defaultBlockState();
                }
                if (roll < 0.04) {
                    return (BlockState)Blocks.CHERRY_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.08) {
                    return Blocks.CHERRY_SLAB.defaultBlockState();
                }
                if (roll < 0.12) {
                    return (BlockState)Blocks.CHERRY_TRAPDOOR.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.15) {
                    return Blocks.CHERRY_BUTTON.defaultBlockState();
                }
                if (roll < 0.55) {
                    return Blocks.STRIPPED_CHERRY_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.CHERRY_LOG.defaultBlockState();
                }
                return Blocks.CHERRY_WOOD.defaultBlockState();
            }
            if (treeType == 4) {
                if (y <= tcY + 2) {
                    if (roll < 0.15) {
                        return (BlockState)Blocks.SPRUCE_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (roll < 0.25) {
                        return Blocks.MUD.defaultBlockState();
                    }
                    if (roll < 0.35) {
                        return Blocks.SPRUCE_SLAB.defaultBlockState();
                    }
                    return roll < 0.7 ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState() : Blocks.SPRUCE_LOG.defaultBlockState();
                }
                if (roll < 0.04) {
                    return (BlockState)Blocks.SPRUCE_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.08) {
                    return Blocks.SPRUCE_SLAB.defaultBlockState();
                }
                if (roll < 0.12) {
                    return (BlockState)Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.15) {
                    return Blocks.SPRUCE_BUTTON.defaultBlockState();
                }
                if (roll < 0.55) {
                    return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.SPRUCE_LOG.defaultBlockState();
                }
                return Blocks.SPRUCE_WOOD.defaultBlockState();
            }
            if (treeType == 5) {
                if (y <= tcY + 2) {
                    if (roll < 0.15) {
                        return (BlockState)Blocks.JUNGLE_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (roll < 0.3) {
                        return Blocks.MANGROVE_ROOTS.defaultBlockState();
                    }
                    return roll < 0.7 ? Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState() : Blocks.JUNGLE_LOG.defaultBlockState();
                }
                if (roll < 0.04) {
                    return (BlockState)Blocks.JUNGLE_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.08) {
                    return Blocks.JUNGLE_SLAB.defaultBlockState();
                }
                if (roll < 0.12) {
                    return (BlockState)Blocks.JUNGLE_TRAPDOOR.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.15) {
                    return Blocks.JUNGLE_BUTTON.defaultBlockState();
                }
                if (roll < 0.55) {
                    return Blocks.STRIPPED_JUNGLE_LOG.defaultBlockState();
                }
                if (roll < 0.85) {
                    return Blocks.JUNGLE_LOG.defaultBlockState();
                }
                return Blocks.JUNGLE_WOOD.defaultBlockState();
            }
            if (y <= tcY + 2) {
                if (roll < 0.15) {
                    return (BlockState)Blocks.ACACIA_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.3) {
                    return Blocks.ACACIA_SLAB.defaultBlockState();
                }
                return roll < 0.7 ? Blocks.STRIPPED_ACACIA_LOG.defaultBlockState() : Blocks.ACACIA_LOG.defaultBlockState();
            }
            if (roll < 0.04) {
                return (BlockState)Blocks.ACACIA_STAIRS.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
            }
            if (roll < 0.08) {
                return Blocks.ACACIA_SLAB.defaultBlockState();
            }
            if (roll < 0.12) {
                return (BlockState)Blocks.ACACIA_TRAPDOOR.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
            }
            if (roll < 0.15) {
                return Blocks.ACACIA_BUTTON.defaultBlockState();
            }
            if (roll < 0.55) {
                return Blocks.STRIPPED_ACACIA_LOG.defaultBlockState();
            }
            if (roll < 0.85) {
                return Blocks.ACACIA_LOG.defaultBlockState();
            }
            return Blocks.ACACIA_WOOD.defaultBlockState();
        }
        if (inTrunkOuter) {
            roll = lr.nextDouble();
            if (y > tcY + H / 2) {
                if (roll < 0.03) {
                    if (treeType == 0) {
                        return Blocks.DARK_OAK_FENCE.defaultBlockState();
                    }
                    if (treeType == 1) {
                        return Blocks.PALE_OAK_FENCE.defaultBlockState();
                    }
                    if (treeType == 2) {
                        return Blocks.BIRCH_FENCE.defaultBlockState();
                    }
                    if (treeType == 3) {
                        return Blocks.CHERRY_FENCE.defaultBlockState();
                    }
                    if (treeType == 4) {
                        return Blocks.SPRUCE_FENCE.defaultBlockState();
                    }
                    if (treeType == 5) {
                        return Blocks.JUNGLE_FENCE.defaultBlockState();
                    }
                    return Blocks.ACACIA_FENCE.defaultBlockState();
                }
                if (roll < 0.05) {
                    if (treeType == 0) {
                        return (BlockState)Blocks.DARK_OAK_FENCE_GATE.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (treeType == 1) {
                        return (BlockState)Blocks.PALE_OAK_FENCE_GATE.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (treeType == 2) {
                        return (BlockState)Blocks.BIRCH_FENCE_GATE.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (treeType == 3) {
                        return (BlockState)Blocks.CHERRY_FENCE_GATE.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (treeType == 4) {
                        return (BlockState)Blocks.SPRUCE_FENCE_GATE.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    if (treeType == 5) {
                        return (BlockState)Blocks.JUNGLE_FENCE_GATE.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                    }
                    return (BlockState)Blocks.ACACIA_FENCE_GATE.defaultBlockState().setValue((Property)BlockStateProperties.HORIZONTAL_FACING, (Comparable)dir);
                }
                if (roll < 0.07) {
                    if (treeType == 0) {
                        return Blocks.MUD_BRICK_WALL.defaultBlockState();
                    }
                    if (treeType == 1) {
                        return Blocks.COBBLESTONE_WALL.defaultBlockState();
                    }
                    if (treeType == 2) {
                        return Blocks.DIORITE_WALL.defaultBlockState();
                    }
                    if (treeType == 3) {
                        return Blocks.BLACKSTONE_WALL.defaultBlockState();
                    }
                    if (treeType == 4) {
                        return Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState();
                    }
                    if (treeType == 5) {
                        return Blocks.MANGROVE_ROOTS.defaultBlockState();
                    }
                    return Blocks.GRANITE_WALL.defaultBlockState();
                }
                if (roll < 0.09) {
                    if (treeType == 2) {
                        return Blocks.BIRCH_FENCE.defaultBlockState();
                    }
                    if (treeType == 3) {
                        return Blocks.CHERRY_FENCE.defaultBlockState();
                    }
                }
                if (roll < 0.1) {
                    return Blocks.IRON_CHAIN.defaultBlockState();
                }
            } else if (y <= tcY) {
                if (roll < 0.03) {
                    if (treeType == 0) {
                        return Blocks.DARK_OAK_SLAB.defaultBlockState();
                    }
                    if (treeType == 1) {
                        return Blocks.PALE_OAK_SLAB.defaultBlockState();
                    }
                    if (treeType == 2) {
                        return Blocks.BIRCH_SLAB.defaultBlockState();
                    }
                    if (treeType == 3) {
                        return Blocks.CHERRY_SLAB.defaultBlockState();
                    }
                    if (treeType == 4) {
                        return Blocks.SPRUCE_SLAB.defaultBlockState();
                    }
                    if (treeType == 5) {
                        return Blocks.JUNGLE_SLAB.defaultBlockState();
                    }
                    return Blocks.ACACIA_SLAB.defaultBlockState();
                }
                if (roll < 0.05) {
                    return Blocks.MOSS_CARPET.defaultBlockState();
                }
            }
            return null;
        }
        if (isLeaf) {
            roll = lr.nextDouble();
            if (treeType == 0) {
                if (roll < 0.6) {
                    return (BlockState)Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.8) {
                    return (BlockState)Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.92) {
                    return (BlockState)Blocks.AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                return Blocks.MOSS_BLOCK.defaultBlockState();
            }
            if (treeType == 1) {
                if (gz >= 12556000 && gz < 12558000) {
                    return (BlockState)Blocks.PALE_OAK_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.7) {
                    return (BlockState)Blocks.PALE_OAK_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.88) {
                    return (BlockState)Blocks.BIRCH_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                return Blocks.MOSS_BLOCK.defaultBlockState();
            }
            if (treeType == 2) {
                if (roll < 0.65) {
                    return (BlockState)Blocks.BIRCH_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.8) {
                    return (BlockState)Blocks.AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.92) {
                    return (BlockState)Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                return Blocks.MOSS_BLOCK.defaultBlockState();
            }
            if (treeType == 3) {
                if (roll < 0.7) {
                    return (BlockState)Blocks.CHERRY_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.85) {
                    return (BlockState)Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.95) {
                    return Blocks.PINK_PETALS.defaultBlockState();
                }
                return Blocks.MOSS_BLOCK.defaultBlockState();
            }
            if (treeType == 4) {
                if (roll < 0.7) {
                    return (BlockState)Blocks.SPRUCE_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.85) {
                    return (BlockState)Blocks.AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.95) {
                    return (BlockState)Blocks.OAK_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                return Blocks.MOSS_BLOCK.defaultBlockState();
            }
            if (treeType == 5) {
                if (roll < 0.65) {
                    return (BlockState)Blocks.JUNGLE_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.8) {
                    return (BlockState)Blocks.AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                if (roll < 0.92) {
                    return (BlockState)Blocks.OAK_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
                }
                return Blocks.MOSS_BLOCK.defaultBlockState();
            }
            if (roll < 0.7) {
                return (BlockState)Blocks.ACACIA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
            }
            if (roll < 0.85) {
                return (BlockState)Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
            }
            if (roll < 0.95) {
                return (BlockState)Blocks.JUNGLE_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
            }
            return Blocks.MOSS_BLOCK.defaultBlockState();
        }
        boolean leafAbove = MixinChunkGenerator.unstableGen$isLeafBlock(treeType, variant, tcX, tcY, tcZ, H, gx, y + 1, gz, leafNoise, treeSeed);
        if (leafAbove) {
            double roll2 = lr.nextDouble();
            if (treeType == 0) {
                boolean isDarkforest;
                boolean bl = isDarkforest = gz >= 12558000 && gz < 12580000;
                if (roll2 < 0.12) {
                    return Blocks.CAVE_VINES.defaultBlockState();
                }
                if (roll2 < 0.17 && !isDarkforest) {
                    return Blocks.LANTERN.defaultBlockState();
                }
                if (roll2 < 0.25) {
                    return Blocks.GLOW_LICHEN.defaultBlockState();
                }
            } else if (treeType == 1) {
                if (gz < 12556000 || gz >= 12558000) {
                    if (roll2 < 0.2) {
                        return Blocks.WEEPING_VINES.defaultBlockState();
                    }
                    if (roll2 < 0.3) {
                        return Blocks.SPORE_BLOSSOM.defaultBlockState();
                    }
                }
            } else if (treeType == 2) {
                if (roll2 < 0.18) {
                    return Blocks.VINE.defaultBlockState();
                }
                if (roll2 < 0.28) {
                    return Blocks.GLOW_LICHEN.defaultBlockState();
                }
            } else if (treeType == 3) {
                if (roll2 < 0.08) {
                    return Blocks.SPORE_BLOSSOM.defaultBlockState();
                }
                if (roll2 < 0.22) {
                    return Blocks.PINK_PETALS.defaultBlockState();
                }
                if (roll2 < 0.3) {
                    return Blocks.HANGING_ROOTS.defaultBlockState();
                }
            } else if (treeType == 4) {
                if (roll2 < 0.08) {
                    return Blocks.LANTERN.defaultBlockState();
                }
                if (roll2 < 0.18) {
                    return Blocks.HANGING_ROOTS.defaultBlockState();
                }
            } else if (treeType == 5) {
                if (roll2 < 0.22) {
                    return Blocks.VINE.defaultBlockState();
                }
                if (roll2 < 0.3) {
                    return Blocks.HANGING_ROOTS.defaultBlockState();
                }
            } else if (treeType == 6) {
                if (roll2 < 0.08) {
                    return Blocks.SPORE_BLOSSOM.defaultBlockState();
                }
                if (roll2 < 0.18) {
                    return Blocks.HANGING_ROOTS.defaultBlockState();
                }
            }
        }
        return null;
    }

    private static double unstableGen$getRainbowHeight(int gx, int gz) {
        double largeHills = Math.sin((double)gx * 0.01) * Math.sin((double)gz * 0.01) * 22.0;
        double mediumHills = Math.sin((double)gx * 0.03 + 1.0) * Math.cos((double)gz * 0.03 + 2.0) * 8.0;
        double smallHills = Math.cos((double)gx * 0.07) * Math.sin((double)gz * 0.07) * 2.0;
        return 80.0 + largeHills + mediumHills + smallHills;
    }

    private static double unstableGen$getRavengerHeight(int gx, int gz) {
        double largeHills = Math.sin((double)gx * 0.01) * Math.sin((double)gz * 0.01) * 22.0;
        double mediumHills = Math.sin((double)gx * 0.03 + 1.0) * Math.cos((double)gz * 0.03 + 2.0) * 8.0;
        double smallHills = Math.cos((double)gx * 0.07) * Math.sin((double)gz * 0.07) * 2.0;
        return 80.0 + largeHills + mediumHills + smallHills;
    }

    private static double unstableGen$getWarpforestHeight(int gx, int gz) {
        double largeHills = Math.sin((double)gx * 0.015) * Math.sin((double)gz * 0.015) * 20.0;
        double mediumHills = Math.sin((double)gx * 0.04 + 1.0) * Math.cos((double)gz * 0.04 + 2.0) * 10.0;
        double smallHills = Math.cos((double)gx * 0.08) * Math.sin((double)gz * 0.08) * 3.0;
        double warpHeight = 90.0 + largeHills + mediumHills + smallHills;
        int transitionStart = 12620000;
        int transitionEnd = 12620100;
        if (gz < transitionEnd) {
            double ravengerHeight = MixinChunkGenerator.unstableGen$getRavengerHeight(gx, gz);
            double progress = (double)(gz - transitionStart) / (double)(transitionEnd - transitionStart);
            if (progress < 0.0) {
                progress = 0.0;
            }
            return ravengerHeight * (1.0 - progress) + warpHeight * progress;
        }
        return warpHeight;
    }

    private static BlockState unstableGen$getWarpforestGroundBlock(long worldSeed, int gx, int gz) {
        int cellX = Math.floorDiv(gx, 85);
        int cellZ = Math.floorDiv(gz - 12620000, 85);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                double noise;
                double distH;
                double baseRadius;
                double outerRadSq;
                int centerZ;
                double dz2;
                int centerX;
                double dx2;
                double distSqH;
                int cx = cellX + dx;
                int cz = cellZ + dz;
                long cellSeed = worldSeed ^ (long)cx * 3249871L ^ (long)cz * 91873111L ^ 0xF4234L;
                Random cr = new Random(cellSeed);
                if (!(cr.nextDouble() < 0.45) || !((distSqH = (dx2 = (double)(gx - (centerX = cx * 85 + 20 + cr.nextInt(45)))) * dx2 + (dz2 = (double)(gz - (centerZ = 12620000 + cz * 85 + 20 + cr.nextInt(45)))) * dz2) <= (outerRadSq = ((baseRadius = 12.0 + cr.nextDouble() * 12.0) + 10.0) * (baseRadius + 10.0))) || !((distH = Math.sqrt(distSqH)) <= baseRadius + 4.0 + (noise = Math.sin((double)gx * 0.3) * Math.cos((double)gz * 0.3)) * 6.0)) continue;
                double sculkNoise = Math.sin((double)gx * 0.6) * Math.cos((double)gz * 0.6);
                if (sculkNoise > 0.65) {
                    return Blocks.SCULK.defaultBlockState();
                }
                return Blocks.MUD.defaultBlockState();
            }
        }
        return null;
    }

    private static BlockState unstableGen$getDarkforestTreeBlock(WorldGenLevel world, long worldSeed, int gx, int y, int gz) {
        int cellX = Math.floorDiv(gx, 13);
        int cellZ = Math.floorDiv(gz, 13);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                long leafHash;
                double leafNoise;
                long treeSeed;
                Random tr;
                BlockState state;
                int H;
                double smallHills;
                double mediumHills;
                double largeHills;
                double targetHeight;
                int tcY;
                int cx = cellX + dx;
                int cz = cellZ + dz;
                long cellSeed = worldSeed ^ (long)cx * 31298711L ^ (long)cz * 116129781L ^ 0x22B8L;
                Random rand = new Random(cellSeed);
                if (!(rand.nextDouble() < 0.6)) continue;
                int tcX = cx * 13 + 2 + rand.nextInt(9);
                int tcZ = cz * 13 + 2 + rand.nextInt(9);
                if (Math.abs(gx - tcX) > 50 || Math.abs(gz - tcZ) > 50 || tcZ < 12559100 || (tcY = (int)Math.round(targetHeight = 62.0 + (largeHills = Math.sin((double)tcX * 0.015) * Math.sin((double)tcZ * 0.015) * 8.0) + (mediumHills = Math.sin((double)tcX * 0.04) * Math.cos((double)tcZ * 0.04) * 4.0) + (smallHills = Math.cos((double)tcX * 0.08) * Math.sin((double)tcZ * 0.08) * 1.5))) < 30) continue;
                int treeType = 0;
                int variant = rand.nextInt(3);
                int n = H = variant == 0 ? 15 + rand.nextInt(5) : 24 + rand.nextInt(8);
                if (y < tcY - 5 || y > tcY + H + 20 || (state = MixinChunkGenerator.unstableGen$getDetailedBlock(tr = new Random(treeSeed = worldSeed ^ (long)tcX * 73856093L ^ (long)tcZ * 19349663L ^ 0x1E61L), treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise = (double)(Math.abs(leafHash = worldSeed ^ (long)gx * 19349663L ^ (long)y * 83492791L ^ (long)gz * 73856093L) % 100L) / 100.0, treeSeed)) == null) continue;
                return state;
            }
        }
        return null;
    }

    private static BlockState unstableGen$getWartsfieldTreeBlock(WorldGenLevel world, long worldSeed, int gx, int y, int gz) {
        int cellX = Math.floorDiv(gx, 13);
        int cellZ = Math.floorDiv(gz, 13);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                long leafHash;
                double leafNoise;
                long treeSeed;
                Random tr;
                BlockState state;
                int H;
                int tcZ;
                int tcX;
                int tcY;
                int cx = cellX + dx;
                int cz = cellZ + dz;
                long cellSeed = worldSeed ^ (long)cx * 31298711L ^ (long)cz * 116129781L ^ 0x22B8L;
                Random rand = new Random(cellSeed);
                if (!(rand.nextDouble() < 0.6) || (tcY = world.getHeight(Heightmap.Types.WORLD_SURFACE_WG, tcX = cx * 13 + 2 + rand.nextInt(9), tcZ = cz * 13 + 2 + rand.nextInt(9))) < 30) continue;
                int treeType = 1;
                int variant = rand.nextInt(3);
                int n = H = variant == 1 ? 20 + rand.nextInt(5) : 12 + rand.nextInt(8);
                if (y < tcY - 5 || y > tcY + H + 20 || (state = MixinChunkGenerator.unstableGen$getDetailedBlock(tr = new Random(treeSeed = worldSeed ^ (long)tcX * 73856093L ^ (long)tcZ * 19349663L ^ 0x1E61L), treeType, variant, tcX, tcY, tcZ, H, gx, y, gz, leafNoise = (double)(Math.abs(leafHash = worldSeed ^ (long)gx * 19349663L ^ (long)y * 83492791L ^ (long)gz * 73856093L) % 100L) / 100.0, treeSeed)) == null) continue;
                return state;
            }
        }
        return null;
    }

    private static BlockState unstableGen$getWarpforestTreeBlock(long worldSeed, int gx, int y, int gz) {
        int cellX = Math.floorDiv(gx, 85);
        int cellZ = Math.floorDiv(gz - 12620000, 85);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                double centerGround;
                double maxBranchReach;
                int cx = cellX + dx;
                int cz = cellZ + dz;
                long cellSeed = worldSeed ^ (long)cx * 3249871L ^ (long)cz * 91873111L ^ 0xF4234L;
                Random cr = new Random(cellSeed);
                if (!(cr.nextDouble() < 0.45)) continue;
                int centerX = cx * 85 + 20 + cr.nextInt(45);
                int centerZ = 12620000 + cz * 85 + 20 + cr.nextInt(45);
                double baseRadius = 12.0 + cr.nextDouble() * 12.0;
                int height = 120 + cr.nextInt(40);
                double dx2 = gx - centerX;
                double dz2 = gz - centerZ;
                double distSq = dx2 * dx2 + dz2 * dz2;
                double distH = Math.sqrt(distSq);
                if (distH > baseRadius + (maxBranchReach = 50.0) + 10.0 || (double)y < (centerGround = MixinChunkGenerator.unstableGen$getWarpforestHeight(centerX, centerZ)) - 20.0 || (double)y > centerGround + (double)height + 110.0) continue;
                double taperRate = 0.1 + new Random(cellSeed + 77L).nextDouble() * 0.08;
                int numBranches = 6 + cr.nextInt(3);
                double topRadius = baseRadius * (1.0 - taperRate);
                double[] branchThetas = new double[numBranches];
                double[] branchMaxOuts = new double[numBranches];
                int[] branchLengths = new int[numBranches];
                for (int i = 0; i < numBranches; ++i) {
                    Random br = new Random(cellSeed + 200L + (long)i * 37L);
                    branchThetas[i] = (double)i * 2.0 * Math.PI / (double)numBranches + br.nextDouble() * 0.2;
                    branchMaxOuts[i] = 25.0 + br.nextDouble() * 15.0;
                    branchLengths[i] = 40 + br.nextInt(20);
                }
                if ((double)y >= centerGround - 20.0 && (double)y <= centerGround + (double)height) {
                    double effectiveRadius;
                    boolean inTrunk;
                    double radius;
                    double progress = ((double)y - centerGround) / (double)height;
                    if (progress < 0.0) {
                        progress = 0.0;
                    }
                    if ((radius = baseRadius * (1.0 - progress * taperRate)) < 1.0) {
                        radius = 1.0;
                    }
                    double angle = Math.atan2(dz2, dx2);
                    double rootFlare = 0.0;
                    if (progress < 0.25) {
                        double flareStrength = 1.0 - progress / 0.25;
                        rootFlare = (Math.sin(angle * 6.0 + new Random(cellSeed + 99L).nextDouble() * 2.0) * 3.5 + Math.cos(angle * 4.0) * 1.5) * flareStrength;
                    }
                    boolean bl = inTrunk = distH <= (effectiveRadius = radius + rootFlare);
                    if (inTrunk && progress >= 0.82) {
                        double splitZone = (progress - 0.82) / 0.18;
                        double minBranchAngleDiff = Math.PI;
                        for (int i = 0; i < numBranches; ++i) {
                            double bTheta = branchThetas[i];
                            double diff = Math.abs(Math.atan2(Math.sin(angle - bTheta), Math.cos(angle - bTheta)));
                            if (!(diff < minBranchAngleDiff)) continue;
                            minBranchAngleDiff = diff;
                        }
                        double halfGap = Math.PI / (double)numBranches;
                        double betweenFactor = Math.min(minBranchAngleDiff / halfGap, 1.0);
                        double erosion = splitZone * splitZone * betweenFactor * effectiveRadius * 1.1;
                        if (distH > effectiveRadius - erosion) {
                            inTrunk = false;
                        }
                    }
                    if (progress < 1.0 && inTrunk) {
                        double sculkTreeNoise;
                        double spotFreqY;
                        double spotFreqX;
                        int numBolts = 2 + cr.nextInt(3);
                        boolean isLightning = false;
                        boolean isFroglight = false;
                        for (int j = 0; j < numBolts; ++j) {
                            double branchThickness;
                            double branchWiggle;
                            double branchAngle;
                            double branchAngleDiff;
                            double branchLinearDist;
                            double branchStartVal;
                            double boltThickness;
                            long boltSeed = cellSeed + (long)j * 1000L;
                            Random br = new Random(boltSeed);
                            double boltAngleBase = (double)j * 2.0 * Math.PI / (double)numBolts + br.nextDouble() * 0.8;
                            double wiggleFreq1 = 0.04 + br.nextDouble() * 0.05;
                            double wiggleFreq2 = 0.1 + br.nextDouble() * 0.1;
                            double boltAngle = boltAngleBase + Math.sin((double)y * wiggleFreq1) * 0.6 + Math.cos((double)y * wiggleFreq2) * 0.3 + Math.sin((double)y * 0.015) * 0.9;
                            double angle2 = Math.atan2(dz2, dx2);
                            double angleDiff = Math.abs(Math.atan2(Math.sin(angle2 - boltAngle), Math.cos(angle2 - boltAngle)));
                            double linearDist = angleDiff * effectiveRadius;
                            if (linearDist <= (boltThickness = 2.0 + Math.sin((double)y * 0.05) * 0.8)) {
                                if (distH > effectiveRadius - 1.4) {
                                    isLightning = true;
                                    break;
                                }
                                if (!(distH > effectiveRadius - 3.2)) break;
                                isFroglight = true;
                                break;
                            }
                            if (!((double)y > centerGround + (double)height * 0.15) || !((double)y < centerGround + (double)height * 0.85) || !((branchStartVal = Math.sin((double)y * 0.08) * Math.cos((double)y * 0.12)) > 0.84) || !((branchLinearDist = (branchAngleDiff = Math.abs(Math.atan2(Math.sin(angle2 - (branchAngle = boltAngle + (branchWiggle = Math.sin((double)y * 0.25) * 0.9 + ((double)y - centerGround) * 0.012))), Math.cos(angle2 - branchAngle)))) * effectiveRadius) <= (branchThickness = 1.0 + Math.cos((double)y * 0.06) * 0.4))) continue;
                            if (distH > effectiveRadius - 1.4) {
                                isLightning = true;
                                break;
                            }
                            if (!(distH > effectiveRadius - 2.8)) break;
                            isFroglight = true;
                            break;
                        }
                        if (isLightning) {
                            return Blocks.STAINED_GLASS.pick(DyeColor.LIGHT_BLUE).defaultBlockState();
                        }
                        if (isFroglight) {
                            return Blocks.VERDANT_FROGLIGHT.defaultBlockState();
                        }
                        double angle2 = Math.atan2(dz2, dx2);
                        double spotVal = Math.sin(angle2 * (spotFreqX = 2.0 + cr.nextDouble() * 2.0) + (double)y * (spotFreqY = 0.04 + cr.nextDouble() * 0.04)) * Math.cos(angle2 * 1.5 - (double)y * 0.02) + Math.sin((double)y * 0.08) * 0.35;
                        if (spotVal > 0.32) {
                            return Blocks.DARK_PRISMARINE.defaultBlockState();
                        }
                        double hyphaeVal = Math.sin(angle2 * 4.0 - (double)y * 0.07) * Math.cos(angle2 * 2.5 + (double)y * 0.05) + Math.sin((double)y * 0.035) * 0.45;
                        if (hyphaeVal > -0.15 || spotVal > 0.12) {
                            return Blocks.WARPED_HYPHAE.defaultBlockState();
                        }
                        if ((double)y <= centerGround + 12.0 && (sculkTreeNoise = Math.sin((double)gx * 0.5) * Math.cos((double)gz * 0.5) * Math.sin((double)y * 0.5)) > 0.45) {
                            return Blocks.SCULK.defaultBlockState();
                        }
                        return Blocks.MUD.defaultBlockState();
                    }
                }
                if (!((double)y >= centerGround + (double)height - 18.0) || !((double)y <= centerGround + (double)height + 100.0)) continue;
                double maxMaxOut = 0.0;
                double maxBLength = 0.0;
                for (int i = 0; i < numBranches; ++i) {
                    if (branchMaxOuts[i] > maxMaxOut) {
                        maxMaxOut = branchMaxOuts[i];
                    }
                    if (!((double)branchLengths[i] > maxBLength)) continue;
                    maxBLength = branchLengths[i];
                }
                double canopyRadius = maxMaxOut + 18.0;
                boolean isLeaf = false;
                if (distH <= canopyRadius) {
                    double edgeProg;
                    double noise;
                    double idealY = centerGround + (double)height + maxBLength + 2.0;
                    double droop = 0.0;
                    if (distH < maxMaxOut) {
                        double innerProg = (maxMaxOut - distH) / maxMaxOut;
                        droop = Math.pow(innerProg, 2.0) * 4.0;
                    } else {
                        double outerProg = (distH - maxMaxOut) / 18.0;
                        droop = Math.pow(outerProg, 2.0) * 15.0;
                    }
                    idealY -= droop;
                    double angle = Math.atan2(dz2, dx2);
                    double layerWave = Math.sin(distH * 0.3) * 2.0 + Math.cos(angle * (double)numBranches * 2.0) * 1.5;
                    double dyLeaf = (double)y - (idealY += layerWave);
                    double thickness = 3.5;
                    if (dyLeaf >= -thickness && dyLeaf <= 1.0 && (noise = Math.sin((double)gx * 0.4) * Math.cos((double)gz * 0.4) * Math.sin((double)y * 0.5)) > -0.2) {
                        isLeaf = true;
                    }
                    if ((edgeProg = distH / canopyRadius) > 0.5) {
                        double noise2;
                        double idealY2 = idealY - 4.0 - Math.sin(distH * 0.4) * 1.5;
                        double dyLeaf2 = (double)y - idealY2;
                        if (!isLeaf && dyLeaf2 >= -2.0 && dyLeaf2 <= 0.0 && (noise2 = Math.sin((double)gx * 0.5 + 10.0) * Math.cos((double)gz * 0.5 - 10.0) * Math.sin((double)y * 0.6)) > 0.0) {
                            isLeaf = true;
                        }
                    }
                }
                boolean inBranch = false;
                for (int i = 0; i < numBranches; ++i) {
                    double dz3;
                    double dx3;
                    double theta = branchThetas[i];
                    double branchStartX = (double)centerX + Math.cos(theta) * topRadius * 0.7;
                    double branchStartZ = (double)centerZ + Math.sin(theta) * topRadius * 0.7;
                    double branchStartY = centerGround + (double)height - 1.0;
                    int bLength = branchLengths[i];
                    double maxOut = branchMaxOuts[i];
                    int s = y - (int)Math.round(branchStartY);
                    if (inBranch || s < -15 || s > bLength) continue;
                    double prog = (double)s / (double)bLength;
                    if (prog < 0.0) {
                        prog = 0.0;
                    }
                    double horizontalOffset = Math.pow(prog, 1.6) * maxOut;
                    double branchX = branchStartX + Math.cos(theta) * horizontalOffset + Math.sin(prog * 5.0) * 1.5;
                    double branchZ = branchStartZ + Math.sin(theta) * horizontalOffset + Math.cos(prog * 5.0) * 1.5;
                    double branchRadius = 4.5 * (1.0 - prog * 0.72);
                    if (branchRadius < 1.2) {
                        branchRadius = 1.2;
                    }
                    if (!((dx3 = (double)gx - branchX) * dx3 + (dz3 = (double)gz - branchZ) * dz3 <= branchRadius * branchRadius)) continue;
                    inBranch = true;
                }
                if (inBranch) {
                    double angle = Math.atan2(dz2, dx2);
                    double spotVal = Math.sin(angle * 3.0 + (double)y * 0.07) * Math.cos(angle * 2.0 - (double)y * 0.04) + Math.sin((double)y * 0.12) * 0.35;
                    if (spotVal > 0.32) {
                        return Blocks.DARK_PRISMARINE.defaultBlockState();
                    }
                    double hyphaeVal = Math.sin(angle * 4.0 - (double)y * 0.08) * Math.cos(angle * 2.5 + (double)y * 0.06) + Math.sin((double)y * 0.04) * 0.45;
                    if (hyphaeVal > -0.15 || spotVal > 0.12) {
                        return Blocks.WARPED_HYPHAE.defaultBlockState();
                    }
                    return Blocks.MUD.defaultBlockState();
                }
                if (!isLeaf) continue;
                return Blocks.WARPED_WART_BLOCK.defaultBlockState();
            }
        }
        return null;
    }

    private static double unstableGen$getMountainHeight(int gx, int gz) {
        if (gz < 12600200) {
            return 0.0;
        }
        int cellX = Math.floorDiv(gx, 110);
        int cellZ = Math.floorDiv(gz - 12600200, 110);
        double maxHeight = 0.0;
        for (int dx = -1; dx <= 1; ++dx) {
            block1: for (int dz = -1; dz <= 1; ++dz) {
                double dist;
                double cdz;
                double cdx;
                double borderNoise;
                double radius;
                double radiusMod;
                double angle;
                double pt;
                double bulge;
                double taper;
                double curCenterZ;
                double curCenterX;
                double progress;
                int y;
                long cHash;
                Random cr;
                int cx = cellX + dx;
                int cz = cellZ + dz;
                if (cz < 0 || !((cr = new Random(cHash = (long)cx * 42398471L ^ (long)cz * 91873111L ^ 0x22B8L)).nextDouble() < 0.8)) continue;
                double centerX = cx * 110 + 10 + cr.nextInt(90);
                double centerZ = 12600200 + cz * 110 + 10 + cr.nextInt(90);
                double centerGround = MixinChunkGenerator.unstableGen$getRavengerHeight((int)centerX, (int)centerZ);
                double butteHeight = 120.0 + cr.nextDouble() * 100.0;
                if (centerZ >= 1.26007E7 && centerZ <= 1.26009E7) {
                    double targetRoofY = 265.0;
                    double roofBase = targetRoofY + Math.sin(centerX * 0.06) * Math.cos(centerZ * 0.06) * 10.0 + Math.cos(centerX * 0.03) * 6.0;
                    butteHeight = roofBase - centerGround + 3.0;
                }
                double baseRadius = 24.0 + cr.nextDouble() * 32.0;
                double shiftX = cr.nextDouble() * 5.0 - 2.5;
                double shiftZ = cr.nextDouble() * 5.0 - 2.5;
                double phase = cr.nextDouble() * Math.PI * 2.0;
                double peakY = centerGround + butteHeight;
                double dxDist = (double)gx - centerX;
                double dzDist = (double)gz - centerZ;
                double baseDist = Math.sqrt(dxDist * dxDist + dzDist * dzDist);
                if (baseDist > baseRadius * 1.8 + 8.0) continue;
                int peakYInt = (int)Math.round(peakY);
                int groundInt = (int)Math.round(centerGround);
                int foundY = -1;
                for (y = peakYInt; y >= groundInt; y -= 8) {
                    progress = ((double)y - centerGround) / butteHeight;
                    curCenterX = centerX + Math.sin(progress * Math.PI + phase) * shiftX * 6.0;
                    curCenterZ = centerZ + Math.cos(progress * Math.PI + phase) * shiftZ * 6.0;
                    taper = 1.0 - progress;
                    bulge = 1.0 + 0.22 * Math.sin(progress * 3.5 * Math.PI) + 0.08 * Math.sin(progress * 10.0 * Math.PI);
                    if (progress > 0.85) {
                        pt = (1.0 - progress) / 0.15;
                        taper *= Math.sqrt(pt);
                    }
                    angle = Math.atan2((double)gz - curCenterZ, (double)gx - curCenterX);
                    radiusMod = 1.0 + 0.35 * Math.sin(angle * 3.0 + phase) + 0.15 * Math.cos(angle * 7.0 - phase);
                    radius = baseRadius * taper * bulge * radiusMod;
                    borderNoise = Math.sin(angle * 5.0) * 1.5 + Math.cos(angle * 12.0) * 0.6;
                    cdx = (double)gx - curCenterX;
                    cdz = (double)gz - curCenterZ;
                    dist = Math.sqrt(cdx * cdx + cdz * cdz) + borderNoise;
                    if (!(dist <= radius)) continue;
                    foundY = y;
                    break;
                }
                if (foundY < groundInt) continue;
                for (y = foundY; y <= Math.min(foundY + 15, peakYInt); ++y) {
                    progress = ((double)y - centerGround) / butteHeight;
                    curCenterX = centerX + Math.sin(progress * Math.PI + phase) * shiftX * 6.0;
                    curCenterZ = centerZ + Math.cos(progress * Math.PI + phase) * shiftZ * 6.0;
                    taper = 1.0 - progress;
                    bulge = 1.0 + 0.22 * Math.sin(progress * 3.5 * Math.PI) + 0.08 * Math.sin(progress * 10.0 * Math.PI);
                    if (progress > 0.85) {
                        pt = (1.0 - progress) / 0.15;
                        taper *= Math.sqrt(pt);
                    }
                    angle = Math.atan2((double)gz - curCenterZ, (double)gx - curCenterX);
                    radiusMod = 1.0 + 0.35 * Math.sin(angle * 3.0 + phase) + 0.15 * Math.cos(angle * 7.0 - phase);
                    radius = baseRadius * taper * bulge * radiusMod;
                    borderNoise = Math.sin(angle * 5.0) * 1.5 + Math.cos(angle * 12.0) * 0.6;
                    cdx = (double)gx - curCenterX;
                    cdz = (double)gz - curCenterZ;
                    dist = Math.sqrt(cdx * cdx + cdz * cdz) + borderNoise;
                    if (dist > radius) {
                        if (!((double)(y - 1) > maxHeight)) continue block1;
                        maxHeight = y - 1;
                        continue block1;
                    }
                    if (y != Math.min(foundY + 15, peakYInt) || !((double)y > maxHeight)) continue;
                    maxHeight = y;
                }
            }
        }
        return maxHeight;
    }

    private static BlockState unstableGen$getMountainBlock(int gx, int y, int gz) {
        double bandNoise = Math.sin((double)gx * 0.05) * Math.cos((double)gz * 0.05) * 1.5;
        int stratifiedY = (int)Math.round((double)y + bandNoise);
        int layer = Math.floorMod(stratifiedY, 20);
        switch (layer) {
            case 0: 
            case 1: 
            case 2: {
                return Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState();
            }
            case 3: {
                return Blocks.TERRACOTTA.defaultBlockState();
            }
            case 4: 
            case 5: {
                return Blocks.DYED_TERRACOTTA.pick(DyeColor.YELLOW).defaultBlockState();
            }
            case 6: {
                return Blocks.DYED_TERRACOTTA.pick(DyeColor.WHITE).defaultBlockState();
            }
            case 7: 
            case 8: 
            case 9: {
                return Blocks.DYED_TERRACOTTA.pick(DyeColor.RED).defaultBlockState();
            }
            case 10: {
                return Blocks.DYED_TERRACOTTA.pick(DyeColor.BROWN).defaultBlockState();
            }
            case 11: 
            case 12: 
            case 13: 
            case 14: {
                return Blocks.RED_SANDSTONE.defaultBlockState();
            }
            case 15: 
            case 16: {
                return Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState();
            }
        }
        return Blocks.TERRACOTTA.defaultBlockState();
    }

    @Inject(method={"applyBiomeDecoration"}, at={@At(value="RETURN")})
    private void unstableGen$clearPlainsTrees(WorldGenLevel world, ChunkAccess chunk, StructureManager structureAccessor, CallbackInfo ci) {
        int botY = chunk.getMinY();
        int topY = botY + chunk.getHeight() - 1;
        int sX = chunk.getPos().getMinBlockX();
        int sZ = chunk.getPos().getMinBlockZ();
        if (botY == -64 && topY >= 319 && Math.max(Math.abs(sX), Math.abs(sZ)) < 12550000) {
            BlockPos.MutableBlockPos pPos = new BlockPos.MutableBlockPos();
            for (int x = 0; x < 16; ++x) {
                for (int z = 0; z < 16; ++z) {
                    int gx = sX + x;
                    int gz = sZ + z;
                    double flatArea = GreatSeaTerrain.noise2D((double)gx / 400.0, (double)gz / 400.0, 54321L);
                    if (!(flatArea > 0.5)) continue;
                    int surfY = 250;
                    pPos.set(x, surfY, z);
                    while (surfY > botY && chunk.getBlockState((BlockPos)pPos).isAir()) {
                        pPos.set(x, --surfY, z);
                    }
                    Holder biome = chunk.getNoiseBiome(x / 4, surfY / 4, z / 4);
                    if (!biome.unwrapKey().isPresent() || !((ResourceKey)biome.unwrapKey().get()).identifier().getPath().equals("plains")) continue;
                    for (int y = surfY + 1; y <= surfY + 20; ++y) {
                        pPos.set(x, y, z);
                        BlockState bs = chunk.getBlockState((BlockPos)pPos);
                        if (!bs.is(BlockTags.LOGS) && !bs.is(BlockTags.LEAVES)) continue;
                        chunk.setBlockState((BlockPos)pPos, Blocks.AIR.defaultBlockState(), 0);
                    }
                }
            }
        }
    }
}

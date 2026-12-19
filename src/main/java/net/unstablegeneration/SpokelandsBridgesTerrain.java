/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Vec3i
 *  net.minecraft.resources.Identifier
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.level.ServerLevelAccessor
 *  net.minecraft.world.level.WorldGenLevel
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.Mirror
 *  net.minecraft.world.level.block.PointedDripstoneBlock
 *  net.minecraft.world.level.block.Rotation
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.DripstoneThickness
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.chunk.ChunkAccess
 *  net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor
 *  net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor
 *  net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings
 *  net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
 *  net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate
 *  net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager
 */
package net.unstablegeneration;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.JigsawReplacementProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.unstablegeneration.UnstableGenerationMod;

public final class SpokelandsBridgesTerrain {
    private static final ThreadLocal<Map<Long, ColumnState>> COLUMN_CACHE = ThreadLocal.withInitial(() -> new LinkedHashMap<Long, ColumnState>(1024, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, ColumnState> eldest) {
            return this.size() > 1024;
        }
    });

    private SpokelandsBridgesTerrain() {
    }

    private static int hash(int x, int z, long seed) {
        long h = seed;
        h ^= (long)x * -7046029254386353131L;
        h ^= (long)z * 7809847782465536322L;
        h = (h ^ h >>> 30) * -4658895280553007687L;
        h = (h ^ h >>> 27) * -7723592293110705685L;
        return (int)(h ^ h >>> 31);
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    private static double grad2D(int hash, double x, double z) {
        int h = hash & 7;
        double u = h < 4 ? x : z;
        double v = h < 4 ? z : x;
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    public static double noise2D(double x, double z, long seed) {
        int xi = (int)Math.floor(x);
        int zi = (int)Math.floor(z);
        double xf = x - (double)xi;
        double zf = z - (double)zi;
        double u = SpokelandsBridgesTerrain.fade(xf);
        double v = SpokelandsBridgesTerrain.fade(zf);
        double n00 = SpokelandsBridgesTerrain.grad2D(SpokelandsBridgesTerrain.hash(xi, zi, seed), xf, zf);
        double n10 = SpokelandsBridgesTerrain.grad2D(SpokelandsBridgesTerrain.hash(xi + 1, zi, seed), xf - 1.0, zf);
        double n01 = SpokelandsBridgesTerrain.grad2D(SpokelandsBridgesTerrain.hash(xi, zi + 1, seed), xf, zf - 1.0);
        double n11 = SpokelandsBridgesTerrain.grad2D(SpokelandsBridgesTerrain.hash(xi + 1, zi + 1, seed), xf - 1.0, zf - 1.0);
        double x1 = Mth.method_16436((double)u, (double)n00, (double)n10);
        double x2 = Mth.method_16436((double)u, (double)n01, (double)n11);
        return Mth.method_16436((double)v, (double)x1, (double)x2);
    }

    public static void generateHouses(WorldGenLevel world, ChunkAccess chunk) {
        int chunkX = chunk.method_12004().field_9181;
        int chunkZ = chunk.method_12004().field_9180;
        int[][] slots = new int[][]{{2, 2}, {9, 2}, {2, 9}, {9, 9}};
        boolean[] hasHouse = new boolean[slots.length];
        MinecraftServer cachedServer = UnstableGenerationMod.CACHED_SERVER;
        for (int i = 0; i < slots.length; ++i) {
            boolean placed;
            int localX = slots[i][0];
            int localZ = slots[i][1];
            int startX = chunk.method_12004().method_8326() + localX;
            int startZ = chunk.method_12004().method_8328() + localZ;
            double cellSize = 80.0;
            VoronoiResult v = SpokelandsBridgesTerrain.getVoronoi(startX, startZ, cellSize, 999L);
            double pDx = (double)startX - v.cx;
            double pDz = (double)startZ - v.cz;
            if (!(pDx * pDx + pDz * pDz >= 196.0)) continue;
            int slotHash = SpokelandsBridgesTerrain.hash(chunkX, chunkZ, 888L + (long)i * 555L);
            int floorY = SpokelandsBridgesTerrain.getFloorY(startX, startZ);
            String[] templates = new String[]{"village/plains/houses/plains_small_house_1", "village/plains/houses/plains_small_house_3", "village/plains/houses/plains_hut_1", "village/plains/houses/plains_hut_2", "village/plains/houses/plains_tool_smith_1", "village/plains/houses/plains_fletcher_house_1"};
            int templateIdx = Math.abs(slotHash) % templates.length;
            String templatePath = templates[templateIdx];
            Rotation[] rotValues = Rotation.values();
            Rotation rot = rotValues[Math.abs(slotHash >> 8) % rotValues.length];
            int finalFloorY = floorY;
            int finalStartX = startX;
            int finalStartZ = startZ;
            int slotI = i;
            if (cachedServer == null || !(placed = SpokelandsBridgesTerrain.placeHouseTemplate(world, cachedServer, templatePath, rot, finalStartX, finalFloorY, finalStartZ))) continue;
            hasHouse[slotI] = true;
        }
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int lx = 0; lx < 16; ++lx) {
            for (int lz = 0; lz < 16; ++lz) {
                int dripHash;
                int gx = chunk.method_12004().method_8326() + lx;
                int gz = chunk.method_12004().method_8328() + lz;
                boolean occupied = false;
                if (hasHouse[0] && lx >= 2 && lx <= 8 && lz >= 2 && lz <= 8) {
                    occupied = true;
                }
                if (hasHouse[1] && lx >= 9 && lx <= 15 && lz >= 2 && lz <= 8) {
                    occupied = true;
                }
                if (hasHouse[2] && lx >= 2 && lx <= 8 && lz >= 9 && lz <= 15) {
                    occupied = true;
                }
                if (hasHouse[3] && lx >= 9 && lx <= 15 && lz >= 9 && lz <= 15) {
                    occupied = true;
                }
                if (occupied || Math.abs(dripHash = SpokelandsBridgesTerrain.hash(gx, gz, 9999L)) % 100 >= 15) continue;
                int localGroundY = SpokelandsBridgesTerrain.getFloorY(gx, gz);
                int dripHeight = 1 + Math.abs(dripHash / 100) % 7;
                BlockPos spawnPos = new BlockPos(gx, localGroundY + 1, gz);
                boolean canPlace = true;
                try {
                    for (int dy = 0; dy < dripHeight; ++dy) {
                        if (world.method_8320(spawnPos.method_10086(dy)).method_26215()) continue;
                        canPlace = false;
                        break;
                    }
                }
                catch (Exception e) {
                    canPlace = false;
                }
                if (!canPlace) continue;
                SpokelandsBridgesTerrain.placeStalagmite(world, spawnPos, dripHeight);
            }
        }
    }

    private static boolean placeHouseTemplate(WorldGenLevel world, MinecraftServer server, String templatePath, Rotation rot, int startX, int floorY, int startZ) {
        try {
            StructureTemplateManager templateManager = server.method_27727();
            Optional templateOpt = templateManager.method_15094(Identifier.method_60655((String)"minecraft", (String)templatePath));
            if (!templateOpt.isPresent()) {
                return false;
            }
            StructureTemplate template = (StructureTemplate)templateOpt.get();
            BlockPos placementPos = new BlockPos(startX, floorY + 1, startZ);
            StructurePlaceSettings placementData = new StructurePlaceSettings().method_15125(Mirror.field_11302).method_15123(rot).method_15133(true).method_15131(false);
            placementData.method_16184((StructureProcessor)BlockIgnoreProcessor.field_16718);
            placementData.method_16184((StructureProcessor)JigsawReplacementProcessor.field_16871);
            template.method_15172((ServerLevelAccessor)world, placementPos, placementPos, placementData, world.method_8409(), 2);
            Vec3i size = template.method_15160();
            int w = size.method_10263();
            int hBox = size.method_10264();
            int d = size.method_10260();
            BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
            for (int dx = -2; dx <= w + 2; ++dx) {
                for (int dz2 = -2; dz2 <= d + 2; ++dz2) {
                    int targetX = startX + dx;
                    int targetZ = startZ + dz2;
                    int localGroundY = SpokelandsBridgesTerrain.getFloorY(targetX, targetZ);
                    if (dx >= 0 && dx < w && dz2 >= 0 && dz2 < d) {
                        for (int yOffset = floorY; yOffset > localGroundY; --yOffset) {
                            mutablePos.method_10103(targetX, yOffset, targetZ);
                            world.method_8652((BlockPos)mutablePos, Blocks.field_10445.method_9564(), 2);
                        }
                    }
                    for (int dy = -2; dy <= hBox + 2; ++dy) {
                        int targetY = floorY + 1 + dy;
                        mutablePos.method_10103(targetX, targetY, targetZ);
                        BlockState state = world.method_8320((BlockPos)mutablePos);
                        if (state == null || !state.method_27852(Blocks.field_16540) && !state.method_27852(Blocks.field_10465)) continue;
                        world.method_8652((BlockPos)mutablePos, Blocks.field_10124.method_9564(), 2);
                    }
                }
            }
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    private static void placeStalagmite(WorldGenLevel world, BlockPos pos, int height) {
        for (int i = 0; i < height; ++i) {
            BlockPos currentPos = pos.method_10086(i);
            BlockState state = (BlockState)Blocks.field_28048.method_9564().method_11657((Property)PointedDripstoneBlock.field_28050, (Comparable)Direction.field_11036);
            DripstoneThickness thickness = i == height - 1 ? DripstoneThickness.field_28065 : (i == height - 2 ? DripstoneThickness.field_28066 : (i == 0 ? DripstoneThickness.field_28068 : DripstoneThickness.field_28067));
            state = (BlockState)state.method_11657((Property)PointedDripstoneBlock.field_28051, (Comparable)thickness);
            world.method_8652(currentPos, state, 0);
        }
    }

    public static int getFloorY(int gx, int gz) {
        double smoothBulge = SpokelandsBridgesTerrain.noise2D((double)gx * 0.025, (double)gz * 0.025, 11111L) * 5.0;
        double stepNoise = SpokelandsBridgesTerrain.noise2D((double)gx * 0.05, (double)gz * 0.05, 22222L);
        int step = (int)Math.floor(stepNoise * 2.5) * 3;
        return -50 + (int)Math.round(smoothBulge) + step;
    }

    public static VoronoiResult getVoronoi(double x, double z, double cellSize, long seed) {
        double cellX = x / cellSize;
        double cellZ = z / cellSize;
        int xi = (int)Math.floor(cellX);
        int zi = (int)Math.floor(cellZ);
        double d1 = Double.MAX_VALUE;
        int hash1 = 0;
        double cxBest = 0.0;
        double czBest = 0.0;
        for (int xOffset = -1; xOffset <= 1; ++xOffset) {
            for (int zOffset = -1; zOffset <= 1; ++zOffset) {
                double rz;
                double centerRealZ;
                double dz;
                int cx = xi + xOffset;
                int cz = zi + zOffset;
                int h = SpokelandsBridgesTerrain.hash(cx, cz, seed);
                double rx = (double)(Math.abs(h) % 1000) / 1000.0;
                double centerRealX = ((double)cx + rx) * cellSize;
                double dx = centerRealX - x;
                double dist = Math.sqrt(dx * dx + (dz = (centerRealZ = ((double)cz + (rz = (double)(Math.abs(SpokelandsBridgesTerrain.hash(cx, cz, seed ^ 0x12345L)) % 1000) / 1000.0)) * cellSize) - z) * dz);
                if (!(dist < d1)) continue;
                d1 = dist;
                hash1 = h;
                cxBest = centerRealX;
                czBest = centerRealZ;
            }
        }
        VoronoiResult result = new VoronoiResult();
        result.d1 = d1;
        result.closestHash = hash1;
        result.cx = cxBest;
        result.cz = czBest;
        return result;
    }

    private static BridgeResult getBridge(double gx, double gz, double cellSize, long seed) {
        BridgeResult result = new BridgeResult();
        result.onBridge = false;
        result.distToEdge = Double.MAX_VALUE;
        double cellX = gx / cellSize;
        double cellZ = gz / cellSize;
        int xi = (int)Math.floor(cellX);
        int zi = (int)Math.floor(cellZ);
        double[] cx = new double[9];
        double[] cz = new double[9];
        int[] ch = new int[9];
        int[] cXi = new int[9];
        int[] cZi = new int[9];
        int count = 0;
        for (int xOffset = -1; xOffset <= 1; ++xOffset) {
            for (int zOffset = -1; zOffset <= 1; ++zOffset) {
                int cxInt = xi + xOffset;
                int czInt = zi + zOffset;
                int h = SpokelandsBridgesTerrain.hash(cxInt, czInt, seed);
                double rx = (double)(Math.abs(h) % 1000) / 1000.0;
                double rz = (double)(Math.abs(SpokelandsBridgesTerrain.hash(cxInt, czInt, seed ^ 0x12345L)) % 1000) / 1000.0;
                cx[count] = ((double)cxInt + rx) * cellSize;
                cz[count] = ((double)czInt + rz) * cellSize;
                ch[count] = h;
                cXi[count] = cxInt;
                cZi[count] = czInt;
                ++count;
            }
        }
        double bridgeWidth = 4.0;
        for (int i = 0; i < count; ++i) {
            for (int j = i + 1; j < count; ++j) {
                double projZ;
                double bendAmt;
                double dh;
                int dzGrid;
                int dxGrid = Math.abs(cXi[i] - cXi[j]);
                if (dxGrid + (dzGrid = Math.abs(cZi[i] - cZi[j])) != 1) continue;
                double dx = cx[j] - cx[i];
                double dz = cz[j] - cz[i];
                double lengthSq = dx * dx + dz * dz;
                double length = Math.sqrt(lengthSq);
                double h1 = SpokelandsBridgesTerrain.getPillarHeight(ch[i]);
                double h2 = SpokelandsBridgesTerrain.getPillarHeight(ch[j]);
                double R = 8.0;
                double effectiveLength = length - 2.0 * R;
                if (effectiveLength <= 4.0 || 1.5 * (dh = Math.abs(h1 - h2)) > effectiveLength * 0.8) continue;
                double perpX = -dz / length;
                double perpZ = dx / length;
                double t = ((gx - cx[i]) * dx + (gz - cz[i]) * dz) / lengthSq;
                double projX = cx[i] + (t = Math.max(0.0, Math.min(1.0, t))) * dx - perpX * (bendAmt = Math.sin(t * Math.PI) * 4.0);
                double distToLine = Math.sqrt((gx - projX) * (gx - projX) + (gz - (projZ = cz[i] + t * dz - perpZ * bendAmt)) * (gz - projZ));
                if (!(distToLine < bridgeWidth)) continue;
                result.onBridge = true;
                if (!(distToLine < result.distToEdge)) continue;
                result.distToEdge = distToLine;
                double distFromStart = t * length;
                double effT = 0.0;
                if (distFromStart > R) {
                    effT = (distFromStart - R) / effectiveLength;
                    effT = Math.max(0.0, Math.min(1.0, effT));
                }
                double smoothT = effT * effT * (3.0 - 2.0 * effT);
                double maxSafeSag = (effectiveLength - 1.5 * dh) / 3.15;
                double actualSag = Math.min(10.0, Math.max(0.0, maxSafeSag));
                double sag = Math.sin(effT * Math.PI) * actualSag;
                double interpHeight = h1 + smoothT * (h2 - h1) - sag;
                result.bridgeYTop = (int)Math.round(interpHeight);
            }
        }
        return result;
    }

    private static boolean isInsideRoundedRect(double gx, double gz, double cx, double cz, double width, double depth, double cornerRadius) {
        double blockCenterX = Math.floor(gx) + 0.5;
        double blockCenterZ = Math.floor(gz) + 0.5;
        double dx = Math.abs(blockCenterX - cx);
        double dz = Math.abs(blockCenterZ - cz);
        if (dx >= width || dz >= depth) {
            return false;
        }
        double innerW = Math.max(0.0, width - cornerRadius);
        double innerD = Math.max(0.0, depth - cornerRadius);
        if (dx > innerW && dz > innerD) {
            double cdx = dx - innerW;
            double cdz = dz - innerD;
            return cdx * cdx + cdz * cdz <= cornerRadius * cornerRadius;
        }
        return true;
    }

    private static double getPillarHeight(int seedHash) {
        if (Math.abs(seedHash) % 100 < 35) {
            return 120.0;
        }
        return 80.0 + (double)(Math.abs(seedHash / 10) % 25);
    }

    private static void populatePillarCache(double gx, double gz, ColumnState state) {
        VoronoiResult v = state.v;
        int floorY = state.floorY;
        int seedHash = v.closestHash;
        double cx = Math.floor(v.cx) + 0.5;
        double cz = Math.floor(v.cz) + 0.5;
        double mainHeight = SpokelandsBridgesTerrain.getPillarHeight(seedHash);
        for (int i = 0; i < state.topHeightCache.length; ++i) {
            state.topHeightCache[i] = -9999.0;
        }
        double distFromCenterSq = (gx - cx) * (gx - cx) + (gz - cz) * (gz - cz);
        if (distFromCenterSq > 1600.0) {
            return;
        }
        double baseCoreWidth = 5.0 + (double)(Math.abs(SpokelandsBridgesTerrain.hash(seedHash, 1, 111L)) % 3);
        double baseCoreDepth = 5.0 + (double)(Math.abs(SpokelandsBridgesTerrain.hash(seedHash, 2, 222L)) % 3);
        int startY = Math.max(-64, floorY);
        int endY = 320;
        int coreEndY = (int)Math.ceil(mainHeight);
        if (coreEndY > endY) {
            coreEndY = endY;
        }
        for (int y = startY; y <= coreEndY; ++y) {
            int index;
            double coreWidth = baseCoreWidth;
            double coreDepth = baseCoreDepth;
            double coreCorner = Math.min(coreWidth, coreDepth) * 0.6;
            if ((double)y > mainHeight - 15.0) {
                double bulgeProgress = ((double)y - (mainHeight - 15.0)) / 15.0;
                coreCorner = Math.min(coreWidth += bulgeProgress * 3.5, coreDepth += bulgeProgress * 3.5);
            }
            if (!SpokelandsBridgesTerrain.isInsideRoundedRect(gx, gz, cx, cz, coreWidth, coreDepth, coreCorner) || (index = y + 64) < 0 || index >= state.inPillarCache.length) continue;
            state.inPillarCache[index] = true;
            state.topHeightCache[index] = Math.max(state.topHeightCache[index], mainHeight);
        }
        int numBundles = 50 + Math.abs(seedHash) % 30;
        for (int b = 0; b < numBundles; ++b) {
            double maxReach;
            double bCZBase;
            double dzFast;
            double bTop;
            int bHash = SpokelandsBridgesTerrain.hash(seedHash, b, 333L);
            double bBot = floorY;
            if (Math.abs(SpokelandsBridgesTerrain.hash(bHash, 4, 777L)) % 100 < 80) {
                bBot = floorY + 10 + Math.abs(SpokelandsBridgesTerrain.hash(bHash, 5, 888L)) % 150;
            }
            if ((bTop = bBot + 5.0 + (double)(Math.abs(SpokelandsBridgesTerrain.hash(bHash, 6, 999L)) % 30)) > mainHeight - 2.0) {
                bTop = mainHeight - 2.0;
            }
            int ledgeStartY = (int)Math.floor(bBot);
            int ledgeEndY = (int)Math.ceil(bTop);
            if (ledgeStartY < startY) {
                ledgeStartY = startY;
            }
            if (ledgeEndY > endY) {
                ledgeEndY = endY;
            }
            if (ledgeStartY > ledgeEndY) continue;
            double angle = (double)(Math.abs(bHash) % 360) / 360.0 * Math.PI * 2.0;
            double baseBWidth = 2.5 + (double)(Math.abs(SpokelandsBridgesTerrain.hash(bHash, 2, 555L)) % 4);
            double baseBDepth = 2.5 + (double)(Math.abs(SpokelandsBridgesTerrain.hash(bHash, 3, 666L)) % 4);
            double extraDist = Math.abs(SpokelandsBridgesTerrain.hash(bHash, 1, 444L)) % 3;
            double distFromCore = Math.max(baseCoreWidth, baseCoreDepth) * 0.5 + extraDist;
            double bCXBase = Math.floor(cx + Math.cos(angle) * distFromCore) + 0.5;
            double dxFast = gx - bCXBase;
            if (dxFast * dxFast + (dzFast = gz - (bCZBase = Math.floor(cz + Math.sin(angle) * distFromCore) + 0.5)) * dzFast > (maxReach = baseBWidth + baseBDepth + 2.0) * maxReach) continue;
            for (int y = ledgeStartY; y <= ledgeEndY; ++y) {
                int index;
                double coreWidth = baseCoreWidth;
                double coreDepth = baseCoreDepth;
                if ((double)y > mainHeight - 15.0) {
                    double bulgeProgress = ((double)y - (mainHeight - 15.0)) / 15.0;
                    coreWidth += bulgeProgress * 3.5;
                    coreDepth += bulgeProgress * 3.5;
                }
                double dist = Math.max(coreWidth, coreDepth) * 0.5 + extraDist;
                double bCX = Math.floor(cx + Math.cos(angle) * dist) + 0.5;
                double bCZ = Math.floor(cz + Math.sin(angle) * dist) + 0.5;
                double bWidth = baseBWidth;
                double bDepth = baseBDepth;
                double bCorner = Math.min(bWidth, bDepth) * 0.5;
                double drop = (double)y - bBot;
                if (drop < 5.0 && drop >= 0.0) {
                    double shrink = (5.0 - drop) * 0.7;
                    bWidth = Math.max(0.5, bWidth - shrink);
                    bDepth = Math.max(0.5, bDepth - shrink);
                    bCorner = Math.min(bWidth, bDepth) * 0.5;
                }
                if (!SpokelandsBridgesTerrain.isInsideRoundedRect(gx, gz, bCX, bCZ, bWidth, bDepth, bCorner) || (index = y + 64) < 0 || index >= state.inPillarCache.length) continue;
                state.inPillarCache[index] = true;
                state.topHeightCache[index] = Math.max(state.topHeightCache[index], bTop);
            }
        }
    }

    public static ColumnState getColumnState(int gx, int gz) {
        long key = (long)gx << 32 | (long)gz & 0xFFFFFFFFL;
        return COLUMN_CACHE.get().computeIfAbsent(key, k -> {
            ColumnState state = new ColumnState();
            state.floorY = SpokelandsBridgesTerrain.getFloorY(gx, gz);
            double cellSize = 45.0;
            state.v = SpokelandsBridgesTerrain.getVoronoi(gx, gz, cellSize, 999L);
            state.bridge = SpokelandsBridgesTerrain.getBridge(gx, gz, cellSize, 999L);
            state.mossDrip = 1;
            if (Math.abs(SpokelandsBridgesTerrain.hash(gx, gz, 111L)) % 100 < 60) {
                state.mossDrip += Math.abs(SpokelandsBridgesTerrain.hash(gx, gz, 222L)) % 4;
            }
            state.strippedDrip = state.mossDrip;
            if (Math.abs(SpokelandsBridgesTerrain.hash(gx, gz, 333L)) % 100 < 70) {
                state.strippedDrip += Math.abs(SpokelandsBridgesTerrain.hash(gx, gz, 444L)) % 6;
            }
            SpokelandsBridgesTerrain.populatePillarCache(gx, gz, state);
            return state;
        });
    }

    public static void generateBlock(ChunkAccess chunk, BlockPos.MutableBlockPos pos, int gx, int y, int gz, int botY, int topY, ColumnState state) {
        int floorY = state.floorY;
        if (y < floorY) {
            chunk.method_12010((BlockPos)pos, Blocks.field_10340.method_9564(), 0);
            return;
        }
        if (y == floorY) {
            chunk.method_12010((BlockPos)pos, Blocks.field_10340.method_9564(), 0);
            return;
        }
        int index = y + 64;
        boolean inPillar = false;
        double topHeight = -9999.0;
        if (index >= 0 && index < state.inPillarCache.length) {
            inPillar = state.inPillarCache[index];
            topHeight = state.topHeightCache[index];
        }
        if (inPillar) {
            boolean inPillarAbove = false;
            if (index + 1 >= 0 && index + 1 < state.inPillarCache.length) {
                inPillarAbove = state.inPillarCache[index + 1];
            }
            if (!inPillarAbove) {
                chunk.method_12010((BlockPos)pos, Blocks.field_28681.method_9564(), 0);
            } else {
                int mossDrip = state.mossDrip;
                int strippedDrip = state.strippedDrip;
                double distFromTop = topHeight - (double)y;
                if (distFromTop < (double)mossDrip) {
                    chunk.method_12010((BlockPos)pos, Blocks.field_28681.method_9564(), 0);
                } else if (distFromTop < (double)strippedDrip) {
                    chunk.method_12010((BlockPos)pos, Blocks.field_10084.method_9564(), 0);
                } else if (Math.abs(SpokelandsBridgesTerrain.hash(gx, gz, 555L + (long)(y >> 2))) % 100 < 15) {
                    chunk.method_12010((BlockPos)pos, Blocks.field_10084.method_9564(), 0);
                } else {
                    chunk.method_12010((BlockPos)pos, Blocks.field_10334.method_9564(), 0);
                }
            }
            return;
        }
        BridgeResult bridge = state.bridge;
        if (bridge.onBridge && y >= bridge.bridgeYTop - 1 && y <= bridge.bridgeYTop) {
            if (y == bridge.bridgeYTop) {
                chunk.method_12010((BlockPos)pos, Blocks.field_9975.method_9564(), 0);
            } else if (y == bridge.bridgeYTop - 1 && bridge.distToEdge <= 2.5) {
                chunk.method_12010((BlockPos)pos, Blocks.field_9975.method_9564(), 0);
            }
            return;
        }
        chunk.method_12010((BlockPos)pos, Blocks.field_10124.method_9564(), 0);
    }

    public static class VoronoiResult {
        public double d1;
        public int closestHash;
        public double cx;
        public double cz;
    }

    public static class BridgeResult {
        public boolean onBridge;
        public int bridgeYTop;
        public double distToEdge;
    }

    public static class ColumnState {
        public int floorY;
        public VoronoiResult v;
        public BridgeResult bridge;
        public int mossDrip;
        public int strippedDrip;
        public boolean[] inPillarCache = new boolean[400];
        public double[] topHeightCache = new double[400];
    }
}


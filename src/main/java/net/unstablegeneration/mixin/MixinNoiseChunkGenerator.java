/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.core.Holder
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.StructureManager
 *  net.minecraft.world.level.biome.BiomeSource
 *  net.minecraft.world.level.biome.MultiNoiseBiomeSource
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.chunk.ChunkAccess
 *  net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator
 *  net.minecraft.world.level.levelgen.RandomState
 *  net.minecraft.world.level.levelgen.blending.Blender
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.unstablegeneration.mixin;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.unstablegeneration.GreatSeaTerrain;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={NoiseBasedChunkGenerator.class}, priority=1001)
public class MixinNoiseChunkGenerator {
    @Unique
    private Boolean unstableGen$isNether = null;

    private static long chunkHashDecay(int cx, int cz) {
        long h = (long)cx * 2654435761L ^ (long)cz * 2246822519L;
        h ^= h >>> 17;
        h *= -4658895280553007687L;
        h ^= h >>> 31;
        return (h *= -7723592293110705685L) ^ h >>> 33;
    }

    private static double decayPillarTop(int cx, int cz) {
        long h = MixinNoiseChunkGenerator.chunkHashDecay(cx, cz);
        double t = (double)(h & Integer.MAX_VALUE) / 2.147483647E9;
        return 200.0 + t * 30.0;
    }

    @Unique
    private static double unstableGen$grad3D(int hash, double x, double y, double z) {
        double u;
        int h = hash & 0xF;
        double d = u = h < 8 ? x : y;
        double v = h < 4 ? y : (h == 12 || h == 14 ? x : z);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }

    @Unique
    private static double unstableGen$fade(double t) {
        return t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
    }

    @Unique
    private static double unstableGen$lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    @Unique
    private static int unstableGen$hashCoord3D(int x, int y, int z, long seed) {
        long h = seed;
        h ^= (long)x * -7046029254386353131L;
        h ^= (long)y * 4547033064716201615L;
        h ^= (long)z * 7809847782465536322L;
        h = (h ^ h >>> 30) * -4658895280553007687L;
        h = (h ^ h >>> 27) * -7723592293110705685L;
        return (int)(h ^ h >>> 31);
    }

    @Unique
    private static double unstableGen$noise3D(double x, double y, double z, long seed) {
        int xi = (int)Math.floor(x);
        int yi = (int)Math.floor(y);
        int zi = (int)Math.floor(z);
        double xf = x - (double)xi;
        double yf = y - (double)yi;
        double zf = z - (double)zi;
        double u = MixinNoiseChunkGenerator.unstableGen$fade(xf);
        double v = MixinNoiseChunkGenerator.unstableGen$fade(yf);
        double w = MixinNoiseChunkGenerator.unstableGen$fade(zf);
        double n000 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi, yi, zi, seed), xf, yf, zf);
        double n100 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi + 1, yi, zi, seed), xf - 1.0, yf, zf);
        double n010 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi, yi + 1, zi, seed), xf, yf - 1.0, zf);
        double n110 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi + 1, yi + 1, zi, seed), xf - 1.0, yf - 1.0, zf);
        double n001 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi, yi, zi + 1, seed), xf, yf, zf - 1.0);
        double n101 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi + 1, yi, zi + 1, seed), xf - 1.0, yf, zf - 1.0);
        double n011 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi, yi + 1, zi + 1, seed), xf, yf - 1.0, zf - 1.0);
        double n111 = MixinNoiseChunkGenerator.unstableGen$grad3D(MixinNoiseChunkGenerator.unstableGen$hashCoord3D(xi + 1, yi + 1, zi + 1, seed), xf - 1.0, yf - 1.0, zf - 1.0);
        double x00 = MixinNoiseChunkGenerator.unstableGen$lerp(u, n000, n100);
        double x10 = MixinNoiseChunkGenerator.unstableGen$lerp(u, n010, n110);
        double x01 = MixinNoiseChunkGenerator.unstableGen$lerp(u, n001, n101);
        double x11 = MixinNoiseChunkGenerator.unstableGen$lerp(u, n011, n111);
        double r0 = MixinNoiseChunkGenerator.unstableGen$lerp(v, x00, x10);
        double r1 = MixinNoiseChunkGenerator.unstableGen$lerp(v, x01, x11);
        return MixinNoiseChunkGenerator.unstableGen$lerp(w, r0, r1);
    }

    @Unique
    private static void unstableGen$drawSpikeStep(ChunkAccess c, int botY, int topY, int startX, int startZ, double x, double y, double z, double coreR) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        if (coreR < 0.0) {
            return;
        }
        double effectiveCoreR = Math.max(0.75, coreR);
        double outerR = effectiveCoreR + 1.0;
        int minX = (int)Math.floor(x - outerR);
        int maxX = (int)Math.ceil(x + outerR);
        int minY = (int)Math.floor(y - outerR);
        int maxY = (int)Math.ceil(y + outerR);
        int minZ = (int)Math.floor(z - outerR);
        int maxZ = (int)Math.ceil(z + outerR);
        for (int by = minY; by <= maxY; ++by) {
            if (by < botY || by > topY) continue;
            for (int bx = minX; bx <= maxX; ++bx) {
                int localX = bx - startX;
                if (localX < 0 || localX >= 16) continue;
                for (int bz = minZ; bz <= maxZ; ++bz) {
                    int localZ = bz - startZ;
                    if (localZ < 0 || localZ >= 16) continue;
                    double dx = (double)bx - x;
                    double dy = (double)by - y;
                    double dz = (double)bz - z;
                    double dist = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
                    if (dist <= effectiveCoreR) {
                        pos.method_10103(localX, by, localZ);
                        c.method_12010((BlockPos)pos, Blocks.field_37573.method_9564(), 0);
                        continue;
                    }
                    if (!(dist <= outerR)) continue;
                    pos.method_10103(localX, by, localZ);
                    BlockState current = c.method_8320((BlockPos)pos);
                    if (!current.method_26215() && !current.method_27852(Blocks.field_10357) && !current.method_27852(Blocks.field_10382) && !current.method_27852(Blocks.field_10164)) continue;
                    c.method_12010((BlockPos)pos, Blocks.field_10357.method_9564(), 0);
                }
            }
        }
    }

    @Unique
    private static void unstableGen$traceSpike(ChunkAccess c, int botY, int topY, int startX, int startZ, double startX_g, double startY_g, double startZ_g, double startVx, double startVy, double startVz, double length, double baseRadius, double bendFactor, double theta, double[][] branchPositions, int branchCount, Random rand) {
        double x = startX_g;
        double y = startY_g;
        double z = startZ_g;
        double startVH = Math.sqrt(startVx * startVx + startVz * startVz);
        double pitch = Math.atan2(startVy, startVH);
        double yaw = theta;
        double ds = 0.25;
        int numSteps = (int)(length / ds);
        for (int step = 0; step <= numSteps; ++step) {
            double coreR;
            double s = (double)step * ds;
            double pct = s / length;
            double vH = Math.cos(pitch -= bendFactor * ds);
            double vy = Math.sin(pitch);
            double vx = Math.cos(yaw) * vH;
            double vz = Math.sin(yaw) * vH;
            x += vx * ds + (rand.nextDouble() - 0.5) * 0.15;
            y += vy * ds;
            z += vz * ds + (rand.nextDouble() - 0.5) * 0.15;
            double wobbleR = (rand.nextDouble() - 0.5) * 0.5;
            if (pct < 0.8) {
                coreR = baseRadius + wobbleR;
            } else {
                double taperPct = (pct - 0.8) / 0.2;
                coreR = baseRadius * (1.0 - taperPct) + wobbleR;
            }
            MixinNoiseChunkGenerator.unstableGen$drawSpikeStep(c, botY, topY, startX, startZ, x, y, z, coreR);
            if (branchPositions == null || branchCount <= 0) continue;
            for (int b = 0; b < branchCount; ++b) {
                double targetPct = 0.15 + (double)b * 0.15;
                int targetStep = (int)(targetPct * length / ds);
                if (step != targetStep) continue;
                branchPositions[b][0] = x;
                branchPositions[b][1] = y;
                branchPositions[b][2] = z;
            }
        }
    }

    @Unique
    private boolean isNetherGenerator() {
        if (this.unstableGen$isNether == null) {
            this.unstableGen$isNether = false;
            BiomeSource source = ((NoiseBasedChunkGenerator)(Object)(Object)this).method_12098();
            if (source instanceof MultiNoiseBiomeSource) {
                MultiNoiseBiomeSource multi = (MultiNoiseBiomeSource)source;
                for (Holder b : multi.method_28443()) {
                    if (!b.method_40230().isPresent() || !((ResourceKey)b.method_40230().get()).method_29177().method_12832().equals("nether_wastes")) continue;
                    this.unstableGen$isNether = true;
                    break;
                }
            }
        }
        return this.unstableGen$isNether;
    }

    @Inject(method={"method_12088"}, at={@At(value="RETURN")}, cancellable=true)
    private void unstableGen$populateNoise(Blender blender, RandomState noiseConfig, StructureManager structureAccessor, ChunkAccess chunk, CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
        int bottomY = chunk.method_31607();
        cir.setReturnValue(((CompletableFuture)cir.getReturnValue()).thenApply(c -> {
            int x;
            int surfY;
            int gz;
            int gx;
            int z;
            int x2;
            int botY = c.method_31607();
            int topY = botY + c.method_31605() - 1;
            int chkX = c.method_12004().method_8326();
            int chkZ = c.method_12004().method_8328();
            if (botY == -64 && topY >= 319 && Math.max(Math.abs(chkX), Math.abs(chkZ)) < 12550000) {
                BlockPos.MutableBlockPos pPos = new BlockPos.MutableBlockPos();
                for (x2 = 0; x2 < 16; ++x2) {
                    for (z = 0; z < 16; ++z) {
                        int y;
                        gx = chkX + x2;
                        gz = chkZ + z;
                        double flatArea = GreatSeaTerrain.noise2D((double)gx / 400.0, (double)gz / 400.0, 54321L);
                        if (!(flatArea > 0.4)) continue;
                        surfY = 250;
                        pPos.method_10103(x2, surfY, z);
                        while (surfY > botY && (c.method_8320((BlockPos)pPos).method_26215() || c.method_8320((BlockPos)pPos).method_27852(Blocks.field_10382))) {
                            pPos.method_10103(x2, --surfY, z);
                        }
                        Holder biome = c.method_16359(x2 / 4, surfY / 4, z / 4);
                        if (!biome.method_40230().isPresent() || !((ResourceKey)biome.method_40230().get()).method_29177().method_12832().equals("plains")) continue;
                        double localNoise = GreatSeaTerrain.noise2D((double)gx / 150.0, (double)gz / 150.0, 11111L);
                        int targetY = 68 + (int)(localNoise * 5.0);
                        double blend = Math.min((flatArea - 0.4) / 0.2, 1.0);
                        int newSurfY = (int)((double)surfY * (1.0 - blend) + (double)targetY * blend);
                        if (newSurfY < surfY) {
                            for (y = newSurfY + 1; y <= surfY; ++y) {
                                pPos.method_10103(x2, y, z);
                                c.method_12010((BlockPos)pPos, Blocks.field_10124.method_9564(), 0);
                            }
                            continue;
                        }
                        if (newSurfY <= surfY) continue;
                        for (y = surfY; y <= newSurfY; ++y) {
                            pPos.method_10103(x2, y, z);
                            c.method_12010((BlockPos)pPos, Blocks.field_10340.method_9564(), 0);
                        }
                    }
                }
            }
            if (botY <= -100) {
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                for (x2 = 0; x2 < 16; ++x2) {
                    for (z = 0; z < 16; ++z) {
                        double oakNoise;
                        boolean isUnderworldOak;
                        boolean soul;
                        gx = c.method_12004().method_8326() + x2;
                        gz = c.method_12004().method_8328() + z;
                        double noise = GreatSeaTerrain.noise2D((double)gx / 120.0, (double)gz / 120.0, 1111L) * 15.0 + GreatSeaTerrain.noise2D((double)gx / 60.0, (double)gz / 60.0, 2222L) * 5.0 + GreatSeaTerrain.noise2D((double)gx / 20.0, (double)gz / 20.0, 3333L) * 2.0;
                        surfY = -150 + (int)noise;
                        int s1 = Math.max(botY, -512);
                        int e1 = Math.min(topY, -1);
                        for (int y = s1; y <= e1; ++y) {
                            pos.method_10103(x2, y, z);
                            if (c.method_8320((BlockPos)pos).method_26215()) continue;
                            c.method_12010((BlockPos)pos, Blocks.field_10124.method_9564(), 0);
                        }
                        double hugeSoulNoise = GreatSeaTerrain.noise2D((double)gx / 800.0, (double)gz / 800.0, 5555L);
                        boolean isHugeSoulLand = hugeSoulNoise > 0.65;
                        double patchNoise1 = GreatSeaTerrain.noise2D((double)gx / 60.0, (double)gz / 60.0, 4444L);
                        double patchNoise2 = GreatSeaTerrain.noise2D((double)gx / 15.0, (double)gz / 15.0, 4445L);
                        double combinedPatchNoise = patchNoise1 * 0.7 + patchNoise2 * 0.3;
                        boolean isLocalPatch = combinedPatchNoise > 0.35;
                        double mycNoise = GreatSeaTerrain.noise2D((double)gx / 40.0, (double)gz / 40.0, 9999L);
                        boolean isMycelium = mycNoise > 0.75;
                        boolean bl = soul = isHugeSoulLand || isLocalPatch;
                        BlockState base = isMycelium ? Blocks.field_10402.method_9564() : (soul ? Blocks.field_10114.method_9564() : Blocks.field_37576.method_9564());
                        int s2 = Math.max(botY, -512);
                        int e2 = Math.min(topY, surfY);
                        for (int y = s2; y <= e2; ++y) {
                            pos.method_10103(x2, y, z);
                            if (y <= -508) {
                                c.method_12010((BlockPos)pos, Blocks.field_9987.method_9564(), 0);
                                continue;
                            }
                            boolean isCave = false;
                            if (y > -480) {
                                boolean isSpaghetti = false;
                                boolean isCheese = false;
                                if (y < surfY - 8) {
                                    double t1 = MixinNoiseChunkGenerator.unstableGen$noise3D((double)gx / 30.0, (double)y / 25.0, (double)gz / 30.0, 7777L);
                                    double t2 = MixinNoiseChunkGenerator.unstableGen$noise3D((double)gx / 30.0, (double)y / 25.0, (double)gz / 30.0, 8888L);
                                    isSpaghetti = Math.abs(t1) + Math.abs(t2) < 0.12;
                                    double cheese = MixinNoiseChunkGenerator.unstableGen$noise3D((double)gx / 60.0, (double)y / 40.0, (double)gz / 60.0, 9999L);
                                    isCheese = cheese > 0.65;
                                }
                                double ravineNoise = GreatSeaTerrain.noise2D((double)gx / 120.0, (double)gz / 120.0, 1234L);
                                double ravineMask = Math.abs(ravineNoise);
                                double rCenterY = -280.0 + GreatSeaTerrain.noise2D((double)gx / 150.0, (double)gz / 150.0, 2345L) * 120.0;
                                double rHeight = 50.0 + GreatSeaTerrain.noise2D((double)gx / 80.0, (double)gz / 80.0, 3456L) * 30.0;
                                double yDist = Math.abs((double)y - rCenterY) / rHeight;
                                boolean isRavine = false;
                                if (yDist < 1.0) {
                                    double rWidth = 0.04 * (1.0 - yDist * yDist);
                                    double rWiggle = MixinNoiseChunkGenerator.unstableGen$noise3D((double)gx / 20.0, (double)y / 20.0, (double)gz / 20.0, 4567L) * 0.015;
                                    if (ravineMask + rWiggle < rWidth) {
                                        isRavine = true;
                                    }
                                }
                                boolean bl2 = isCave = isSpaghetti || isCheese || isRavine;
                            }
                            if (isCave) {
                                c.method_12010((BlockPos)pos, Blocks.field_10124.method_9564(), 0);
                                continue;
                            }
                            c.method_12010((BlockPos)pos, base, 0);
                        }
                        if (isMycelium && surfY >= botY && surfY < topY) {
                            pos.method_10103(x2, surfY, z);
                            if (c.method_8320((BlockPos)pos).method_27852(Blocks.field_10402)) {
                                long flowerHash;
                                Random fRand;
                                pos.method_10103(x2, surfY + 1, z);
                                if (c.method_8320((BlockPos)pos).method_26215() && (fRand = new Random(flowerHash = (long)gx * 567891L ^ (long)gz * 987654L)).nextDouble() < 0.15) {
                                    BlockState flower = fRand.nextBoolean() ? Blocks.field_10182.method_9564() : Blocks.field_10449.method_9564();
                                    c.method_12010((BlockPos)pos, flower, 0);
                                }
                            }
                        }
                        boolean bl3 = isUnderworldOak = (oakNoise = GreatSeaTerrain.noise2D((double)gx / 300.0, (double)gz / 300.0, 9999L)) > 0.65;
                        if (!isUnderworldOak || surfY < botY || surfY >= topY) continue;
                        long treeHash = (long)gx * 81985529216486895L ^ (long)gz * 1147797409030816545L;
                        if (Math.abs(treeHash ^= treeHash >>> 15) % 100L >= 12L) continue;
                        int trunkHeight = 4 + (int)(Math.abs(treeHash >> 3) % 4L);
                        for (int ty = 1; ty <= trunkHeight; ++ty) {
                            int treeY = surfY + ty;
                            if (treeY > topY) continue;
                            pos.method_10103(x2, treeY, z);
                            c.method_12010((BlockPos)pos, Blocks.field_10431.method_9564(), 0);
                        }
                    }
                }
                int startX = c.method_12004().method_8326();
                int startZ = c.method_12004().method_8328();
                long worldSeed = UnstableGenerationMod.CACHED_SERVER != null ? UnstableGenerationMod.CACHED_SERVER.method_30002().method_8412() : 0L;
                int cx = Math.floorDiv(startX, 16);
                int cz = Math.floorDiv(startZ, 16);
                for (int dcx = -4; dcx <= 4; ++dcx) {
                    for (int dcz = -4; dcz <= 4; ++dcz) {
                        int ncx = cx + dcx;
                        int ncz = cz + dcz;
                        long chunkSeed = worldSeed ^ (long)ncx * 31298711L ^ (long)ncz * 116129781L ^ 0x22B8L;
                        Random rand = new Random(chunkSeed);
                        if (!(rand.nextDouble() < 0.005)) continue;
                        int tcX = ncx * 16 + 2 + rand.nextInt(12);
                        int tcZ = ncz * 16 + 2 + rand.nextInt(12);
                        double noiseVal = GreatSeaTerrain.noise2D((double)tcX / 120.0, (double)tcZ / 120.0, 1111L) * 15.0 + GreatSeaTerrain.noise2D((double)tcX / 60.0, (double)tcZ / 60.0, 2222L) * 5.0 + GreatSeaTerrain.noise2D((double)tcX / 20.0, (double)tcZ / 20.0, 3333L) * 2.0;
                        int tcY = -150 + (int)noiseVal;
                        double mainL = 36.0 + rand.nextDouble() * 24.0;
                        double mainRadius = 3.5 + rand.nextDouble() * 2.0;
                        double mainBend = 0.01 + rand.nextDouble() * 0.01;
                        double mainTheta = rand.nextDouble() * 2.0 * Math.PI;
                        double startVx = Math.cos(mainTheta) * (0.1 + rand.nextDouble() * 0.1);
                        double startVy = 0.9 + rand.nextDouble() * 0.1;
                        double startVz = Math.sin(mainTheta) * (0.1 + rand.nextDouble() * 0.1);
                        double vLen = Math.sqrt(startVx * startVx + startVy * startVy + startVz * startVz);
                        MixinNoiseChunkGenerator.unstableGen$traceSpike(c, botY, topY, startX, startZ, tcX, tcY - 3, tcZ, startVx /= vLen, startVy /= vLen, startVz /= vLen, mainL, mainRadius, mainBend, mainTheta, null, 0, rand);
                        int branchCount = 3 + rand.nextInt(4);
                        for (int b = 0; b < branchCount; ++b) {
                            double bX = (double)tcX + (rand.nextDouble() - 0.5) * 8.0;
                            double bY = (double)(tcY - 4) + (rand.nextDouble() - 0.5) * 3.0;
                            double bZ = (double)tcZ + (rand.nextDouble() - 0.5) * 8.0;
                            double bL = mainL * (0.3 + rand.nextDouble() * 0.3);
                            double bR = mainRadius * (0.4 + rand.nextDouble() * 0.3);
                            double bBend = 0.01 + rand.nextDouble() * 0.02;
                            double bTheta = rand.nextDouble() * 2.0 * Math.PI;
                            double bVx = Math.cos(bTheta) * (0.5 + rand.nextDouble() * 0.4);
                            double bVy = 0.4 + rand.nextDouble() * 0.3;
                            double bVz = Math.sin(bTheta) * (0.5 + rand.nextDouble() * 0.4);
                            double bLenSq = Math.sqrt(bVx * bVx + bVy * bVy + bVz * bVz);
                            MixinNoiseChunkGenerator.unstableGen$traceSpike(c, botY, topY, startX, startZ, bX, bY, bZ, bVx /= bLenSq, bVy /= bLenSq, bVz /= bLenSq, bL, bR, bBend, bTheta, null, 0, rand);
                        }
                    }
                }
            }
            int sX = c.method_12004().method_8326();
            int sZ = c.method_12004().method_8328();
            if (Math.max(Math.abs(sX), Math.abs(sZ)) >= 12550000) {
                BlockPos.MutableBlockPos clrPos = new BlockPos.MutableBlockPos();
                for (int x3 = 0; x3 < 16; ++x3) {
                    for (int z2 = 0; z2 < 16; ++z2) {
                        int gx2 = sX + x3;
                        int gz2 = sZ + z2;
                        if (Math.max(Math.abs(gx2), Math.abs(gz2)) < 12550821 || gx2 >= 12801940 && gx2 < 12802100 || gx2 >= 12900000 && gx2 <= 12950000) continue;
                        for (int y = botY; y <= topY; ++y) {
                            clrPos.method_10103(x3, y, z2);
                            BlockState bs = c.method_8320((BlockPos)clrPos);
                            if (!bs.method_27852(Blocks.field_10382) && !bs.method_27852(Blocks.field_10164)) continue;
                            c.method_12010((BlockPos)clrPos, Blocks.field_10124.method_9564(), 0);
                        }
                    }
                }
            }
            int startX = c.method_12004().method_8326();
            int startZ = c.method_12004().method_8328();
            int endX = c.method_12004().method_8327();
            int endZ = c.method_12004().method_8329();
            if (startX >= 12802100 || startZ >= 17550821 || endX >= 12802100 || endZ >= 17550821) {
                long clusterZ;
                long clusterX;
                Random rnd;
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
                int modStartX = (startX % 512 + 512) % 512;
                int modStartZ = (startZ % 512 + 512) % 512;
                for (int x4 = 0; x4 < 16; ++x4) {
                    for (int z3 = 0; z3 < 16; ++z3) {
                        int gx3 = startX + x4;
                        int gz3 = startZ + z3;
                        if (gx3 >= 12900000 && gx3 <= 12950000) continue;
                        if (gx3 >= 13302100 || gz3 >= 22550821) {
                            int cx = (gx3 % 512 + 512) % 512;
                            int cz = (gz3 % 512 + 512) % 512;
                            if (cx < 128 && cz < 128) {
                                int mx = (gx3 % 6 + 6) % 6;
                                int mz = (gz3 % 6 + 6) % 6;
                                for (int y = botY; y <= topY; ++y) {
                                    pos.method_10103(x4, y, z3);
                                    if (y <= 252) {
                                        int my = (y % 6 + 6) % 6;
                                        if (mx == 0 && my == 0 && mz == 0) {
                                            c.method_12010((BlockPos)pos, Blocks.field_10219.method_9564(), 0);
                                            continue;
                                        }
                                        if (c.method_8320((BlockPos)pos).method_26215()) continue;
                                        c.method_12010((BlockPos)pos, Blocks.field_10124.method_9564(), 0);
                                        continue;
                                    }
                                    if (c.method_8320((BlockPos)pos).method_26215()) continue;
                                    c.method_12010((BlockPos)pos, Blocks.field_10124.method_9564(), 0);
                                }
                                continue;
                            }
                            for (int y = botY; y <= topY; ++y) {
                                pos.method_10103(x4, y, z3);
                                if (c.method_8320((BlockPos)pos).method_26215()) continue;
                                c.method_12010((BlockPos)pos, Blocks.field_10124.method_9564(), 0);
                            }
                            continue;
                        }
                        if (gx3 < 12802100 && gz3 < 17550821) continue;
                        int dx = gx3 - 12802100;
                        int dz = gz3 - 17550821;
                        int maxDist = Math.max(Math.max(0, dx), Math.max(0, dz));
                        int zoneIndex = maxDist / 250;
                        double cellSizeD = 6.0 * Math.pow(1.5, zoneIndex);
                        int spacing = (int)Math.min(cellSizeD, 1000000.0);
                        int mx = (dx % 6 + 6) % 6;
                        int mz = (dz % spacing + spacing) % spacing;
                        for (int y = botY; y <= topY; ++y) {
                            pos.method_10103(x4, y, z3);
                            int my = ((y - 102) % spacing + spacing) % spacing;
                            if (mx == 0 && my == 0 && mz == 0) {
                                c.method_12010((BlockPos)pos, Blocks.field_10219.method_9564(), 0);
                                continue;
                            }
                            if (c.method_8320((BlockPos)pos).method_26215()) continue;
                            c.method_12010((BlockPos)pos, Blocks.field_10124.method_9564(), 0);
                        }
                    }
                }
                if (Math.max(Math.abs(startX), Math.abs(startZ)) >= 22550821 && modStartX == 64 && modStartZ == 64 && (rnd = new Random((clusterX = startX >= 0 ? (long)(startX / 512) : (long)((startX - 511) / 512)) * 31298711L ^ (clusterZ = startZ >= 0 ? (long)(startZ / 512) : (long)((startZ - 511) / 512)) * 116129781L)).nextFloat() < 0.05f) {
                    int px = startX + 8;
                    int pz = startZ + 8;
                    UnstableGenerationMod.SERVER_TASKS.offer(() -> {
                        ServerLevel w;
                        MinecraftServer server = UnstableGenerationMod.CACHED_SERVER;
                        if (server != null && (w = server.method_3847(Level.field_25179)) != null) {
                            String cmd = String.format("place structure minecraft:desert_pyramid %d 253 %d", px, pz);
                            try {
                                server.method_3734().method_9235().execute(cmd, server.method_3739().method_9227(w).method_9217());
                            }
                            catch (Exception e) {
                                UnstableGenerationMod.LOGGER.error("Failed to place pyramid", (Throwable)e);
                            }
                        }
                    });
                }
            }
            if (startX >= 12630000 && startX < 12640000) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (x = 0; x < 16; ++x) {
                    for (int z4 = 0; z4 < 16; ++z4) {
                        int gx4 = startX + x;
                        int gz4 = startZ + z4;
                        for (int y = topY; y >= botY; --y) {
                            pos2.method_10103(x, y, z4);
                            BlockState bs = c.method_8320((BlockPos)pos2);
                            if (bs.method_26215() || bs.method_27852(Blocks.field_10382) || bs.method_27852(Blocks.field_10164)) continue;
                            pos2.method_10103(x, y + 1, z4);
                            BlockState above = y == topY ? Blocks.field_10124.method_9564() : c.method_8320((BlockPos)pos2);
                            boolean isExposed = above.method_26215();
                            pos2.method_10103(x, y, z4);
                            if (!isExposed || !bs.method_27852(Blocks.field_10340)) continue;
                            c.method_12010((BlockPos)pos2, Blocks.field_10219.method_9564(), 0);
                            long h = (long)gx4 * 73856093L ^ (long)y * 19349663L ^ (long)gz4 * 83492791L;
                            double rand = (double)(h & Integer.MAX_VALUE) / 2.147483647E9;
                            if (rand < 0.02) {
                                pos2.method_10103(x, y + 1, z4);
                                c.method_12010((BlockPos)pos2, rand < 0.01 ? Blocks.field_10182.method_9564() : Blocks.field_10449.method_9564(), 0);
                            }
                            for (int dy = 1; dy <= 3; ++dy) {
                                if (y - dy < botY) continue;
                                pos2.method_10103(x, y - dy, z4);
                                if (!c.method_8320((BlockPos)pos2).method_27852(Blocks.field_10340)) continue;
                                c.method_12010((BlockPos)pos2, Blocks.field_10566.method_9564(), 0);
                            }
                        }
                    }
                }
            }
            if (startX >= 12640000 && startX < 12642000) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (x = 0; x < 16; ++x) {
                    for (int z5 = 0; z5 < 16; ++z5) {
                        int gx5 = startX + x;
                        int gz5 = startZ + z5;
                        double n1 = GreatSeaTerrain.noise2D((double)gx5 / 70.0, (double)gz5 / 70.0, 1234L);
                        double n2 = GreatSeaTerrain.noise2D((double)gx5 / 35.0, (double)gz5 / 35.0, 5678L);
                        double n3 = GreatSeaTerrain.noise2D((double)gx5 / 15.0, (double)gz5 / 15.0, 9012L);
                        double ridge1 = 1.0 - Math.abs(n1);
                        double ridge2 = 1.0 - Math.abs(n2);
                        double ridge3 = 1.0 - Math.abs(n3);
                        double ridgeCombined = Math.pow(ridge1, 1.5) * 65.0 + Math.pow(ridge2, 1.5) * 20.0 + ridge3 * 8.0;
                        int surfY2 = 64 + (int)ridgeCombined;
                        for (int y = topY; y >= botY; --y) {
                            pos2.method_10103(x, y, z5);
                            if (y <= surfY2) {
                                if (y == surfY2) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_10102.method_9564(), 0);
                                    continue;
                                }
                                if (y >= surfY2 - 4) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_9979.method_9564(), 0);
                                    continue;
                                }
                                c.method_12010((BlockPos)pos2, Blocks.field_10340.method_9564(), 0);
                                continue;
                            }
                            if (c.method_8320((BlockPos)pos2).method_26215() || c.method_8320((BlockPos)pos2).method_27852(Blocks.field_10382)) continue;
                            c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                        }
                    }
                }
            }
            if (startX >= 12642000 && startX < 12645000) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (x = 0; x < 16; ++x) {
                    for (int z6 = 0; z6 < 16; ++z6) {
                        for (int y = topY; y >= botY; --y) {
                            pos2.method_10103(x, y, z6);
                            BlockState bs = c.method_8320((BlockPos)pos2);
                            if (bs.method_27852(Blocks.field_10340)) {
                                pos2.method_10103(x, y + 1, z6);
                                BlockState above = y == topY ? Blocks.field_10124.method_9564() : c.method_8320((BlockPos)pos2);
                                pos2.method_10103(x, y, z6);
                                if (above.method_26215()) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_10102.method_9564(), 0);
                                    continue;
                                }
                                c.method_12010((BlockPos)pos2, Blocks.field_9979.method_9564(), 0);
                                continue;
                            }
                            if (!bs.method_27852(Blocks.field_10219) && !bs.method_27852(Blocks.field_10566)) continue;
                            pos2.method_10103(x, y + 1, z6);
                            BlockState above = y == topY ? Blocks.field_10124.method_9564() : c.method_8320((BlockPos)pos2);
                            pos2.method_10103(x, y, z6);
                            if (above.method_26215()) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10102.method_9564(), 0);
                                continue;
                            }
                            c.method_12010((BlockPos)pos2, Blocks.field_9979.method_9564(), 0);
                        }
                    }
                }
            }
            if (startX >= 12650000 && startX < 12800500) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (x = 0; x < 16; ++x) {
                    for (int z7 = 0; z7 < 16; ++z7) {
                        int gx6 = startX + x;
                        int gz6 = startZ + z7;
                        int cx = Math.floorDiv(gx6, 16);
                        int cz = Math.floorDiv(gz6, 16);
                        long h = (long)cx * 2654435761L ^ (long)cz * 2246822519L;
                        h ^= h >>> 17;
                        h *= -4658895280553007687L;
                        h ^= h >>> 31;
                        h *= -7723592293110705685L;
                        h ^= h >>> 33;
                        int biomeIdx = (int)(Math.abs(h) % 20L);
                        BlockState topBlock = Blocks.field_10219.method_9564();
                        BlockState underBlock = Blocks.field_10566.method_9564();
                        if (biomeIdx == 8) {
                            topBlock = Blocks.field_10102.method_9564();
                            underBlock = Blocks.field_9979.method_9564();
                        } else if (biomeIdx == 9 || biomeIdx == 19) {
                            topBlock = Blocks.field_10534.method_9564();
                            underBlock = Blocks.field_10415.method_9564();
                        } else if (biomeIdx == 5 || biomeIdx == 6) {
                            topBlock = Blocks.field_10491.method_9564();
                            underBlock = Blocks.field_10566.method_9564();
                        } else if (biomeIdx == 17) {
                            topBlock = Blocks.field_10402.method_9564();
                            underBlock = Blocks.field_10566.method_9564();
                        }
                        for (int y = topY; y >= botY; --y) {
                            pos2.method_10103(x, y, z7);
                            BlockState bs = c.method_8320((BlockPos)pos2);
                            if (bs.method_26215() || bs.method_27852(Blocks.field_10382)) continue;
                            pos2.method_10103(x, y + 1, z7);
                            BlockState above = y == topY ? Blocks.field_10124.method_9564() : c.method_8320((BlockPos)pos2);
                            boolean isExposed = above.method_26215() || above.method_27852(Blocks.field_10382);
                            pos2.method_10103(x, y, z7);
                            if (!isExposed || !bs.method_27852(Blocks.field_10340)) continue;
                            c.method_12010((BlockPos)pos2, topBlock, 0);
                            for (int dy = 1; dy <= 2; ++dy) {
                                if (y - dy < botY) continue;
                                pos2.method_10103(x, y - dy, z7);
                                if (!c.method_8320((BlockPos)pos2).method_27852(Blocks.field_10340)) continue;
                                c.method_12010((BlockPos)pos2, underBlock, 0);
                            }
                        }
                    }
                }
            }
            if (startX >= 12800000) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (x = 0; x < 16; ++x) {
                    for (int z8 = 0; z8 < 16; ++z8) {
                        int gx7 = startX + x;
                        int gz7 = startZ + z8;
                        if (gx7 >= 12801940 && gx7 < 12802100) {
                            for (int y = topY; y >= botY; --y) {
                                pos2.method_10103(x, y, z8);
                                if (y >= 60 && y <= 62) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_10382.method_9564(), 0);
                                    continue;
                                }
                                BlockState bs = c.method_8320((BlockPos)pos2);
                                if (bs.method_26215()) continue;
                                c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                            }
                            continue;
                        }
                        if (gx7 >= 12802100) continue;
                        double fadeAlpha = ((double)gx7 - 1.28008E7) / 1200.0;
                        fadeAlpha = Math.max(0.0, Math.min(1.0, fadeAlpha));
                        double cellSizeD = Math.pow(32.0, fadeAlpha);
                        int cellSize = Math.max(1, (int)cellSizeD);
                        int cxDecay = 799999;
                        int czDecay = Math.floorDiv(gz7, 16);
                        long hd = (long)cxDecay * 2654435761L ^ (long)czDecay * 2246822519L;
                        hd ^= hd >>> 17;
                        hd *= -4658895280553007687L;
                        hd ^= hd >>> 31;
                        hd *= -7723592293110705685L;
                        hd ^= hd >>> 33;
                        int biomeIdx = (int)(Math.abs(hd) % 20L);
                        BlockState topBlock = Blocks.field_10219.method_9564();
                        BlockState fillBlock = Blocks.field_10340.method_9564();
                        if (biomeIdx == 8) {
                            topBlock = Blocks.field_10102.method_9564();
                            fillBlock = Blocks.field_9979.method_9564();
                        } else if (biomeIdx == 9 || biomeIdx == 19) {
                            topBlock = Blocks.field_10534.method_9564();
                            fillBlock = Blocks.field_10415.method_9564();
                        } else if (biomeIdx == 5 || biomeIdx == 6) {
                            topBlock = Blocks.field_10491.method_9564();
                        } else if (biomeIdx == 17) {
                            topBlock = Blocks.field_10402.method_9564();
                        }
                        int repeatedX = 12799984 + (gx7 & 0xF);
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
                        double tNoise = a1 * Math.sin(((double)repeatedX + px1) * f1) * Math.cos(((double)gz7 + pz1) * f1) + a2 * Math.sin(((double)repeatedX + px2) * f2) * Math.cos(((double)gz7 + pz2) * f2);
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
                            tNoise += a3 * Math.sin(((double)repeatedX + px1) * f3) * Math.cos(((double)gz7 + pz1) * f3);
                        }
                        double terrainHeight = pillarTop + tNoise;
                        int localZ = gz7 - czDecay * 16;
                        int patternZ = Math.floorMod(czDecay, 3);
                        if (patternZ == 2) {
                            terrainHeight -= (double)(15 - localZ) * 2.5;
                        }
                        double steepness = fadeAlpha * fadeAlpha * 2.5;
                        boolean prevWasTop = false;
                        for (int y = topY; y >= botY; --y) {
                            double rand;
                            boolean inTerrain;
                            pos2.method_10103(x, y, z8);
                            BlockState bs = c.method_8320((BlockPos)pos2);
                            if (bs.method_27852(Blocks.field_10164)) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                                prevWasTop = false;
                                continue;
                            }
                            boolean bl = inTerrain = y <= (int)terrainHeight;
                            if (!inTerrain) {
                                if (!bs.method_26215()) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                                }
                                prevWasTop = false;
                                continue;
                            }
                            int modX = Math.floorMod(gx7, cellSize);
                            int modZ = Math.floorMod(gz7, cellSize);
                            int modY = Math.floorMod(y, cellSize);
                            int distX = Math.min(modX, cellSize - modX);
                            int distZ = Math.min(modZ, cellSize - modZ);
                            int distY = Math.min(modY, cellSize - modY);
                            int chebDist = Math.max(distX, Math.max(distY, distZ));
                            double survivalProb = Math.max(0.0, 1.0 - (double)chebDist * steepness);
                            long bh = (long)gx7 * 73856093L ^ (long)y * 19349663L ^ (long)gz7 * 83492791L;
                            bh ^= bh >>> 16;
                            bh *= 2246822507L;
                            bh ^= bh >>> 13;
                            bh *= 3266489909L;
                            if ((rand = (double)((bh ^= bh >>> 16) & Integer.MAX_VALUE) / 2.147483647E9) >= survivalProb) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                                prevWasTop = false;
                                continue;
                            }
                            if (!prevWasTop) {
                                c.method_12010((BlockPos)pos2, topBlock, 0);
                                prevWasTop = true;
                                continue;
                            }
                            c.method_12010((BlockPos)pos2, fillBlock, 0);
                        }
                    }
                }
            }
            int flStartZ = c.method_12004().method_8328();
            int flEndZ = c.method_12004().method_8329();
            if (flEndZ <= -17550000) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (int x5 = 0; x5 < 16; ++x5) {
                    for (int z9 = 0; z9 < 16; ++z9) {
                        BlockState bs;
                        int y;
                        int topSolid = Integer.MIN_VALUE;
                        for (y = topY; y >= botY; --y) {
                            pos2.method_10103(x5, y, z9);
                            bs = c.method_8320((BlockPos)pos2);
                            if (bs.method_26215() || bs.method_27852(Blocks.field_10382) || bs.method_27852(Blocks.field_10164)) continue;
                            topSolid = y;
                            break;
                        }
                        if (topSolid == Integer.MIN_VALUE) continue;
                        pos2.method_10103(x5, topSolid, z9);
                        c.method_12010((BlockPos)pos2, Blocks.field_10491.method_9564(), 0);
                        for (y = topSolid + 1; y <= topY; ++y) {
                            pos2.method_10103(x5, y, z9);
                            bs = c.method_8320((BlockPos)pos2);
                            if (!bs.method_27852(Blocks.field_10477) && !bs.method_27852(Blocks.field_10491) && !bs.method_27852(Blocks.field_10295) && !bs.method_27852(Blocks.field_10225) && !bs.method_27852(Blocks.field_10384) && bs.method_26215()) continue;
                            c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                        }
                    }
                }
            }
            if (startZ >= 12552000 && startZ < 12600000) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (int x6 = 0; x6 < 16; ++x6) {
                    for (int z10 = 0; z10 < 16; ++z10) {
                        boolean isExposed;
                        int gx8 = c.method_12004().method_8326() + x6;
                        int gz8 = startZ + z10;
                        if (gz8 >= 12552000 && gz8 < 12555000) {
                            for (int y = topY; y >= botY; --y) {
                                long fh;
                                double frand;
                                pos2.method_10103(x6, y, z10);
                                BlockState bs = c.method_8320((BlockPos)pos2);
                                if (bs.method_27852(Blocks.field_10382)) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_10340.method_9564(), 0);
                                    bs = Blocks.field_10340.method_9564();
                                }
                                if (bs.method_26215()) continue;
                                pos2.method_10103(x6, y + 1, z10);
                                BlockState above = y == topY ? Blocks.field_10124.method_9564() : c.method_8320((BlockPos)pos2);
                                isExposed = above.method_26215();
                                pos2.method_10103(x6, y, z10);
                                if (!isExposed || !bs.method_27852(Blocks.field_10340)) continue;
                                c.method_12010((BlockPos)pos2, Blocks.field_28681.method_9564(), 0);
                                if (c.method_8320((BlockPos)pos2).method_27852(Blocks.field_28681) && (frand = (double)(Math.abs(fh = (long)gx8 * 31298711L ^ (long)gz8 * 116129781L) % 100L) / 100.0) < 0.6) {
                                    pos2.method_10103(x6, y + 1, z10);
                                    BlockState flower = frand < 0.2 ? Blocks.field_10554.method_9564() : (frand < 0.4 ? Blocks.field_10226.method_9564() : Blocks.field_10182.method_9564());
                                    c.method_12010((BlockPos)pos2, flower, 0);
                                }
                                for (int dy = 1; dy <= 3; ++dy) {
                                    if (y - dy < botY) continue;
                                    pos2.method_10103(x6, y - dy, z10);
                                    if (!c.method_8320((BlockPos)pos2).method_27852(Blocks.field_10340)) continue;
                                    c.method_12010((BlockPos)pos2, Blocks.field_10566.method_9564(), 0);
                                }
                            }
                        }
                        if (gz8 < 12556000 || gz8 >= 12558000) continue;
                        for (int y = topY; y >= botY; --y) {
                            pos2.method_10103(x6, y, z10);
                            BlockState bs = c.method_8320((BlockPos)pos2);
                            if (bs.method_27852(Blocks.field_10382)) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10340.method_9564(), 0);
                                bs = Blocks.field_10340.method_9564();
                            }
                            if (bs.method_26215()) continue;
                            pos2.method_10103(x6, y + 1, z10);
                            BlockState above = y == topY ? Blocks.field_10124.method_9564() : c.method_8320((BlockPos)pos2);
                            isExposed = above.method_26215();
                            pos2.method_10103(x6, y, z10);
                            if (!isExposed || !bs.method_27852(Blocks.field_10340)) continue;
                            double netherrackNoise = Math.sin((double)gx8 * 0.1) * Math.sin((double)gz8 * 0.1);
                            if (netherrackNoise > 0.4) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10515.method_9564(), 0);
                            } else {
                                c.method_12010((BlockPos)pos2, Blocks.field_22120.method_9564(), 0);
                                pos2.method_10103(x6, y + 1, z10);
                                long rh = (long)gx8 * 31298711L ^ (long)gz8 * 116129781L;
                                double rrand = (double)(Math.abs(rh) % 100L) / 100.0;
                                if (rrand < 0.6) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_22125.method_9564(), 0);
                                }
                                pos2.method_10103(x6, y, z10);
                            }
                            for (int dy = 1; dy <= 3; ++dy) {
                                if (y - dy < botY) continue;
                                pos2.method_10103(x6, y - dy, z10);
                                if (!c.method_8320((BlockPos)pos2).method_27852(Blocks.field_10340)) continue;
                                c.method_12010((BlockPos)pos2, Blocks.field_10515.method_9564(), 0);
                            }
                        }
                    }
                }
            }
            if (startX >= 12580000 && startX < 12600000) {
                boolean chunkInValley;
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                int cz = Math.floorDiv(startZ, 16);
                long hz = (long)cz * 2654435761L;
                hz ^= hz >>> 17;
                hz *= -4658895280553007687L;
                hz ^= hz >>> 31;
                hz *= -7723592293110705685L;
                hz ^= hz >>> 33;
                int biomeSlot = (int)(Math.abs(hz) % 5L);
                for (int x7 = 0; x7 < 16; ++x7) {
                    for (int z11 = 0; z11 < 16; ++z11) {
                        int y;
                        int gz9 = startZ + z11;
                        boolean inValley = Math.abs(gz9) < 64;
                        int surfY3 = inValley ? 246 : 256;
                        for (y = botY; y <= topY; ++y) {
                            pos2.method_10103(x7, y, z11);
                            if (c.method_8320((BlockPos)pos2).method_26215()) continue;
                            c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                        }
                        for (y = botY; y <= surfY3; ++y) {
                            pos2.method_10103(x7, y, z11);
                            int depth = surfY3 - y;
                            int cycle = depth % 20;
                            if (cycle == 0) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10219.method_9564(), 0);
                                continue;
                            }
                            if (cycle == 1 || cycle == 2) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10566.method_9564(), 0);
                                continue;
                            }
                            if (cycle != 3 && cycle != 4) continue;
                            c.method_12010((BlockPos)pos2, Blocks.field_10340.method_9564(), 0);
                        }
                        if (inValley || biomeSlot != 4) continue;
                        pos2.method_10103(x7, surfY3 + 1, z11);
                        c.method_12010((BlockPos)pos2, Blocks.field_10477.method_9564(), 0);
                    }
                }
                boolean bl = chunkInValley = Math.abs(startZ + 8) < 64;
                if (!chunkInValley) {
                    int baseSurfY;
                    int treeX = 8;
                    int treeZ = 8;
                    for (int layerSurfY = baseSurfY = 256; layerSurfY >= botY + 20; layerSurfY -= 20) {
                        BlockState leafBlock;
                        BlockState logBlock;
                        int trunkHeight;
                        int treeSurfY = layerSurfY + 1;
                        if (layerSurfY == baseSurfY) {
                            switch (biomeSlot) {
                                case 0: {
                                    trunkHeight = 6;
                                    logBlock = Blocks.field_10511.method_9564();
                                    leafBlock = Blocks.field_10539.method_9564();
                                    break;
                                }
                                case 1: {
                                    trunkHeight = 5;
                                    logBlock = Blocks.field_42729.method_9564();
                                    leafBlock = Blocks.field_42731.method_9564();
                                    break;
                                }
                                case 2: {
                                    trunkHeight = 5;
                                    logBlock = Blocks.field_10010.method_9564();
                                    leafBlock = Blocks.field_10035.method_9564();
                                    break;
                                }
                                case 3: {
                                    trunkHeight = 5;
                                    logBlock = Blocks.field_10431.method_9564();
                                    leafBlock = Blocks.field_10503.method_9564();
                                    break;
                                }
                                default: {
                                    trunkHeight = 7;
                                    logBlock = Blocks.field_10037.method_9564();
                                    leafBlock = Blocks.field_9988.method_9564();
                                    break;
                                }
                            }
                        } else {
                            trunkHeight = 5;
                            logBlock = Blocks.field_10431.method_9564();
                            leafBlock = Blocks.field_10503.method_9564();
                        }
                        for (int ty = 0; ty < trunkHeight; ++ty) {
                            if (treeSurfY + ty > topY) continue;
                            pos2.method_10103(treeX, treeSurfY + ty, treeZ);
                            c.method_12010((BlockPos)pos2, logBlock, 0);
                        }
                        int topTrunk = treeSurfY + trunkHeight;
                        for (int lx = -2; lx <= 2; ++lx) {
                            for (int lz = -2; lz <= 2; ++lz) {
                                for (int ly = -2; ly <= 1; ++ly) {
                                    int dist;
                                    int bx = treeX + lx;
                                    int bz = treeZ + lz;
                                    int by = topTrunk + ly;
                                    if (bx < 0 || bx >= 16 || bz < 0 || bz >= 16 || by > topY || by < botY || lx == 0 && lz == 0 && ly < 0 || (dist = Math.abs(lx) + Math.abs(ly) + Math.abs(lz)) > 4) continue;
                                    pos2.method_10103(bx, by, bz);
                                    if (!c.method_8320((BlockPos)pos2).method_26215()) continue;
                                    c.method_12010((BlockPos)pos2, leafBlock, 0);
                                }
                            }
                        }
                    }
                }
            }
            if (startX >= 12570000 && startX < 12573000) {
                long worldSeed = UnstableGenerationMod.CACHED_SERVER != null ? UnstableGenerationMod.CACHED_SERVER.method_30002().method_8412() : 0L;
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (int x8 = 0; x8 < 16; ++x8) {
                    int gx9 = startX + x8;
                    for (int z12 = 0; z12 < 16; ++z12) {
                        int gz10 = startZ + z12;
                        double n1 = GreatSeaTerrain.noise2D((double)gx9 * 0.004, (double)gz10 * 0.004, 0x270FL ^ worldSeed);
                        double n2 = GreatSeaTerrain.noise2D((double)gx9 * 0.015, (double)gz10 * 0.015, 0x22B8L ^ worldSeed);
                        double h = 80.0 + n1 * 60.0 + n2 * 15.0;
                        double m1 = GreatSeaTerrain.noise2D((double)gx9 * 0.01, (double)gz10 * 0.01, 0x1E61L ^ worldSeed);
                        boolean wasAir = true;
                        for (int y = topY; y >= botY; --y) {
                            pos2.method_10103(x8, y, z12);
                            if (y <= -50) {
                                if (!c.method_8320((BlockPos)pos2).method_26215()) {
                                    c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                                }
                                wasAir = true;
                                continue;
                            }
                            double m2 = GreatSeaTerrain.noise2D((double)gx9 * 0.02, (double)y * 0.05, 0x1A0AL ^ worldSeed);
                            double m3 = GreatSeaTerrain.noise2D((double)gz10 * 0.02, (double)y * 0.05, 0x15B3L ^ worldSeed);
                            double mask = m1 + m2 + m3;
                            if ((double)y <= h && mask > 0.4) {
                                if (y > -45) {
                                    if (wasAir) {
                                        c.method_12010((BlockPos)pos2, Blocks.field_10219.method_9564(), 0);
                                    } else {
                                        boolean wasTopRecent;
                                        double m2_u = GreatSeaTerrain.noise2D((double)gx9 * 0.02, (double)(y + 3) * 0.05, 0x1A0AL ^ worldSeed);
                                        double m3_u = GreatSeaTerrain.noise2D((double)gz10 * 0.02, (double)(y + 3) * 0.05, 0x15B3L ^ worldSeed);
                                        boolean bl = wasTopRecent = (double)(y + 3) > h || m1 + m2_u + m3_u <= 0.4;
                                        if (wasTopRecent) {
                                            c.method_12010((BlockPos)pos2, Blocks.field_10566.method_9564(), 0);
                                        } else {
                                            c.method_12010((BlockPos)pos2, Blocks.field_10340.method_9564(), 0);
                                        }
                                    }
                                } else {
                                    c.method_12010((BlockPos)pos2, Blocks.field_10340.method_9564(), 0);
                                }
                                wasAir = false;
                                continue;
                            }
                            if (!c.method_8320((BlockPos)pos2).method_26215()) {
                                c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                            }
                            wasAir = true;
                        }
                    }
                }
            }
            if (startX >= 12900000 && startX <= 12950000) {
                BlockPos.MutableBlockPos pos2 = new BlockPos.MutableBlockPos();
                for (int x9 = 0; x9 < 16; ++x9) {
                    for (int z13 = 0; z13 < 16; ++z13) {
                        int gx10 = startX + x9;
                        if (gx10 < 12900000 || gx10 > 12950000) continue;
                        for (int y = botY; y < -50; ++y) {
                            pos2.method_10103(x9, y, z13);
                            if (c.method_8320((BlockPos)pos2).method_26215()) continue;
                            c.method_12010((BlockPos)pos2, Blocks.field_10124.method_9564(), 0);
                        }
                    }
                }
            }
            return c;
        }));
    }
}


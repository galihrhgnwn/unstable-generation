/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.ArgumentType
 *  com.mojang.brigadier.arguments.BoolArgumentType
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  net.minecraft.commands.CommandBuildContext
 *  net.minecraft.commands.CommandSourceStack
 *  net.minecraft.commands.Commands
 *  net.minecraft.commands.Commands$CommandSelection
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.server.permissions.PermissionCheck
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.level.Level
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.unstablegeneration.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collections;
import java.util.function.Predicate;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.unstablegeneration.MistConfig;
import net.unstablegeneration.UnstableConfig;
import net.unstablegeneration.UnstableGenerationMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Commands.class})
public class MixinCommandRegistration {
    @Inject(method="registerVanillaCommands", at={@At(value="HEAD")})
    private static void unstableGen$registerCommands(CommandDispatcher dispatcher, Commands.CommandSelection environment, CommandBuildContext commandRegistryAccess, CallbackInfo ci) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"amplified").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                BlockPos targetPos = new BlockPos(62000, 100, 0);
                player.teleportTo(targetWorld, (double)targetPos.getX(), (double)targetPos.getY(), (double)targetPos.getZ(), Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to The Amplified region!"), false);
            }
            return 1;
        }));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"greatsea").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                BlockPos targetPos = new BlockPos(-250000, 230, 0);
                player.teleportTo(targetWorld, (double)targetPos.getX(), (double)targetPos.getY(), (double)targetPos.getZ(), Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to The Great Sea!"), false);
            }
            return 1;
        }));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"underworld").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).executes(context -> {
            ServerLevel targetWorld;
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null && (targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.NETHER)) != null) {
                BlockPos targetPos = new BlockPos(0, -40, 0);
                player.teleportTo(targetWorld, (double)targetPos.getX(), (double)targetPos.getY(), (double)targetPos.getZ(), Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to The Underworld!"), false);
            }
            return 1;
        }));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"farlands").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).then(Commands.literal((String)"normal").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.2550821E7, player.getY(), 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"negative").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, -1.2550821E7, player.getY(), 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Negative Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"grids").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.28021E7, player.getY(), 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Beyond Farlands Grids!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"grasshills").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.263E7, 250.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Grasshills!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"sandhills").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.264E7, 250.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Sandhills!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"sand").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.2642E7, 250.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Sand Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"grasschunks").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.2645E7, 250.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Grasschunks!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"spikes").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.2575E7, player.getY(), 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spikes Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"repeating").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.258E7, 150.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Repeating Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"floating").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.257E7, 150.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Floating Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"cherry").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.26E7, 100.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Cherry Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"chunks").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.265E7, 200.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Chunklands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"decay").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.28E7, 150.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Farlands Decay!"), false);
            }
            return 1;
        })));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"greatsea").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).then(Commands.literal((String)"start").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, -250000.0, 230.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Great Sea Start!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"end").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, -1000000.0, 230.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Great Sea End!"), false);
            }
            return 1;
        })));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"mist").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 100.0, -100000.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to The Mist!"), false);
            }
            return 1;
        }));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"mistconfig").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).then(Commands.argument((String)"chunks", (ArgumentType)IntegerArgumentType.integer((int)1, (int)32)).executes(context -> {
            int chunks;
            MistConfig.mistChunks = chunks = IntegerArgumentType.getInteger((CommandContext)context, (String)"chunks");
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("\u00a7d\u00a7lMist view distance set to \u00a7f" + chunks + " chunk" + (chunks == 1 ? "" : "s") + "\u00a7d.")), false);
            return 1;
        })));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"smuggler").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, -600000.0, 150.0, 0.0, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to Smuggler's Past!"), false);
            }
            return 1;
        }));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"spokelands").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 100.0, 1.2550825E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands!"), false);
            }
            return 1;
        })).then(Commands.literal((String)"normal").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 100.0, 1.2550825E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the South Farlands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"flowerfield").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 100.0, 1.2552E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Flowerfield!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"wartsfield").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 100.0, 1.2556E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Wartsfield!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"waveylands").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 100.0, 1.2558E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Waveylands!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"darkforest").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 100.0, 1.2559E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Darkforest!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"fibers").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 1.465, -62.0, 1.2559502E7, Collections.emptySet(), 0.0f, player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Fibers!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"bridges").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 150.0, 1.258E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Bridges!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"rainbow").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 110.0, 1.259E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Rainbow!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"ravenger").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 110.0, 1.26E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Ravenger!"), false);
            }
            return 1;
        }))).then(Commands.literal((String)"warpforest").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                ServerLevel targetWorld = ((CommandSourceStack)context.getSource()).getServer().getLevel(Level.OVERWORLD);
                player.teleportTo(targetWorld, 0.0, 110.0, 1.262E7, Collections.emptySet(), player.getYRot(), player.getXRot(), false);
                ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)"Teleported to the Spokelands Warpforest!"), false);
            }
            return 1;
        })));
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"unstable").requires((Predicate)Commands.hasPermission((PermissionCheck)CommandPermissionLevels.LEVEL_GAMEMASTERS))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"utility").then(Commands.literal((String)"enderchest_wipe").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().enderchestWipe = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Enderchest Wipe set to " + val)), false);
            return 1;
        })))).then(Commands.literal((String)"remove_villages").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().removeVillages = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Remove Villages set to " + val)), false);
            return 1;
        })))).then(Commands.literal((String)"remove_ominousvaults").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().removeOminousVaults = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Remove Ominous Vaults set to " + val)), false);
            return 1;
        })))).then(Commands.literal((String)"remove_vaults").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().removeVaults = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Remove Vaults set to " + val)), false);
            return 1;
        })))).then(Commands.literal((String)"mobs_spawn_farlands").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().mobsSpawnFarlands = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Mobs Spawn in Farlands set to " + val)), false);
            return 1;
        })))).then(Commands.literal((String)"ancient_debris").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().ancientDebris = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Ancient Debris Spawn set to " + val)), false);
            return 1;
        })))).then(Commands.literal((String)"firework_farlands").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().fireworkFarlands = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Fireworks in Farlands set to " + val)), false);
            return 1;
        })))).then(Commands.literal((String)"netherportal_farlands").then(Commands.argument((String)"value", (ArgumentType)BoolArgumentType.bool()).executes(context -> {
            boolean val;
            UnstableConfig.getInstance().netherportalFarlands = val = BoolArgumentType.getBool((CommandContext)context, (String)"value");
            UnstableConfig.save();
            ((CommandSourceStack)context.getSource()).sendSuccess(() -> Component.literal((String)("Netherportals in Chunklands set to " + val)), false);
            return 1;
        }))))).then(Commands.literal((String)"fun").then(Commands.literal((String)"totem_stasis").executes(context -> {
            ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayer();
            if (player != null) {
                boolean holdingTotem;
                boolean bl = holdingTotem = player.getMainHandItem().is(Items.TOTEM_OF_UNDYING) || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
                if (!holdingTotem) {
                    ((CommandSourceStack)context.getSource()).sendFailure((Component)Component.literal((String)"\u00a7cNo totem found"));
                    return 0;
                }
                UnstableGenerationMod.StasisLocation loc = new UnstableGenerationMod.StasisLocation((ResourceKey<Level>)player.level().dimension(), player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
                UnstableGenerationMod.TOTEM_STASIS_MAP.put(player.getUUID(), loc);
            }
            return 1;
        }))));
    }
}


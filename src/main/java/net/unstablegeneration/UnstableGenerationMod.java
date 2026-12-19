/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ModInitializer
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
 *  net.minecraft.registry.Registries
 *  net.minecraft.registry.Registry
 *  net.minecraft.registry.RegistryKey
 *  net.minecraft.registry.RegistryKeys
 *  net.minecraft.registry.entry.RegistryEntry
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.util.Identifier
 *  net.minecraft.world.World
 *  net.minecraft.world.biome.Biome
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package net.unstablegeneration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.unstablegeneration.AmplifiedSwitchFunction;
import net.unstablegeneration.BeyondFarlandsCheck;
import net.unstablegeneration.CherryFarlandsFunction;
import net.unstablegeneration.CherryFarlandsSurfaceFunction;
import net.unstablegeneration.FurtherlandsFunction;
import net.unstablegeneration.GreatSeaSurfaceFunction;
import net.unstablegeneration.GreatSeaSwitchFunction;
import net.unstablegeneration.MemberChecker;
import net.unstablegeneration.RadiusCheck;
import net.unstablegeneration.SmugglersPastFunction;
import net.unstablegeneration.SpokelandsFunction;
import net.unstablegeneration.SpokelandsSurfaceFunction;
import net.unstablegeneration.TerracedDensityFunction;
import net.unstablegeneration.UnstableConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UnstableGenerationMod
implements ModInitializer {
    public static final String MOD_ID = "unstablegeneration";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"unstablegeneration");
    public static RegistryEntry<Biome> UNDERWORLD_BIOME = null;
    public static RegistryEntry<Biome> UNDERWORLD_OAK_BIOME = null;
    public static RegistryEntry<Biome> VOID_BIOME = null;
    public static RegistryEntry<Biome> SNOWY_BIOME = null;
    public static RegistryEntry<Biome> CHERRY_BIOME = null;
    public static RegistryEntry<Biome> PLAINS_BIOME = null;
    public static RegistryEntry<Biome> DESERT_BIOME = null;
    public static RegistryEntry<Biome> WARPED_FOREST_BIOME = null;
    public static final List<RegistryEntry<Biome>> CHUNKLANDS_BIOMES = new ArrayList<RegistryEntry<Biome>>();
    public static MinecraftServer CACHED_SERVER = null;
    public static final Queue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<Runnable>();
    public static final Map<UUID, StasisLocation> TOTEM_STASIS_MAP = new ConcurrentHashMap<UUID, StasisLocation>();

    public void onInitialize() {
        LOGGER.info("Unstable Generation Initialized!");
        UnstableConfig.getInstance();
        MemberChecker.check();
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"radius_check"), RadiusCheck.AXIS_VALUE_CODEC);
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"terraced"), (Object)TerracedDensityFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"amplified_switch"), (Object)AmplifiedSwitchFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"great_sea_switch"), (Object)GreatSeaSwitchFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"great_sea_surface_switch"), (Object)GreatSeaSurfaceFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"beyond_farlands_check"), (Object)BeyondFarlandsCheck.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"smugglers_past_function"), (Object)SmugglersPastFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"furtherlands_function"), (Object)FurtherlandsFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"cherry_farlands_function"), (Object)CherryFarlandsFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"cherry_farlands_surface_function"), (Object)CherryFarlandsSurfaceFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"spokelands_function"), (Object)SpokelandsFunction.CODEC_HOLDER.comp_640());
        Registry.method_10230((Registry)Registries.field_41160, (Identifier)Identifier.method_60655((String)MOD_ID, (String)"spokelands_surface_function"), (Object)SpokelandsSurfaceFunction.CODEC_HOLDER.comp_640());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Runnable task;
            while ((task = SERVER_TASKS.poll()) != null) {
                try {
                    task.run();
                }
                catch (Exception e) {
                    LOGGER.error("Error executing delayed task", (Throwable)e);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            CACHED_SERVER = server;
            try {
                UNDERWORLD_BIOME = server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)MOD_ID, (String)"underworld")).orElse(null);
                UNDERWORLD_OAK_BIOME = server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)MOD_ID, (String)"underworld_oak")).orElse(null);
                VOID_BIOME = server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)"minecraft", (String)"the_void")).orElse(null);
                SNOWY_BIOME = (RegistryEntry)server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)"minecraft", (String)"snowy_plains")).orElseThrow();
                CHERRY_BIOME = (RegistryEntry)server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)"minecraft", (String)"cherry_grove")).orElseThrow();
                PLAINS_BIOME = (RegistryEntry)server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)"minecraft", (String)"plains")).orElseThrow();
                DESERT_BIOME = (RegistryEntry)server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)"minecraft", (String)"desert")).orElseThrow();
                WARPED_FOREST_BIOME = (RegistryEntry)server.method_30611().method_30530(RegistryKeys.field_41236).method_10223(Identifier.method_60655((String)"minecraft", (String)"warped_forest")).orElseThrow();
                String[] chunklandsBiomeIds = new String[]{"minecraft:plains", "minecraft:forest", "minecraft:birch_forest", "minecraft:dark_forest", "minecraft:taiga", "minecraft:snowy_taiga", "minecraft:snowy_plains", "minecraft:savanna", "minecraft:desert", "minecraft:badlands", "minecraft:jungle", "minecraft:swamp", "minecraft:cherry_grove", "minecraft:meadow", "minecraft:windswept_hills", "minecraft:grove", "minecraft:flower_forest", "minecraft:mushroom_fields", "minecraft:old_growth_pine_taiga", "minecraft:wooded_badlands"};
                CHUNKLANDS_BIOMES.clear();
                Registry biomeRegistry = server.method_30611().method_30530(RegistryKeys.field_41236);
                for (String id : chunklandsBiomeIds) {
                    biomeRegistry.method_10223(Identifier.method_60654((String)id)).ifPresent(CHUNKLANDS_BIOMES::add);
                }
                LOGGER.info("Biomes successfully cached.");
            }
            catch (Exception e) {
                LOGGER.error("Failed to load biomes", (Throwable)e);
            }
        });
    }

    public static class StasisLocation {
        public final RegistryKey<World> worldKey;
        public final double x;
        public final double y;
        public final double z;
        public final float yaw;
        public final float pitch;

        public StasisLocation(RegistryKey<World> worldKey, double x, double y, double z, float yaw, float pitch) {
            this.worldKey = worldKey;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }
}


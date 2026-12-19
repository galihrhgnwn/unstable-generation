/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ModInitializer
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Registry
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.Identifier
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.biome.Biome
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
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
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
    public static Holder<Biome> UNDERWORLD_BIOME = null;
    public static Holder<Biome> UNDERWORLD_OAK_BIOME = null;
    public static Holder<Biome> VOID_BIOME = null;
    public static Holder<Biome> SNOWY_BIOME = null;
    public static Holder<Biome> CHERRY_BIOME = null;
    public static Holder<Biome> PLAINS_BIOME = null;
    public static Holder<Biome> DESERT_BIOME = null;
    public static Holder<Biome> WARPED_FOREST_BIOME = null;
    public static final List<Holder<Biome>> CHUNKLANDS_BIOMES = new ArrayList<Holder<Biome>>();
    public static MinecraftServer CACHED_SERVER = null;
    public static final Queue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<Runnable>();
    public static final Map<UUID, StasisLocation> TOTEM_STASIS_MAP = new ConcurrentHashMap<UUID, StasisLocation>();

    public void onInitialize() {
        LOGGER.info("Unstable Generation Initialized!");
        UnstableConfig.getInstance();
        MemberChecker.check();
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"radius_check"), RadiusCheck.AXIS_VALUE_CODEC);
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"terraced"), (Object)TerracedDensityFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"amplified_switch"), (Object)AmplifiedSwitchFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"great_sea_switch"), (Object)GreatSeaSwitchFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"great_sea_surface_switch"), (Object)GreatSeaSurfaceFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"beyond_farlands_check"), (Object)BeyondFarlandsCheck.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"smugglers_past_function"), (Object)SmugglersPastFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"furtherlands_function"), (Object)FurtherlandsFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"cherry_farlands_function"), (Object)CherryFarlandsFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"cherry_farlands_surface_function"), (Object)CherryFarlandsSurfaceFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"spokelands_function"), (Object)SpokelandsFunction.CODEC_HOLDER.codec());
        Registry.register((Registry)BuiltInRegistries.DENSITY_FUNCTION_TYPE, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"spokelands_surface_function"), (Object)SpokelandsSurfaceFunction.CODEC_HOLDER.codec());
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
                UNDERWORLD_BIOME = server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"underworld")).orElse(null);
                UNDERWORLD_OAK_BIOME = server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"underworld_oak")).orElse(null);
                VOID_BIOME = server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)"minecraft", (String)"the_void")).orElse(null);
                SNOWY_BIOME = (Holder)server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)"minecraft", (String)"snowy_plains")).orElseThrow();
                CHERRY_BIOME = (Holder)server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)"minecraft", (String)"cherry_grove")).orElseThrow();
                PLAINS_BIOME = (Holder)server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)"minecraft", (String)"plains")).orElseThrow();
                DESERT_BIOME = (Holder)server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)"minecraft", (String)"desert")).orElseThrow();
                WARPED_FOREST_BIOME = (Holder)server.registryAccess().lookupOrThrow(Registries.BIOME).get(Identifier.fromNamespaceAndPath((String)"minecraft", (String)"warped_forest")).orElseThrow();
                String[] chunklandsBiomeIds = new String[]{"minecraft:plains", "minecraft:forest", "minecraft:birch_forest", "minecraft:dark_forest", "minecraft:taiga", "minecraft:snowy_taiga", "minecraft:snowy_plains", "minecraft:savanna", "minecraft:desert", "minecraft:badlands", "minecraft:jungle", "minecraft:swamp", "minecraft:cherry_grove", "minecraft:meadow", "minecraft:windswept_hills", "minecraft:grove", "minecraft:flower_forest", "minecraft:mushroom_fields", "minecraft:old_growth_pine_taiga", "minecraft:wooded_badlands"};
                CHUNKLANDS_BIOMES.clear();
                Registry<Biome> biomeRegistry = server.registryAccess().lookupOrThrow(Registries.BIOME);
                for (String id : chunklandsBiomeIds) {
                    biomeRegistry.get(Identifier.parse((String)id)).ifPresent(CHUNKLANDS_BIOMES::add);
                }
                LOGGER.info("Biomes successfully cached.");
            }
            catch (Exception e) {
                LOGGER.error("Failed to load biomes", (Throwable)e);
            }
        });
    }

    public static class StasisLocation {
        public final ResourceKey<Level> worldKey;
        public final double x;
        public final double y;
        public final double z;
        public final float yaw;
        public final float pitch;

        public StasisLocation(ResourceKey<Level> worldKey, double x, double y, double z, float yaw, float pitch) {
            this.worldKey = worldKey;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ModInitializer
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
 *  net.minecraft.registry.RegistryKeys
 */
package net.unstablegeneration;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.RegistryKeys;

public class DumpDF
implements ModInitializer {
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            System.out.println("===== DUMPING DENSITY FUNCTIONS =====");
            server.getRegistryManager().getOrThrow(RegistryKeys.DENSITY_FUNCTION).getKeys().forEach(key -> System.out.println("DF: " + key.getValue().toString()));
            System.out.println("=====================================");
        });
    }
}


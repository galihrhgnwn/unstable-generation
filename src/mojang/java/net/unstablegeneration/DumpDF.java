/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ModInitializer
 *  net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
 *  net.minecraft.core.registries.Registries
 */
package net.unstablegeneration;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.Registries;

public class DumpDF
implements ModInitializer {
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            System.out.println("===== DUMPING DENSITY FUNCTIONS =====");
            server.registryAccess().lookupOrThrow(Registries.DENSITY_FUNCTION).registryKeySet().forEach(key -> System.out.println("DF: " + key.identifier().toString()));
            System.out.println("=====================================");
        });
    }
}


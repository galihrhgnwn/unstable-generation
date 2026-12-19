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
            server.method_30611().method_30530(Registries.field_41240).method_42021().forEach(key -> System.out.println("DF: " + key.method_29177().toString()));
            System.out.println("=====================================");
        });
    }
}


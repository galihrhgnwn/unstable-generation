/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.levelgen.DensityFunction
 *  net.minecraft.world.level.levelgen.DensityFunction$FunctionContext
 */
package net.unstablegeneration;

import java.lang.reflect.Method;
import net.minecraft.world.level.levelgen.DensityFunction;

public class MappingChecker {
    public static void check() {
        System.out.println("Checking DensityFunction methods:");
        for (Method m : DensityFunction.class.getMethods()) {
            System.out.println("Method: " + m.getName() + " Return: " + m.getReturnType().getSimpleName());
        }
        System.out.println("\nChecking NoisePos methods:");
        for (Method m : DensityFunction.FunctionContext.class.getMethods()) {
            System.out.println("Method: " + m.getName() + " Return: " + m.getReturnType().getSimpleName());
        }
    }
}


/*
 * Decompiled with CFR 0.152.
 */
package net.unstablegeneration;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class MemberChecker {
    public static void check() {
        try (PrintWriter out = new PrintWriter(new FileWriter("methods.txt"));){
            for (String className : new String[]{"net.minecraft.world.dimension.PortalForcer", "net.minecraft.world.dimension.NetherPortal"}) {
                out.println(className + " Methods:");
                Class<?> clazz = Class.forName(className);
                for (Method method : clazz.getDeclaredMethods()) {
                    out.print("Method: " + method.getName() + " -> " + method.getReturnType().getSimpleName() + " (");
                    for (Class<?> p : method.getParameterTypes()) {
                        out.print(p.getSimpleName() + ", ");
                    }
                    out.println(")");
                }
                out.println("Fields:");
                for (AccessibleObject accessibleObject : clazz.getDeclaredFields()) {
                    out.println(((Field)accessibleObject).getType().getSimpleName() + " " + ((Field)accessibleObject).getName());
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
}


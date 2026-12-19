/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Blocks
 *  net.minecraft.state.property.Properties
 *  net.minecraft.state.property.Property
 */
package net.unstablegeneration;

import net.minecraft.block.Blocks;
import net.minecraft.state.property.Properties;
import net.minecraft.state.property.Property;

public class TestDecay {
    public static void test() {
        Object o = Blocks.OAK_LEAVES.getDefaultState().with((Property)Properties.PERSISTENT, (Comparable)Boolean.valueOf(true));
    }
}


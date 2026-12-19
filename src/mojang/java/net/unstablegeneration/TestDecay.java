/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.Property
 */
package net.unstablegeneration;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

public class TestDecay {
    public static void test() {
        Object o = Blocks.OAK_LEAVES.defaultBlockState().setValue((Property)BlockStateProperties.PERSISTENT, (Comparable)Boolean.valueOf(true));
    }
}


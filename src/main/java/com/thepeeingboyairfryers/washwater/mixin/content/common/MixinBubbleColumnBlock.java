package com.thepeeingboyairfryers.washwater.mixin.content.common;

import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(BubbleColumnBlock.class)
public class MixinBubbleColumnBlock {

    /**
     * @reason disable bubble columns for now
     * @author ewoudje
     *
     * TODO we want to maybe make bubble column a type of air?
     */
    @Overwrite
    private static boolean canExistIn(BlockState state) {
        return false;
    }
}

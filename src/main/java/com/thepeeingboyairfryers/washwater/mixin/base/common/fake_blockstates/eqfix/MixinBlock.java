package com.thepeeingboyairfryers.washwater.mixin.base.common.fake_blockstates.eqfix;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.thepeeingboyairfryers.washwater.util.WWBlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * This is why faking blockstates is problematic...
 */
@Mixin(Block.class)
public class MixinBlock {

    @Definition(id = "blockstate1", local = @Local(type = BlockState.class, ordinal = 0))
    @Definition(id = "blockstate2", local = @Local(type = BlockState.class, ordinal = 1))
    @Expression("blockstate2 != blockstate1")
    @ModifyExpressionValue(
            method = "updateOrDestroy(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;II)V",
            at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private static boolean updateOrDestroyCheck(boolean original,
                                                   @Local(type = BlockState.class, ordinal = 0, argsOnly = true) BlockState blockstate1,
                                                   @Local(type = BlockState.class, ordinal = 1, argsOnly = true) BlockState blockstate2
    ) {
        return !WWBlockState.equals(blockstate1, blockstate2);
    }
}

package com.thepeeingboyairfryers.washwater.mixin.base.common.fake_blockstates.eqfix;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.thepeeingboyairfryers.washwater.util.WWBlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * This is why faking blockstates is problematic...
 */
@Mixin(RedStoneWireBlock.class)
public class MixinRedStoneWireBlock {

    @Definition(id = "blockstate", local = @Local(type = BlockState.class, ordinal = 0))
    @Definition(id = "level", local = @Local(type = Level.class, ordinal = 0))
    @Definition(id = "pos", local = @Local(type = BlockPos.class, ordinal = 0))
    @Definition(id = "getBlockState", method = "Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;")
    @Expression("level.getBlockState(pos) == blockstate")
    @ModifyExpressionValue(
            method = "updatePowerStrength",
            at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private static boolean updatePowerStrengthCheck(boolean original,
                                                   @Local(type = BlockState.class, ordinal = 0, argsOnly = true) BlockState blockstate,
                                                   @Local(type = Level.class, ordinal = 0, argsOnly = true) Level level,
                                                   @Local(type = BlockPos.class, ordinal = 0, argsOnly = true) BlockPos pos
    ) {
        return WWBlockState.equals(blockstate, level.getBlockState(pos));
    }
}

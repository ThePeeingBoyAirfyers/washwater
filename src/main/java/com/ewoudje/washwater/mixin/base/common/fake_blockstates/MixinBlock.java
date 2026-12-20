package com.ewoudje.washwater.mixin.base.common.fake_blockstates;

import com.ewoudje.washwater.ducks.IFluidState;
import com.ewoudje.washwater.util.WWBlockState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Block.class)
public class MixinBlock {

    @WrapOperation(
            method = "updateOrDestroy(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;II)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z")
    )
    private static boolean moveFluidOver(LevelAccessor instance, BlockPos pos, BlockState state, int i, int j, Operation<Boolean> original, @Local(argsOnly = true, ordinal = 0) BlockState oldState) {
        if (!oldState.getFluidState().isEmpty() && !(state instanceof WWBlockState))
            state = new WWBlockState(((IFluidState) oldState.getFluidState()).ww€getFluid(), state);

        return original.call(instance, pos, state, i, j);
    }
}

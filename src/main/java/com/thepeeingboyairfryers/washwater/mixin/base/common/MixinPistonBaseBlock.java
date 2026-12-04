package com.thepeeingboyairfryers.washwater.mixin.base.common;

import com.thepeeingboyairfryers.washwater.base.common.flow.WaterDisplacement;
import com.thepeeingboyairfryers.washwater.base.common.fluids.FluidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public class MixinPistonBaseBlock {

    @Inject(at = @At("HEAD"), method = "moveBlocks", cancellable = true)
    private void moveBlocks(Level level, BlockPos pos, Direction facing, boolean extending, CallbackInfoReturnable<Boolean> cir) {
        if (!FluidUtil.hasFluid(level, pos.relative(facing))) return;
        WaterDisplacement.DisplacementPlan plan = WaterDisplacement.planFluidDisplacements(level, pos.relative(facing));
        if (plan.remainder() != 0) {
            cir.cancel();
        }
    }
}

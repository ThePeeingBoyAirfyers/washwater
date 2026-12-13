package com.thepeeingboyairfryers.washwater.mixin.base.common;

import com.thepeeingboyairfryers.washwater.base.common.flow.WaterDisplacement;
import com.thepeeingboyairfryers.washwater.base.common.fluids.BlockFluidProperties;
import com.thepeeingboyairfryers.washwater.base.common.fluids.FluidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public class MixinLevel {

    @Shadow
    @Final
    public boolean isClientSide;

    @Inject(
            at = @At("HEAD"),
            method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
            cancellable = true
    )
    private void doDisplacementCheck(BlockPos pos, BlockState newState, int flags, CallbackInfoReturnable<Boolean> cir) {
        if (!FluidUtil.hasFluid((Level) (Object) this, pos)) return;
        if (!BlockFluidProperties.isSolid((Level) (Object) this, newState, pos.getX(), pos.getY(), pos.getZ())) return;

        WaterDisplacement.DisplacementPlan plan = WaterDisplacement.planFluidDisplacements((Level) (Object) this, pos);
        if (plan.remainder() == 0) {
            if (!this.isClientSide) {
                WaterDisplacement.applyDisplacements((Level) (Object) this, plan);
            }
        } else {
            cir.setReturnValue(false);
        }
    }
}

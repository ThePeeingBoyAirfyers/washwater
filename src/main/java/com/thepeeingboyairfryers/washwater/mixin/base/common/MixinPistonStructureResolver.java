package com.thepeeingboyairfryers.washwater.mixin.base.common;

import com.thepeeingboyairfryers.washwater.base.common.flow.WaterDisplacement;
import com.thepeeingboyairfryers.washwater.base.common.fluids.FluidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonStructureResolver.class)
public class MixinPistonStructureResolver {

    @Shadow
    Level level;

    @Inject(at = @At("HEAD"), method = "addBlockLine", cancellable = true)
    private void addBlockLine(BlockPos originPos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
        for (int i = 1; i < 13; i++) {
            BlockPos offsetPos = originPos.relative(direction, i);
            if (FluidUtil.hasFluid(level, offsetPos)) {
                WaterDisplacement.DisplacementPlan plan = WaterDisplacement.planFluidDisplacements(level, offsetPos);
                if (plan.remainder() != 0) {
                    cir.cancel();
                    return;
                }
            }
        }
    }
}


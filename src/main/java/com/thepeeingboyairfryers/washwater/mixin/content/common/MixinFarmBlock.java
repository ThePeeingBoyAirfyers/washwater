package com.thepeeingboyairfryers.washwater.mixin.content.common;

import com.thepeeingboyairfryers.washwater.Config;
import com.thepeeingboyairfryers.washwater.WashWater;
import com.thepeeingboyairfryers.washwater.base.common.WaterInfo;
import com.thepeeingboyairfryers.washwater.base.common.fluids.FluidUtil;
import com.thepeeingboyairfryers.washwater.base.common.fluids.MultiFluidValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Iterator;

@Mixin(FarmBlock.class)
public class MixinFarmBlock {

    @Redirect(method = "randomTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/FarmBlock;isNearWater(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"
            )
    )
    private boolean checkAndConsumeWater(LevelReader levelReader, BlockPos pos) {
        if (!(levelReader instanceof ServerLevel level)) {
            WashWater.LOGGER.error("MixinFarmBlock received a levelReader that was not an instance of ServerLevel");
            return false;
        }
        if (level.isRaining()) return true;

        for(BlockPos blockpos : BlockPos.betweenClosed(pos.offset(-4, 0, -4), pos.offset(4, 1, 4))) {
            int volumeAtBlock = FluidUtil.getVolume(level, blockpos, FluidUtil.WATER_TYPE);
            if (volumeAtBlock > Config.FARM_CONSUMPTION_PER_TICK.getAsInt()) {
                FluidUtil.setVolume(level, blockpos, MultiFluidValue.single(FluidUtil.WATER_TYPE, (short) (volumeAtBlock - Config.FARM_CONSUMPTION_PER_TICK.getAsInt())));
                return true;
            } else {
                FluidUtil.setVolume(level, blockpos, MultiFluidValue.single(FluidUtil.WATER_TYPE, (short) 0));
            }
        }
        return false;
    }
}

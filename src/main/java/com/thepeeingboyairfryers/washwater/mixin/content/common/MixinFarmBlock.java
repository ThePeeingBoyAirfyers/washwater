package com.thepeeingboyairfryers.washwater.mixin.content.common;

import com.thepeeingboyairfryers.washwater.Config;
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
    private boolean checkAndConsumeWater(LevelReader levelReader, BlockPos blockPos) {
        if (((Level) levelReader).isRaining()) return true;
        Iterator var2 = BlockPos.betweenClosed(blockPos.offset(-4, 0, -4), blockPos.offset(4, 1, 4)).iterator();
        BlockPos blockPos2;
        do {
            if (!var2.hasNext()) {
                return false;
            }
            blockPos2 = (BlockPos)var2.next();
        } while(FluidUtil.getVolume((Level) levelReader, blockPos2, FluidUtil.WATER_TYPE) < Config.FARM_CONSUMPTION_PER_TICK.getAsInt());

        int prevVol = FluidUtil.getVolume((Level) levelReader, blockPos2, FluidUtil.WATER_TYPE);

        if (prevVol < Config.FARM_CONSUMPTION_PER_TICK.getAsInt()) {
            return false;
        }
        FluidUtil.setVolume((ServerLevel) levelReader, blockPos2, MultiFluidValue.single(FluidUtil.WATER_TYPE, (short) (prevVol - Config.FARM_CONSUMPTION_PER_TICK.getAsInt())));
        return true;
    }

}

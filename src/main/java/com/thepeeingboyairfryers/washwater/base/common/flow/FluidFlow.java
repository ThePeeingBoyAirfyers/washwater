package com.thepeeingboyairfryers.washwater.base.common.flow;

import com.thepeeingboyairfryers.washwater.base.common.WaterInfo;
import com.thepeeingboyairfryers.washwater.base.common.fluids.MultiFluidValue;
import com.thepeeingboyairfryers.washwater.base.common.scheduling.FluidTickSection;
import com.thepeeingboyairfryers.washwater.util.PseudoRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;

public class FluidFlow {
    private FluidType type;
    private FluidRegion region;
    private BlockPos selfPos;
    private MultiFluidValue self;
    private MultiFluidValue under;

    public void tick(FluidRegion iRegion, BlockPos pos) {
        this.region = iRegion;
        this.selfPos = pos;

        var iter = region.getFluids(selfPos).iterator();
        if (!iter.hasNext()) return;
        type = iter.next().fluidType();
        if (iter.hasNext()) return;

        self = region.getFluids(selfPos);
        int volume = self.forFluid(type);
        if (volume <= 0) return;

        under = region.getFluids(selfPos.getX(), selfPos.getY() - 1, selfPos.getZ());

        //Downwards flow
        if (!region.isSolid(selfPos.getX(), selfPos.getY() - 1, selfPos.getZ()) && under.forFluid(type) < WaterInfo.VOLUME_PER_BLOCK) {
            if (handleOtherFluid(selfPos.getX(), selfPos.getY() - 1, selfPos.getZ()))
                return;

            volume = flowDownward();
        }

        //Flow sideways
        if (volume > 0) {
            volume = equalizeWater(volume, false);
        }

        if (volume != self.forFluid(type))
            region.setVolume(selfPos, fluid(volume));
    }

    private int flowDownward() {
        int underY = selfPos.getY() - 1;
        int underVolume = under.forFluid(type);
        int volume = equalizeWater(self.forFluid(type), true);

        //Delete water at world bottom (void)
        if (underY == region.getMinBuildHeight()) {
            region.setVolume(selfPos, fluid(0));
            return 0;
        }

        var transaction = Math.min(volume, WaterInfo.VOLUME_PER_BLOCK - underVolume);

        // Set water below but if its in an outside section then use waterfallfix
        if (!region.hasBeenTicked(selfPos.getX(), underY, selfPos.getZ())) {
            ((FluidTickSection) region).getWaterfallFix().addLate(region, selfPos.getX(), underY, selfPos.getZ(), fluid(transaction));
        } else {
            region.setVolume(selfPos.getX(), underY, selfPos.getZ(), fluid(underVolume + transaction));
        }

        return volume - transaction;
    }

    private int equalizeWater(int newVolume, boolean inwardOnly) {
        for (Direction direction : PseudoRandom.getRandomDirectionArray()) {
            int x = selfPos.getX() + direction.getStepX();
            int y = selfPos.getY();
            int z = selfPos.getZ() + direction.getStepZ();
            int otherVolume = region.getFluidVolume(x, y, z, type);

            if (region.isSolid(x, y, z)) continue;
            if (handleOtherFluid(x, y, z)) continue; //TODO prob causes a bug since it doesnt affect our newVolume

            int transfer = (newVolume - otherVolume) / WaterInfo.FLOW_DIVIDER; //TODO better code then just a fixed divider
            if ((transfer > 2 && !inwardOnly && newVolume > WaterInfo.SURFACE_TENSION_LIMIT) || transfer < -2) {
                newVolume -= transfer;
                region.setVolume(x, y, z, fluid(otherVolume + transfer));
            }
        }

        return newVolume;
    }

    private boolean handleOtherFluid(int x, int y, int z) {
        MultiFluidValue value = region.getFluids(x, y, z);
        if (value.getTotalVolume() == value.forFluid(type))
            return false;

        int lavaAmount = -1;
        if (type == WaterInfo.WATER_TYPE) {
            lavaAmount = value.forFluid(NeoForgeMod.LAVA_TYPE.value());
        } else if (type == NeoForgeMod.LAVA_TYPE.value()) {
            lavaAmount = self.forFluid(NeoForgeMod.LAVA_TYPE.value());
        }

        if (lavaAmount != -1) {
            region.setVolume(x, y, z, MultiFluidValue.EMPTY);
            region.setVolume(selfPos, MultiFluidValue.EMPTY);
            region.setState(x, y, z, lavaAmount > 900 ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.STONE.defaultBlockState());
        }

        return true;
    }

    private MultiFluidValue fluid(int i) {
        return MultiFluidValue.single(type, (short) i);
    }
}

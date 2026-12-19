package com.ewoudje.washwater.base.common.flow;

import com.ewoudje.washwater.base.common.WaterInfo;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.util.PseudoRandom;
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

            //TODO is this needed? volume = equalize(selfPos, self.forFluid(type), EqualizingType.INWARD_ONLY, FlowType.EQUALIZE);

            volume = flowDownward(volume);

            if (volume > 0) {
                volume = equalize(selfPos.below(), volume, EqualizingType.OUTWARD_ONLY, FlowType.ALL);
            }
        }

        //Flow sideways
        if (volume > 0) {
            volume = equalize(selfPos, volume, EqualizingType.BOTH, FlowType.EQUALIZE);
        }

        if (volume != self.forFluid(type))
            region.setVolume(selfPos, fluid(volume));

        if (volume == 0 && !region.getFluids(selfPos.getX(), selfPos.getY() + 1, selfPos.getZ()).isEmpty())
            ((CachedFluidRegion) region).toBeTicked(selfPos.getX(), selfPos.getY(), selfPos.getZ());
    }

    private int flowDownward(int volume) {
        int underY = selfPos.getY() - 1;
        int underVolume = under.forFluid(type);

        //Delete water at world bottom (void)
        if (underY <= region.getMinBuildHeight()) return 0;

        var transaction = Math.min(volume, WaterInfo.VOLUME_PER_BLOCK - underVolume);
        if (transaction < 0) return volume;

        region.setVolume(selfPos.getX(), underY, selfPos.getZ(), fluid(underVolume + transaction));

        return volume - transaction;
    }

    private int equalize(BlockPos pos, int volume, EqualizingType eqType, FlowType flowType) {
        for (Direction direction : PseudoRandom.getRandomDirectionArray()) {
            int x = pos.getX() + direction.getStepX();
            int y = pos.getY();
            int z = pos.getZ() + direction.getStepZ();
            int otherVolume = region.getFluidVolume(x, y, z, type);

            if (region.isSolid(x, y, z)) continue;
            if (handleOtherFluid(x, y, z)) continue; //TODO prob causes a bug since it doesnt affect our volume

            int transfer = flowType.transactionAmount(volume, otherVolume);
            if ((transfer > 2 && eqType.doOutward() && volume > WaterInfo.SURFACE_TENSION_LIMIT)
                    || (transfer < -2 && eqType.doInward())) {
                volume -= transfer;
                region.setVolume(x, y, z, fluid(otherVolume + transfer));
            }
        }

        return volume;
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

    private enum EqualizingType {
        INWARD_ONLY,
        OUTWARD_ONLY,
        BOTH;

        public boolean doInward() {
            return this == INWARD_ONLY || this == BOTH;
        }

        public boolean doOutward() {
            return this == OUTWARD_ONLY || this == BOTH;
        }
    }

    private enum FlowType {
        ALL,
        EQUALIZE;

        public int transactionAmount(int sourceVolume, int targetVolume) {
            return switch (this) {
                case ALL -> Math.min(sourceVolume, WaterInfo.VOLUME_PER_BLOCK - targetVolume);
                case EQUALIZE -> (sourceVolume - targetVolume) / WaterInfo.FLOW_DIVIDER; //TODO better code then just a fixed divider;
            };
        }
    }
}

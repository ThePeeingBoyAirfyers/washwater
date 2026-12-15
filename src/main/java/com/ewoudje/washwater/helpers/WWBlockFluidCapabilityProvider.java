package com.ewoudje.washwater.helpers;

import com.ewoudje.washwater.base.common.WaterInfo;
import com.ewoudje.washwater.base.common.fluids.FluidManager;
import com.ewoudje.washwater.base.common.fluids.FluidUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.IBlockCapabilityProvider;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WWBlockFluidCapabilityProvider implements IBlockCapabilityProvider<IFluidHandler, Direction> {
    public static final WWBlockFluidCapabilityProvider INSTANCE = new WWBlockFluidCapabilityProvider();

    @Override
    public @Nullable IFluidHandler getCapability(
            @NotNull Level level,
            @NotNull BlockPos blockPos,
            @NotNull BlockState blockState,
            @Nullable BlockEntity blockEntity,
            @Nullable Direction direction
    ) {
        if (FluidUtil.isSolid(level, blockPos)) return null;
        return new OneFluidHandler(level, blockPos);
    }

    //TODO we prob want to use AbstractFluidCapability instead..
    // Currently it can push higher then the source which is questionable
    private class OneFluidHandler implements IFluidHandler {
        private final Level level;
        private final BlockPos pos;
        private OneFluidHandler(Level iLevel, BlockPos iPos) {
            //TODO this can be optimized by storing the attachment instead
            this.level = iLevel;
            this.pos = iPos;
        }

        public FluidType getFluidType() {
            var iter = FluidUtil.getFluids(level, pos).iterator();
            if (iter.hasNext())
                return iter.next().fluidType();

            return null;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public @NotNull FluidStack getFluidInTank(int i) {
            FluidType fluidType = getFluidType();
            if (i == 0 && fluidType != null)
                return new FluidStack(FluidManager.getFluidForType(fluidType), FluidUtil.getFluids(level, pos).forFluid(fluidType));

            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int i) {
            return WaterInfo.VOLUME_PER_BLOCK;
        }

        @Override
        public boolean isFluidValid(int i, @NotNull FluidStack fluidStack) {
            FluidType fluidType = getFluidType();
            return i == 0 && (fluidType == null || fluidStack.is(fluidType));
        }

        @Override
        public int fill(@NotNull FluidStack fluidStack, @NotNull FluidAction fluidAction) {
            return switch (fluidAction) {
                case EXECUTE -> FluidUtil.addVolume(level, pos, fluidStack.getFluidType(), fluidStack.getAmount());
                case SIMULATE -> FluidUtil.canAddVolume(level, pos, fluidStack.getFluidType(), fluidStack.getAmount());
            };
        }

        @Override
        public @NotNull FluidStack drain(@NotNull FluidStack fluidStack, @NotNull FluidAction fluidAction) {
            FluidType fluidType = getFluidType();
            if (!fluidStack.is(fluidType)) return FluidStack.EMPTY;


            int amount = switch (fluidAction) {
                case EXECUTE -> FluidUtil.drainVolume(level, pos, fluidStack.getFluidType(), fluidStack.getAmount());
                case SIMULATE -> FluidUtil.canDrainVolume(level, pos, fluidStack.getFluidType(), fluidStack.getAmount());
            };

            return new FluidStack(FluidManager.getFluidForType(fluidType), amount);
        }

        @Override
        public @NotNull FluidStack drain(int i, @NotNull FluidAction fluidAction) {
            FluidType fluidType = getFluidType();
            if (fluidType == null) return FluidStack.EMPTY;

            int amount = switch (fluidAction) {
                case EXECUTE -> FluidUtil.drainVolume(level, pos, fluidType, i);
                case SIMULATE -> FluidUtil.canDrainVolume(level, pos, fluidType, i);
            };

            return new FluidStack(FluidManager.getFluidForType(fluidType), amount);
        }
    }
}

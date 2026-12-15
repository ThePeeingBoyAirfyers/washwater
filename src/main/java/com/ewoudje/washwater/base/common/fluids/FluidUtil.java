package com.ewoudje.washwater.base.common.fluids;

import com.ewoudje.washwater.base.common.flow.FluidMovement;
import com.ewoudje.washwater.base.common.scheduling.FluidTicker;
import com.ewoudje.washwater.base.common.storage.FluidSectionManager;
import com.ewoudje.washwater.util.DirectionUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

public class FluidUtil {
    public static final FluidType WATER_TYPE = NeoForgeMod.WATER_TYPE.value();
    public static final short VOLUME_OF_BLOCK = 1000;

    private FluidUtil() {
        throw new IllegalStateException();
    }

    /**
     * @deprecated Use FluidMovement.planAddFluid instead
     */
    @Deprecated
    public static int addVolume(Level level, BlockPos pos, FluidType type, int volume) {
        FluidMovement.DisplacementPlan plan = FluidMovement.planAddFluid(level, pos, MultiFluidValue.single(type, (short) volume));
        return plan.apply(level);
    }

    /**
     * @deprecated Use FluidMovement.planAddFluid instead
     */
    @Deprecated
    public static int canAddVolume(Level level, BlockPos pos, FluidType type, int volume) {
        FluidMovement.DisplacementPlan plan = FluidMovement.planAddFluid(level, pos, MultiFluidValue.single(type, (short) volume));
        if (plan.remainder() == 0) return volume;
        return plan.fluidToBeMoved();
    }

    public static int drainVolume(Level level, BlockPos pos, FluidType fluidType, int volume) {
        //TODO make it plan too
        int canDrainVolume = canDrainVolume(level, pos, fluidType, volume);
        if (canDrainVolume == 0) return 0;

        var chunk = level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        var fluidChunk = FluidSectionManager.getAttachmentFor(chunk);

        MultiFluidValue value = fluidChunk.getFluids(pos.getX() & 15, pos.getY(), pos.getZ() & 15);
        int newVolume = value.forFluid(fluidType) - canDrainVolume;
        if (newVolume < 0)
            throw new IllegalStateException("canDrainVolume gave us a wrong value");

        MultiFluidValue result = value.setFluid(fluidType, (short) newVolume);
        fluidChunk.setVolume(pos.getX() & 15, pos.getY(), pos.getZ() & 15, result);

        if (level instanceof ServerLevel sl) {
            if (result.isEmpty()) {
                for (var direction : DirectionUtils.HORIZONTAL_TOP) {
                    FluidTicker.tickIfFluid(
                            sl,
                            pos.getX() + direction.getStepX(),
                            pos.getY() + direction.getStepY(),
                            pos.getZ() + direction.getStepZ()
                    );
                }
            } else {
                FluidTicker.tickFluid(sl, pos);
            }
        }

        return canDrainVolume;
    }

    public static int canDrainVolume(Level level, BlockPos pos, FluidType fluidType, int volume) {
        if (level.isOutsideBuildHeight(pos)) return 0;
        if (volume < 0) throw new IllegalArgumentException("Negative volume");
        if (volume == 0) return 0;
        if (FluidUtil.isSolid(level, pos)) return 0;

        MultiFluidValue value = getFluids(level, pos);
        return Math.min(value.forFluid(fluidType), volume);
    }

    public static short getAllVolume(Level level, BlockPos pos) {
        return getAllVolume(level, pos.getX(), pos.getY(), pos.getZ());
    }

    public static short getAllVolume(Level level, int x, int y, int z) {
        if (level.isOutsideBuildHeight(y)) return 0;
        var chunk = level.getChunk(x >> 4, z >> 4);
        var fluidChunk = FluidSectionManager.getAttachmentFor(chunk);
        return fluidChunk.getAllVolume(x, y, z);
    }

    public static short getVolume(Level level, BlockPos pos, FluidType type) {
        return getVolume(level, pos.getX(), pos.getY(), pos.getZ(), type);
    }

    public static void setVolume(Level level, BlockPos pos, MultiFluidValue fluids) {
        setVolume(level, pos.getX(), pos.getY(), pos.getZ(), fluids);
    }

    public static void setVolume(Level level, int x, int y, int z, MultiFluidValue fluids) {
        if (level.isOutsideBuildHeight(y)) return;
        var chunk = level.getChunk(x >> 4, z >> 4);
        var fluidChunk = FluidSectionManager.getAttachmentFor(chunk);
        fluidChunk.setVolume(x & 15, y, z & 15, fluids);

        if (level instanceof ServerLevel sl) {
            if (!fluids.isEmpty()) {
                FluidTicker.tickFluid(sl, x, y, z);
            }

            for (var direction : DirectionUtils.HORIZONTAL_TOP) {
                FluidTicker.tickIfFluid(sl, x + direction.getStepX(), y + direction.getStepY(), z + direction.getStepZ());
            }
        }
    }

    public static short getVolume(Level level, int x, int y, int z, FluidType type) {
        return getVolume(
                level.getChunk(x >> 4, z >> 4),
                x, y, z,
                type
        );
    }

    public static short getVolume(LevelChunk chunk, int x, int y, int z, FluidType type) {
        if (chunk.isOutsideBuildHeight(y)) return 0;
        return FluidSectionManager.getAttachmentFor(chunk).getVolume(x, y, z, type);
    }

    public static boolean isFilledUp(Level level, BlockPos pos) {
        return getAllVolume(level, pos) >= VOLUME_OF_BLOCK;
    }

    public static boolean hasFluid(Level level, BlockPos pos) {
        return getAllVolume(level, pos.getX(), pos.getY(), pos.getZ()) > 0;
    }

    public static boolean hasFluid(Level level, int x, int y, int z) {
        return getAllVolume(level, x, y, z) > 0;
    }

    public static boolean isSolid(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return true;
        BlockState state = level.getBlockState(pos);
        return BlockFluidProperties.isSolid(level, state, pos.getX(), pos.getY(), pos.getZ());
    }

    public static MultiFluidValue getFluids(@NotNull Level level, @NotNull BlockPos pos) {
        return getFluids(
                level.getChunk(pos.getX() >> 4, pos.getZ() >> 4),
                pos.getX(),
                pos.getY(),
                pos.getZ()
        );
    }

    public static MultiFluidValue getFluids(@NotNull LevelChunk chunk, int x, int y, int z) {
        return FluidSectionManager.getAttachmentFor(chunk).getFluids(x, y, z);
    }
}

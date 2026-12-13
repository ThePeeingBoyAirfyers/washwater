package com.thepeeingboyairfryers.washwater.base.common;

import com.thepeeingboyairfryers.washwater.Config;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;

public class WaterInfo {
    public static final FluidType WATER_TYPE = NeoForgeMod.WATER_TYPE.value();
    public static final short VOLUME_PER_BLOCK = (short) Config.VOLUME_PER_BLOCK.getAsInt();
    public static final short PRECISION_BUCKET_CAPACITY = (short) Config.PRECISION_BUCKET_CAPACITY.getAsInt();
    public static final short VOLUME_PER_LEVEL = (short) ((VOLUME_PER_BLOCK / 8) + 1);
    public static final short CUT_OFF_VALUE = (short) (VOLUME_PER_LEVEL * 7);
    public static final short SURFACE_TENSION_LIMIT = 20;
    public static final int FLOW_DIVIDER = 8;
    public static final int PRECISION_BUCKET_RADIUS = 2;

    //TODO move this somewhere
    public static boolean isSolid(BlockGetter getter, BlockState state, int x, int y, int z) {
        if (!Config.EXPERIMENTAL_PARTIAL_BLOCKS.getAsBoolean())
            return !state.isAir() && state.getFluidState().isEmpty();

        return !state.isAir() && state.getFluidState().isEmpty() && !state.hasProperty(BlockStateProperties.WATERLOGGED);
    }

    private WaterInfo() {
        throw new IllegalStateException();
    }
}

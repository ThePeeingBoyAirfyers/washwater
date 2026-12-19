package com.ewoudje.washwater.base.client.fluid_rendering.impl.basic;

import com.ewoudje.washwater.base.client.fluid_rendering.impl.FluidRenderingState;
import com.ewoudje.washwater.base.common.WaterInfo;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.ducks.ILevelSliceFluids;
import net.caffeinemc.mods.sodium.client.model.quad.ModelQuad;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FluidFaceHandler {
    private static final float UPPER_CHECK = 0.98f;
    // For water that has water above it, when higher then 820 volume it will not be rendered as having lack of water
    private static final float UNDER_WATER_UPPER_CHECK = 0.82f;

    private final BlockPos.MutableBlockPos scratchPos = new BlockPos.MutableBlockPos();
    private final float[] heights = new float[6];
    private final BlockOcclusionCache occlusionCache = new BlockOcclusionCache();
    private final FluidRenderingState state;

    private float northWestHeight;
    private float northEastHeight;
    private float southWestHeight;
    private float southEastHeight;
    private float selfHeight;

    public FluidFaceHandler(FluidRenderingState renderingState) {
        this.state = renderingState;
    }

    public boolean configureFace(Direction dir) {
        if (this.isFullBlockFluidOccluded(dir))
            return false;
        float yOffset = 0.00000001F;
        float c1, c2;
        float x1, x2;
        float z1, z2;
        switch (dir) {
            case NORTH:
                c1 = northWestHeight;
                c2 = northEastHeight;
                x1 = 0.0F;
                x2 = 1.0F;
                z1 = 0.001F;
                z2 = z1;
                break;

            case SOUTH:
                c1 = southEastHeight;
                c2 = southWestHeight;
                x1 = 1.0F;
                x2 = 0.0F;
                z1 = 0.999F;
                z2 = z1;
                break;
            case WEST:
                c1 = southWestHeight;
                c2 = northWestHeight;
                x1 = 0.001F;
                x2 = x1;
                z1 = 1.0F;
                z2 = 0.0F;
                break;
            case EAST:
                c1 = northEastHeight;
                c2 = southEastHeight;
                x1 = 0.999F;
                x2 = x1;
                z1 = 0.0F;
                z2 = 1.0F;
                break;

            case DOWN:
                setVertex(state.getQuad(), 0, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f);
                setVertex(state.getQuad(), 1, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f);
                setVertex(state.getQuad(), 2, 1.0f, 0.0f, 1.0f, 1.0f, 1.0f);
                setVertex(state.getQuad(), 3, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
                return true;

            case UP:
                setVertex(state.getQuad(), 0, 0.0f, southWestHeight, 1.0f, 0.0f, 0.0f);
                setVertex(state.getQuad(), 1, 1.0f, southEastHeight, 1.0f, 1.0f, 0.0f);
                setVertex(state.getQuad(), 2, 1.0f, northEastHeight, 0.0f, 1.0f, 1.0f);
                setVertex(state.getQuad(), 3, 0.0f, northWestHeight, 0.0f, 0.0f, 1.0f);
                return true;
            default:
                throw new IllegalArgumentException();
        }

        //Horizontal Directions
        setVertex(state.getQuad(), 0, x2, c2, z2, 1f, 1f);
        setVertex(state.getQuad(), 1, x2, yOffset, z2, 1f, 1f);
        setVertex(state.getQuad(), 2, x1, yOffset, z1, 1f, 1f);
        setVertex(state.getQuad(), 3, x1, c1, z1, 1f, 1f);

        return true;
    }

    public void fetchHeights() {
        ILevelSliceFluids fluids = state.getFluids();
        for (Direction dir : Direction.values()) {
            MultiFluidValue fluid = fluids.ww€getFluidFor(state.getX() + dir.getStepX(), state.getY() + dir.getStepY(), state.getZ() + dir.getStepZ());
            heights[dir.ordinal()] = (fluid.getTotalVolume() / (float) WaterInfo.VOLUME_PER_BLOCK) - 0.001f;
        }

        MultiFluidValue fluid = fluids.ww€getFluidFor(state.getX(), state.getY(), state.getZ());
        selfHeight = fluid.getTotalVolume() / (float) WaterInfo.VOLUME_PER_BLOCK;

        setCornerHeights(
                calculateCornerHeight(fluids, Direction.NORTH, Direction.WEST),
                calculateCornerHeight(fluids, Direction.NORTH, Direction.EAST),
                calculateCornerHeight(fluids, Direction.SOUTH, Direction.WEST),
                calculateCornerHeight(fluids, Direction.SOUTH, Direction.EAST)
        );
    }

    public void setCornerHeights(float iNorthWestHeight, float iNorthEastHeight, float iSouthWestHeight, float iSouthEastHeight) {
        this.northWestHeight = iNorthWestHeight;
        this.northEastHeight = iNorthEastHeight;
        this.southWestHeight = iSouthWestHeight;
        this.southEastHeight = iSouthEastHeight;
    }

    private void setVertex(ModelQuad quad, int i, float x, float y, float z, float u, float v) {
        quad.setX(i, x);
        quad.setY(i, y);
        quad.setZ(i, z);
        quad.setTexU(i, u);
        quad.setTexV(i, v);
    }

    private boolean isFullBlockFluidOccluded(Direction dir) {
        if (!shouldDrawFullBlockFluidSide(state.getBlockState(), state.getLevel(), state.getBlockPos(), dir, state.getFluidState(), Shapes.block()))
            return true;
        if (dir == Direction.DOWN)
            return heights[dir.ordinal()] >= UPPER_CHECK;
        if (dir == Direction.UP)
            return selfHeight >= UNDER_WATER_UPPER_CHECK && heights[dir.ordinal()] > 0;
        return heights[dir.ordinal()] > 0;
    }

    private boolean shouldDrawFullBlockFluidSide(BlockState selfBlockState, BlockGetter view, BlockPos selfPos, Direction facing, FluidState fluid, VoxelShape fluidShape) {
        if (selfBlockState.canOcclude())
            occlusionCache.shouldDrawFullBlockFluidSide(selfBlockState, view, selfPos, facing, fluid, fluidShape);

        scratchPos.set(selfPos.getX() + facing.getStepX(), selfPos.getY() + facing.getStepY(), selfPos.getZ() + facing.getStepZ());
        BlockState otherState = view.getBlockState(scratchPos);
        //TODO doesnt call neoforges IBlockExtension#shouldHideAdjacentFluidFace
        if (facing == Direction.UP) {
            return true;
        } else if (!otherState.canOcclude()) {
            return true;
        } else {
            VoxelShape otherShape = otherState.getFaceOcclusionShape(view, scratchPos, facing.getOpposite());
            if (otherShape.isEmpty()) {
                return true;
            } else {
                return otherShape != Shapes.block();
            }
        }
    }

    private float calculateCornerHeight(ILevelSliceFluids fluids, Direction dirA, Direction dirB) {
        int divisor = 1;
        float heightA = heights[dirA.ordinal()];
        float heightB = heights[dirB.ordinal()];
        MultiFluidValue fluidDiag = fluids.ww€getFluidFor(state.getX() + dirA.getStepX() + dirB.getStepX(), state.getY(), state.getZ() + dirA.getStepZ() + dirB.getStepZ());
        MultiFluidValue fluidAAbove = fluids.ww€getFluidFor(state.getX() + dirA.getStepX(), state.getY() + 1, state.getZ() + dirA.getStepZ());
        MultiFluidValue fluidBAbove = fluids.ww€getFluidFor(state.getX() + dirB.getStepX(), state.getY() + 1, state.getZ() + dirB.getStepZ());
        MultiFluidValue fluidDiagAbove = fluids.ww€getFluidFor(state.getX() + dirA.getStepX() + dirB.getStepX(), state.getY() + 1, state.getZ() + dirA.getStepZ() + dirB.getStepZ());
        float heightDiag = fluidDiag.getTotalVolume() / (float) WaterInfo.VOLUME_PER_BLOCK;

        if ((!fluidAAbove.isEmpty() && heightA >= UPPER_CHECK)
                || (!fluidBAbove.isEmpty() && heightB >= UPPER_CHECK)
                || (!fluidDiagAbove.isEmpty() && heightDiag >= UPPER_CHECK))
            return 1.0f;

        if (heightA > 0)
            divisor++;
        if (heightB > 0)
            divisor++;
        if (heightDiag > 0)
            divisor++;

        return ((selfHeight + heightA + heightB + heightDiag) / (float) divisor);
    }

}

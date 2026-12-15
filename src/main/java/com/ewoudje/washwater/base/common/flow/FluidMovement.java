package com.ewoudje.washwater.base.common.flow;

import com.ewoudje.washwater.Config;
import com.ewoudje.washwater.base.common.WaterInfo;
import com.ewoudje.washwater.base.common.fluids.FluidUtil;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.util.PseudoRandom;
import it.unimi.dsi.fastutil.longs.Long2ShortMap;
import it.unimi.dsi.fastutil.longs.Long2ShortOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FluidMovement {

    private FluidMovement() {
        throw new AssertionError();
    }

    public static DisplacementPlan planFluidDisplacements(Level level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return DisplacementPlan.EMPTY;
        var iter = FluidUtil.getFluids(level, pos).iterator();
        if (!iter.hasNext()) return DisplacementPlan.EMPTY;
        var entry = iter.next();
        if (iter.hasNext()) throw new UnsupportedOperationException();

        Long2ShortMap map = new Long2ShortOpenHashMap();
        short remainder = entry.volume();
        remainder = planDisplacementInDirections(level, pos, entry.fluidType(), remainder, map, findViableHorizontalDirections(level, pos));
        if (remainder > 0) remainder = planAddFluid(level, pos.above(), entry.fluidType(), remainder, map);

        return new DisplacementPlan(remainder, entry.fluidType(), map);
    }

    public static DisplacementPlan planAddFluid(Level level, BlockPos pos, MultiFluidValue fluidValue) {
        if (level.isOutsideBuildHeight(pos)) return DisplacementPlan.EMPTY;
        var iter = fluidValue.iterator();
        if (!iter.hasNext()) return DisplacementPlan.EMPTY;
        var entry = iter.next();
        if (iter.hasNext()) throw new UnsupportedOperationException();
        if (FluidUtil.isSolid(level, pos)) return DisplacementPlan.EMPTY;

        Long2ShortMap map = new Long2ShortOpenHashMap();
        short remainder = planAddFluid(level, pos, entry.fluidType(), entry.volume(), map);
        return new DisplacementPlan(remainder, entry.fluidType(), map);
    }

    private static short planAddFluid(Level level, BlockPos pos, FluidType type, short amount, Long2ShortMap plan) {
        int maxDisplacement = Config.MAX_DISPLACEMENT_DISTANCE.getAsInt();
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        short remainder = amount;

        for (int i = 0; i <= maxDisplacement && remainder > 0; i++) {
            mutablePos.set(pos.getX(), pos.getY() + i, pos.getZ());
            if (FluidUtil.isSolid(level, mutablePos)) return remainder;
            MultiFluidValue fluid = FluidUtil.getFluids(level, mutablePos);

            //TODO multifluid
            if (!fluid.isEmpty() && !fluid.iterator().next().fluidType().equals(type))
                continue;

            short amountToBeMoved = (short) Math.min(WaterInfo.VOLUME_PER_BLOCK - fluid.getTotalVolume(), remainder);
            if (amountToBeMoved == 0) continue;

            plan.put(mutablePos.asLong(), amountToBeMoved);
            remainder -= amountToBeMoved;

        }

        return remainder;
    }

    private static short planDisplacementInDirections(Level level, BlockPos pos, FluidType type, short remainder, Long2ShortMap entries, List<Direction> viableDirections) {
        while (remainder > 0 && !viableDirections.isEmpty()) {
            Direction biasDir = PseudoRandom.getRandomElement(viableDirections);
            Iterator<Direction> dirIterator = viableDirections.iterator();
            short theoreticalCut = (short) (remainder / viableDirections.size());
            short theoreticalCutBias = (short) (theoreticalCut + (remainder % viableDirections.size()));

            while (dirIterator.hasNext()) {
                Direction dir = dirIterator.next();
                short cut = dir == biasDir ? theoreticalCutBias : theoreticalCut;
                short cutRemainder = displaceInDirection(level, pos, entries, type, dir, cut);

                if (cutRemainder > 0) {
                    dirIterator.remove();
                }

                remainder = (short) (remainder - (cut - cutRemainder));
            }
        }

        return remainder;
    }

    private static List<Direction> findViableHorizontalDirections(Level level, BlockPos pos) {
        List<Direction> viableDirections = new ArrayList<>(0);
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            if (!FluidUtil.isSolid(level, pos.relative(dir))) {
                viableDirections.add(dir);
            }
        }
        return viableDirections;
    }

    private static short displaceInDirection(Level level, BlockPos pos, Long2ShortMap entries, FluidType type, Direction dir, short amount) {
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        short remainder = amount;
        int maxDisplacement = Config.MAX_DISPLACEMENT_DISTANCE.getAsInt();
        for (int i = 1; i <= maxDisplacement && remainder > 0; i++) {
            remainder = planAddFluid(level, mutablePos.set(pos).move(dir, i), type, remainder, entries);
        }

        return remainder;
    }

    public record DisplacementPlan(short remainder, FluidType type, @Nullable Long2ShortMap placements) {
        public static final DisplacementPlan EMPTY = new DisplacementPlan((short) 0, WaterInfo.WATER_TYPE, null);

        public short apply(Level level) {
            if (placements == null) return 0;
            short result = 0;
            BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
            for (var entry : placements.long2ShortEntrySet()) {
                blockPos.set(entry.getLongKey());
                var before = FluidUtil.getFluids(level, blockPos);
                short newVolume = (short) (before.forFluid(type) + entry.getShortValue());

                if (newVolume > WaterInfo.VOLUME_PER_BLOCK)
                    throw new IllegalStateException("Displacement failed");

                result += entry.getShortValue();
                FluidUtil.setVolume(level, blockPos, before.setFluid(type, newVolume));
            }

            return result;
        }

        public short fluidToBeMoved() {
            if (placements == null) return 0;
            return (short) placements.values().intStream().sum();
        }

        public boolean doesNothing() {
            return placements == null || placements.isEmpty();
        }
    }
}

package com.thepeeingboyairfryers.washwater.base.common.flow;

import com.thepeeingboyairfryers.washwater.Config;
import com.thepeeingboyairfryers.washwater.base.common.fluids.FluidUtil;
import com.thepeeingboyairfryers.washwater.base.common.fluids.MultiFluidValue;
import com.thepeeingboyairfryers.washwater.util.PseudoRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WaterDisplacement {

    private WaterDisplacement() {
        throw new AssertionError();
    }

    public static DisplacementPlan planFluidDisplacements(Level level, BlockPos pos) {
        List<DisplacementEntry> entries = new ArrayList<>();
        FluidType type = null;
        MultiFluidValue.Entry fluid = null;

        for (MultiFluidValue.Entry fluidEntry : FluidUtil.getFluids(level, pos)) {
            if (type != null) throw new IllegalStateException();
            type = fluidEntry.fluidType();
            fluid = fluidEntry;
        }
        int initialVolume = fluid.volume();
        int remainder = initialVolume;

        remainder = planDisplacementInDirections(level, pos, type, remainder, entries, findViableHorizontalDirections(level, pos));
        if (remainder > 0) remainder = tryDisplace(level, pos, type, remainder, entries);

        return new DisplacementPlan(remainder, type, entries);
    }

    public static int planDisplacementInDirections(Level level, BlockPos pos, FluidType type, int remainder, List<DisplacementEntry> entries, List<Direction> viableDirections) {
        while (remainder > 0 && !viableDirections.isEmpty()) {
            Direction biasDir = PseudoRandom.getRandomElement(viableDirections);
            Iterator<Direction> dirIterator = viableDirections.iterator();
            int theoreticalCut = remainder / viableDirections.size();
            int theoreticalCutBias = theoreticalCut + (remainder % viableDirections.size());

            while (dirIterator.hasNext()) {
                Direction dir = dirIterator.next();
                int cut = dir == biasDir ? theoreticalCutBias : theoreticalCut;
                int cutRemainder = displaceInDirection(level, pos, entries, type, dir, cut);

                if (cutRemainder > 0) {
                    dirIterator.remove();
                }

                remainder -= cut - cutRemainder;
            }
        }
        return remainder;
    }

    public static void applyDisplacements(Level level, DisplacementPlan plan) {
        for (DisplacementEntry entry : plan.entries) {
            int applied = FluidUtil.addVolume(level, new BlockPos(entry.x, entry.y, entry.z), plan.type, entry.displacement);
            if (applied < entry.displacement)
                throw new IllegalStateException("Displacement failed");
        }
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

    private static int displaceInDirection(Level level, BlockPos pos, List<DisplacementEntry> entries, FluidType type, Direction dir, int cut) {
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        int cutRemainder = cut;
        int maxDisplacement = Config.MAX_DISPLACEMENT_DISTANCE.getAsInt();
        for (int i = 1; i <= maxDisplacement && cutRemainder > 0; i++) {
            cutRemainder = tryDisplace(level, mutablePos.set(pos).move(dir, i), type, cutRemainder, entries);
        }

        return cutRemainder;
    }

    private static int tryDisplace(Level level, BlockPos pos, FluidType type, int remainder, List<DisplacementEntry> entries) {
        if (FluidUtil.isSolid(level, pos)) return remainder;
        int used = FluidUtil.canAddVolume(level, pos, type, remainder);

        if (used <= 0) return remainder;
        entries.add(new DisplacementEntry(pos.getX(), pos.getY(), pos.getZ(), used));

        return remainder - used;
    }

    public record DisplacementEntry(int x, int y, int z, int displacement) { }
    public record DisplacementPlan(int remainder, FluidType type, List<DisplacementEntry> entries) { }
}

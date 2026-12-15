package com.ewoudje.washwater.gameplay.common.features.bucket;

import com.ewoudje.washwater.base.common.WaterInfo;
import com.ewoudje.washwater.base.common.fluids.FluidUtil;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.LinkedList;
import java.util.Queue;

//TODO code should be rewritten
public class BucketBfs {

    private static final int RADIUS = WaterInfo.PRECISION_BUCKET_RADIUS;

    private BucketBfs() {
    }

    public static short findFluid(Level level, BlockPos pos, FluidType type, short amount) {
        int xX = pos.getX() - RADIUS;
        int zZ = pos.getZ() - RADIUS;

        Queue<Node> queue = new LinkedList<>();
        queue.add(new Node(RADIUS, RADIUS, 0));

        short lookingFor = amount;
        while (!queue.isEmpty()) {
            Node popped = queue.poll();
            BlockPos nodePos = getAbsolutePos(xX, zZ, pos, popped, 0, 0);
            if (popped.distance > RADIUS) continue;
            MultiFluidValue fluid = FluidUtil.getFluids(level, nodePos);

            short amountOfFluid = fluid.forFluid(type);
            if (amountOfFluid == 0) continue;
            short toTake = (short) Math.min(amountOfFluid, lookingFor);

            FluidUtil.setVolume(level, nodePos, fluid.setFluid(type, (short) (amountOfFluid - toTake)));
            lookingFor -= toTake;

            if (lookingFor == 0) return amount;
            addNeighbours(popped, queue);
        }

        return (short) (amount - lookingFor);
    }

    private static void addNeighbours(Node popped, Queue<Node> queue) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            int xDist = Math.abs(popped.x + dir.getStepX() - RADIUS);
            int zDist = Math.abs(popped.z + dir.getStepZ() - RADIUS);
            if (xDist <= RADIUS && zDist <= RADIUS) {
                queue.add(new Node(popped.x + dir.getStepX(), popped.z + dir.getStepZ(), popped.distance + 1));
            }
        }
    }

    private static BlockPos getAbsolutePos(int xX, int zZ, BlockPos pos, Node popped, int offsetX, int offsetZ) {
        return new BlockPos(xX + popped.x + offsetX, pos.getY(), zZ + popped.z + offsetZ);
    }

    public static class Node {
        private int x;
        private int z;
        private int distance;

        public Node(int iX, int iZ, int iDistance) {
            this.x = iX;
            this.z = iZ;
            this.distance = iDistance;
        }
    }
}

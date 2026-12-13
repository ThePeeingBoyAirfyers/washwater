package com.ewoudje.washwater.base.common.scheduling;

import com.ewoudje.washwater.base.common.flow.FluidRegion;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;

public interface FluidTickingContext {

    void tickFluid(FluidRegion region, int x, int y, int z, MultiFluidValue value, int random);

    TickTracker makeTickTracker(TickTracker prevTickTracker, int sX, int sY, int sZ, LocalPosSet nextTickInSection);

    void queueTask(FluidTickingTask task);

    FluidTickStrategy getStrategy();
}

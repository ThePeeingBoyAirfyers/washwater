package com.ewoudje.washwater.base.common.scheduling.impl;

import com.ewoudje.washwater.base.common.WaterInfo;
import com.ewoudje.washwater.base.common.flow.FluidRegion;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.base.common.scheduling.FluidTickSection;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.Pair;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixes waterfall clumping, seperated out cus its a wierd fix, we should look into making this more sane?
 */
public class WaterfallFix {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final FluidTickSection section;
    private final List<FluidAddOperation> operations = new ArrayList<>();

    public WaterfallFix(FluidTickSection iSection) {
        this.section = iSection;
    }

    public void addLate(FluidRegion origin, int x, int y, int z, MultiFluidValue fluid) {
        if (fluid.isEmpty()) return;
        operations.add(new FluidAddOperation(x, y, z, fluid));
        ((FluidTickSection) origin).toBeTicked(x, y, z);
    }

    public void apply() {
        for (var opr : operations) {
            MultiFluidValue fluids = section.getFluids(opr.x, opr.y, opr.z);
            MultiFluidValue toBeAdded = opr.fluid;
            if (fluids.getTotalVolume() + toBeAdded.getTotalVolume() > WaterInfo.VOLUME_PER_BLOCK) {
                Pair<MultiFluidValue, MultiFluidValue> pair = toBeAdded.split((short) (WaterInfo.VOLUME_PER_BLOCK - fluids.getTotalVolume()));
                toBeAdded = pair.left();

                MultiFluidValue fluidsAbove = section.getFluids(opr.x, opr.y + 1, opr.z);
                section.setVolume(opr.x, opr.y + 1, opr.z, fluidsAbove.add(pair.right()));
            }

            if (!toBeAdded.isEmpty())
                section.setVolume(opr.x, opr.y, opr.z, fluids.add(toBeAdded));
        }
    }

    private record FluidAddOperation(int x, int y, int z, MultiFluidValue fluid) { }
}

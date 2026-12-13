package com.thepeeingboyairfryers.washwater.base.common.scheduling.impl;

import com.mojang.logging.LogUtils;
import com.thepeeingboyairfryers.washwater.base.common.WaterInfo;
import com.thepeeingboyairfryers.washwater.base.common.flow.FluidRegion;
import com.thepeeingboyairfryers.washwater.base.common.fluids.MultiFluidValue;
import com.thepeeingboyairfryers.washwater.base.common.scheduling.FluidTickSection;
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
        operations.add(new FluidAddOperation(x, y, z, fluid));
        ((FluidTickSection) origin).toBeTicked(x, y, z);
    }

    public void apply() {
        for (var opr : operations) {
            MultiFluidValue fluids = section.getFluids(opr.x, opr.y, opr.z);
            if (fluids.getTotalVolume() + opr.fluid().getTotalVolume() > WaterInfo.VOLUME_PER_BLOCK) {
                LOGGER.error("Fluid Add operation applied too many fluid to a single block?");
                continue; //TODO this happens i think when some sections are loaded and some are unloaded?
                // But i tought mc only loads sections in columns which sound wierd?
            }

            section.setVolume(opr.x, opr.y, opr.z, fluids.add(opr.fluid));
        }
    }

    private record FluidAddOperation(int x, int y, int z, MultiFluidValue fluid) { }
}

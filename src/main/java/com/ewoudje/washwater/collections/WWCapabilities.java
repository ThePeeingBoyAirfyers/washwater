package com.ewoudje.washwater.collections;

import com.ewoudje.washwater.helpers.WWItemFluidCapability;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class WWCapabilities {
    private WWCapabilities() {
        throw new IllegalStateException("Utility class");
    }

    public static void register(IEventBus bus) {
        bus.addListener((RegisterCapabilitiesEvent e) -> {
            e.registerItem(
                    Capabilities.FluidHandler.ITEM,
                    (item, ctx) -> new WWItemFluidCapability(item),
                    WWItems.PRECISION_BUCKET,
                    WWItems.FLUID_PIPETTE
            );
        });
    }
}

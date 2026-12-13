package com.ewoudje.washwater.base.common.scheduling;

import com.ewoudje.washwater.WashWater;
import com.ewoudje.washwater.base.common.scheduling.impl.FixedWorkForeman;
import com.ewoudje.washwater.util.registry.LevelConfigurationInterface;
import com.ewoudje.washwater.util.registry.LevelConfigurationRegistry;
import com.ewoudje.washwater.util.registry.LevelConfigurationSide;
import net.minecraft.server.level.ServerLevel;

public interface FluidTickForeman extends LevelConfigurationInterface<FluidTickForeman> {
    LevelConfigurationRegistry<FluidTickForeman> REGISTRY = LevelConfigurationRegistry.create(
            WashWater.resource("foreman"),
            LevelConfigurationSide.SERVER,
            () -> new FixedWorkForeman(4)
    );

    int calculateWork(ServerLevel level, int currentProgress, FluidTickStrategy strategy);
}

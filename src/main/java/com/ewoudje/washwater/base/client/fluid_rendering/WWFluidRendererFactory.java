package com.ewoudje.washwater.base.client.fluid_rendering;

import com.ewoudje.washwater.WashWater;
import com.ewoudje.washwater.base.client.fluid_rendering.impl.FluidRenderingState;
import com.ewoudje.washwater.base.client.fluid_rendering.impl.basic.BasicFluidRendererFactory;
import com.ewoudje.washwater.util.registry.LevelConfigurationInterface;
import com.ewoudje.washwater.util.registry.LevelConfigurationRegistry;
import com.ewoudje.washwater.util.registry.LevelConfigurationSide;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface WWFluidRendererFactory extends LevelConfigurationInterface<WWFluidRendererFactory> {
    LevelConfigurationRegistry<WWFluidRendererFactory> REGISTRY =
            LevelConfigurationRegistry.create(WashWater.resource("fluid_renderer"), LevelConfigurationSide.CLIENT, BasicFluidRendererFactory::new);

    @NotNull WWFluidRenderer create(
            @Nullable WWFluidRenderer currentRenderer,
            @NotNull FluidRenderingState state
    );
}

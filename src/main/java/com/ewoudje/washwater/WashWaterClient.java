package com.ewoudje.washwater;

import com.ewoudje.washwater.gameplay.client.LilyPadBakedModel;
import com.ewoudje.washwater.base.client.fluid_rendering.WWFluidRendererFactory;
import com.ewoudje.washwater.collections.WWDataComponentTypes;
import com.ewoudje.washwater.debug.DebugFluidRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.NewRegistryEvent;

import static com.ewoudje.washwater.collections.WWItems.PRECISION_BUCKET;

@Mod(value = WashWater.MOD_ID, dist = Dist.CLIENT)
public class WashWaterClient {
    public WashWaterClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener((FMLClientSetupEvent e) -> registerItemProperties());
        modEventBus.addListener(LilyPadBakedModel::modifyBakedModelsEvent);
        DebugFluidRenderer.register(container.getEventBus());

        modEventBus.addListener((NewRegistryEvent e) -> {
            e.register(WWFluidRendererFactory.REGISTRY.registry());
        });
    }

    private void registerItemProperties() {
        ItemProperties.register(PRECISION_BUCKET.get(), ResourceLocation.parse("bucket_level"), (itemStack, clientWorld, livingEntity, seed) -> {
            if (!itemStack.has(WWDataComponentTypes.FLUID_VALUE)) return 0f;

            //noinspection DataFlowIssue
            return (itemStack.get(WWDataComponentTypes.FLUID_VALUE).getTotalVolume() / (float) Config.PRECISION_BUCKET_CAPACITY.getAsInt());
        });
    }
}

package com.ewoudje.washwater.base.common.fluids;

import com.ewoudje.washwater.WashWater;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

import java.util.HashSet;
import java.util.Set;

public class BlockFluidProperties {
    public static final TagKey<Block> SUBMERSIBLES =
            TagKey.create(Registries.BLOCK, WashWater.resource("submersibles"));

    public static final TagKey<Block> SWAMPABLES =
            TagKey.create(Registries.BLOCK, WashWater.resource("swampables"));

    private static final Set<Block> NON_SOLIDS = new HashSet<>();
    private static final Set<Block> SWAMPABLE = new HashSet<>();

    private BlockFluidProperties() {
        throw new AssertionError();
    }

    public static void onTagsUpdated(TagsUpdatedEvent event) {
        if (!event.shouldUpdateStaticData()) return;
        var registry = event.getRegistryAccess().registry(Registries.BLOCK).orElseThrow();
        var submersibles = registry.getOrCreateTag(SUBMERSIBLES);
        var swampables = registry.getOrCreateTag(SWAMPABLES);

        NON_SOLIDS.clear();
        SWAMPABLE.clear();

        submersibles.stream().map(Holder::value).forEach(NON_SOLIDS::add);
        swampables.stream().map(Holder::value).forEach(s -> {
            NON_SOLIDS.add(s);
            SWAMPABLE.add(s);
        });
    }

    public static boolean isSolid(BlockGetter getter, BlockState state, int x, int y, int z) {
        return !state.isAir() && state.getFluidState().isEmpty() && !NON_SOLIDS.contains(state.getBlock());
    }

}

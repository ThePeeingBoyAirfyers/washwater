package com.thepeeingboyairfryers.washwater.base.common.fluids;

import com.thepeeingboyairfryers.washwater.Config;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.event.config.ModConfigEvent;

import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class BlockFluidProperties {
    private static Set<Block> nonSolids;

    private BlockFluidProperties() {
        throw new AssertionError();
    }

    public static void onConfigLoading(ModConfigEvent.Loading loading) {
        build();
    }

    public static void onConfigReloading(ModConfigEvent.Reloading reloading) {
        //TODO build();
    }

    private static void build() {
        nonSolids = Config.FILLABLE_BLOCKS.get().stream()
                .map(Pattern::compile)
                .map(Pattern::asPredicate)
                .flatMap(p -> BuiltInRegistries.BLOCK.keySet().stream()
                        .filter(r -> p.test(r.toString())))
                .map(BuiltInRegistries.BLOCK::get)
                .collect(Collectors.toUnmodifiableSet());
    }

    public static boolean isSolid(BlockGetter getter, BlockState state, int x, int y, int z) {
        return !state.isAir() && state.getFluidState().isEmpty() && !nonSolids.contains(state.getBlock());
    }

}

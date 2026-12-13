package com.thepeeingboyairfryers.washwater.mixin.base.common.fake_blockstates;

import com.thepeeingboyairfryers.washwater.base.common.fluids.MultiFluidValue;
import com.thepeeingboyairfryers.washwater.ducks.IUpdateServerVerifiedFluid;
import com.thepeeingboyairfryers.washwater.util.WWBlockState;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(BlockStatePredictionHandler.class)
public class MixinBlockStatePredictionHandler implements IUpdateServerVerifiedFluid {
    @Shadow
    @Final
    private Long2ObjectOpenHashMap<BlockStatePredictionHandler.ServerVerifiedState> serverVerifiedStates;

    @Unique
    @Override
    public void ww€setServerVerifiedFluid(int x, int y, int z, MultiFluidValue value) {
        BlockStatePredictionHandler.ServerVerifiedState state = serverVerifiedStates.get(BlockPos.asLong(x, y, z));
        if (state == null) return;
        state.blockState = WWBlockState.setFluid(state.blockState, value);
    }
}

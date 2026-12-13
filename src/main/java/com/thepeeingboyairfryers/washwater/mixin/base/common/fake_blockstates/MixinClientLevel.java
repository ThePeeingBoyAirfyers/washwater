package com.thepeeingboyairfryers.washwater.mixin.base.common.fake_blockstates;

import com.thepeeingboyairfryers.washwater.base.common.fluids.MultiFluidValue;
import com.thepeeingboyairfryers.washwater.ducks.IUpdateServerVerifiedFluid;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ClientLevel.class)
public class MixinClientLevel implements IUpdateServerVerifiedFluid {

    @Shadow
    @Final
    private BlockStatePredictionHandler blockStatePredictionHandler;

    @Unique
    @Override
    public void ww€setServerVerifiedFluid(int x, int y, int z, MultiFluidValue value) {
        ((IUpdateServerVerifiedFluid) blockStatePredictionHandler).ww€setServerVerifiedFluid(x, y, z, value);
    }
}

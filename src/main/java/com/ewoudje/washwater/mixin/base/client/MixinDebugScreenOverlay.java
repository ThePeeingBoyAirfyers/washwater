package com.ewoudje.washwater.mixin.base.client;

import com.ewoudje.washwater.ducks.IFluidState;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(DebugScreenOverlay.class)
public class MixinDebugScreenOverlay {

    @Inject(
            method = "getSystemInformation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;getValues()Ljava/util/Map;")
    )
    private void addVolume(CallbackInfoReturnable<List<String>> cir, @Local List<String> result, @Local FluidState state) {
        result.add("Fluids: " + ((IFluidState) state).ww€getFluid());
    }
}

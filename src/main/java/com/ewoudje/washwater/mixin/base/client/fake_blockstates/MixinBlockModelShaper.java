package com.ewoudje.washwater.mixin.base.client.fake_blockstates;

import com.ewoudje.washwater.ducks.IFakeRegistryObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.block.BlockModelShaper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Map;

@Mixin(BlockModelShaper.class)
public class MixinBlockModelShaper {


    @WrapOperation(
            method = "getBlockModel",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object ww€getBlockModel(Map instance, Object o, Operation<Object> original) {
        if (o instanceof IFakeRegistryObject<?> f) o = f.ww€getOG();
        return original.call(instance, o);
    }
}

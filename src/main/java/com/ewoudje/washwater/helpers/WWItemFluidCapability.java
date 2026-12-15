package com.ewoudje.washwater.helpers;

import com.ewoudje.washwater.Config;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.collections.WWDataComponentTypes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.NotNull;

public class WWItemFluidCapability extends AbstractFluidCapability implements IFluidHandlerItem {

    private final ItemStack itemStack;

    public WWItemFluidCapability(ItemStack iItemStack) {
        this.itemStack = iItemStack;
    }

    @Override
    protected @NotNull MultiFluidValue getFluid() {
        MultiFluidValue value = itemStack.get(WWDataComponentTypes.FLUID_VALUE);
        return value == null ? MultiFluidValue.EMPTY : value;
    }

    @Override
    protected void updateFluid(@NotNull MultiFluidValue fluidValue) {
        itemStack.set(WWDataComponentTypes.FLUID_VALUE, fluidValue);
    }

    @Override
    protected short getCapacity() {
        return (short) Config.PRECISION_BUCKET_CAPACITY.getAsInt();
    }

    @Override
    public @NotNull ItemStack getContainer() {
        return itemStack;
    }
}

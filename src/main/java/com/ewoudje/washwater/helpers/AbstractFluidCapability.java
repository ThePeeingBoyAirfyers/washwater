package com.ewoudje.washwater.helpers;


import com.ewoudje.washwater.base.common.fluids.FluidManager;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

public abstract class AbstractFluidCapability implements IFluidHandler {

    protected abstract @NotNull MultiFluidValue getFluid();
    protected abstract void updateFluid(@NotNull MultiFluidValue fluidValue);
    protected abstract short getCapacity();

    @Override
    public int getTanks() {
        return getFluid().size();
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        var iter = getFluid().iterator();
        MultiFluidValue.Entry entry = null;
        for (int i = 0; i <= tank; i++) {
            entry = iter.next();
        }

        return entry.asFluidStack();
    }

    @Override
    public int getTankCapacity(int tank) {
        int left = getCapacity() - getFluid().getTotalVolume();
        assert left >= 0;

        return left;
    }

    @Override
    public boolean isFluidValid(int tank, @NotNull FluidStack stack) {
        return true;
    }

    @Override
    public int fill(@NotNull FluidStack resource, @NotNull FluidAction action) {
        MultiFluidValue value = getFluid();
        int toMove = Math.min(getCapacity() - value.getTotalVolume(), resource.getAmount());

        if (action.execute()) {
            short newVolume = (short) (value.forFluid(resource.getFluidType()) + toMove);
            updateFluid(value.setFluid(resource.getFluidType(), newVolume));
        }

        return toMove;
    }

    @Override
    public @NotNull FluidStack drain(@NotNull FluidStack resource, @NotNull FluidAction action) {
        MultiFluidValue value = getFluid();
        if (value.isEmpty()) return FluidStack.EMPTY;

        short amountOfFluid = value.forFluid(resource.getFluidType());
        int toMove = Math.min(amountOfFluid, resource.getAmount());
        if (toMove == 0) return FluidStack.EMPTY;

        if (action.execute()) {
            updateFluid(value.setFluid(resource.getFluidType(), (short) (amountOfFluid - toMove)));
        }

        return new FluidStack(resource.getFluid(), toMove);
    }

    @Override
    public @NotNull FluidStack drain(int maxDrain, @NotNull FluidAction action) {
        MultiFluidValue value = getFluid();
        if (value.isEmpty()) return FluidStack.EMPTY;

        var entry = value.iterator().next();
        int toMove = Math.min(entry.volume(), maxDrain);
        if (toMove == 0) return FluidStack.EMPTY;

        if (action.execute()) {
            updateFluid(value.setFluid(entry.fluidType(), (short) (entry.volume() - toMove)));
        }

        return new FluidStack(FluidManager.getFluidForType(entry.fluidType()), toMove);
    }
}


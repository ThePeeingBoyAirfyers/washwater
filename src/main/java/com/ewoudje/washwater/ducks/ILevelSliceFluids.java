package com.ewoudje.washwater.ducks;

import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import org.jetbrains.annotations.NotNull;

public interface ILevelSliceFluids {
    @NotNull MultiFluidValue ww€getFluidFor(int x, int y, int z);
}

package com.ewoudje.washwater.base.common.fluids;

import com.ewoudje.washwater.base.common.WaterInfo;
import it.unimi.dsi.fastutil.Pair;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;

public class SingleFluidValue implements MultiFluidValue {
    private final Entry entry;

    SingleFluidValue(@NotNull FluidType fluidTyp, short vol) {
        assert vol > 0;
        this.entry = new Entry(vol, fluidTyp);
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public short forFluid(@NotNull FluidType type) {
        if (entry.fluidType().equals(type)) {
            return entry.volume();
        } else return 0;
    }

    @Override
    public @NotNull Iterator<Entry> iterator() {
        return Collections.singleton(entry).iterator();
    }

    public FluidType getFluidType() {
        return entry.fluidType();
    }

    @Override
    public short getTotalVolume() {
        return entry.volume();
    }

    @Override
    public @NotNull MultiFluidValue setFluid(@NotNull FluidType type, short value) {
        if (entry.fluidType().equals(type)) {
            if (value == 0) return MultiFluidValue.EMPTY;
            return new SingleFluidValue(type, value);
        }

        //TODO multifluids
        throw new UnsupportedOperationException();
    }

    public short getVolume() {
        return entry.volume();
    }

    @Override
    public @NotNull MultiFluidValue add(@NotNull MultiFluidValue fluid) {
        if (fluid.isEmpty()) return this;
        if (getVolume() + fluid.getTotalVolume() > WaterInfo.VOLUME_PER_BLOCK)
            throw new IllegalArgumentException("Trying to add too much fluid");

        if (fluid instanceof SingleFluidValue s) {
            if (s.getFluidType().equals(getFluidType())) {
                int newVolume = s.getVolume() + getVolume();
                return new SingleFluidValue(getFluidType(), (short) newVolume);
            }
        }

        //TODO multifluids
        throw new UnsupportedOperationException();
    }

    @Override
    public @NotNull Pair<MultiFluidValue, MultiFluidValue> split(short amount) {
        int amountToTake = amount;
        int leftOver = getVolume() - amount;
        MultiFluidValue right;
        if (leftOver < 0) {
            amountToTake = getVolume();
            right = MultiFluidValue.EMPTY;
        } else {
            right = MultiFluidValue.single(getFluidType(), (short) leftOver);
        }

        return Pair.of(
                MultiFluidValue.single(getFluidType(), (short) amountToTake),
                right
        );
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SingleFluidValue entries = (SingleFluidValue) o;
        return Objects.equals(entry, entries.entry);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(entry);
    }

    @Override
    public String toString() {
        return entry.fluidType() + ", " + getVolume();
    }
}

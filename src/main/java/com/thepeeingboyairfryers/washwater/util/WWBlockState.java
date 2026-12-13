package com.thepeeingboyairfryers.washwater.util;

import com.mojang.serialization.MapCodec;
import com.thepeeingboyairfryers.washwater.base.common.fluids.FluidManager;
import com.thepeeingboyairfryers.washwater.base.common.fluids.MultiFluidValue;
import com.thepeeingboyairfryers.washwater.ducks.IFakeRegistryObject;
import com.thepeeingboyairfryers.washwater.mixin.accessors.BlockStateBase;
import com.thepeeingboyairfryers.washwater.mixin.accessors.StateHolderAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;

/**
 * This is in general a bad idea, I'm gonna keep it around for now but blockstates are meant to be 'constants' and memory location comparable.
 */
public class WWBlockState extends BlockState implements IFakeRegistryObject<BlockState> {
    private final MultiFluidValue fluid;
    private final BlockState og;

    public WWBlockState(MultiFluidValue iFluid, BlockState iOg) {
        super(iOg.getBlock(), ((StateHolderAccessor) iOg).getValues(), (MapCodec<BlockState>) ((StateHolderAccessor) iOg).getPropertiesCodec());
        if (iFluid.isEmpty()) throw new IllegalArgumentException();

        this.og = iOg;
        this.fluid = iFluid;

        this.cache = ((BlockStateBase) iOg).getCache();
        ((BlockStateBase) this).setRandomlyTicking(iOg.isRandomlyTicking());
    }

    public MultiFluidValue getFluid() {
        return fluid;
    }

    @Override
    public @NotNull FluidState getFluidState() {
        return FluidManager.getFluidState(fluid);
    }

    @Override
    public <T extends Comparable<T>, V extends T> BlockState setValue(Property<T> property, V value) {
        return new WWBlockState(fluid, og.setValue(property, value));
    }

    @Override
    public BlockState ww€getOG() {
        return og;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof BlockState bs)
            return equals(this, bs);

        return false;
    }

    @Override
    public int hashCode() {
        return ww€getOG().hashCode();
    }

    public static boolean equals(BlockState blockState1, BlockState blockState2) {
        BlockState bs1 = blockState1 instanceof IFakeRegistryObject<?> fake ? (BlockState) fake.ww€getOG() : blockState1;
        BlockState bs2 = blockState2 instanceof IFakeRegistryObject<?> fake ? (BlockState) fake.ww€getOG() : blockState2;
        return bs1 == bs2;
    }

    public static BlockState setFluid(BlockState base, MultiFluidValue fluid) {
        BlockState og = base instanceof IFakeRegistryObject<?> fake ? (BlockState) fake.ww€getOG() : base;
        if (fluid.isEmpty()) return og;
        return new WWBlockState(fluid, og);
    }
}

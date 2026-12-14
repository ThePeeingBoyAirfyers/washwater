package com.ewoudje.washwater.base.common.storage.impl.sections;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.base.common.packets.DumbFluidUpdatePacket;
import com.ewoudje.washwater.base.common.packets.UpdateRequestInfo;
import com.ewoudje.washwater.base.common.storage.FluidSection;
import it.unimi.dsi.fastutil.shorts.ShortRBTreeSet;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;

public class DumbFluidSection extends UpgradeableFluidSection {
    public static final MapCodec<DumbFluidSection> CODEC = RecordCodecBuilder.mapCodec(b -> b.group(
            MultiFluidValue.CODEC.listOf().fieldOf("array").forGetter(s -> Arrays.asList(s.array)),
            Codec.INT.fieldOf("nonEmpty").forGetter(DumbFluidSection::getNonEmpty)
    ).apply(b, (list, nonEmpty) -> new DumbFluidSection(list.toArray(new MultiFluidValue[16 * 16 * 16]), nonEmpty, false)));

    private final MultiFluidValue[] array;
    private final ShortSet dirty = new ShortRBTreeSet();
    private int nonEmpty;

    public DumbFluidSection(boolean isClientSide) {
        this(new MultiFluidValue[16 * 16 * 16], 0, isClientSide);
        Arrays.fill(array, MultiFluidValue.EMPTY);
    }

    public DumbFluidSection(MultiFluidValue[] iArray, int iNonEmpty, boolean isClientSide) {
        super(isClientSide);
        array = iArray;
        nonEmpty = iNonEmpty;
    }

    @Override
    public void volume(int x, int y, int z, @NotNull MultiFluidValue fluids) {
        short p = FluidSection.localPos2Short(x, y, z);
        var prev = array[p];
        if (fluids.isEmpty() && !prev.isEmpty()) {
            nonEmpty--;
        } else if (!fluids.isEmpty() && prev.isEmpty()) nonEmpty++;

        array[p] = fluids;
        dirty.add(p);
        markDirty();
    }

    @Override
    public @NotNull MultiFluidValue volume(int x, int y, int z) {
        return array[FluidSection.localPos2Short(x, y, z)];
    }

    @Override
    protected boolean empty() {
        return nonEmpty == 0;
    }

    @Override
    public @Nullable CustomPacketPayload updatePacket(SectionPos pos, UpdateRequestInfo info) {
        if (dirty.isEmpty() && info.onlyDirties()) return null;
        var updates = new ArrayList<Pair<Short, MultiFluidValue>>();
        if (info.isFullUpdate()) {
            for (short i = 0; i < array.length; i++) {
                updates.add(Pair.of(i, array[i]));
            }
        } else {
            updates.ensureCapacity(dirty.size());
            for (short s : dirty) {
                updates.add(Pair.of(s, array[s]));
            }

            for (short s : info.mustIncludePositions()) {
                updates.add(Pair.of(s, array[s]));
            }

            dirty.clear();
        }
        return new DumbFluidUpdatePacket(pos, updates);
    }

    @Override
    protected @NotNull MapCodec<? extends FluidSection> myCodec() {
        return CODEC;
    }

    @Override
    protected void copy(FluidSection section) {
        section.fill(array);

        nonEmpty = 0;
        for (MultiFluidValue value : array) {
            if (!value.isEmpty()) {
                nonEmpty++;
            }
        }
    }

    private int getNonEmpty() {
        return nonEmpty;
    }
}

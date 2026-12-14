package com.ewoudje.washwater.base.common.storage.impl.sections;

import com.mojang.serialization.MapCodec;
import com.ewoudje.washwater.base.common.fluids.MultiFluidValue;
import com.ewoudje.washwater.base.common.packets.UpdateRequestInfo;
import com.ewoudje.washwater.base.common.storage.FluidSection;
import com.ewoudje.washwater.base.common.storage.FluidSectionContainer;
import com.ewoudje.washwater.base.common.storage.FluidSectionUpgradeInfo;
import com.ewoudje.washwater.base.common.storage.impl.DefaultFluidSectionUpgradeStrategy;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class UpgradeableFluidSection implements FluidSection {
    private final boolean clientSide;
    private FluidSectionContainer container;
    private FluidSection otherSection = null;
    private boolean isAcquired = false; // Yes this is not very safe
    private boolean acqDirty = false;


    public UpgradeableFluidSection(boolean iClientSide) {
        this.clientSide = iClientSide;
    }

    protected void upgrade(@NotNull FluidSectionUpgradeInfo info) {
        if (container == null)
            otherSection = DefaultFluidSectionUpgradeStrategy.INSTANCE.upgrade(this, info, clientSide);
        else
            otherSection = container.upgrade(this, info);
        if (isAcquired) otherSection.acquire();
    }

    @Override
    public void setVolume(int x, int y, int z, @NotNull MultiFluidValue fluids) {
        if (otherSection == null) {
            assert checkAccess();
            volume(x, y, z, fluids);
        } else otherSection.setVolume(x, y, z, fluids);
    }

    protected abstract void volume(int x, int y, int z, @NotNull MultiFluidValue fluids);

    @Override
    public short getVolumeOf(int x, int y, int z, FluidType type) {
        if (otherSection == null) {
            return volumeOf(x, y, z, type);
        }

        return otherSection.getVolumeOf(x, y, z, type);
    }

    // Replace for faster impl
    protected short volumeOf(int x, int y, int z, FluidType type) {
        return volume(x, y, z).forFluid(type);
    }

    @Override
    public short getAllVolume(int x, int y, int z) {
        if (otherSection == null) {
            return allVolume(x, y, z);
        }

        return otherSection.getAllVolume(x, y, z);
    }

    // Replace for faster impl
    protected short allVolume(int x, int y, int z) {
        return volume(x, y, z).getTotalVolume();
    }

    @Override
    public @NotNull MultiFluidValue getFluids(int x, int y, int z) {
        if (otherSection == null) {
            return volume(x, y, z);
        }

        return otherSection.getFluids(x, y, z);
    }

    protected abstract @NotNull MultiFluidValue volume(int x, int y, int z);

    @Override
    public boolean isEmpty() {
        if (otherSection == null) {
            return empty();
        }

        return otherSection.isEmpty();
    }

    protected abstract boolean empty();

    @Override
    public void setContainer(@NotNull FluidSectionContainer iContainer) {
        if (otherSection == null) {
            // assert checkAccess(); TODO gets sometimes made on chunk build thread which is sus
            container = iContainer;
        } else {
            otherSection.setContainer(iContainer);
        }
    }

    protected void markDirty() {
        if (!isAcquired && container != null)
            container.markDirty();
        else acqDirty = true;
    }

    @Override
    public @Nullable CustomPacketPayload buildUpdatePacket(SectionPos pos, UpdateRequestInfo info) {
        if (otherSection == null) {
            assert checkAccess();
            return updatePacket(pos, info);
        }

        return otherSection.buildUpdatePacket(pos, info);
    }

    protected abstract @Nullable CustomPacketPayload updatePacket(SectionPos pos, UpdateRequestInfo info);

    @Override
    public MapCodec<? extends FluidSection> codec() {
        if (otherSection == null) return myCodec();
        return otherSection.codec();
    }

    protected abstract @NotNull MapCodec<? extends FluidSection> myCodec();

    @Override
    public void copyFrom(FluidSection section) {
        if (section.isEmpty()) return;

        if (otherSection == null) {
            assert checkAccess();
            copy(section);
        } else otherSection.copyFrom(section);
    }

    // "slow" impl
    protected void copy(FluidSection section) {
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    volume(x, y, z, section.getFluids(x, y, z));
                }
            }
        }
    }

    @Override
    public void acquire() {
        if (otherSection != null) {
            otherSection.acquire();
            return;
        }

        if (isAcquired) throw new IllegalStateException("Already acquired");
        isAcquired = true;
        acqDirty = false;

        assert checkAccess();
    }

    @Override
    public void release() {
        if (otherSection != null) {
            otherSection.release();
            return;
        }

        assert checkAccess();
        if (!isAcquired) throw new IllegalStateException("Cannot release a non-acquired fluid section");
        isAcquired = false;
        if (acqDirty)
            container.markDirty();
    }

    private boolean checkAccess() {
        return true; //todo (MainThreads.isMainThread() != isAcquired);
    }
}

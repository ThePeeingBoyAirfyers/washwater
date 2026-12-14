package com.ewoudje.washwater.base.common.storage.attachment;

import com.ewoudje.washwater.WashWater;
import com.ewoudje.washwater.base.common.fluids.FluidManager;
import com.ewoudje.washwater.util.registry.impl.ConfigurationsStorage;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WWAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, WashWater.MOD_ID);
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FluidChunkAttachment>> FLUID_CHUNK =
            ATTACHMENTS.register(
                    "fluid",
                    () -> AttachmentType
                            .builder(FluidChunkAttachment::new)
                            .serialize(new IAttachmentSerializer<>() {
                                @Override
                                public @NotNull FluidChunkAttachment read(@NotNull IAttachmentHolder holder, @NotNull Tag tag, HolderLookup.@NotNull Provider provider) {
                                    ChunkAccess chunk = (ChunkAccess) holder;
                                    var result = FluidChunkAttachment.CODEC.codec()
                                            .parse(provider.createSerializationContext(NbtOps.INSTANCE), tag)
                                            .getOrThrow();

                                    result.configure(chunk);

                                    return result;
                                }

                                @Override
                                public @Nullable Tag write(@NotNull FluidChunkAttachment attachment, HolderLookup.@NotNull Provider provider) {
                                    return  FluidChunkAttachment.CODEC.codec()
                                            .encodeStart(provider.createSerializationContext(NbtOps.INSTANCE), attachment)
                                            .getOrThrow();
                                }
                            })
                            .build()
            );
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FluidsIndexationAttachment>> FLUIDS_INDEXATION =
            ATTACHMENTS.register(
                    "fluids_indexation",
                    () -> AttachmentType
                            .builder(FluidsIndexationAttachment::create)
                            .serialize(FluidsIndexationAttachment.CODEC.codec())
                            .sync(new AttachmentSyncHandler<>() {
                                private final StreamCodec<ByteBuf, FluidsIndexationAttachment> codec = ByteBufCodecs.fromCodec(FluidsIndexationAttachment.CODEC.codec());

                                @Override
                                public void write(@NotNull RegistryFriendlyByteBuf buf, @NotNull FluidsIndexationAttachment attachment, boolean initialSync) {
                                    codec.encode(buf, attachment);
                                }

                                @Override
                                public @NotNull FluidsIndexationAttachment read(@NotNull IAttachmentHolder holder, @NotNull RegistryFriendlyByteBuf buf, @Nullable FluidsIndexationAttachment previousValue) {
                                    var result = codec.decode(buf);
                                    FluidManager.setFluidsIndexation(result);
                                    return result;
                                }
                            })
                            .build()
            );

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ConfigurationsStorage>> CONFIGURATIONS = ATTACHMENTS.register(
            "configurations",
            () -> AttachmentType.builder(ConfigurationsStorage::new)
                    .serialize(ConfigurationsStorage.CODEC)
                    .build()
    );

    private WWAttachments() {
        throw new IllegalStateException();
    }

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
    }
}

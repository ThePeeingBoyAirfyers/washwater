package com.ewoudje.washwater.mixin.base.common.fake_blockstates;

import com.ewoudje.washwater.base.common.WWNetworking;
import com.ewoudje.washwater.base.common.packets.OneFluidUpdatePacket;
import com.ewoudje.washwater.ducks.IFluidState;
import com.ewoudje.washwater.mixin.accessors.ClientboundSectionBlocksUpdatePacketAccessor;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class MixinServerCommonPacketListenerImpl {
    @Shadow
    public abstract void send(Packet<?> packet);

    @Inject(method = "send(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketSendListener;)V", at = @At("TAIL"))
    private void includeWater(Packet<?> packet, PacketSendListener listener, CallbackInfo ci) {
        if (packet.type() == GamePacketTypes.CLIENTBOUND_BLOCK_UPDATE) {
            var update = (ClientboundBlockUpdatePacket) packet;
            var fluid = ((IFluidState) update.getBlockState().getFluidState()).ww€getFluid();
            // Yea this is a whole book, maybe we should look into some kind of flag?
            if (!fluid.isEmpty() || !update.getBlockState().getBlock().defaultBlockState().getFluidState().isEmpty())
                send(new OneFluidUpdatePacket(update.getPos(), fluid).toVanillaClientbound());
        } else if (packet.type() == GamePacketTypes.CLIENTBOUND_SECTION_BLOCKS_UPDATE) {
            var update = (ClientboundSectionBlocksUpdatePacketAccessor) packet;
            ServerLevel serverLevel = (ServerLevel) ((ServerGamePacketListenerImpl) (Object) this).getPlayer().level();
            WWNetworking.sendSectionUpdateOutOfOrder(serverLevel, update.getSectionPos(), update.getLocalPositions());
        }
    }
}

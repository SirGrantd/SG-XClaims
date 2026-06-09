package net.sirgrantd.sg_xclaims.network.toast.payload;

import dev.architectury.networking.NetworkManager;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import net.sirgrantd.sg_xclaims.SGXClaimsMod;
import net.sirgrantd.sg_xclaims.network.toast.ClaimToast;
import net.sirgrantd.sg_xclaims.network.toast.ClientToastHandler;

public record BuyLoadToastPacket(int amount, double totalPrice) implements CustomPacketPayload {
    public static final Type<BuyLoadToastPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SGXClaimsMod.MOD_ID, "buy_load_toast"));

    public static final StreamCodec<FriendlyByteBuf, BuyLoadToastPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, BuyLoadToastPacket::amount,
            ByteBufCodecs.DOUBLE, BuyLoadToastPacket::totalPrice,
            BuyLoadToastPacket::new);

    @Override
    public Type<BuyLoadToastPacket> type() {
        return TYPE;
    }

    public static void handle(BuyLoadToastPacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientToastHandler.exibirToast(message.amount(), message.totalPrice(), ClaimToast.MessageType.BUY_LOAD);
        });
    }
}
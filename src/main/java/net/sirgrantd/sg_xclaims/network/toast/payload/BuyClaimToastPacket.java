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

public record BuyClaimToastPacket(int amount, double totalPrice) implements CustomPacketPayload {
    public static final Type<BuyClaimToastPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SGXClaimsMod.MOD_ID, "buy_claim_toast"));

    public static final StreamCodec<FriendlyByteBuf, BuyClaimToastPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, BuyClaimToastPacket::amount,
            ByteBufCodecs.DOUBLE, BuyClaimToastPacket::totalPrice,
            BuyClaimToastPacket::new);

    @Override
    public Type<BuyClaimToastPacket> type() {
        return TYPE;
    }

    public static void handle(BuyClaimToastPacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientToastHandler.exibirToast(message.amount(), message.totalPrice(), ClaimToast.MessageType.BUY_CLAIM);
        });
    }
}
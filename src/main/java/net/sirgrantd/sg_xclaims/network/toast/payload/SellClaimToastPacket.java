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

public record SellClaimToastPacket(int amount, double totalProfit) implements CustomPacketPayload {
    public static final Type<SellClaimToastPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SGXClaimsMod.MOD_ID, "sell_claim_toast"));

    public static final StreamCodec<FriendlyByteBuf, SellClaimToastPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SellClaimToastPacket::amount,
            ByteBufCodecs.DOUBLE, SellClaimToastPacket::totalProfit,
            SellClaimToastPacket::new);

    @Override
    public Type<SellClaimToastPacket> type() {
        return TYPE;
    }

    public static void handle(SellClaimToastPacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientToastHandler.exibirToast(message.amount(), message.totalProfit(), ClaimToast.MessageType.SELL_CLAIM);
        });
    }

}

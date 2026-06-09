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

public record SellLoadToastPacket(int amount, double totalProfit) implements CustomPacketPayload {
    public static final Type<SellLoadToastPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SGXClaimsMod.MOD_ID, "sell_load_toast"));

    public static final StreamCodec<FriendlyByteBuf, SellLoadToastPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, SellLoadToastPacket::amount,
            ByteBufCodecs.DOUBLE, SellLoadToastPacket::totalProfit,
            SellLoadToastPacket::new);

    @Override
    public Type<SellLoadToastPacket> type() {
        return TYPE;
    }

    public static void handle(SellLoadToastPacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientToastHandler.exibirToast(message.amount(), message.totalProfit(), ClaimToast.MessageType.SELL_LOAD);
        });
    }

}

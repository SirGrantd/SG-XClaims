package net.sirgrantd.sg_xclaims.network.toast.payload;

import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.sirgrantd.sg_xclaims.SGXClaimsMod;
import net.sirgrantd.sg_xclaims.network.toast.ClaimToast;
import net.sirgrantd.sg_xclaims.network.toast.ClientToastHandler;
import net.sirgrantd.sg_xclaims.network.toast.ClaimToast.ErrorsType;

public record ErrorClaimToastPacket(ErrorsType errorType) implements CustomPacketPayload {
    public static final Type<ErrorClaimToastPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SGXClaimsMod.MOD_ID, "error_claim_toast"));

    public static final StreamCodec<FriendlyByteBuf, ErrorClaimToastPacket> STREAM_CODEC = StreamCodec.composite(
            StreamCodec.of(FriendlyByteBuf::writeEnum, buf -> buf.readEnum(ErrorsType.class)),
            ErrorClaimToastPacket::errorType,
            ErrorClaimToastPacket::new);

    @Override
    public Type<ErrorClaimToastPacket> type() {
        return TYPE;
    }

    public static void handle(ErrorClaimToastPacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientToastHandler.exibirToast(0, 0, ClaimToast.MessageType.ERROR);
        });
    }
}

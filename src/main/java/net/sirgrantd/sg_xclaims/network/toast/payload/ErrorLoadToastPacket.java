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

public record ErrorLoadToastPacket(ErrorsType errorType) implements CustomPacketPayload {
    public static final Type<ErrorLoadToastPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SGXClaimsMod.MOD_ID, "error_load_toast"));

    public static final StreamCodec<FriendlyByteBuf, ErrorLoadToastPacket> STREAM_CODEC = StreamCodec.composite(
            StreamCodec.of(FriendlyByteBuf::writeEnum, buf -> buf.readEnum(ErrorsType.class)),
            ErrorLoadToastPacket::errorType,
            ErrorLoadToastPacket::new);

    @Override
    public Type<ErrorLoadToastPacket> type() {
        return TYPE;
    }

    public static void handle(ErrorLoadToastPacket message, NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientToastHandler.exibirToast(0, 0, ClaimToast.MessageType.ERROR);
        });
    }
}

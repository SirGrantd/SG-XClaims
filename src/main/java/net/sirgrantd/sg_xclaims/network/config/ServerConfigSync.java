package net.sirgrantd.sg_xclaims.network.config;

import net.neoforged.neoforge.network.PacketDistributor;
import net.sirgrantd.sg_xclaims.SGXClaimsMod;
import net.sirgrantd.sg_xclaims.configs.ServerConfig;
import net.sirgrantd.sg_xclaims.network.config.payload.SyncServerConfigS2C;

public final class ServerConfigSync {
    private ServerConfigSync() {
    }

    public static void syncToAllPlayersNextTick() {
        SGXClaimsMod.queueServerWork(1, () -> {
            PacketDistributor.sendToAllPlayers(new SyncServerConfigS2C(
                    ServerConfig.pricePerChunk,
                    ServerConfig.pricePerChunkLoading
            ));
        });
    }
}
package net.sirgrantd.sg_xclaims.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientSyncedConfig {
    private static double pricePerChunk = 100.0;
    private static double pricePerChunkLoading = 500.0;

    private ClientSyncedConfig() {}

    public static double getPricePerChunk() {
        return pricePerChunk;
    }

    public static double getPricePerChunkLoading() {
        return pricePerChunkLoading;
    }

    public static void apply(double pricePerChunk, double pricePerChunkLoading) {
        ClientSyncedConfig.pricePerChunk = pricePerChunk;
        ClientSyncedConfig.pricePerChunkLoading = pricePerChunkLoading;
    }
}
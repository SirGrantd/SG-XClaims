package net.sirgrantd.sg_xclaims.configs;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import net.sirgrantd.sg_xclaims.SGXClaimsMod;

@EventBusSubscriber(modid = SGXClaimsMod.MOD_ID)
public class ServerConfig {

    public static double pricePerChunk;
    public static double pricePerChunkLoading;

    public static class Config {
        public static final ModConfigSpec.Builder CONFIG_BUILDER = new ModConfigSpec.Builder();

        public static final ModConfigSpec.ConfigValue<Double> PRICE_PER_CHUNK;
        public static final ModConfigSpec.ConfigValue<Double> PRICE_PER_CHUNK_LOADING;

        static {
            CONFIG_BUILDER.push("CLAIM PRICES");

            PRICE_PER_CHUNK = CONFIG_BUILDER
                    .comment("The price for claiming a chunk.")
                    .defineInRange("pricePerChunk", 250.0, 0.00, 1000000.0);

            CONFIG_BUILDER.pop();

            CONFIG_BUILDER.push("CLAIM LOADING PRICES");

            PRICE_PER_CHUNK_LOADING = CONFIG_BUILDER
                    .comment("The price for loading a claimed chunk.")
                    .defineInRange("pricePerChunkLoading", 2500.0, 0.00, 1000000.0);

            CONFIG_BUILDER.pop();

            SPEC = CONFIG_BUILDER.build();
        }

        public static final ModConfigSpec SPEC;
    }

    public static void bakeConfig() {
        pricePerChunk = Config.PRICE_PER_CHUNK.get();
        pricePerChunkLoading = Config.PRICE_PER_CHUNK_LOADING.get();
    }

    @SubscribeEvent
    public static void onLoad(final ModConfigEvent.Loading event) {
        if (event.getConfig().getType() == ModConfig.Type.SERVER
                && event.getConfig().getSpec() == Config.SPEC) {

            bakeConfig();
        }
    }

    @SubscribeEvent
    public static void onReload(final ModConfigEvent.Reloading event) {
        if (event.getConfig().getType() == ModConfig.Type.SERVER
                && event.getConfig().getSpec() == Config.SPEC) {

            bakeConfig();
        }
    }
}

package net.sirgrantd.sg_xclaims.events;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.networking.NetworkManager;

import dev.ftb.mods.ftbchunks.api.ClaimResult;
import dev.ftb.mods.ftbchunks.api.ClaimedChunk;
import dev.ftb.mods.ftbchunks.api.event.ClaimedChunkEvent;
import dev.ftb.mods.ftblibrary.math.ChunkDimPos;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import net.sirgrantd.sg_economy.api.EconomyEventProvider;
import net.sirgrantd.sg_economy.api.SGEconomyApi;
import net.sirgrantd.sg_xclaims.configs.ServerConfig;
import net.sirgrantd.sg_xclaims.network.toast.payload.SellClaimToastPacket;
import net.sirgrantd.sg_xclaims.network.toast.payload.SellLoadToastPacket;

public class SellClaims {
    private static final ConcurrentHashMap<UUID, Set<ChunkDimPos>> PENDING = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Set<ChunkDimPos>> PENDING_LOAD = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, Double> CLAIM_PROFIT_TICK = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Double> LOAD_PROFIT_TICK = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Integer> CHUNKS_SOLD_TICK = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Integer> LOADS_SOLD_TICK = new ConcurrentHashMap<>();

    public static void init() {
        ClaimedChunkEvent.BEFORE_UNCLAIM.register(SellClaims::beforeUnclaim);
        ClaimedChunkEvent.AFTER_UNCLAIM.register(SellClaims::afterUnclaim);

        TickEvent.SERVER_POST.register(SellClaims::onServerTick);

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SellClaimToastPacket.TYPE,
                SellClaimToastPacket.STREAM_CODEC,
                SellClaimToastPacket::handle);
    }

    // Método utilitário para que o SellLoad saiba se a chunk está sendo removida
    // pelo SellClaims
    public static boolean isPendingUnclaim(UUID uuid, ChunkDimPos pos) {
        Set<ChunkDimPos> set = PENDING.get(uuid);
        return set != null && set.contains(pos);
    }

    private static CompoundEventResult<ClaimResult> beforeUnclaim(CommandSourceStack source,
            ClaimedChunk claimedChunk) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return CompoundEventResult.pass();
        }

        PENDING.computeIfAbsent(player.getUUID(), uuid -> ConcurrentHashMap.newKeySet()).add(claimedChunk.getPos());

        // Se a chunk também possuía load, registramos para vender o load junto
        if (claimedChunk.isForceLoaded()) {
            PENDING_LOAD.computeIfAbsent(player.getUUID(), uuid -> ConcurrentHashMap.newKeySet())
                    .add(claimedChunk.getPos());
        }

        return CompoundEventResult.pass();
    }

    private static void afterUnclaim(CommandSourceStack source, ClaimedChunk claimedChunk) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Set<ChunkDimPos> set = PENDING.get(player.getUUID());
        if (set == null || !set.remove(claimedChunk.getPos())) {
            return;
        }
        if (set.isEmpty()) {
            PENDING.remove(player.getUUID());
        }

        double claimProfit = ServerConfig.pricePerChunk;
        double loadProfit = 0;
        int loadsSold = 0;

        Set<ChunkDimPos> loadSet = PENDING_LOAD.get(player.getUUID());
        if (loadSet != null && loadSet.remove(claimedChunk.getPos())) {
            loadProfit = ServerConfig.pricePerChunkLoading;
            loadsSold = 1;
            if (loadSet.isEmpty()) {
                PENDING_LOAD.remove(player.getUUID());
            }
        }

        EconomyEventProvider economy = SGEconomyApi.get();
        double totalProfit = claimProfit + loadProfit; // Junta o lucro dos dois

        if (economy.isDecimalSystem()) {
            economy.depositBalance(player, totalProfit);
        } else {
            economy.depositBalanceAsInt(player, (int) totalProfit);
        }

        UUID uuid = player.getUUID();
        CLAIM_PROFIT_TICK.merge(uuid, claimProfit, Double::sum);
        CHUNKS_SOLD_TICK.merge(uuid, 1, Integer::sum);

        if (loadsSold > 0) {
            LOAD_PROFIT_TICK.merge(uuid, loadProfit, Double::sum);
            LOADS_SOLD_TICK.merge(uuid, loadsSold, Integer::sum);
        }
    }

    private static void onServerTick(MinecraftServer server) {
        if (CHUNKS_SOLD_TICK.isEmpty()) {
            return;
        }

        for (Map.Entry<UUID, Integer> entry : CHUNKS_SOLD_TICK.entrySet()) {
            UUID uuid = entry.getKey();
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (player != null) {
                int chunksSold = entry.getValue();
                double claimProfit = CLAIM_PROFIT_TICK.getOrDefault(uuid, 0.0);

                // Toast da venda do Claim
                NetworkManager.sendToPlayer(player, new SellClaimToastPacket(chunksSold, claimProfit));

                // Toast da venda do Load (se houver)
                int loadsSold = LOADS_SOLD_TICK.getOrDefault(uuid, 0);
                if (loadsSold > 0) {
                    double loadProfit = LOAD_PROFIT_TICK.getOrDefault(uuid, 0.0);
                    NetworkManager.sendToPlayer(player, new SellLoadToastPacket(loadsSold, loadProfit));
                }
            }
        }

        CLAIM_PROFIT_TICK.clear();
        LOAD_PROFIT_TICK.clear();
        CHUNKS_SOLD_TICK.clear();
        LOADS_SOLD_TICK.clear();
    }
}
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
import net.sirgrantd.sg_xclaims.network.toast.payload.SellLoadToastPacket;

public class SellLoad {
    private static final ConcurrentHashMap<UUID, Set<ChunkDimPos>> PENDING = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, Double> PROFIT_TICK = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Integer> LOAD_SOLD_TICK = new ConcurrentHashMap<>();

    public static void init() {
        ClaimedChunkEvent.BEFORE_UNLOAD.register(SellLoad::beforeUnload);
        ClaimedChunkEvent.AFTER_UNLOAD.register(SellLoad::afterUnload);

        TickEvent.SERVER_POST.register(SellLoad::onServerTick);

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                SellLoadToastPacket.TYPE,
                SellLoadToastPacket.STREAM_CODEC,
                SellLoadToastPacket::handle);
    }

    private static CompoundEventResult<ClaimResult> beforeUnload(CommandSourceStack source, ClaimedChunk claimedChunk) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return CompoundEventResult.pass();
        }

        // Ignora a venda dupla: se a chunk já está sendo Unclaimed, o SellClaims vai
        // reembolsar o load
        if (SellClaims.isPendingUnclaim(player.getUUID(), claimedChunk.getPos())) {
            return CompoundEventResult.pass();
        }

        PENDING.computeIfAbsent(player.getUUID(), uuid -> ConcurrentHashMap.newKeySet()).add(claimedChunk.getPos());
        return CompoundEventResult.pass();
    }

    private static void afterUnload(CommandSourceStack source, ClaimedChunk claimedChunk) {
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

        EconomyEventProvider economy = SGEconomyApi.get();
        double profit = ServerConfig.pricePerChunkLoading;

        if (economy.isDecimalSystem()) {
            economy.depositBalance(player, profit);
        } else {
            economy.depositBalanceAsInt(player, (int) profit);
        }

        UUID uuid = player.getUUID();
        PROFIT_TICK.merge(uuid, profit, Double::sum);
        LOAD_SOLD_TICK.merge(uuid, 1, Integer::sum);
    }

    private static void onServerTick(MinecraftServer server) {
        if (PROFIT_TICK.isEmpty()) {
            return;
        }

        for (Map.Entry<UUID, Double> entry : PROFIT_TICK.entrySet()) {
            UUID uuid = entry.getKey();
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (player != null) {
                double profit = entry.getValue();
                int loadsSold = LOAD_SOLD_TICK.getOrDefault(uuid, 0);

                NetworkManager.sendToPlayer(player, new SellLoadToastPacket(loadsSold, profit));
            }

            PROFIT_TICK.clear();
            LOAD_SOLD_TICK.clear();
        }
    }
}
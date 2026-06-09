package net.sirgrantd.sg_xclaims.events;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import dev.architectury.event.events.common.TickEvent;
import dev.architectury.event.CompoundEventResult;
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
import net.sirgrantd.sg_xclaims.network.toast.ClaimToast;
import net.sirgrantd.sg_xclaims.network.toast.payload.BuyClaimToastPacket;
import net.sirgrantd.sg_xclaims.network.toast.payload.ErrorClaimToastPacket;

public class BuyClaims {
    private static final ConcurrentHashMap<UUID, Set<ChunkDimPos>> PENDING = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, Double> COST_TICK = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Integer> CHUNKS_BOUGHT_TICK = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<UUID, Boolean> IS_ERROR = new ConcurrentHashMap<>();

    public static void init() {
        ClaimedChunkEvent.BEFORE_CLAIM.register(BuyClaims::beforeClaim);
        ClaimedChunkEvent.AFTER_CLAIM.register(BuyClaims::afterClaim);

        TickEvent.SERVER_POST.register(BuyClaims::onServerTick);

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                BuyClaimToastPacket.TYPE,
                BuyClaimToastPacket.STREAM_CODEC,
                BuyClaimToastPacket::handle);

        NetworkManager.registerReceiver(
                NetworkManager.Side.S2C,
                ErrorClaimToastPacket.TYPE,
                ErrorClaimToastPacket.STREAM_CODEC,
                ErrorClaimToastPacket::handle);
    }

    private static CompoundEventResult<ClaimResult> beforeClaim(CommandSourceStack source, ClaimedChunk claimedChunk) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return CompoundEventResult.pass();
        }

        EconomyEventProvider economy = SGEconomyApi.get();

        if (economy.isDecimalSystem()) {
            double balance = economy.getBalance(player);

            if (balance < ServerConfig.pricePerChunk) {
                IS_ERROR.put(player.getUUID(), true);
                return CompoundEventResult
                        .interruptTrue(ClaimResult.customProblem("sg_xclaims.claim.error_enough_money_ftb"));
            }

            PENDING.computeIfAbsent(player.getUUID(), uuid -> ConcurrentHashMap.newKeySet()).add(claimedChunk.getPos());

            return CompoundEventResult.pass();

        } else {
            int balance = (int) economy.getBalanceAsInt(player);

            if (balance < (int) ServerConfig.pricePerChunk) {
                IS_ERROR.put(player.getUUID(), true);
                return CompoundEventResult
                        .interruptTrue(ClaimResult.customProblem("sg_xclaims.claim.error_enough_money_ftb"));
            }

            PENDING.computeIfAbsent(player.getUUID(), uuid -> ConcurrentHashMap.newKeySet()).add(claimedChunk.getPos());

            return CompoundEventResult.pass();
        }
    }

    private static void afterClaim(CommandSourceStack source, ClaimedChunk claimedChunk) {
        if (!(source.getEntity() instanceof ServerPlayer player))
            return;

        Set<ChunkDimPos> set = PENDING.get(player.getUUID());
        if (set == null || !set.remove(claimedChunk.getPos()))
            return;
        if (set.isEmpty())
            PENDING.remove(player.getUUID(), set);

        EconomyEventProvider economy = SGEconomyApi.get();
        double pricePerChunk = ServerConfig.pricePerChunk;

        if (economy.isDecimalSystem()) {
            economy.withdrawBalance(player, pricePerChunk);
        } else {
            economy.withdrawBalance(player, (int) pricePerChunk);
        }

        UUID uuid = player.getUUID();
        COST_TICK.merge(uuid, pricePerChunk, Double::sum);
        CHUNKS_BOUGHT_TICK.merge(uuid, 1, Integer::sum);
    }

    private static void onServerTick(MinecraftServer server) {
        if (!IS_ERROR.isEmpty()) {
            for (UUID uuid : IS_ERROR.keySet()) {
                ServerPlayer player = server.getPlayerList().getPlayer(uuid);

                if (player != null) {
                    NetworkManager.sendToPlayer(player,
                            new ErrorClaimToastPacket(ClaimToast.ErrorsType.NOT_ENOUGH_MONEY));
                }
            }

            IS_ERROR.clear();
        }

        if (COST_TICK.isEmpty())
            return;

        for (Map.Entry<UUID, Double> entry : COST_TICK.entrySet()) {
            UUID uuid = entry.getKey();
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (player != null) {
                double totalCost = entry.getValue();
                int totalChunks = CHUNKS_BOUGHT_TICK.getOrDefault(uuid, 1);

                NetworkManager.sendToPlayer(player, new BuyClaimToastPacket(totalChunks, totalCost));
            }
        }

        COST_TICK.clear();
        CHUNKS_BOUGHT_TICK.clear();
    }
}
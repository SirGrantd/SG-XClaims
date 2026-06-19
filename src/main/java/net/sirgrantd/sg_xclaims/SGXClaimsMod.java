package net.sirgrantd.sg_xclaims;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.minecraft.util.Tuple;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.sirgrantd.sg_xclaims.configs.ClientConfig;
import net.sirgrantd.sg_xclaims.configs.ServerConfig;
import net.sirgrantd.sg_xclaims.events.BuyClaims;
import net.sirgrantd.sg_xclaims.events.BuyLoad;
import net.sirgrantd.sg_xclaims.events.SellClaims;
import net.sirgrantd.sg_xclaims.events.SellLoad;
import net.sirgrantd.sg_xclaims.network.SGXNetwork;
import net.sirgrantd.sg_xclaims.network.config.payload.SyncServerConfigS2C;

@Mod("sg_xclaims")
public class SGXClaimsMod {
	public static final Logger LOGGER = LogManager.getLogger(SGXClaimsMod.class);
	public static final String MOD_ID = "sg_xclaims";

	public SGXClaimsMod(IEventBus modEventBus, ModContainer modContainer) {
		NeoForge.EVENT_BUS.register(SGXClaimsMod.class);
		modEventBus.addListener(SGXNetwork::registerNetworking);

		SGXNetwork.addNetworkMessage(
				SyncServerConfigS2C.TYPE,
				SyncServerConfigS2C.STREAM_CODEC,
				SyncServerConfigS2C::handle);

		BuyClaims.init();
		SellClaims.init();
		BuyLoad.init();
		SellLoad.init();

		modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.Config.SPEC,
				String.format("%s-client.toml", MOD_ID));
		modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.Config.SPEC,
				String.format("%s-server.toml", MOD_ID));
	}

	@EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
	public static class ClientProxy {
		@SubscribeEvent
		public static void setupClient(FMLClientSetupEvent event) {
		}
	}

	private static final Collection<Tuple<Runnable, Integer>> workQueue = new ConcurrentLinkedQueue<>();

	public static void queueServerWork(int tick, Runnable action) {
		workQueue.add(new Tuple<>(action, tick));
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post event) {
		List<Tuple<Runnable, Integer>> actions = new ArrayList<>();
		workQueue.forEach(work -> {
			work.setB(work.getB() - 1);
			if (work.getB() == 0)
				actions.add(work);
		});
		actions.forEach(e -> e.getA().run());
		workQueue.removeAll(actions);
	}

}

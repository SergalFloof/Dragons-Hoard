package dragonshoard.binnie.botany.core;

import dragonshoard.binnie.botany.GardeningManager;
import dragonshoard.binnie.botany.api.BotanyAPI;
import dragonshoard.binnie.botany.api.gardening.IGardeningManager;
import dragonshoard.binnie.botany.api.genetics.IFlowerRoot;
import dragonshoard.binnie.botany.genetics.FlowerRoot;

public class BotanyCore {
	public static final int CHANCE_INTERPOLLINATION = 20;

	public static IFlowerRoot getFlowerRoot() {
		if (BotanyAPI.flowerRoot == null) {
			BotanyAPI.flowerRoot = new FlowerRoot();
		}
		return BotanyAPI.flowerRoot;
	}

	public static IGardeningManager getGardening() {
		if (BotanyAPI.gardening == null) {
			BotanyAPI.gardening = new GardeningManager();
		}
		return BotanyAPI.gardening;
	}
}

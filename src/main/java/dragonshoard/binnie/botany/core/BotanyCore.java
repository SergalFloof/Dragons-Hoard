package dragonshoard.binnie.botany.core;

import dragonshoard.binnie.botany.GardeningManager;
import dragonshoard.binnie.botany.genetics.FlowerRoot;
import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.gardening.IGardeningManager;
import dragonshoard.forestry.api.botany.genetics.IFlowerRoot;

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

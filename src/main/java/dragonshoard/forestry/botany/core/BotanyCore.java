package dragonshoard.forestry.botany.core;


import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.gardening.IGardeningManager;
import dragonshoard.forestry.api.botany.genetics.IFlowerRoot;
import dragonshoard.forestry.botany.GardeningManager;
import dragonshoard.forestry.botany.genetics.FlowerRoot;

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

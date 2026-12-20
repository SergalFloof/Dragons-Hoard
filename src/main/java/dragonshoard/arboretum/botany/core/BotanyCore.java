package dragonshoard.arboretum.botany.core;


import dragonshoard.arboretum.api.botany.BotanyAPI;
import dragonshoard.arboretum.api.botany.gardening.IGardeningManager;
import dragonshoard.arboretum.api.botany.genetics.IFlowerRoot;
import dragonshoard.arboretum.botany.GardeningManager;
import dragonshoard.arboretum.botany.genetics.FlowerRoot;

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

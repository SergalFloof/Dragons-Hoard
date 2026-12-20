package dragonshoard.arboretum.api.core;

import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.event.LootTableLoadEvent;

public interface IForestryConstants {

	/**
	 * @return The villager ID for the Apiarist Villager.
	 */
	String getApicultureVillagerID();

	/**
	 * @return The villager ID for the Arborist Villager.
	 */
	String getArboricultureVillagerID();

	/**
	 * @return The {@link LootTableLoadEvent} key for adding items to the Forestry Villager chest.
	 */
	ResourceLocation getVillagerChestLootKey();
}

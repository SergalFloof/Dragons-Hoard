package dragonshoard.cmd;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

import dragonshoard.datagen.DiscManager.DiscDefinition;
import dragonshoard.registry.CMD;
import dragonshoard.registry.ModItems;

public class EntityLivingHandler {


	private static final String DROP_PREFIX = "drops:";

	@SubscribeEvent
	public void onEntityLivingDeath(LivingDeathEvent event) {
		if (!(event.getEntity().level() instanceof ServerLevel level)) {
			return;
		}

		Entity entity = event.getEntity();

		ResourceLocation entityId =
				ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());

		if (entityId == null) {
			return;
		}

		String entityName = entityId.toString();
		String entityPath = entityId.getPath();

		for (DiscDefinition definition : CMD.discDefinitions) {
			int totalChance = getDropChance(
					definition.getConfigLines(),
					entityName,
					entityPath
					);

			if (totalChance <= 0) {
				continue;
			}

			int chance = Math.min(totalChance, 100);

			if (level.random.nextInt(100) < chance) {
				var registeredDisc = ModItems.getDisc(definition.getName());

				if (registeredDisc != null && registeredDisc.isPresent()) {
					entity.spawnAtLocation(
							new ItemStack(registeredDisc.get()),
							0.0F
							);
				}
			}
		}
	}

	private int getDropChance(
			List<String> configLines,
			String entityName,
			String entityPath) {

		int totalChance = 0;

		for (String rawLine : configLines) {
			String line = rawLine.trim();

			if (!line.regionMatches(true, 0, DROP_PREFIX, 0, DROP_PREFIX.length())) {
				continue;
			}

			String rule = line.substring(DROP_PREFIX.length()).trim();
			String[] parts = rule.split(":");

			if (parts.length < 2) {
				continue;
			}

			String creatureName = String.join(":", 
					java.util.Arrays.copyOf(parts, parts.length - 1)).trim();

			int chance;
			try {
				chance = Integer.parseInt(parts[parts.length - 1].trim());
			} catch (NumberFormatException exception) {
				continue;
			}

			if (creatureName.equalsIgnoreCase("All")
					|| creatureName.equals(entityName)
					|| creatureName.equals(entityPath)) {
				totalChance += chance;
			}
		}

		return totalChance;
	}


}

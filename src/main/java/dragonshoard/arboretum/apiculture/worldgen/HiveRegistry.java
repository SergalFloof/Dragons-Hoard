package dragonshoard.arboretum.apiculture.worldgen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dragonshoard.arboretum.api.apiculture.IHiveDrop;
import dragonshoard.arboretum.api.apiculture.hives.IHiveDescription;
import dragonshoard.arboretum.api.apiculture.hives.IHiveRegistry;

public class HiveRegistry implements IHiveRegistry {

	private final Map<String, Hive> hives = new HashMap<>();

	@Override
	public void registerHive(String hiveName, IHiveDescription hiveDescription) {
		if (hives.containsKey(hiveName)) {
			throw new IllegalArgumentException("Hive already exists with name: " + hiveName);
		}

		Hive hive = new Hive(hiveDescription);
		hives.put(hiveName, hive);
	}

	@Override
	public void addDrops(String hiveName, IHiveDrop... drops) {
		addDrops(hiveName, Arrays.asList(drops));
	}

	@Override
	public void addDrops(String hiveName, List<IHiveDrop> drops) {
		Hive hive = hives.get(hiveName);
		if (hive == null) {
			throw new IllegalArgumentException("No hive registered with name: " + hiveName);
		}

		hive.addDrops(drops);
	}

	public List<Hive> getHives() {
		return new ArrayList<>(hives.values());
	}

	public List<IHiveDrop> getDrops(String hiveName) {
		Hive hive = hives.get(hiveName);
		if (hive == null) {
			throw new IllegalArgumentException("No hive registered with name: " + hiveName);
		}

		return hive.getDrops();
	}
}

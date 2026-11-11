

package dragonshoard.forestry.farming;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Multimap;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.common.ForgeConfigSpec;

import dragonshoard.forestry.api.farming.IFarmLogic;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.api.farming.IFarmRegistry;
import dragonshoard.forestry.api.farming.IFarmable;
import dragonshoard.forestry.api.farming.IFarmableInfo;
import dragonshoard.forestry.api.farming.ISimpleFarmLogic;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.farming.logic.FakeFarmProperties;
import dragonshoard.forestry.farming.logic.FarmLogicSimple;
import dragonshoard.forestry.farming.logic.FarmProperties;
import dragonshoard.forestry.farming.logic.farmables.FarmableInfo;

public final class FarmRegistry implements IFarmRegistry {

    private static final FarmRegistry INSTANCE = new FarmRegistry();

    private final Multimap<String, IFarmable> farmables = HashMultimap.create();
    private final Map<String, IFarmableInfo> farmableInfo = new LinkedHashMap<>();
    private final Map<ItemStack, Integer> fertilizers = new LinkedHashMap<>();
    private final Map<String, IFarmProperties> farmInstances = new HashMap<>();

    private FertilizerConfig fertilizer = FertilizerConfig.DUMMY;

    public static FarmRegistry getInstance() {
        return INSTANCE;
    }

    @Override
    @Deprecated
    public void registerLogic(String identifier, IFarmLogic logic) {
    }

    @Override
    public void registerFarmables(String identifier, IFarmable... farmablesArray) {
        IFarmableInfo info = getFarmableInfo(identifier);

        for (IFarmable farmable : farmablesArray) {
            farmable.addInformation(info);
        }

        farmables.putAll(identifier, Arrays.asList(farmablesArray));
    }

    @Override
    public Collection<IFarmable> getFarmables(String identifier) {
        return farmables.get(identifier);
    }

    @Override
    public IFarmableInfo getFarmableInfo(String identifier) {
        return farmableInfo.computeIfAbsent(identifier, FarmableInfo::new);
    }

    @Override
    public IFarmLogic createCropLogic(
            IFarmProperties instance,
            boolean isManual,
            ISimpleFarmLogic simpleFarmLogic) {
        return new FarmLogicSimple(instance, isManual, simpleFarmLogic);
    }

    @Override
    public IFarmProperties createFakeInstance(IFarmLogic logic) {
        return new FakeFarmProperties(logic);
    }

    @Override
    public void registerFertilizer(ItemStack itemStack, int value) {
        if (itemStack.isEmpty()) {
            return;
        }

        fertilizers.put(itemStack.copy(), value);

        // Keep registered fertilizers usable even when the legacy farm
        // configuration has not yet been migrated to ForgeConfigSpec.
        fertilizer = new FertilizerConfig(new LinkedHashMap<>(fertilizers));
    }

    @Override
    public int getFertilizeValue(ItemStack itemStack) {
        return fertilizer.getFertilizeValue(itemStack);
    }

    @Override
    public IFarmProperties registerLogic(
            String identifier,
            IFarmProperties farmInstance) {
        farmInstances.put(identifier, farmInstance);
        return farmInstance;
    }

    @Override
    public IFarmProperties registerLogic(
            String identifier,
            BiFunction<IFarmProperties, Boolean, IFarmLogic> logicFactory,
            String... farmablesIdentifiers) {

        Set<String> identifiers = new HashSet<>(Arrays.asList(farmablesIdentifiers));
        identifiers.add(identifier);

        IFarmProperties instance =
                new FarmProperties(logicFactory, identifiers, identifier);

        farmInstances.put(identifier, instance);
        return instance;
    }

    @Override
    @Nullable
    public IFarmProperties getProperties(String identifier) {
        return farmInstances.get(identifier);
    }

    /**
     * Loads fertilizer entries from the modern Forge config value.
     *
     * Missing registered fertilizers are added to the config list so that
     * newly registered fertilizers receive their default values.
     */
    void loadConfig(
            ForgeConfigSpec.ConfigValue<List<? extends String>> configValue) {

        Map<String, String> defaultEntries = getItemStrings();
        List<String> fertilizerEntries = new ArrayList<>(configValue.get());

        Map<String, String> configEntries = new HashMap<>();
        ImmutableMap.Builder<ItemStack, Integer> fertilizerMap =
                ImmutableMap.builder();

        parseConfig(fertilizerEntries, fertilizerMap, configEntries);

        boolean updated = false;

        for (Entry<String, String> defaultEntry : defaultEntries.entrySet()) {
            if (!configEntries.containsKey(defaultEntry.getKey())) {
                fertilizerEntries.add(defaultEntry.getValue());
                updated = true;
            }
        }

        if (updated) {
            Collections.sort(fertilizerEntries);
            configValue.set(fertilizerEntries);

            configEntries.clear();
            fertilizerMap = ImmutableMap.builder();
            parseConfig(fertilizerEntries, fertilizerMap, configEntries);
        }

        fertilizer = new FertilizerConfig(fertilizerMap.build());
    }

    /**
     * Returns the default fertilizer entries for the Forge config definition.
     */
    List<String> getDefaultFertilizerEntries() {
        List<String> defaultEntries =
                new ArrayList<>(getItemStrings().values());

        Collections.sort(defaultEntries);
        return defaultEntries;
    }

    private void parseConfig(
            List<? extends String> fertilizerList,
            ImmutableMap.Builder<ItemStack, Integer> fertilizerMap,
            Map<String, String> configEntries) {

        for (String entry : fertilizerList) {
            String[] split = entry.split(";", 2);

            if (split.length < 2) {
                Log.error("Forestry failed to parse a fertilizer config entry.");
                continue;
            }

            String itemName = split[0];
            ItemStack fertilizerItem = ItemStackUtil.parseItemStackString(
                    itemName,
                    ItemStackUtil.WILDCARD_VALUE);

            if (fertilizerItem == null || fertilizerItem.isEmpty()) {
                Log.error(
                        "Forestry failed to parse a fertilizer config entry because the item does not exist.");
                continue;
            }

            String value = split[1];
            int fertilizerValue;

            try {
                fertilizerValue = Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                Log.error("Forestry failed to parse fertilizer value '{}'.", value);
                continue;
            }

            if (fertilizerValue > 0) {
                fertilizerMap.put(fertilizerItem, fertilizerValue);
            }

            configEntries.put(itemName, value);
        }
    }

    private Map<String, String> getItemStrings() {
        Map<String, String> itemStrings = new HashMap<>(fertilizers.size());

        for (Entry<ItemStack, Integer> entry : fertilizers.entrySet()) {
            String itemString = ItemStackUtil.getStringForItemStack(entry.getKey());

            if (itemString != null) {
                itemStrings.put(
                        itemString,
                        itemString + ";" + entry.getValue());
            }
        }

        return itemStrings;
    }

    private static class FertilizerConfig {

        private static final FertilizerConfig DUMMY =
                new FertilizerConfig(Collections.emptyMap());

        private final Map<ItemStack, Integer> fertilizers;

        private FertilizerConfig(Map<ItemStack, Integer> fertilizers) {
            this.fertilizers = fertilizers;
        }

        private int getFertilizeValue(ItemStack itemStack) {
            for (Entry<ItemStack, Integer> fertilizer : fertilizers.entrySet()) {
                ItemStack fertilizerStack = fertilizer.getKey();

                if (ItemStackUtil.isIdenticalItem(fertilizerStack, itemStack)) {
                    return fertilizer.getValue();
                }
            }

            return 0;
        }
    }
}

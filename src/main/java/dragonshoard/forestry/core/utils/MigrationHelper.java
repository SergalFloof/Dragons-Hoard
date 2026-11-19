package dragonshoard.forestry.core.utils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

import dragonshoard.forestry.core.config.Constants;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class MigrationHelper {

    private static final Map<String, String> blockRemappings = new HashMap<>();
    private static final Map<String, String> itemRemappings = new HashMap<>();
    private static final Map<String, String> tileRemappings = new HashMap<>();

    private static final Set<String> ignoredMappings = new HashSet<>();

    public static final Pattern underscores = Pattern.compile("_");

    static {
        // Greenhouse
        ignoredMappings.add("greenhouse.sprinkler");

        itemRemappings.put("greenhouse.plain", "greenhouse");
        blockRemappings.put("greenhouse.plain", "greenhouse");
        itemRemappings.put("greenhouse.gearbox", "greenhouse");
        blockRemappings.put("greenhouse.gearbox", "greenhouse");
        itemRemappings.put("greenhouse.control", "greenhouse");
        blockRemappings.put("greenhouse.control", "greenhouse");
        itemRemappings.put("greenhouse.fan", "climatiser");
        blockRemappings.put("greenhouse.fan", "climatiser");
        itemRemappings.put("greenhouse.heater", "climatiser");
        blockRemappings.put("greenhouse.heater", "climatiser");
        blockRemappings.put("greenhouse.dehumidifier", "climatiser");
        itemRemappings.put("greenhouse.dehumidifier", "climatiser");
        blockRemappings.put("greenhouse.humidifier", "climatiser");
        itemRemappings.put("greenhouse.humidifier", "climatiser");
        itemRemappings.put("greenhouse.dryer", "climatiser");
        blockRemappings.put("greenhouse.dryer", "climatiser");

        // Arboriculture
        itemRemappings.put("pile_dirt", "loam");
        blockRemappings.put("pile_dirt", "loam");
        itemRemappings.put("pile_wood", "wood_pile");
        blockRemappings.put("pile_wood", "wood_pile");
        blockRemappings.put("pile_ash", "ash_block_0");
        blockRemappings.put("ash_block", "ash_block_0");

        // Apiculture
        addTileRemappingName("Alveary", "alveary_plain");
        addTileRemappingName("Swarm", "hive_wild");
        addTileRemappingName("AlvearySwarmer", "alveary_swarmer");
        addTileRemappingName("AlvearyHeater", "alveary_heater");
        addTileRemappingName("AlvearyFan", "alveary_fan");
        addTileRemappingName("AlvearyHygro", "alveary_hygro");
        addTileRemappingName("AlvearyStabiliser", "alveary_stabiliser");
        addTileRemappingName("AlvearySieve", "alveary_sieve");
        addTileRemappingName("Candle", "candle");

        // Arboriculture
        addTileRemappingName("Sapling", "sapling");
        addTileRemappingName("Leaves", "leaves");
        addTileRemappingName("Pods", "pods");

        // Farming
        addTileRemappingName("Farm", "farm");
        addTileRemappingName("FarmGearbox", "farm_gearbox");
        addTileRemappingName("FarmHatch", "farm_hatch");
        addTileRemappingName("FarmValve", "farm_valve");
        addTileRemappingName("FarmControl", "farm_control");

        // Lepidopterology
        addTileRemappingName("Cocoon", "cocoon");

        // Sorting
        addTileRemappingName("GeneticFilter", "genetic_filter");
    }

    public static void addBlockName(String blockName) {
        add(blockName, blockRemappings);
    }

    public static void addItemName(String itemName) {
        add(itemName, itemRemappings);
    }

    public static void addTileName(String tileName) {
        add(tileName, tileRemappings);
    }

    private static void add(String name, Map<String, String> remappings) {
        String nameWithoutUnderscores =
                underscores.matcher(name).replaceAll("");

        if (!name.equals(nameWithoutUnderscores)
                && !remappings.containsKey(nameWithoutUnderscores)) {
            remappings.put(nameWithoutUnderscores, name);
        }
    }

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {

        // Block mappings
        for (MissingMappingsEvent.Mapping<Block> missingMapping :
                event.getMappings(ForgeRegistries.Keys.BLOCKS, Constants.MOD_ID)) {

            ResourceLocation oldId = missingMapping.getKey();
            String resourcePath = oldId.getPath();

            if (ignoredMappings.contains(resourcePath)) {
                missingMapping.ignore();
                continue;
            }

            String replacement = blockRemappings.get(resourcePath);

            if (replacement == null) {
                continue;
            }

            ResourceLocation newId =
                    new ResourceLocation(oldId.getNamespace(), replacement);

            Block remappedBlock = ForgeRegistries.BLOCKS.getValue(newId);

            if (remappedBlock != null && remappedBlock != Blocks.AIR) {
                missingMapping.remap(remappedBlock);
            }
        }

        // Item mappings
        for (MissingMappingsEvent.Mapping<Item> missingMapping :
                event.getMappings(ForgeRegistries.Keys.ITEMS, Constants.MOD_ID)) {

            ResourceLocation oldId = missingMapping.getKey();
            String resourcePath = oldId.getPath();

            if (ignoredMappings.contains(resourcePath)) {
                missingMapping.ignore();
                continue;
            }

            String replacement = itemRemappings.get(resourcePath);

            if (replacement == null) {
                continue;
            }

            ResourceLocation newId =
                    new ResourceLocation(oldId.getNamespace(), replacement);

            Item remappedItem = ForgeRegistries.ITEMS.getValue(newId);

            if (remappedItem != null && remappedItem != Items.AIR) {
                missingMapping.remap(remappedItem);
            }
        }
    }

    @Nullable
    public static String getRemappedTileName(String resourcePath) {
        String replacement = tileRemappings.get(resourcePath);

        if (replacement != null) {
            return Constants.MOD_ID + ":" + replacement;
        }

        return null;
    }

    private MigrationHelper() {
    }

    public static void addTileRemappingName(
            String oldName,
            String remappedName) {

        String uncapitalizedName = oldName.isEmpty()
                ? oldName
                : oldName.substring(0, 1).toLowerCase(Locale.ROOT)
                        + oldName.substring(1);

        tileRemappings.put(
                "dragonshoard.forestry." + uncapitalizedName,
                remappedName
        );
    }
}

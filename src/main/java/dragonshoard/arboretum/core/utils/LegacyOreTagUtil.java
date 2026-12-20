package dragonshoard.arboretum.core.utils;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.TagKey;

public final class LegacyOreTagUtil {

    private LegacyOreTagUtil() {
    }
    
    /**
     * Resolves a legacy OreDictionary name to its modern item tag.
     *
     * Unknown legacy names deliberately return null. Treating arbitrary names
     * as Forge tag paths creates plausible-looking but nonexistent tags and
     * silently breaks recipe matching.
     */
    @Nullable
    public static ResourceLocation getLegacyOreTag(String oreName) {
        if (oreName == null || oreName.isBlank()) {
            return null;
        }

        if (oreName.indexOf(':') >= 0) {
            return ResourceLocation.tryParse(oreName);
        }

        String tag = switch (oreName) {
            // Common Forge material and block tags.
            case "oreCopper" -> "forge:ores/copper";
            case "oreTin" -> "forge:ores/tin";
            case "oreApatite" -> "forge:ores/apatite";
            case "blockApatite" -> "forge:storage_blocks/apatite";
            case "blockCopper" -> "forge:storage_blocks/copper";
            case "blockTin" -> "forge:storage_blocks/tin";
            case "blockBronze" -> "forge:storage_blocks/bronze";
            case "blockCharcoal" -> "forge:storage_blocks/charcoal";
            case "gemApatite" -> "forge:gems/apatite";
            case "ingotCopper" -> "forge:ingots/copper";
            case "ingotTin" -> "forge:ingots/tin";
            case "ingotBronze" -> "forge:ingots/bronze";
            case "gearBronze" -> "forge:gears/bronze";
            case "gearCopper" -> "forge:gears/copper";
            case "gearTin" -> "forge:gears/tin";
            case "gearStone" -> "forge:gears/stone";
            case "dustAsh" -> "forge:dusts/ash";
            case "dustRedstone" -> "forge:dusts/redstone";
            case "gemDiamond" -> "forge:gems/diamond";
            case "gemQuartz" -> "forge:gems/quartz";
            case "ingotGold" -> "forge:ingots/gold";
            case "ingotIron" -> "forge:ingots/iron";
            case "blockCactus" -> "forge:cactus";

            // Wood, stone, glass and vanilla material groups.
            case "blockWool" -> "forge:wool";
            case "craftingTableWood" -> "forge:workbenches";
            case "treeSapling" -> "minecraft:saplings";
            case "logWood" -> "minecraft:logs";
            case "plankWood" -> "minecraft:planks";
            case "slabWood" -> "forge:slabs/wooden";
            case "fenceWood" -> "forge:fences/wooden";
            case "fenceGateWood" -> "forge:fence_gates/wooden";
            case "stairWood" -> "forge:stairs/wooden";
            case "doorWood" -> "forge:doors/wooden";
            case "trapdoorWood" -> "forge:trapdoors/wooden";
            case "treeLeaves" -> "forge:leaves";
            case "paneGlass" -> "forge:glass_panes";
            case "sand" -> "forge:sand";
            case "stickWood" -> "forge:rods/wooden";
            case "stone" -> "forge:stone";
            case "cobblestone" -> "forge:cobblestone";
            case "dirt" -> "forge:dirt";
            case "blockGlass" -> "forge:glass";
            case "chestWood" -> "forge:chests/wooden";
            case "leather" -> "forge:leather";
            case "sugarcane" -> "forge:crops/sugar_cane";
            case "slimeball" -> "forge:slimeballs";

            // Arboretum and cross-mod legacy groups. These tags provide stable
            // targets for datapacks and integrations to contribute their items.
            case "beeComb" -> "arboretum:bee_combs";
            case "dropRoyalJelly" -> "arboretum:drops/royal_jelly";
            case "dropHoneydew" -> "arboretum:drops/honeydew";
            case "itemPollen" -> "arboretum:pollen";
            case "dropHoney" -> "arboretum:drops/honey";
            case "itemBeeswax" -> "arboretum:beeswax";
            case "itemCharcoal" -> "arboretum:charcoal";
            case "brickPeat" -> "arboretum:bricks/peat";
            case "pulpWood" -> "forge:pulp/wood";
            case "cropCherry" -> "forge:crops/cherry";
            case "cropWalnut" -> "arboretum:crops/walnut";
            case "cropChestnut" -> "arboretum:crops/chestnut";
            case "cropLemon" -> "forge:crops/lemon";
            case "cropPlum" -> "forge:crops/plum";
            case "cropDate" -> "arboretum:crops/date";
            case "cropPapaya" -> "forge:crops/papaya";
            case "cropWheat" -> "forge:crops/wheat";
            case "cropPotato" -> "forge:crops/potato";
            case "cropCarrot" -> "forge:crops/carrot";
            case "fruitForestry" -> "arboretum:fruits";
            case "dyeBlack" -> "forge:dyes/black";
            case "dyeRed" -> "forge:dyes/red";
            case "dyeGreen" -> "forge:dyes/green";
            case "dyeBrown" -> "forge:dyes/brown";
            case "dyeBlue" -> "forge:dyes/blue";
            case "dyePurple" -> "forge:dyes/purple";
            case "dyeCyan" -> "forge:dyes/cyan";
            case "dyeLightGray" -> "forge:dyes/light_gray";
            case "dyeGray" -> "forge:dyes/gray";
            case "dyePink" -> "forge:dyes/pink";
            case "dyeLime" -> "forge:dyes/lime";
            case "dyeYellow" -> "forge:dyes/yellow";
            case "dyeLightBlue" -> "forge:dyes/light_blue";
            case "dyeMagenta" -> "forge:dyes/magenta";
            case "dyeOrange" -> "forge:dyes/orange";
            case "dyeWhite" -> "forge:dyes/white";
            default -> null;
        };

        if (tag != null) {
            return ResourceLocation.tryParse(tag);
        }

        // Support the conventional OreDictionary prefixes for materials not
        // explicitly listed above.
        String path = null;
        if (oreName.startsWith("ingot")) {
            path = "ingots/" + decapitalize(oreName.substring(5));
        } else if (oreName.startsWith("dust")) {
            path = "dusts/" + decapitalize(oreName.substring(4));
        } else if (oreName.startsWith("gem")) {
            path = "gems/" + decapitalize(oreName.substring(3));
        } else if (oreName.startsWith("ore")) {
            path = "ores/" + decapitalize(oreName.substring(3));
        } else if (oreName.startsWith("nugget")) {
            path = "nuggets/" + decapitalize(oreName.substring(6));
        } else if (oreName.startsWith("block")) {
            path = "storage_blocks/" + decapitalize(oreName.substring(5));
        } else if (oreName.startsWith("crop")) {
            path = "crops/" + decapitalize(oreName.substring(4));
        }

        return path == null ? null : new ResourceLocation("forge", path);
    }

    private static String decapitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }
        return Character.toLowerCase(value.charAt(0)) + value.substring(1);
    }
}
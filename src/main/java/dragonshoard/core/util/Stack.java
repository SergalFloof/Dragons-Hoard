package dragonshoard.core.util;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.utils.Log;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class Stack {
    private final String name;
    private final int meta;

    public Stack(String name, int meta) {
        this.name = name;
        this.meta = meta;
    }

    public static List<Stack> parseStackStrings(String itemStackStrings, int missingMetaValue) {
        String[] parts = itemStackStrings.split("(\\s*;\\s*)+");
        return parseStackStrings(parts, missingMetaValue);
    }

    public static List<Stack> parseStackStrings(String[] parts, int missingMetaValue) {
        List<Stack> stacks = new ArrayList<>();

        for (String itemStackString : parts) {
            Stack stack = parseStackString(itemStackString, missingMetaValue);
            if (stack != null) {
                stacks.add(stack);
            }
        }

        return stacks;
    }

    @Nullable
    public static Stack parseStackString(String stackString, int missingMetaValue) {
        stackString = stackString.trim();

        if (stackString.isEmpty()) {
            return null;
        }

        String[] parts = stackString.split(":+");

        if (parts.length != 2 && parts.length != 3) {
            Log.warning("Stack string (" + stackString
                    + ") isn't formatted properly. Suitable formats are "
                    + "<modId>:<name>, <modId>:<name>:<meta> or "
                    + "<modId>:<name>:*, e.g. IC2:blockWall:*");
            return null;
        }

        String name = parts[0] + ':' + parts[1];
        int meta;

        if (parts.length == 2) {
            meta = missingMetaValue;
        } else {
            try {
                meta = parts[2].equals("*")
                        ? 32767
                        : NumberFormat.getIntegerInstance().parse(parts[2]).intValue();
            } catch (ParseException e) {
                Log.warning("ItemStack string (" + stackString
                        + ") has improperly formatted metadata. Suitable metadata "
                        + "are integer values or *.");
                return null;
            }
        }

        return new Stack(name, meta);
    }

    @Nullable
    public Item getItem() {
        Item item = BuiltInRegistries.ITEM.get(
                ResourceLocation.tryParse(name));

        if (item == null || item == net.minecraft.world.item.Items.AIR
                && !name.equals("minecraft:air")) {
            Log.warning("Failed to find item for (" + name + ") in the Minecraft registry.");
            return null;
        }

        return item;
    }

    @Nullable
    public Block getBlock() {
        ResourceLocation id = ResourceLocation.tryParse(name);
        if (id == null) {
            Log.warning("Failed to find block for (" + name + ") in the Minecraft registry.");
            return null;
        }

        Block block = BuiltInRegistries.BLOCK.get(id);

        if (block == null || block == net.minecraft.world.level.block.Blocks.AIR
                && !name.equals("minecraft:air")) {
            Log.warning("Failed to find block for (" + name + ") in the Minecraft registry.");
            return null;
        }

        return block;
    }

    public int getMeta() {
        return meta;
    }
}

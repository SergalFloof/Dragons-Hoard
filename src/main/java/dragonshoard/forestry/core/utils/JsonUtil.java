
package dragonshoard.forestry.core.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.common.util.JsonUtils;

public final class JsonUtil {

    private JsonUtil() {
    }

    public static ItemStack deserializeItemStack(JsonObject object, ItemStack fallback) {
        return deserializeItemStack(object, fallback, false);
    }

    public static ItemStack deserializeItemStack(
            JsonObject object,
            ItemStack fallback,
            boolean logError) {

        if (!object.has("item")) {
            if (logError) {
                Log.error("Unsupported icon type, currently only items are supported (add 'item' key)");
            }
            return fallback;
        }

        try {
            ResourceLocation itemId = new ResourceLocation(object.get("item").getAsString());
            Item item = BuiltInRegistries.ITEM.getOptional(itemId)
                    .orElseThrow(() -> new JsonSyntaxException("Unknown item: " + itemId));

            ItemStack stack = new ItemStack(item, 1);

            int meta = object.has("data")
                    ? object.get("data").getAsInt()
                    : 0;

            // Legacy metadata has no direct equivalent for modern item stacks.
            // Damageable items use the value as damage.
            if (meta > 0 && item.canBeDepleted()) {
                stack.setDamageValue(meta);
            }

            if (object.has("nbt")) {
                CompoundTag tag = JsonUtils.readNBT(object, "nbt");
                if (tag != null) {
                    stack.setTag(tag);
                }
            }

            return stack;

        } catch (JsonSyntaxException | IllegalArgumentException e) {
            if (logError) {
                Log.trace("Failed to parse item.", e);
            }
            return fallback;
        }
    }
}

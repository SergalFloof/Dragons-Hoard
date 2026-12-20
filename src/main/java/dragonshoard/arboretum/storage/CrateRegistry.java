
package dragonshoard.arboretum.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.storage.ICrateRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.registries.ForgeRegistries;

public class CrateRegistry implements ICrateRegistry {

    private final List<CrateDefinition> crates = new ArrayList<>();
    private final List<String> rejectedTags = new ArrayList<>();
    private final List<ItemStack> rejectedItems = new ArrayList<>();

    @Override
    public void registerCrate(String tagName) {
        if (tagName == null || tagName.isBlank()
                || rejectedTags.contains(tagName)) {
            return;
        }

        ResourceLocation tagLocation = ResourceLocation.tryParse(tagName);

        if (tagLocation == null) {
            return;
        }

        for (CrateDefinition definition : crates) {
            if (tagName.equals(definition.tagName())) {
                return;
            }
        }

        crates.add(new CrateDefinition(tagName, ItemStack.EMPTY));
    }

    @Override
    public void registerCrate(Block block) {
        if (block != null) {
            registerCrate(new ItemStack(block));
        }
    }

    @Override
    public void registerCrate(Item item) {
        if (item != null) {
            registerCrate(new ItemStack(item));
        }
    }

    @Override
    public void registerCrate(ItemStack stack) {
        if (stack == null || stack.isEmpty() || isBlacklisted(stack)) {
            return;
        }

        for (CrateDefinition definition : crates) {
            if (definition.tagName() == null
                    && ItemStack.isSameItemSameTags(
                            definition.stack(), stack)) {
                return;
            }
        }

        crates.add(new CrateDefinition(null, stack.copy()));
    }

    @Override
    public void blacklistCrate(ItemStack stack) {
        if (stack != null && !stack.isEmpty()) {
            rejectedItems.add(stack.copy());
        }
    }

    public void blacklistTag(String tagName) {
        if (tagName != null && !tagName.isBlank()) {
            rejectedTags.add(tagName);
            crates.removeIf(definition ->
                    tagName.equals(definition.tagName()));
        }
    }

    private boolean isBlacklisted(ItemStack stack) {
        for (ItemStack rejected : rejectedItems) {
            if (ItemStack.isSameItemSameTags(rejected, stack)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns an immutable view of the registered crate definitions.
     */
    public List<CrateDefinition> getCrates() {
        return Collections.unmodifiableList(crates);
    }

    /**
     * Resolves an item tag into its first available item stack.
     * Returns ItemStack.EMPTY if the tag has no registered items.
     */
    @Nullable
    public ItemStack getTagStack(String tagName) {
        ResourceLocation location = ResourceLocation.tryParse(tagName);

        if (location == null) {
            return null;
        }

        TagKey<Item> tag = TagKey.create(Registries.ITEM, location);

        return ForgeRegistries.ITEMS.tags()
                .getTag(tag)
                .stream()
                .findFirst()
                .map(ItemStack::new)
                .orElse(ItemStack.EMPTY);
    }

    public record CrateDefinition(
            @Nullable String tagName,
            ItemStack stack
    ) {
        public CrateDefinition {
            stack = stack.copy();
        }

        @Override
        public ItemStack stack() {
            return stack.copy();
        }
    }
}

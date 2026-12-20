
package dragonshoard.arboretum.core.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.apiculture.items.BeeMiscItems;
import dragonshoard.arboretum.botany.items.BotanyItems;
import dragonshoard.arboretum.botany.items.CeramicItems;
import dragonshoard.arboretum.factory.items.FactoryItems;
import dragonshoard.arboretum.genetics.item.GeneticsItems;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ItemMisc extends ItemCore {

    private final IItemMiscProvider[] items;

    public ItemMisc(
            IItemMiscProvider[] items,
            String name
    ) {
        super(name);
        this.items = items;
    }

    public ItemMisc(IItemMiscProvider[] items) {
        this(items, "misc");
    }

    /**
     * Compatibility constructors for modules that still supply a creative tab.
     * The tab is managed by the creative-tab registry, not by this item.
     */
    public ItemMisc(
            Supplier<? extends CreativeModeTab> tab,
            IItemMiscProvider[] items,
            String name
    ) {
        super(name);
        this.items = items;
    }

    public ItemMisc(
            Supplier<? extends CreativeModeTab> tab,
            IItemMiscProvider[] items
    ) {
        this(tab, items, "misc");
    }

    /**
     * Compatibility constructor for existing callers that already have a tab.
     */
    public ItemMisc(
            CreativeModeTab tab,
            IItemMiscProvider[] items,
            String name
    ) {
        this(() -> tab, items, name);
    }

    public ItemMisc(
            CreativeModeTab tab,
            IItemMiscProvider[] items
    ) {
        this(() -> tab, items, "misc");
    }

    private IItemMiscProvider getItem(int damage) {
        if (damage < 0 || damage >= items.length) {
            return items[0];
        }

        return items[damage];
    }

    public ItemStack getStack(IItemMiscProvider type, int size) {
        ItemStack stack = new ItemStack(this, size);
        stack.setDamageValue(type.ordinal());
        return stack;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        IItemMiscProvider item = getItem(stack.getDamageValue());
        List<String> information = new ArrayList<>();
        item.addInformation(information);

        for (String line : information) {
            tooltip.add(Component.literal(line));
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        // Botany's gardening materials share one item and select their
        // individual models through the botany_misc item predicate.
        if (items.length > 0 && items[0] instanceof BotanyItems) {
            manager.registerItemModel(item, 0, "botany_misc");
            return;
        }

        // Ceramic mortar is the only active variant in ceramic_misc.
        // Use the registered item's root model so Forge discovers and bakes it.
        if (items.length > 0 && items[0] instanceof CeramicItems) {
            manager.registerItemModel(item, 0);
            return;
        }

        // Genetics materials share one registered Item. Their damage
        // values select the matching model through genetics_variant.
        if (items.length > 0 && items[0] instanceof GeneticsItems) {
            manager.registerItemModel(item, 0);
            return;
        }

        // Factory and apiculture misc items share one registered Item.
        // Select their metadata variants through a single root model and
        // the arboretum:misc_variant item property.
        if (items.length > 0
                && (items[0] instanceof FactoryItems
                        || items[0] instanceof BeeMiscItems)) {
            manager.registerItemModel(item, 0);
            return;
        }

        for (IItemMiscProvider type : items) {
            manager.registerItemModel(
                    item,
                    type.ordinal(),
                    "item/misc/" + type.getModelPath()
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        IItemMiscProvider item = getItem(stack.getDamageValue());
        return Component.literal(item.getDisplayName(stack));
    }
}

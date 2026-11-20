package dragonshoard.forestry.core.items;

import dragonshoard.forestry.api.core.IModelManager;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ItemMisc extends ItemCore {

    private final CreativeModeTab creativeTab;
    private final IItemMiscProvider[] items;

    public ItemMisc(CreativeModeTab tab, IItemMiscProvider[] items, String name) {
        super(name);
        this.creativeTab = tab;
        this.items = items;
    }

    public ItemMisc(CreativeModeTab tab, IItemMiscProvider[] items) {
        this(tab, items, "misc");
    }

    @Override
    public void fillItemCategory(CreativeModeTab tab, NonNullList<ItemStack> stacks) {
        if (tab == this.creativeTab) {
            for (IItemMiscProvider item : this.items) {
                if (item.isActive()) {
                    stacks.add(getStack(item, 1));
                }
            }
        }
    }

    private IItemMiscProvider getItem(int damage) {
        if (damage < 0 || damage >= this.items.length) {
            return this.items[0];
        }

        return this.items[damage];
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
        for (IItemMiscProvider type : items) {
            manager.registerItemModel(
                    item,
                    type.ordinal(),
                    "misc/" + type.getModelPath()
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        IItemMiscProvider item = getItem(stack.getDamageValue());
        return Component.literal(item.getDisplayName(stack));
    }
}
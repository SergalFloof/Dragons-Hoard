
package dragonshoard.binnie.extratrees.items;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.items.IItemMiscProvider;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ItemETFood extends Item implements IItemModelRegister {

    static final IItemMiscProvider[] items = Food.VALUES;

    private static final int MINIMUM_USE_DURATION = 8;

    public ItemETFood() {
        super(new Item.Properties().stacksTo(64));
    }

    private IItemMiscProvider getItem(int damage) {
        if (damage < 0 || damage >= items.length) {
            return items[0];
        }

        return items[damage];
    }

    private Food getFood(ItemStack itemStack) {
        int damage = TileEntityMetadata.getItemDamage(itemStack);

        if (damage < 0 || damage >= Food.VALUES.length) {
            damage = 0;
        }

        return Food.VALUES[damage];
    }

    public ItemStack getStack(IItemMiscProvider type, int size) {
        ItemStack stack = new ItemStack(this, size);
        TileEntityMetadata.setItemDamage(stack, type.ordinal());
        return stack;
    }

    public void addCreativeVariants(List<ItemStack> items) {
        for (IItemMiscProvider item : ItemETFood.items) {
            if (item.isActive()) {
                items.add(this.getStack(item, 1));
            }
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        IItemMiscProvider item = this.getItem(
                TileEntityMetadata.getItemDamage(stack)
        );

        return Component.literal(item.getDisplayName(stack));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            net.minecraft.world.item.TooltipFlag flag
    ) {
        IItemMiscProvider item = this.getItem(
                TileEntityMetadata.getItemDamage(stack)
        );

        List<String> information = new ArrayList<>();
        item.addInformation(information);

        for (String line : information) {
            tooltip.add(Component.literal(line));
        }
    }

    @Override
    public FoodProperties getFoodProperties(
            ItemStack stack,
            @Nullable LivingEntity entity
    ) {
        int hunger = this.getFood(stack).getHealth();

        return new FoodProperties.Builder()
                .nutrition(hunger)
                .saturationMod(hunger / 10.0F)
                .build();
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return MINIMUM_USE_DURATION
                + this.getFood(stack).getHealth() * 2;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        // The modern ModelManager currently supports one model per item.
        // The individual food models will need item model overrides.
        manager.registerItemModel(
                item,
                0,
                "foods/" + Food.VALUES[0].getModelPath()
        );
    }
}

package dragonshoard.forestry.core.items;

import java.util.Locale;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.registration.ItemRegistration;

public class ItemFruit extends ItemForestry implements IItemModelRegister {

    private static final String FRUIT_TAG = "ForestryFruit";

    public enum EnumFruit {
        CHERRY(OreDictUtil.CROP_CHERRY),
        WALNUT(OreDictUtil.CROP_WALNUT),
        CHESTNUT(OreDictUtil.CROP_CHESTNUT),
        LEMON(OreDictUtil.CROP_LEMON),
        PLUM(OreDictUtil.CROP_PLUM),
        DATES(OreDictUtil.CROP_DATE),
        PAPAYA(OreDictUtil.CROP_PAPAYA);

        public static final EnumFruit[] VALUES = values();

        private final String oreDict;

        EnumFruit(String oreDict) {
            this.oreDict = oreDict;
        }

        public ItemStack getStack() {
            return getStack(1);
        }

        public ItemStack getStack(int amount) {
            return ItemFruit.createStack(this, amount);
        }

        public String getOreDict() {
            return oreDict;
        }

        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public ItemFruit() {
        super(new Item.Properties().food(
                new FoodProperties.Builder()
                        .nutrition(1)
                        .saturationMod(0.2F)
                        .build()));
    }

    /**
     * Creates a stack of the requested fruit variant.
     *
     * Minecraft 1.20.1 no longer supports the old metadata-based
     * ItemStack constructor, so the variant is stored in the stack's tag.
     */
    public static ItemStack createStack(EnumFruit fruit, int amount) {
        ItemStack stack = new ItemStack(
                ItemRegistration.FRUITS.get(),
                amount
        );

        stack.getOrCreateTag().putString(
                FRUIT_TAG,
                fruit.getSerializedName()
        );

        stack.getOrCreateTag().putInt(
                "CustomModelData",
                fruit.ordinal() + 1
        );

        return stack;
    }

    /**
     * Returns the fruit variant stored on the stack.
     * Unmarked stacks default to cherries for compatibility.
     */
    public static EnumFruit getFruit(ItemStack stack) {
        if (stack.isEmpty()) {
            return EnumFruit.CHERRY;
        }

        CompoundTag tag = stack.getTag();

        if (tag == null || !tag.contains(FRUIT_TAG)) {
            return EnumFruit.CHERRY;
        }

        String name = tag.getString(FRUIT_TAG);

        for (EnumFruit fruit : EnumFruit.VALUES) {
            if (fruit.getSerializedName().equals(name)) {
                return fruit;
            }
        }

        return EnumFruit.CHERRY;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                getDescriptionId(stack) + "." + getFruit(stack).getSerializedName()
        );
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        return super.getDescriptionId();
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        // All fruit variants share one item in 1.20.1. The CustomModelData
        // tag selects the appropriate model through fruits.json overrides.
        manager.registerItemModel(item, 0, "fruits");
    }
}
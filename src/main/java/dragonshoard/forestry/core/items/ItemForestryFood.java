package dragonshoard.forestry.core.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

public class ItemForestryFood extends ItemForestry implements IItemModelRegister {

    private boolean isDrink = false;

    public ItemForestryFood(int heal) {
        this(heal, 0.6F);
    }

    public ItemForestryFood(int heal, float saturation) {
        super(new Item.Properties().food(
                new FoodProperties.Builder()
                        .nutrition(heal)
                        .saturationMod(saturation)
                        .build()
        ));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return isDrink ? UseAnim.DRINK : UseAnim.EAT;
    }

    public ItemForestryFood setIsDrink() {
        isDrink = true;
        return this;
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }
    
    protected ItemForestryFood(FoodProperties foodProperties) {
        super(new Item.Properties().food(foodProperties));
    }
}
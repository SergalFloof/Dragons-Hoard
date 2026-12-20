
package dragonshoard.arboretum.core.items;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;

public class ItemForestryFood extends ItemForestry {

    private boolean isDrink = false;

    public ItemForestryFood(int heal) {
        this(heal, 0.6F);
    }

    public ItemForestryFood(int heal, float saturation) {
        super(new Properties().food(
                new FoodProperties.Builder()
                        .nutrition(heal)
                        .saturationMod(saturation)
                        .build()
        ));
    }

    protected ItemForestryFood(FoodProperties foodProperties) {
        super(new Properties().food(foodProperties));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return isDrink ? UseAnim.DRINK : UseAnim.EAT;
    }

    public ItemForestryFood setIsDrink() {
        isDrink = true;
        return this;
    }
}

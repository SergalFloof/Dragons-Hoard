package dragonshoard.arboretum.food.items;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.ItemForestryFood;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemAmbrosia extends ItemForestryFood {

    public ItemAmbrosia() {
        super(
                new FoodProperties.Builder()
                        .nutrition(Constants.FOOD_AMBROSIA_HEAL)
                        .saturationMod(0.6F)
                        .alwaysEat()
                        .effect(
                                () -> new MobEffectInstance(
                                        MobEffects.REGENERATION,
                                        40,
                                        0
                                ),
                                1.0F
                        )
                        .build()
        );
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return true;
    }
}
package dragonshoard.arboretum.core.items;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.modules.IModuleLifecycle;
import dragonshoard.arboretum.core.utils.RecipeUtil;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class ModuleItems implements IModuleLifecycle {


    @Override
    public void init() {
    }

    @Override
    public void postInit() {
        RecipeUtil recipeUtil = new RecipeUtil(Constants.MOD_ID);

        ItemStack fieldKit = new ItemStack(ItemRegistration.FIELD_KIT.get());
        fieldKit.setDamageValue(63);

        recipeUtil.addRecipe(
                "field_kit",
                fieldKit,
                "g  ",
                " is",
                " pi",
                'g', Blocks.GLASS_PANE,
                'i', Items.IRON_INGOT,
                'p', Items.PAPER,
                's', Items.INK_SAC
        );
    }
}
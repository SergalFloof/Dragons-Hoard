package dragonshoard.forestry.core.items;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.forestry.core.utils.RecipeUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class ModuleItems implements IModuleLifecycle {

    @Override
    public void preInit() {
        BinnieCore.setFieldKit(new ItemFieldKit());
        BinnieCore.getBinnieProxy().registerItem(BinnieCore.getFieldKit());

        BinnieCore.setGenesis(new ItemGenesis());
        BinnieCore.getBinnieProxy().registerItem(BinnieCore.getGenesis());
    }

    @Override
    public void init() {
    }

    @Override
    public void postInit() {
        RecipeUtil recipeUtil = new RecipeUtil(Constants.CORE_MOD_ID);

        ItemStack fieldKit = new ItemStack(BinnieCore.getFieldKit());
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

package dragonshoard.forestry.arboriculture;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import dragonshoard.forestry.api.arboriculture.ICharcoalManager;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.arboriculture.charcoal.CharcoalManager;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.registration.BlockRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.CHARCOAL,
        name = "Charcoal",
        author = "Nedelosk",
        url = Constants.URL,
        unlocalizedDescription = "for.module.charcoal.description"
)
public class ModuleCharcoal extends BlankForestryModule {

    @Override
    public void setupAPI() {
        TreeManager.charcoalManager = new CharcoalManager();
    }

    @Override
    public void registerItemsAndBlocks() {
        // Blocks and their items are registered through BlockRegistration.
    }

    @Override
    public void postInit() {
        ICharcoalManager manager = TreeManager.charcoalManager;

        if (manager == null) {
            return;
        }

        manager.registerWall(Blocks.CLAY, 3);
        manager.registerWall(BlockRegistration.LOAM.get(), 4);
        manager.registerWall(Blocks.END_STONE, 6);
        manager.registerWall(Blocks.END_STONE_BRICKS, 6);
        manager.registerWall(Blocks.DIRT, 2);
        manager.registerWall(Blocks.GRAVEL, 1);
        manager.registerWall(Blocks.NETHERRACK, 3);
        manager.registerWall(ModuleCore.getBlocks().ashBrick, 5);
    }

    @Override
    public void registerRecipes() {
        Block woodPile = BlockRegistration.WOOD_PILE.get();
        Block decorativeWoodPile =
                BlockRegistration.WOOD_PILE_DECORATIVE.get();
        Block charcoal = BlockRegistration.CHARCOAL.get();
        Block loam = BlockRegistration.LOAM.get();

        ItemRegistryCore coreItems = ModuleCore.getItems();

        // Wood pile
        RecipeUtil.addShapelessRecipe(
                "wood_pile",
                new ItemStack(woodPile),
                OreDictUtil.LOG_WOOD,
                OreDictUtil.LOG_WOOD,
                OreDictUtil.LOG_WOOD,
                OreDictUtil.LOG_WOOD
        );

        RecipeUtil.addShapelessRecipe(
                "wood_pile_decorative",
                new ItemStack(woodPile),
                decorativeWoodPile
        );

        RecipeUtil.addShapelessRecipe(
                "decorative_wood_pile",
                new ItemStack(decorativeWoodPile),
                woodPile
        );

        // Charcoal block
        RecipeUtil.addRecipe(
                "charcoal_block",
                charcoal,
                "###",
                "###",
                "###",
                '#', new ItemStack(Items.CHARCOAL)
        );

        RecipeUtil.addShapelessRecipe(
                "charcoal",
                new ItemStack(Items.CHARCOAL, 9),
                charcoal
        );

        // Loam
        RecipeUtil.addShapelessRecipe(
                "loam",
                new ItemStack(loam, 4),
                Items.CLAY_BALL,
                coreItems.compost,
                Items.CLAY_BALL,
                OreDictUtil.SAND,
                Items.CLAY_BALL,
                OreDictUtil.SAND,
                Items.CLAY_BALL,
                coreItems.compost,
                Items.CLAY_BALL
        );
    }
}

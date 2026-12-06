
package dragonshoard.forestry.lepidopterology;

import java.util.Set;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.ICarpenterManager;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.lepidopterology.items.ItemMothDatabase;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.binnie.extratrees.ExtraTrees;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.MOTH_DATABASE,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        name = "Database",
        unlocalizedDescription = "extratrees.module.database.moth"
)
public class ModuleMothDatabase extends BlankForestryModule {

    public static Item itemDictionaryLepi;

    @Override
    public void registerItemsAndBlocks() {
        itemDictionaryLepi = new ItemMothDatabase();
        ExtraTrees.proxy.registerItem(itemDictionaryLepi);

        // The item must also be included in the forge:binnie_database item tag.
        // This replaces the old OreDictionary registration.
    }

    @Override
    public void doInit() {
        ICarpenterManager carpenterManager =
                RecipeManagers.carpenterManager;

        FluidStack water = new FluidStack(
                Fluids.WATER,
                2000
        );

        carpenterManager.addRecipe(
                100,
                water,
                ItemStack.EMPTY,
                new ItemStack(itemDictionaryLepi),
                "X#X",
                "YEY",
                "RDR",
                '#', Blocks.GLASS_PANE,
                'X', Items.GOLD_INGOT,
                'Y', "ingotBronze",
                'R', Items.REDSTONE,
                'D', Items.DIAMOND,
                'E', Items.EMERALD
        );
    }

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.EXTRA_TREES_MOD_ID,
                        ExtraTreesModuleUIDs.CORE
                ),
                new ResourceLocation(
                        "forestry",
                        "lepidopterology"
                )
        );
    }
}

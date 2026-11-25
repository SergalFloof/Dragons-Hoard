
package dragonshoard.binnie.extratrees.modules;

import java.util.Set;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.BlockMachine;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.registration.ItemRegistration;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryRecipeManager;
import dragonshoard.binnie.extratrees.machines.distillery.recipes.DistilleryRecipeManager;
import dragonshoard.binnie.extratrees.machines.fruitpress.recipes.FruitPressRecipeManager;
import dragonshoard.binnie.extratrees.machines.lumbermill.recipes.LumbermillRecipeManager;
import dragonshoard.forestry.api.arboriculture.recipes.ExtraTreesRecipeManager;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.MACHINES,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        name = "Machines",
        unlocalizedDescription = "extratrees.module.machines"
)
public class ModuleMachine extends BlankForestryModule {

    public static BlockMachine blockMachine;

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.MOD_ID,
                        ForestryModuleUids.CORE
                ),
                new ResourceLocation(
                        Constants.EXTRA_TREES_MOD_ID,
                        ExtraTreesModuleUIDs.CORE
                )
        );
    }

    @Override
    public void setupAPI() {
        ExtraTreesRecipeManager.breweryManager =
                new BreweryRecipeManager();

        ExtraTreesRecipeManager.lumbermillManager =
                new LumbermillRecipeManager();

        ExtraTreesRecipeManager.fruitPressManager =
                new FruitPressRecipeManager();

        ExtraTreesRecipeManager.distilleryManager =
                new DistilleryRecipeManager();
    }

    @Override
    public void registerItemsAndBlocks() {
    	MachineGroup machineGroup = new MachineGroup(
    	        Constants.EXTRA_TREES_MOD_ID,
    	        ExtraTrees.instance.getProxy(),
    	        "machine",
    	        "machine",
    	        ExtraTreeMachine.values()
    	);

        blockMachine = machineGroup.getBlock();

        // Machine rendering still needs its own renderer migration.
    }

    @Override
    public void doInit() {
        RecipeUtil recipeUtil =
                new RecipeUtil(Constants.EXTRA_TREES_MOD_ID);

        // Lumbermill
        recipeUtil.addRecipe(
                "lumbermill",
                ExtraTreeMachine.Lumbermill.get(1),
                "gAg",
                "GsG",
                "gPg",
                'G', Blocks.GLASS,
                'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                'A', Items.IRON_AXE,
                's', ItemRegistration.STURDY_CASING.get(),
                'P', "gearBronze"
        );

        // Fruit press
        recipeUtil.addRecipe(
                "press",
                ExtraTreeMachine.Press.get(1),
                "iGi",
                "tSt",
                "tPt",
                'i', "ingotIron",
                'G', Blocks.GLASS,
                't', "ingotTin",
                'S', ItemRegistration.STURDY_CASING.get(),
                'P', "gearBronze"
        );

        // Brewery
        recipeUtil.addRecipe(
                "brewery",
                ExtraTreeMachine.BREWERY.get(1),
                "bGb",
                "iSi",
                "bPb",
                'i', "ingotIron",
                'G', Blocks.GLASS,
                'b', "gearBronze",
                'S', ItemRegistration.STURDY_CASING.get(),
                'P', "gearBronze"
        );

        // Distillery
        recipeUtil.addRecipe(
                "distillery",
                ExtraTreeMachine.Distillery.get(1),
                "rGr",
                "iSi",
                "rPr",
                'i', "ingotIron",
                'G', Blocks.GLASS,
                'r', "dustRedstone",
                'S', ItemRegistration.STURDY_CASING.get(),
                'P', "gearBronze"
        );

        if (dragonshoard.forestry.api.core.ForestryAPI.moduleManager
                .isModuleEnabled(
                        Constants.EXTRA_TREES_MOD_ID,
                        ExtraTreesModuleUIDs.CARPENTRY
                )) {

            // Woodworker
            recipeUtil.addRecipe(
                    "woodworker",
                    ExtraTreeMachine.Woodworker.get(1),
                    "wGw",
                    "GsG",
                    "ggg",
                    'G', Blocks.GLASS,
                    'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                    'w', "plankWood",
                    's', ItemRegistration.IMPREGNATED_CASING.get()
            );

            // Panelworker
            recipeUtil.addRecipe(
                    "panelworker",
                    ExtraTreeMachine.Panelworker.get(1),
                    "wGw",
                    "GsG",
                    "ggg",
                    'G', Blocks.GLASS,
                    'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                    'w', "slabWood",
                    's', ItemRegistration.IMPREGNATED_CASING.get()
            );

            // Glassworker
            recipeUtil.addRecipe(
                    "glassworker",
                    ExtraTreeMachine.Glassworker.get(1),
                    "wGw",
                    "GsG",
                    "ggg",
                    'G', Blocks.GLASS,
                    'g', ExtraTreeItems.PROVEN_GEAR.get(1),
                    'w', Blocks.GLASS,
                    's', ItemRegistration.IMPREGNATED_CASING.get()
            );
        }
    }
}

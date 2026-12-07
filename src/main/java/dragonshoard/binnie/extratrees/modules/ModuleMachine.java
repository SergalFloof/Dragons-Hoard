
package dragonshoard.binnie.extratrees.modules;

import java.util.Set;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.BlockMachine;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.forestry.factory.recipes.BreweryRecipeManager;
import dragonshoard.forestry.factory.recipes.DistilleryRecipeManager;
import dragonshoard.forestry.factory.recipes.FruitPressRecipeManager;
import dragonshoard.forestry.factory.recipes.LumbermillRecipeManager;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.forestry.factory.FactoryMachine;
import dragonshoard.forestry.api.arboriculture.recipes.ExtraTreesRecipeManager;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;

import net.minecraft.resources.ResourceLocation;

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
    	        FactoryMachine.values()
    	);

        blockMachine = machineGroup.getBlock();

        // Machine rendering still needs its own renderer migration.
    }

   
}

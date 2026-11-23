
package dragonshoard.binnie.extratrees.modules;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import dragonshoard.forestry.modules.BlankForestryModule;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

@ForestryModule(
        moduleID = ExtraTreesModuleUIDs.KITCHEN,
        containerID = Constants.EXTRA_TREES_MOD_ID,
        name = "Kitchen",
        unlocalizedDescription = "extratrees.module.kitchen"
)
public class ModuleKitchen extends BlankForestryModule {

    public static Block blockKitchen = Blocks.AIR;

    @Override
    public void registerItemsAndBlocks() {
        // TODO implement kitchen
        /*
        final MachineGroup machineGroup = new MachineGroup(
                ExtraTrees.instance,
                "kitchen",
                "kitchen",
                KitchenMachine.values()
        );
        machineGroup.setCreativeTab(Tabs.tabArboriculture);
        machineGroup.customRenderer = false;
        blockKitchen = machineGroup.getBlock();
        */
    }
}

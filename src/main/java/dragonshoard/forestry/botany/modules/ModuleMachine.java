package dragonshoard.forestry.botany.modules;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.BlockMachine;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.MachineGroup;

import java.util.Set;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.machines.BotanyMachine;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.factory.items.FactoryItems;
import dragonshoard.forestry.registration.ItemRegistration;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

@ForestryModule(
        moduleID = BotanyModuleUIDs.MACHINES,
        containerID = Constants.ASSETS,
        name = "Machines",
        unlocalizedDescription = "botany.module.machines"
)
public class ModuleMachine extends BlankForestryModule {

    public static BlockMachine blockMachine;

    public ModuleMachine() {
        super();
    }

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.ASSETS,
                        ForestryModuleUids.CORE
                ),
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        BotanyModuleUIDs.CORE
                )
        );
    }

    @Override
    public void registerItemsAndBlocks() {
        MachineGroup machineGroup = new MachineGroup(
                Constants.MOD_ID,
                Botany.instance.getProxy(),
                "machine",
                "machine",
                BotanyMachine.values()
        );

        blockMachine = machineGroup.getBlock();
    }

    @Override
    public void doInit() {
    	RecipeUtil recipeUtil = new RecipeUtil(Constants.MOD_ID);

        ItemStack tileworkerBase = FactoryItems.PROVEN_GEAR.get(1);

        ItemStack tileworker = new ItemStack(blockMachine);
        ItemMachine.setMachineType(
                tileworker,
                BotanyMachine.Tileworker.ordinal()
        );

        recipeUtil.addRecipe(
                "tileworker",
                tileworker,
                "wGw",
                "GsG",
                "ggg",
                'G', Blocks.GLASS,
                'g', tileworkerBase,
                'w', Items.CLAY_BALL,
                's', ItemRegistration.IMPREGNATED_CASING.get()
        );
    }
}
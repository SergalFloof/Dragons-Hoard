package dragonshoard.forestry.botany.modules;


import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.BlockMachine;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.core.util.RecipeUtil;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.machines.BotanyMachine;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.registration.ItemRegistration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.registries.ForgeRegistries;

@ForestryModule(
        moduleID = BotanyModuleUIDs.MACHINES,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Machines",
        unlocalizedDescription = "botany.module.machines"
)
public class ModuleMachine extends BlankModule {

    public static BlockMachine blockMachine;

    public ModuleMachine() {
        super(Constants.BOTANY_MOD_ID, BotanyModuleUIDs.CORE);
    }

    @Override
    public void registerItemsAndBlocks() {
        MachineGroup machineGroup = new MachineGroup(
                Botany.instance,
                "machine",
                "machine",
                BotanyMachine.values()
        );

        blockMachine = machineGroup.getBlock();
    }

    @Override
    public void doInit() {
        RecipeUtil recipeUtil = new RecipeUtil(Constants.BOTANY_MOD_ID);

        ItemStack tileworkerBase;

        Item provenGear = ForgeRegistries.ITEMS.getValue(
                new ResourceLocation(
                        Constants.EXTRA_TREES_MOD_ID,
                        "proven_gear"
                )
        );

        if (provenGear != null) {
            tileworkerBase = new ItemStack(provenGear);
        } else {
            tileworkerBase = new ItemStack(
                    ItemRegistration.IMPREGNATED_STICK.get()
            );
        }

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
package dragonshoard.forestry.core.machines.storage;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.binnie.core.util.RecipeUtil;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class ModuleStorage implements IModuleLifecycle {

    @Override
    public void preInit() {
        MachineGroup machineGroup = new MachineGroup(
                BinnieCore.getInstance(),
                "machine.storage",
                "storage",
                Compartment.values()
        );

        BinnieCore.setPackageCompartment(machineGroup);
        machineGroup.setCreativeTab(CreativeModeTabs.BUILDING_BLOCKS);
    }

    @Override
    public void init() {
        RecipeUtil recipeUtil = new RecipeUtil(Constants.CORE_MOD_ID);

        // Modern Forge tag identifiers replace the old OreDictionary names.
        String ironGear = "forge:gears/iron";
        String goldGear = "forge:gears/gold";
        String diamondGear = "forge:gems/diamond";

        recipeUtil.addRecipe(
                "compartment",
                Compartment.Compartment.get(1),
                "pcp", "cbc", "pcp",
                'b', Items.BOOK,
                'c', "minecraft:chests",
                'p', Blocks.STONE_BUTTON
        );

        recipeUtil.addRecipe(
                "compartment_copper",
                Compartment.CompartmentCopper.get(1),
                "pcp", "cbc", "pcp",
                'b', Compartment.Compartment.get(1),
                'c', "forge:gears/copper",
                'p', Blocks.STONE_BUTTON
        );

        recipeUtil.addRecipe(
                "compartment_bronze",
                Compartment.CompartmentBronze.get(1),
                "pcp", "cbc", "pcp",
                'b', Compartment.CompartmentCopper.get(1),
                'c', "forge:gears/bronze",
                'p', Items.GOLD_NUGGET
        );

        recipeUtil.addRecipe(
                "compartment_iron",
                Compartment.CompartmentIron.get(1),
                "pcp", "cbc", "pcp",
                'b', Compartment.CompartmentCopper.get(1),
                'c', ironGear,
                'p', Items.GOLD_NUGGET
        );

        recipeUtil.addRecipe(
                "compartment_gold",
                Compartment.CompartmentGold.get(1),
                "pcp", "cbc", "pcp",
                'b', Compartment.CompartmentIron.get(1),
                'c', goldGear,
                'p', "forge:gems/emerald"
        );

        recipeUtil.addRecipe(
                "compartment_diamond",
                Compartment.CompartmentDiamond.get(1),
                "pcp", "cbc", "pcp",
                'b', Compartment.CompartmentGold.get(1),
                'c', diamondGear,
                'p', "forge:gems/emerald"
        );
    }
}
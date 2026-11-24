
package dragonshoard.forestry.core.machines.storage;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.forestry.core.modules.IModuleLifecycle;
import dragonshoard.forestry.core.utils.RecipeUtil;

import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class ModuleStorage implements IModuleLifecycle {

    private static MachineGroup packageCompartment;

    public static void registerMachine() {
        if (packageCompartment != null) {
            return;
        }

        packageCompartment = new MachineGroup(
                Constants.CORE_MOD_ID,
                "machine.storage",
                "storage",
                Compartment.values()
        );
    }

    @Override
    public void preInit() {
        // The machine is registered during mod construction.
    }

    public static MachineGroup getPackageCompartment() {
        if (packageCompartment == null) {
            throw new IllegalStateException(
                    "The storage machine group has not been initialized."
            );
        }

        return packageCompartment;
    }

    @Override
    public void init() {
        RecipeUtil recipeUtil = new RecipeUtil(Constants.CORE_MOD_ID);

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

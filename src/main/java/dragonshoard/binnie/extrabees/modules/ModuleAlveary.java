package dragonshoard.binnie.extrabees.modules;

import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.circuit.AlvearySimulatorCircuitType;
import dragonshoard.binnie.extrabees.circuit.BinnieCircuitLayout;
import dragonshoard.binnie.extrabees.circuit.BinnieCircuitSocketType;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.forestry.api.modules.IForestryModule;

import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.forestry.core.utils.RecipeUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

@ForestryModule(
        moduleID = ExtraBeesModuleUIDs.ALVEARY,
        containerID = Constants.EXTRA_BEES_MOD_ID,
        name = "Alveary",
        unlocalizedDescription = "extrabees.module.alveary"
)
public class ModuleAlveary implements IForestryModule {

    public static MachineGroup machineGroup;
    public static Block blockAlveary;

  

    @Override
    public void registerItemsAndBlocks() {
        machineGroup = new MachineGroup(
                Constants.EXTRA_BEES_MOD_ID,
                ExtraBees.instance.getProxy(),
                "alveary",
                "alveary",
                ExtraBeeMachines.values()
        );

        blockAlveary = machineGroup.getBlock();
    }

    @Override
    public void registerRecipes() {
        RecipeUtil recipeUtil = new RecipeUtil(Constants.EXTRA_BEES_MOD_ID);

        ItemStack alveary = new ItemStack(
                ForgeRegistries.ITEMS.getValue(
                        new ResourceLocation("forestry", "alveary.plain")
                )
        );

        Item thermionicTubes = ForgeRegistries.ITEMS.getValue(
                new ResourceLocation("forestry", "thermionic_tubes")
        );

        Item chipsets = ForgeRegistries.ITEMS.getValue(
                new ResourceLocation("forestry", "chipsets")
        );

        recipeUtil.addRecipe(
                "alveary_mutator",
                ExtraBeeMachines.MUTATOR.get(1),
                "g g",
                " a ",
                "t t",
                'g', Items.GOLD_INGOT,
                'a', alveary,
                't', new ItemStack(thermionicTubes)
        );

        recipeUtil.addRecipe(
                "alveary_frame",
                ExtraBeeMachines.FRAME.get(1),
                "iii",
                "tat",
                " t ",
                'i', Items.IRON_INGOT,
                'a', alveary,
                't', new ItemStack(thermionicTubes)
        );

        recipeUtil.addRecipe(
                "alveary_rain_shield",
                ExtraBeeMachines.RAIN_SHIELD.get(1),
                " b ",
                "bab",
                "t t",
                'b', Items.BRICK,
                'a', alveary,
                't', new ItemStack(thermionicTubes)
        );

        recipeUtil.addRecipe(
                "alveary_lighting",
                ExtraBeeMachines.LIGHTING.get(1),
                "iii",
                "iai",
                " t ",
                'i', Items.GLOWSTONE_DUST,
                'a', alveary,
                't', new ItemStack(thermionicTubes)
        );

        recipeUtil.addRecipe(
                "alveary_stimulator",
                ExtraBeeMachines.STIMULATOR.get(1),
                "kik",
                "iai",
                " t ",
                'i', Items.GOLD_NUGGET,
                'a', alveary,
                't', new ItemStack(thermionicTubes),
                'k', new ItemStack(chipsets)
        );

        recipeUtil.addRecipe(
                "alveary_hatchery",
                ExtraBeeMachines.HATCHERY.get(1),
                "i i",
                " a ",
                "iti",
                'i', Blocks.GLASS_PANE,
                'a', alveary,
                't', new ItemStack(thermionicTubes)
        );

        recipeUtil.addRecipe(
                "alveary_transmission",
                ExtraBeeMachines.TRANSMISSION.get(1),
                " t ",
                "tat",
                " t ",
                'a', alveary,
                't', "gearTin"
        );

        ICircuitLayout stimulatorLayout = new BinnieCircuitLayout(
                "Stimulator",
                BinnieCircuitSocketType.STIMULATOR
        );

        for (AlvearySimulatorCircuitType type
                : AlvearySimulatorCircuitType.values()) {
            type.createCircuit(stimulatorLayout);
        }
    }
}
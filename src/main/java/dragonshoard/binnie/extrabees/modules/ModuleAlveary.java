package dragonshoard.binnie.extrabees.modules;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.binnie.core.Mods;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.core.util.RecipeUtil;
import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.circuit.AlvearySimulatorCircuitType;
import dragonshoard.binnie.extrabees.circuit.BinnieCircuitLayout;
import dragonshoard.binnie.extrabees.circuit.BinnieCircuitSocketType;
import dragonshoard.binnie.extrabees.machines.ExtraBeeMachines;
import dragonshoard.binnie.extrabees.machines.TileExtraBeeAlveary;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.api.modules.ForestryModule;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

@ForestryModule(moduleID = ExtraBeesModuleUIDs.ALVEARY, containerID = Constants.EXTRA_BEES_MOD_ID, name = "Alveary", unlocalizedDescription = "extrabees.module.alveary")
public class ModuleAlveary extends BlankModule {
	public static Block blockAlveary;

	public ModuleAlveary() {
		super(Constants.EXTRA_BEES_MOD_ID, ExtraBeesModuleUIDs.CORE);
	}

	@Override
	public void preInit() {
		final MachineGroup machineGroup = new MachineGroup(ExtraBees.instance, "alveary", "alveary", ExtraBeeMachines.values());
		machineGroup.setCreativeTab(Tabs.tabApiculture);
		BinnieCore.getBinnieProxy().registerTileEntity(TileExtraBeeAlveary.class, new ResourceLocation("extrabees:tile.alveary"));
		ModuleAlveary.blockAlveary = machineGroup.getBlock();
	}

	@Override
	public void registerRecipes() {
		RecipeUtil recipeUtil = new RecipeUtil(Constants.EXTRA_BEES_MOD_ID);
		ItemStack alveary = Mods.dragonshoard.forestry.stack("alveary.plain");
		Item thermionicTubes = Mods.dragonshoard.forestry.item("thermionic_tubes");
		Item chipsets = Mods.dragonshoard.forestry.item("chipsets");

		recipeUtil.addRecipe("alveary_mutator", ExtraBeeMachines.MUTATOR.get(1), "g g", " a ", "t t", 'g', Items.GOLD_INGOT, 'a', alveary, 't', new ItemStack(thermionicTubes, 1, 5));
		recipeUtil.addRecipe("alveary_frame", ExtraBeeMachines.FRAME.get(1), "iii", "tat", " t ", 'i', Items.IRON_INGOT, 'a', alveary, 't', new ItemStack(thermionicTubes, 1, 4));
		recipeUtil.addRecipe("alveary_rain_shield", ExtraBeeMachines.RAIN_SHIELD.get(1), " b ", "bab", "t t", 'b', Items.BRICK, 'a', alveary, 't', new ItemStack(thermionicTubes, 1, 4));
		recipeUtil.addRecipe("alveary_lighting", ExtraBeeMachines.LIGHTING.get(1), "iii", "iai", " t ", 'i', Items.GLOWSTONE_DUST, 'a', alveary, 't', new ItemStack(thermionicTubes, 1, 4));
		recipeUtil.addRecipe("alveary_stimulator", ExtraBeeMachines.STIMULATOR.get(1), "kik", "iai", " t ", 'i', Items.GOLD_NUGGET, 'a', alveary, 't', new ItemStack(thermionicTubes, 1, 4), 'k', new ItemStack(chipsets, 1, 2));
		recipeUtil.addRecipe("alveary_hatchery", ExtraBeeMachines.HATCHERY.get(1), "i i", " a ", "iti", 'i', Blocks.GLASS_PANE, 'a', alveary, 't', new ItemStack(thermionicTubes, 1, 5));
		recipeUtil.addRecipe("alveary_transmission", ExtraBeeMachines.TRANSMISSION.get(1), " t ", "tat", " t ", 'a', alveary, 't', "gearTin");
		ICircuitLayout stimulatorLayout = new BinnieCircuitLayout("Stimulator", BinnieCircuitSocketType.STIMULATOR);
		for (final AlvearySimulatorCircuitType type : AlvearySimulatorCircuitType.values()) {
			type.createCircuit(stimulatorLayout);
		}
	}
}

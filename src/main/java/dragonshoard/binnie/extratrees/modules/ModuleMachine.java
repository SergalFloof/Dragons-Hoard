package dragonshoard.binnie.extratrees.modules;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.MachineGroup;
import dragonshoard.binnie.core.Mods;
import dragonshoard.binnie.core.modules.BlankModule;
import dragonshoard.binnie.core.util.RecipeUtil;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.api.recipes.ExtraTreesRecipeManager;
import dragonshoard.binnie.extratrees.items.ExtraTreeItems;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.machines.brewery.recipes.BreweryRecipeManager;
import dragonshoard.binnie.extratrees.machines.distillery.recipes.DistilleryRecipeManager;
import dragonshoard.binnie.extratrees.machines.fruitpress.recipes.FruitPressRecipeManager;
import dragonshoard.binnie.extratrees.machines.lumbermill.recipes.LumbermillRecipeManager;
import dragonshoard.binnie.extratrees.machines.nursery.TileEntityNursery;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.ResourceLocation;

@ForestryModule(moduleID = ExtraTreesModuleUIDs.MACHINES, containerID = Constants.EXTRA_TREES_MOD_ID, name = "Machines", unlocalizedDescription = "extratrees.module.machines")
public class ModuleMachine extends BlankModule {

	public static Block blockMachine;

	public ModuleMachine() {
		super(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.CORE);
	}

	@Override
	public void setupAPI() {
		ExtraTreesRecipeManager.breweryManager = new BreweryRecipeManager();
		ExtraTreesRecipeManager.lumbermillManager = new LumbermillRecipeManager();
		ExtraTreesRecipeManager.fruitPressManager = new FruitPressRecipeManager();
		ExtraTreesRecipeManager.distilleryManager = new DistilleryRecipeManager();
	}

	@Override
	public void registerItemsAndBlocks() {
		final MachineGroup machineGroup = new MachineGroup(ExtraTrees.instance, "machine", "machine", ExtraTreeMachine.values());
		machineGroup.setCreativeTab(Tabs.tabArboriculture);
		blockMachine = machineGroup.getBlock();
		// TODO fix rendering
		Object rendererMachine = null;// BinnieCore.proxy.createObject("dragonshoard.binnie.core.machines.RendererMachine");
		BinnieCore.getBinnieProxy().registerTileEntity(TileEntityNursery.class, new ResourceLocation("extratrees:tile.nursery"));
	}

	@Override
	public void doInit() {
		RecipeUtil recipeUtil = new RecipeUtil(Constants.EXTRA_TREES_MOD_ID);
		recipeUtil.addRecipe("lumbermill", ExtraTreeMachine.Lumbermill.get(1), "gAg", "GsG", "gPg", 'G', Blocks.GLASS, 'g', ExtraTreeItems.PROVEN_GEAR.get(1), 'A', Items.IRON_AXE, 's', Mods.dragonshoard.forestry.stack("sturdy_machine"), 'P', "gearBronze");
		recipeUtil.addRecipe("press", ExtraTreeMachine.Press.get(1), "iGi", "tSt", "tPt", 'i', "ingotIron", 'G', Blocks.GLASS, 't', "ingotTin", 'S', Mods.dragonshoard.forestry.stack("sturdy_machine"), 'P', "gearBronze");
		recipeUtil.addRecipe("brewery", ExtraTreeMachine.BREWERY.get(1), "bGb", "iSi", "bPb", 'i', "ingotIron", 'G', Blocks.GLASS, 'b', "gearBronze", 'S', Mods.dragonshoard.forestry.stack("sturdy_machine"), 'P', "gearBronze");
		recipeUtil.addRecipe("distillery", ExtraTreeMachine.Distillery.get(1), "rGr", "iSi", "rPr", 'i', "ingotIron", 'G', Blocks.GLASS, 'r', "dustRedstone", 'S', Mods.dragonshoard.forestry.stack("sturdy_machine"), 'P', "gearBronze");
		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.CARPENTRY)) {
			recipeUtil.addRecipe("woodworker", ExtraTreeMachine.Woodworker.get(1), "wGw", "GsG", "ggg", 'G', Blocks.GLASS, 'g', ExtraTreeItems.PROVEN_GEAR.get(1), 'w', Blocks.PLANKS, 's', Mods.dragonshoard.forestry.stack("impregnated_casing"));
			recipeUtil.addRecipe("panelworker", ExtraTreeMachine.Panelworker.get(1), "wGw", "GsG", "ggg", 'G', Blocks.GLASS, 'g', ExtraTreeItems.PROVEN_GEAR.get(1), 'w', Blocks.WOODEN_SLAB, 's', Mods.dragonshoard.forestry.stack("impregnated_casing"));
			recipeUtil.addRecipe("glassworker", ExtraTreeMachine.Glassworker.get(1), "wGw", "GsG", "ggg", 'G', Blocks.GLASS, 'g', ExtraTreeItems.PROVEN_GEAR.get(1), 'w', Blocks.GLASS, 's', Mods.dragonshoard.forestry.stack("impregnated_casing"));
		}
	}
}

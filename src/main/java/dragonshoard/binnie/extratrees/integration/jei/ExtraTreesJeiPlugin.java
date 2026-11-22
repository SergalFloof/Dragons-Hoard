package dragonshoard.binnie.extratrees.integration.jei;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.integration.jei.Drawables;
import dragonshoard.binnie.extratrees.blocks.decor.FenceDescription;
import dragonshoard.binnie.extratrees.blocks.decor.FenceType;
import dragonshoard.binnie.extratrees.integration.jei.brewery.BreweryRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.brewery.BreweryRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.distillery.DistilleryRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.distillery.DistilleryRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.fruitpress.FruitPressRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.fruitpress.FruitPressRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.lumbermill.LumbermillRecipeCategory;
import dragonshoard.binnie.extratrees.integration.jei.lumbermill.LumbermillRecipeMaker;
import dragonshoard.binnie.extratrees.integration.jei.multifence.MultiFenceRecipeRegistryPlugin;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.binnie.extratrees.modules.ModuleAlcohol;
import dragonshoard.binnie.extratrees.modules.ModuleWood;
import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;
import mezz.jei.api.IGuiHelper;
import mezz.jei.api.IJeiHelpers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.ISubtypeRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

@JEIPlugin
public class ExtraTreesJeiPlugin implements IModPlugin {
	public static IJeiHelpers jeiHelpers;
	public static IGuiHelper guiHelper;
	public static Drawables drawables;

	@Override
	public void registerItemSubtypes(ISubtypeRegistry subtypeRegistry) {
		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.WOOD)) {
			subtypeRegistry.registerSubtypeInterpreter(Item.getItemFromBlock(ModuleWood.blockMultiFence), (ItemStack itemStack) -> {
				FenceDescription desc = WoodManager.getFenceDescription(itemStack);
				if (desc != null) {
					FenceType type = WoodManager.getFenceType(itemStack);
					return type + ":" + desc.getPlankType().getDesignMaterialName().toLowerCase() + ':' + desc.getSecondaryPlankType().getDesignMaterialName().toLowerCase();
				}
				return Integer.toString(itemStack.getItemDamage());
			});
		}
		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.ALCOHOL)) {
			subtypeRegistry.registerSubtypeInterpreter(ModuleAlcohol.drink, (ItemStack itemStack) -> {
				String glassware = ModuleAlcohol.drink.getGlassware(itemStack).getName();
				FluidStack fluidStack = FluidUtil.getFluidContained(itemStack);
				if (fluidStack == null) {
					return glassware;
				}
				return glassware + ':' + fluidStack.getFluid().getName();
			});
		}
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registry) {
		ExtraTreesJeiPlugin.jeiHelpers = registry.getJeiHelpers();
		ExtraTreesJeiPlugin.guiHelper = jeiHelpers.getGuiHelper();
		ExtraTreesJeiPlugin.drawables = Drawables.getDrawables(guiHelper);

		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.MACHINES)) {
			registry.addRecipeCategories(
				new LumbermillRecipeCategory(),
				new FruitPressRecipeCategory(),
				new BreweryRecipeCategory(),
				new DistilleryRecipeCategory()
			);
		}
	}

	@Override
	public void register(IModRegistry registry) {
		IJeiHelpers jeiHelpers = registry.getJeiHelpers();
		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.MACHINES)) {
			registry.addRecipeCatalyst(ExtraTreeMachine.Lumbermill.get(1), RecipeUids.LUMBERMILL);
			registry.addRecipeCatalyst(ExtraTreeMachine.Press.get(1), RecipeUids.FRUIT_PRESS);
			registry.addRecipeCatalyst(ExtraTreeMachine.BREWERY.get(1), RecipeUids.BREWING);
			registry.addRecipeCatalyst(ExtraTreeMachine.Distillery.get(1), RecipeUids.DISTILLING);

			registry.addRecipes(LumbermillRecipeMaker.create(jeiHelpers), RecipeUids.LUMBERMILL);
			registry.addRecipes(FruitPressRecipeMaker.create(), RecipeUids.FRUIT_PRESS);
			registry.addRecipes(BreweryRecipeMaker.create(), RecipeUids.BREWING);
			registry.addRecipes(DistilleryRecipeMaker.create(), RecipeUids.DISTILLING);
		}

		if (ForestryAPI.moduleManager.isModuleEnabled(Constants.EXTRA_TREES_MOD_ID, ExtraTreesModuleUIDs.WOOD)) {
			registry.addRecipeRegistryPlugin(new MultiFenceRecipeRegistryPlugin());
		}
	}
}

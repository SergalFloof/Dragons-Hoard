
package dragonshoard.forestry.core;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.FluidStack;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.fuels.FuelManager;
import dragonshoard.forestry.api.fuels.GeneratorFuel;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.items.EnumContainerType;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import dragonshoard.forestry.core.items.ItemRegistryFluids;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;

@ForestryModule(
        containerID = Constants.ASSETS,
        moduleID = ForestryModuleUids.FLUIDS,
        name = "Fluids",
        author = "mezz",
        url = Constants.URL,
        unlocalizedDescription = "for.module.fluids.description"
)
public class ModuleFluids extends BlankForestryModule {

    @Nullable
    private static ItemRegistryFluids items;

    public static ItemRegistryFluids getItems() {
        return Preconditions.checkNotNull(items);
    }

    @Override
    public boolean canBeDisabled() {
        return false;
    }

    @Override
    public void registerItemsAndBlocks() {
        // Fluid container items are registered through ItemRegistration.
        // Resolve them after Forge has processed the item registry event.
    }

    public static void initializeRegistries() {
        items = new ItemRegistryFluids();
    }

    @Override
    public void doInit() {
        if (RecipeManagers.squeezerManager != null) {
            ItemRegistryCore itemRegistryCore = ModuleCore.getItems();

            RecipeManagers.squeezerManager.addContainerRecipe(
                    10,
                    getItems().canEmpty.getItemStack(),
                    itemRegistryCore.ingotTin.copy(),
                    0.05F
            );

            RecipeManagers.squeezerManager.addContainerRecipe(
                    10,
                    getItems().waxCapsuleEmpty.getItemStack(),
                    itemRegistryCore.beeswax.getItemStack(),
                    0.10F
            );

            RecipeManagers.squeezerManager.addContainerRecipe(
                    10,
                    getItems().refractoryEmpty.getItemStack(),
                    itemRegistryCore.refractoryWax.getItemStack(),
                    0.10F
            );
        }

        FluidStack ethanol = Fluids.BIO_ETHANOL.getFluid(1);
        if (ethanol != null) {
            GeneratorFuel ethanolFuel = new GeneratorFuel(
                    ethanol,
                    (int) (32 * ForestryAPI.activeMode.getFloatSetting(
                            "fuel.ethanol.generator")),
                    4
            );

            FuelManager.generatorFuel.put(ethanol.getFluid(), ethanolFuel);
        }

        FluidStack biomass = Fluids.BIOMASS.getFluid(1);
        if (biomass != null) {
            GeneratorFuel biomassFuel = new GeneratorFuel(
                    biomass,
                    (int) (8 * ForestryAPI.activeMode.getFloatSetting(
                            "fuel.biomass.generator")),
                    1
            );

            FuelManager.generatorFuel.put(biomass.getFluid(), biomassFuel);
        }
    }

    @Override
    public void registerRecipes() {
        Fluid milk = Fluids.MILK.getFluid();

        if (milk == null) {
            return;
        }

        for (EnumContainerType containerType : EnumContainerType.values()) {
            if (containerType == EnumContainerType.JAR
                    || containerType == EnumContainerType.GLASS) {
                continue;
            }

            RecipeUtil.addRecipe(
                    "cake_" + containerType.getName(),
                    new ItemStack(Items.CAKE),
                    "AAA",
                    "BEB",
                    "CCC",
                    'A', getItems().getContainer(containerType, milk),
                    'B', Items.SUGAR,
                    'C', Items.WHEAT,
                    'E', Items.EGG
            );
        }
    }
}

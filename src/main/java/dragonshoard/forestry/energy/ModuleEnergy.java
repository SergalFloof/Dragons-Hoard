
package dragonshoard.forestry.energy;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.fml.DistExecutor;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.energy.proxy.ProxyEnergy;
import dragonshoard.forestry.energy.proxy.ProxyEnergyClient;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.registration.BlockRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.ENERGY,
        name = "Energy",
        author = "SirSengir",
        url = Constants.URL,
        unlocalizedDescription = "for.module.energy.description"
)
public class ModuleEnergy extends BlankForestryModule {

    public static final ProxyEnergy proxy =
            DistExecutor.safeRunForDist(
                    () -> ProxyEnergyClient::new,
                    () -> ProxyEnergy::new
            );

    @Override
    public void registerRecipes() {

        RecipeUtil.addRecipe(
                "peat_engine",
                new ItemStack(BlockRegistration.PEAT_ENGINE.get()),
                "###",
                " X ",
                "YVY",
                '#', "ingotCopper",
                'X', "blockGlass",
                'Y', "gearCopper",
                'V', Blocks.PISTON
        );

        RecipeUtil.addRecipe(
                "biogas_engine",
                new ItemStack(BlockRegistration.BIOGAS_ENGINE.get()),
                "###",
                " X ",
                "YVY",
                '#', "ingotBronze",
                'X', "blockGlass",
                'Y', "gearBronze",
                'V', Blocks.PISTON
        );

        if (ForestryAPI.activeMode.getBooleanSetting(
                "energy.engine.clockwork")) {

            RecipeUtil.addRecipe(
                    "clockwork_engine",
                    new ItemStack(BlockRegistration.CLOCKWORK_ENGINE.get()),
                    "###",
                    " X ",
                    "ZVY",
                    '#', "plankWood",
                    'X', "blockGlass",
                    'Y', Items.CLOCK,
                    'Z', "gearCopper",
                    'V', Blocks.PISTON
            );
        }
    }
}

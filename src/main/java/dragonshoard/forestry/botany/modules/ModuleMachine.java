package dragonshoard.forestry.botany.modules;


import dragonshoard.forestry.core.config.Constants;

import java.util.Set;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.factory.items.FactoryItems;
import dragonshoard.forestry.factory.FactoryMachine;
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
                ),
                new ResourceLocation(
                        Constants.ASSETS,
                        ForestryModuleUids.FACTORY
                )
        );
    }

    @Override
    public void registerItemsAndBlocks() {
        // The Tileworker is registered as part of Forestry's shared machine block.
    }

    @Override
    public void doInit() {
    	RecipeUtil recipeUtil = new RecipeUtil(Constants.MOD_ID);

        ItemStack tileworkerBase = FactoryItems.PROVEN_GEAR.get(1);

        ItemStack tileworker = FactoryMachine.TILEWORKER.get(1);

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

package dragonshoard.arboretum.botany.modules;

import java.util.Set;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.recipes.RecipeManagers;
import dragonshoard.arboretum.botany.Botany;
import dragonshoard.arboretum.botany.items.ItemDatabaseBotany;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.modules.BotanyModuleUIDs;
import dragonshoard.arboretum.modules.BlankForestryModule;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

@ForestryModule(
        moduleID = BotanyModuleUIDs.DATABASE,
        containerID = Constants.BOTANY_MOD_ID,
        name = "Database",
        unlocalizedDescription = "botany.module.database"
)
public class ModuleDatabase extends BlankForestryModule {

    public static ItemDatabaseBotany database;

    @Override
    public Set<ResourceLocation> getDependencyUids() {
        return Set.of(
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        BotanyModuleUIDs.CORE
                )
        );
    }

    @Override
    public void doInit() {
        database = ItemRegistration.BOTANY_DATABASE.get();

        // Keep client model registration.
        Botany.proxy.registerItem(database);
    }

    @Override
    public void registerRecipes() {
        RecipeManagers.carpenterManager.addRecipe(
                100,
                new FluidStack(Fluids.WATER, 2000),
                ItemStack.EMPTY,
                new ItemStack(database),
                "X#X",
                "YEY",
                "RDR",
                '#', Blocks.GLASS_PANE,
                'X', Items.GOLD_INGOT,
                'Y', Items.GOLD_NUGGET,
                'R', Items.REDSTONE,
                'D', Items.DIAMOND,
                'E', Items.EMERALD
        );
    }
}

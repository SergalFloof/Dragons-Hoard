
package dragonshoard.forestry.botany.modules;

import java.util.Set;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.botany.Botany;
import dragonshoard.forestry.botany.items.ItemDatabaseBotany;
import dragonshoard.forestry.botany.registration.BotanyItemRegistration;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.modules.BotanyModuleUIDs;
import dragonshoard.forestry.modules.BlankForestryModule;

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
    public void registerItemsAndBlocks() {
        database = new ItemDatabaseBotany();

        BotanyItemRegistration.register("database", database);

        // Keep client model registration.
        Botany.proxy.registerItem(database);
    }

    @Override
    public void registerRecipes() {
        RecipeManagers.carpenterManager.addRecipe(
                100,
                Binnie.LIQUID.getFluidStack(
                        ManagerLiquid.WATER,
                        2000
                ),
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

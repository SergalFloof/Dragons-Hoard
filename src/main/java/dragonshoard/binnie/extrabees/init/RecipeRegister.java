
package dragonshoard.binnie.extrabees.init;

import java.util.List;
import java.util.Locale;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.extrabees.items.types.EnumHoneyComb;
import dragonshoard.binnie.extrabees.items.types.EnumHoneyDrop;
import dragonshoard.binnie.extrabees.items.types.EnumPropolis;
import dragonshoard.binnie.extrabees.items.types.ExtraBeeItems;
import dragonshoard.binnie.extrabees.modules.ModuleCore;

import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.fluids.ManagerLiquid;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.forestry.registration.ItemRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

public final class RecipeRegister {

    private static final RecipeUtil RECIPE_UTIL =
            new RecipeUtil("extrabees");

    private RecipeRegister() {
    }

    public static void doInitRecipes() {

        /*
         * The old IC2 honey crystal recipe is temporarily omitted.
         * ItemHoneyCrystal currently has no getCharged() implementation.
         */

        for (EnumHoneyComb comb : EnumHoneyComb.values()) {
            comb.addRecipe();
        }

        for (EnumHoneyDrop drop : EnumHoneyDrop.values()) {
            drop.addRecipe();
        }

        for (EnumPropolis propolis : EnumPropolis.values()) {
            propolis.addRecipe();
        }

        addForestryRecipes();
        addMiscItemRecipes();
    }

    private static void addForestryRecipes() {

        RecipeManagers.carpenterManager.addRecipe(
                100,
                Binnie.LIQUID.getFluidStack(
                        ManagerLiquid.WATER,
                        2000
                ),
                ItemStack.EMPTY,
                new ItemStack(ModuleCore.dictionaryBees),
                "X#X",
                "YEY",
                "RDR",
                '#', Blocks.GLASS_PANE,
                'X', Items.GOLD_INGOT,
                'Y', OreDictUtil.INGOT_TIN,
                'R', Items.REDSTONE,
                'D', Items.DIAMOND,
                'E', Items.EMERALD
        );
    }

    private static void addMiscItemRecipes() {

        ItemStack lapisShard = ExtraBeeItems.LAPIS_SHARD.get(1);

        RECIPE_UTIL.addShapelessRecipe(
                "lapis_from_shards",
                new ItemStack(Items.LAPIS_LAZULI),
                lapisShard,
                lapisShard,
                lapisShard,
                lapisShard
        );

        for (ExtraBeeItems item : ExtraBeeItems.values()) {

            if (item.metalString != null) {

                String metal = item.metalString.toLowerCase(Locale.ROOT);

                List<ItemStack> dusts =
                        OreDictUtil.getOres("forge:dusts/" + metal);

                List<ItemStack> ingots =
                        OreDictUtil.getOres("forge:ingots/" + metal);

                ItemStack input = item.get(1);

                if (!dusts.isEmpty()) {

                    RECIPE_UTIL.addShapelessRecipe(
                            item.getModelPath() + "_dust",
                            dusts.get(0).copy(),
                            input,
                            input,
                            input,
                            input
                    );

                } else if (!ingots.isEmpty()) {

                    RECIPE_UTIL.addShapelessRecipe(
                            item.getModelPath() + "_ingot",
                            ingots.get(0).copy(),
                            input,
                            input,
                            input,
                            input,
                            input,
                            input,
                            input,
                            input,
                            input
                    );

                } else if (item == ExtraBeeItems.COAL_DUST) {

                    RECIPE_UTIL.addShapelessRecipe(
                            "coal_dust_to_coal",
                            new ItemStack(Items.COAL),
                            input,
                            input,
                            input,
                            input
                    );
                }

            } else if (item.gemString != null) {

                String gem = item.gemString.toLowerCase(Locale.ROOT);

                List<ItemStack> gems =
                        OreDictUtil.getOres("forge:gems/" + gem);

                ItemStack input = item.get(1);

                if (!gems.isEmpty()) {

                    RECIPE_UTIL.addShapelessRecipe(
                            item.getModelPath() + "_gem",
                            gems.get(0).copy(),
                            input,
                            input,
                            input,
                            input,
                            input,
                            input,
                            input,
                            input,
                            input
                    );
                }
            }
        }

        Item woodGear = ForgeRegistries.ITEMS.getValue(
                new ResourceLocation("buildcraftcore", "gear_wood")
        );

        ItemStack gear = woodGear != null && woodGear != Items.AIR
                ? new ItemStack(woodGear)
                : new ItemStack(Blocks.OAK_PLANKS);

        RecipeManagers.carpenterManager.addRecipe(
                100,
                Fluids.FOR_HONEY.getFluid(500),
                ItemStack.EMPTY,
                ExtraBeeItems.SCENTED_GEAR.get(1),
                " j ",
                "bgb",
                " p ",
                'j', ItemRegistration.ROYAL_JELLY.get(),
                'b', ItemRegistration.BEESWAX.get(),
                'p', ItemRegistration.POLLEN.get(),
                'g', gear
        );
    }
}

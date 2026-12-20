
package dragonshoard.arboretum.genetics.machine.incubator;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.genetics.item.GeneticLiquid;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.modules.ForestryModuleUids;
import dragonshoard.arboretum.modules.ModuleHelper;
import dragonshoard.arboretum.registration.ItemRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Incubator {

    public static final int[] SLOT_QUEUE = new int[]{0, 1, 2};

    public static final int SLOT_INCUBATOR = 3;

    public static final int[] SLOT_OUTPUT = new int[]{4, 5, 6};

    public static final int TANK_INPUT = 0;

    public static final int TANK_OUTPUT = 1;

    private static final List<IIncubatorRecipe> RECIPES = new ArrayList<>();

    @Nullable
    private static IncubatorRecipeLarvae LARVAE_RECIPE;

    public static void addRecipes() {
        RECIPES.add(new IncubatorRecipe(
                GeneticsItems.GrowthMedium.get(1),
                new FluidStack(Fluids.WATER, 25),
                GeneticLiquid.GrowthMedium.get(25),
                0.2F
        ));

        RECIPES.add(new IncubatorRecipe(
                new ItemStack(Items.WHEAT),
                GeneticLiquid.GrowthMedium.get(25),
                GeneticLiquid.Bacteria.get(5),
                0.2F
        ));

        RECIPES.add(new IncubatorRecipe(
                GeneticsItems.GrowthMedium.get(1),
                GeneticLiquid.Bacteria.get(0),
                GeneticLiquid.Bacteria.get(5),
                0.05F
        ));

        RECIPES.add(new IncubatorRecipe(
                new ItemStack(Items.SUGAR),
                GeneticLiquid.Bacteria.get(2),
                null,
                0.5F,
                0.2F
        ).setOutputStack(GeneticsItems.Enzyme.get(1)));

        RECIPES.add(new IncubatorRecipe(
                GeneticsItems.GrowthMedium.get(1),
                GeneticLiquid.BacteriaPoly.get(0),
                GeneticLiquid.BacteriaPoly.get(5),
                0.05F
        ));

        RECIPES.add(new IncubatorRecipe(
                GeneticsItems.GrowthMedium.get(1),
                GeneticLiquid.BacteriaVector.get(0),
                GeneticLiquid.BacteriaVector.get(5),
                0.05F
        ));

        // Metadata 15 in the old dye item represented bone meal.
        RECIPES.add(new IncubatorRecipe(
                new ItemStack(Items.BONE_MEAL),
                GeneticLiquid.Bacteria.get(10),
                GeneticLiquid.BacteriaPoly.get(10),
                0.1F
        ));

        RECIPES.add(new IncubatorRecipe(
                new ItemStack(Items.BLAZE_POWDER),
                GeneticLiquid.Bacteria.get(10),
                GeneticLiquid.BacteriaVector.get(10),
                0.05F
        ));

        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            ItemStack beeLarvaeWildcard =
                    new ItemStack(ItemRegistration.BEE_LARVAE_GE.get());

            LARVAE_RECIPE = new IncubatorRecipeLarvae(beeLarvaeWildcard);
            RECIPES.add(LARVAE_RECIPE);
        }
    }

    public static List<IIncubatorRecipe> getRecipes() {
        return Collections.unmodifiableList(RECIPES);
    }

    @Nullable
    public static IncubatorRecipeLarvae getLarvaeRecipe() {
        return LARVAE_RECIPE;
    }
}

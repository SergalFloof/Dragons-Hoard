
package dragonshoard.arboretum.genetics.integration.jei.incubator;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.genetics.machine.incubator.IncubatorRecipe;
import dragonshoard.arboretum.genetics.machine.incubator.IncubatorRecipeLarvae;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LarvaeIncubatorRecipeMaker {

    public static List<LarvaeIncubatorRecipeWrapper> create(
            @Nullable IncubatorRecipeLarvae recipeLarvae
    ) {
        if (recipeLarvae == null || BeeManager.beeRoot == null) {
            return Collections.emptyList();
        }

        List<LarvaeIncubatorRecipeWrapper> recipes = new ArrayList<>();

        for (IBee bee : BeeManager.beeRoot.getIndividualTemplates()) {
            ItemStack larvae = BeeManager.beeRoot.getMemberStack(
                    bee,
                    EnumBeeType.LARVAE
            );

            if (larvae.isEmpty()) {
                continue;
            }

            ItemStack drone = BeeManager.beeRoot.getMemberStack(
                    bee,
                    EnumBeeType.DRONE
            );

            IncubatorRecipe recipe = new IncubatorRecipe(
                    larvae,
                    recipeLarvae.getInput(),
                    recipeLarvae.getOutput(),
                    recipeLarvae.getLossChance(),
                    recipeLarvae.getChance()
            );

            recipe.setOutputStack(drone);
            recipes.add(new LarvaeIncubatorRecipeWrapper(recipe));
        }

        return recipes;
    }
}

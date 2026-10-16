package dragonshoard.compat;

import appeng.recipes.handlers.InscriberRecipe;
import dragonshoard.DragonsHoard;
import dragonshoard.registry.AE2;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public class JEI implements IModPlugin {

    private static final ResourceLocation ID =
            new ResourceLocation(DragonsHoard.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration) {

        RecipeType<InscriberRecipe> inscriberType =
                RecipeType.create(
                        "ae2",
                        "inscriber",
                        InscriberRecipe.class
                );

        registration.addRecipeCatalyst(
                new ItemStack(AE2.ADVANCED_INSCRIBER.get()),
                inscriberType
        );
    }
}

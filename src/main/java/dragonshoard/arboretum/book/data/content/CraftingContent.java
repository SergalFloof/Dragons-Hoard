
package dragonshoard.arboretum.book.data.content;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IGuiElementFactory;
import dragonshoard.arboretum.book.data.CraftingData;
import dragonshoard.arboretum.book.gui.elements.CraftingElement;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Book content that displays one or more crafting recipes.
 */
@OnlyIn(Dist.CLIENT)
public class CraftingContent extends BookContent<CraftingData> {

    @Override
    public Class<CraftingData> getDataClass() {
        return CraftingData.class;
    }

    @Override
    public boolean addElements(
            IElementGroup page,
            IGuiElementFactory factory,
            @Nullable BookContent previous,
            @Nullable IGuiElement previousElement,
            int pageHeight
    ) {
        if (data == null || data.locations == null || data.locations.length == 0) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return false;
        }

        RecipeManager recipeManager = minecraft.level.getRecipeManager();
        List<Recipe<?>> recipes = new ArrayList<>();

        for (ResourceLocation location : data.locations) {
        	recipeManager.byKey(location).ifPresent(recipes::add);
        }

        if (recipes.isEmpty()) {
            return false;
        }

        page.add(new CraftingElement(
                0,
                0,
                recipes.toArray(new Recipe<?>[0])
        ));

        return true;
    }
}

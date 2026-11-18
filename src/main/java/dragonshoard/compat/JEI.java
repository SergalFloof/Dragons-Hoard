package dragonshoard.compat;

import dragonshoard.DragonsHoard;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.blocks.BlockRegistryCore;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.fml.ModList;

@JeiPlugin
public class JEI implements IModPlugin {

    private static final ResourceLocation ID =
            new ResourceLocation(DragonsHoard.MOD_ID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registerForestryDescriptions(registration);
    }

    private static void registerForestryDescriptions(
            IRecipeRegistration registration) {
        ItemRegistryCore items = ModuleCore.getItems();
        BlockRegistryCore blocks = ModuleCore.getBlocks();

        addDescription(registration, items.solderingIron);
        addDescription(registration, items.circuitboards);
        addDescription(registration, items.tubes);
        addDescription(registration, items.pipette);
        addDescription(registration, items.kitPickaxe);
        addDescription(registration, items.kitShovel);
        addDescription(registration, items.fertilizerCompound);

        addDescription(registration, blocks.analyzer);
        addDescription(registration, blocks.bogEarth);
        addDescription(registration, blocks.humus);
    }

    private static void addDescription(
            IRecipeRegistration registration,
            ItemLike itemLike) {
        Item item = itemLike.asItem();
        if (item == Items.AIR) {
            return;
        }

        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
        if (itemId == null) {
            return;
        }

        registration.addIngredientInfo(
                item.getDefaultInstance(),
                VanillaTypes.ITEM_STACK,
                Component.translatable(
                        "for.jei.description." + itemId.getPath()
                )
        );
    }

    @Override
    public void registerRecipeCatalysts(
            IRecipeCatalystRegistration registration) {

        // JEI can be installed without AE2, so avoid resolving AE2 classes
        // unless the mod is actually present.
        if (!ModList.get().isLoaded("ae2")) {
            return;
        }

        try {
            Class<?> inscriberRecipeClass = Class.forName(
                    "appeng.recipes.handlers.InscriberRecipe"
            );

            Item inscriber = BuiltInRegistries.ITEM.get(
                    new ResourceLocation(DragonsHoard.MOD_ID, "advanced_inscriber")
            );
            if (inscriber == Items.AIR) {
                return;
            }

            registration.addRecipeCatalyst(
                    new ItemStack(inscriber),
                    createInscriberRecipeType(inscriberRecipeClass)
            );
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "AE2 is loaded, but its InscriberRecipe class could not be found.",
                    e
            );
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static RecipeType<?> createInscriberRecipeType(Class<?> recipeClass) {
        return RecipeType.create("ae2", "inscriber", (Class) recipeClass);
    }
}

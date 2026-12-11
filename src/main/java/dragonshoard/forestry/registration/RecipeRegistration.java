
package dragonshoard.forestry.registration;

import dragonshoard.forestry.lepidopterology.recipes.MatingRecipe;
import dragonshoard.forestry.botany.recipes.PigmentRecipe;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.decor.multifence.MultiFenceRecipeEmbedded;
import dragonshoard.forestry.decor.multifence.MultiFenceRecipeSize;
import dragonshoard.forestry.decor.multifence.MultiFenceRecipeSolid;
import dragonshoard.forestry.botany.recipes.CeramicTileRecipe;
import dragonshoard.forestry.botany.recipes.ClayRecipe;
import dragonshoard.forestry.botany.recipes.PigmentBlackRecipe;
import dragonshoard.forestry.botany.recipes.StainedGlassRecipe;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

public final class RecipeRegistration {

    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(
                    ForgeRegistries.RECIPE_SERIALIZERS,
                    Constants.MOD_ID
            );

    public static final RegistryObject<RecipeSerializer<MatingRecipe>> MATING =
            RECIPE_SERIALIZERS.register(
                    "mating",
                    () -> new SimpleCraftingRecipeSerializer<>(MatingRecipe::new)
            );
    public static final RegistryObject<RecipeSerializer<PigmentRecipe>> BOTANY_PIGMENT =
            RECIPE_SERIALIZERS.register(
                    "botany_pigment",
                    () -> new SimpleCraftingRecipeSerializer<>(PigmentRecipe::new)
            );

    public static final RegistryObject<RecipeSerializer<CeramicTileRecipe>> BOTANY_CERAMIC_TILE =
            RECIPE_SERIALIZERS.register(
                    "botany_ceramic_tile",
                    () -> new SimpleCraftingRecipeSerializer<>(CeramicTileRecipe::new)
            );

    public static final RegistryObject<RecipeSerializer<StainedGlassRecipe>> BOTANY_STAINED_GLASS =
            RECIPE_SERIALIZERS.register(
                    "botany_stained_glass",
                    () -> new SimpleCraftingRecipeSerializer<>(StainedGlassRecipe::new)
            );

    public static final RegistryObject<RecipeSerializer<ClayRecipe>> BOTANY_CLAY =
            RECIPE_SERIALIZERS.register(
                    "botany_clay",
                    () -> new SimpleCraftingRecipeSerializer<>(ClayRecipe::new)
            );

    public static final RegistryObject<RecipeSerializer<PigmentBlackRecipe>> BOTANY_PIGMENT_BLACK =
            RECIPE_SERIALIZERS.register(
                    "botany_pigment_black",
                    () -> new SimpleCraftingRecipeSerializer<>(PigmentBlackRecipe::new)
            );
    
    public static final RegistryObject<RecipeSerializer<MultiFenceRecipeSize>> MULTIFENCE_SIZE =
            RECIPE_SERIALIZERS.register(
                    "multifence_size",
                    () -> new SimpleCraftingRecipeSerializer<>(MultiFenceRecipeSize::new)
            );
    
    public static final RegistryObject<RecipeSerializer<MultiFenceRecipeSolid>> MULTIFENCE_SOLID =
            RECIPE_SERIALIZERS.register(
                    "multifence_solid",
                    () -> new SimpleCraftingRecipeSerializer<>(MultiFenceRecipeSolid::new)
            );
    
    public static final RegistryObject<RecipeSerializer<MultiFenceRecipeEmbedded>> MULTIFENCE_EMBEDDED =
            RECIPE_SERIALIZERS.register(
                    "multifence_embedded",
                    () -> new SimpleCraftingRecipeSerializer<>(MultiFenceRecipeEmbedded::new)
            );

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }

    private RecipeRegistration() {
    }
}

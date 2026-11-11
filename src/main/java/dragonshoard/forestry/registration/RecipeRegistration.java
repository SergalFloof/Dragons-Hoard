
package dragonshoard.forestry.registration;

import dragonshoard.forestry.lepidopterology.recipes.MatingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class RecipeRegistration {

    private static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(
                    ForgeRegistries.RECIPE_SERIALIZERS,
                    "forestry"
            );

    public static final RegistryObject<RecipeSerializer<MatingRecipe>> MATING =
            RECIPE_SERIALIZERS.register(
                    "mating",
                    () -> new SimpleCraftingRecipeSerializer<>(MatingRecipe::new)
            );

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }

    private RecipeRegistration() {
    }
}

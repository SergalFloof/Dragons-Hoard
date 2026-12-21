package dragonshoard.computers.shared.registry;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.media.recipes.DiskRecipe;
import dragonshoard.computers.shared.media.recipes.PrintoutRecipe;
import dragonshoard.computers.shared.peripheral.cardsystem.recipes.DyeCardRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class RecipeRegistration
{
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, DragonsComputers.MOD_ID);

    // Disk Recipe
    public static final RegistryObject<RecipeSerializer<DiskRecipe>> DISK =
        SERIALIZERS.register(
            "disk",
            () -> new SimpleCraftingRecipeSerializer<>(DiskRecipe::new)
        );
    
    public static final RegistryObject<RecipeSerializer<PrintoutRecipe>> PRINTOUT =
    	    SERIALIZERS.register(
    	        "printout",
    	        () -> new SimpleCraftingRecipeSerializer<>(PrintoutRecipe::new)
    	    );

    public static final RegistryObject<RecipeSerializer<DyeCardRecipe>> DYE_CARD =
        SERIALIZERS.register(
            "dye_card",
            () -> new SimpleCraftingRecipeSerializer<>(DyeCardRecipe::new)
        );

    private RecipeRegistration()
    {
    }

    public static void register(IEventBus eventBus)
    {
        SERIALIZERS.register(eventBus);
    }
}
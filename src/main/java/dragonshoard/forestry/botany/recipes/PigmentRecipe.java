package dragonshoard.forestry.botany.recipes;


import dragonshoard.forestry.api.botany.BotanyAPI;
import dragonshoard.forestry.api.botany.genetics.IFlower;
import dragonshoard.forestry.botany.registration.BotanyItemRegistration;
import dragonshoard.forestry.botany.registration.BotanyRecipeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class PigmentRecipe extends CustomRecipe {

    public PigmentRecipe(
            ResourceLocation id,
            CraftingBookCategory category
    ) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer crafting, Level level) {
        int count = 0;

        for (int i = 0; i < crafting.getContainerSize(); i++) {
            ItemStack stack = crafting.getItem(i);

            if (stack.isEmpty()) {
                continue;
            }

            if (++count > 1) {
                return false;
            }

            if (BotanyAPI.flowerRoot == null
                    || !BotanyAPI.flowerRoot.isMember(stack)) {
                return false;
            }

            IFlower flower = BotanyAPI.flowerRoot.getMember(stack);

            if (flower == null || flower.getAge() < 1) {
                return false;
            }
        }

        return count == 1;
    }

    @Override
    public ItemStack assemble(
            CraftingContainer crafting,
            RegistryAccess registries
    ) {
        if (BotanyAPI.flowerRoot == null) {
            return ItemStack.EMPTY;
        }

        for (int i = 0; i < crafting.getContainerSize(); i++) {
            ItemStack stack = crafting.getItem(i);

            if (stack.isEmpty()) {
                continue;
            }

            IFlower flower = BotanyAPI.flowerRoot.getMember(stack);

            if (flower == null || flower.getAge() < 1) {
                return ItemStack.EMPTY;
            }

            ItemStack pigment = new ItemStack(BotanyItemRegistration.PIGMENT.get());
            pigment.setDamageValue(
                    flower.getGenome().getPrimaryColor().getID()
            );

            return pigment;
        }

        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(
            CraftingContainer crafting
    ) {
        return NonNullList.withSize(
                crafting.getContainerSize(),
                ItemStack.EMPTY
        );
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return BotanyRecipeRegistration.PIGMENT.get();
    }
}
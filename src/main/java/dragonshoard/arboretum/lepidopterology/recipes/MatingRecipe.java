
package dragonshoard.arboretum.lepidopterology.recipes;

import dragonshoard.arboretum.api.lepidopterology.ButterflyManager;
import dragonshoard.arboretum.api.lepidopterology.EnumFlutterType;
import dragonshoard.arboretum.api.lepidopterology.IButterfly;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.registration.RecipeRegistration;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class MatingRecipe extends CustomRecipe {

    public MatingRecipe(ResourceLocation id, net.minecraft.world.item.crafting.CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer crafting, Level level) {
        boolean mated = true;
        int butterflies = 0;
        int sera = 0;

        for (int i = 0; i < crafting.getContainerSize(); i++) {
            ItemStack stack = crafting.getItem(i);

            if (ButterflyManager.butterflyRoot.isMember(
                    stack,
                    EnumFlutterType.BUTTERFLY)) {

                butterflies++;
                mated = ButterflyManager.butterflyRoot.isMated(stack);

            } else if (ButterflyManager.butterflyRoot.isMember(
                    stack,
                    EnumFlutterType.SERUM)) {

                sera++;
            }
        }

        return !mated && butterflies == 1 && sera == 1;
    }

    @Override
    public ItemStack assemble(
    		CraftingContainer crafting,
            RegistryAccess registryAccess) {

        IButterfly butterfly = null;
        IButterfly serum = null;

        for (int i = 0; i < crafting.getContainerSize(); i++) {
            ItemStack stack = crafting.getItem(i);

            if (ButterflyManager.butterflyRoot.isMember(
                    stack,
                    EnumFlutterType.BUTTERFLY)) {

                butterfly = ButterflyManager.butterflyRoot.getMember(stack);

            } else if (ButterflyManager.butterflyRoot.isMember(
                    stack,
                    EnumFlutterType.SERUM)) {

                serum = ButterflyManager.butterflyRoot.getMember(stack);
            }
        }

        if (butterfly == null || serum == null) {
            return ItemStack.EMPTY;
        }

        IButterfly mated = butterfly.copy();
        mated.mate(serum);

        return ButterflyManager.butterflyRoot.getMemberStack(
                mated,
                EnumFlutterType.BUTTERFLY
        );
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer crafting) {
        return NonNullList.withSize(crafting.getContainerSize(), ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistration.MATING.get();
    }
}

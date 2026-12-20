package dragonshoard.arboretum.core.gui.elements;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.core.NonNullList;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class IngredientElement extends AbstractItemElement {
    private final NonNullList<ItemStack> items;

    public IngredientElement(int xPos, int yPos, Ingredient ingredient) {
        super(xPos, yPos);
        items = NonNullList.create();
        for (ItemStack stack : ingredient.getItems()) {
            items.add(stack);
        }
    }

    public IngredientElement(int xPos, int yPos, NonNullList<ItemStack> items) {
        super(xPos, yPos);
        this.items = items;
    }

    @Override
    protected ItemStack getStack() {
        if (items.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int index = (int) (System.currentTimeMillis() / 1000 % items.size());
        return items.get(index);
    }
}


package dragonshoard.arboretum.storage;

import java.awt.Color;
import java.util.function.Predicate;

import dragonshoard.arboretum.api.storage.BackpackManager;
import dragonshoard.arboretum.api.storage.IBackpackDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class BackpackDefinition implements IBackpackDefinition {

    private final int primaryColor;
    private final int secondaryColor;
    private final Predicate<ItemStack> filter;

    public BackpackDefinition(Color primaryColor, Color secondaryColor) {
        this(
                primaryColor,
                secondaryColor,
                BackpackManager.backpackInterface.createBackpackFilter()
        );
    }

    public BackpackDefinition(
            Color primaryColor,
            Color secondaryColor,
            Predicate<ItemStack> filter
    ) {
        this.primaryColor = primaryColor.getRGB();
        this.secondaryColor = secondaryColor.getRGB();
        this.filter = filter;
    }

    @Override
    public Predicate<ItemStack> getFilter() {
        return filter;
    }

    @Override
    public String getName(ItemStack backpack) {
        return Component.translatable(
                backpack.getItem().getDescriptionId()
        ).getString();
    }

    @Override
    public int getPrimaryColour() {
        return primaryColor;
    }

    @Override
    public int getSecondaryColour() {
        return secondaryColor;
    }
}

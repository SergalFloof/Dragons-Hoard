
package dragonshoard.arboretum.core.genetics.analyzer;

import java.util.function.Supplier;

import dragonshoard.arboretum.api.genetics.IDatabaseTab;
import dragonshoard.arboretum.api.genetics.IIndividual;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public abstract class DatabaseTab<I extends IIndividual> implements IDatabaseTab<I> {

    private final Supplier<ItemStack> stackSupplier;
    private final String name;

    public DatabaseTab(String name, Supplier<ItemStack> stackSupplier) {
        this.name = name;
        this.stackSupplier = stackSupplier;
    }

    @Override
    public ItemStack getIconStack() {
        return stackSupplier.get();
    }

    @Override
    public String getTooltip(I individual) {
        return Component.translatable(
                "for.gui.database.tab." + name + ".name"
        ).getString();
    }
}

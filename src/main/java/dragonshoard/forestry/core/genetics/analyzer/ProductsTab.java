
package dragonshoard.forestry.core.genetics.analyzer;

import java.util.Collection;
import java.util.Collections;
import java.util.function.Supplier;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.gui.GuiElementAlignment;
import dragonshoard.forestry.api.gui.IDatabaseElement;
import dragonshoard.forestry.api.gui.IElementLayoutHelper;
import dragonshoard.forestry.core.gui.elements.GuiElementFactory;
import dragonshoard.forestry.core.gui.elements.ItemElement;
import dragonshoard.forestry.core.utils.Translator;

public class ProductsTab extends DatabaseTab<IIndividual> {

    public ProductsTab(Supplier<ItemStack> stackSupplier) {
        super("products", stackSupplier);
    }

    @Override
    public void createElements(
            IDatabaseElement container,
            IIndividual individual,
            ItemStack itemStack) {

        IElementLayoutHelper groupHelper = container.layoutHelper(
                (x, y) -> GuiElementFactory.INSTANCE
                        .createHorizontal(x + 4, y, 18)
                        .setDistance(2),
                90,
                0
        );

        Collection<ItemStack> products = getProducts(individual);

        if (!products.isEmpty()) {
            container.label(
                    Translator.translateToLocal("for.gui.beealyzer.produce"),
                    GuiElementAlignment.TOP_CENTER
            );

            products.forEach(product ->
                    groupHelper.add(new ItemElement(0, 0, product)));

            groupHelper.finish();
        }

        Collection<ItemStack> specialties = getSpecialties(individual);

        if (specialties.isEmpty()) {
            return;
        }

        container.label(
                Translator.translateToLocal("for.gui.beealyzer.specialty"),
                GuiElementAlignment.TOP_CENTER
        );

        specialties.forEach(specialty ->
                groupHelper.add(new ItemElement(0, 0, specialty)));

        groupHelper.finish();
    }

    private Collection<ItemStack> getSpecialties(IIndividual individual) {
        if (individual instanceof IBee bee) {
            return bee.getSpecialtyList();
        } else if (individual instanceof ITree tree) {
            return tree.getSpecialties().keySet();
        }

        return Collections.emptyList();
    }

    private Collection<ItemStack> getProducts(IIndividual individual) {
        if (individual instanceof IBee bee) {
            return bee.getProduceList();
        } else if (individual instanceof ITree tree) {
            return tree.getProducts().keySet();
        }

        return Collections.emptyList();
    }
}

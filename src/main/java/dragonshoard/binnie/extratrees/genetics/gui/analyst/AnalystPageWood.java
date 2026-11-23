
package dragonshoard.binnie.extratrees.genetics.gui.analyst;

import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAlleleBoolean;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.utils.datastructures.UniqueItemStackSet;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collection;

@OnlyIn(Dist.CLIENT)
public class AnalystPageWood extends Control implements ITitledWidget {

    public AnalystPageWood(
            IWidget parent,
            IArea area,
            ITree ind,
            IAnalystManager analystManager
    ) {
        super(parent, area);

        setColor(6697728);

        ITreeGenome genome = ind.getGenome();
        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 12;

        if (((IAlleleBoolean) genome.getActiveAllele(
                EnumTreeChromosome.FIREPROOF
        )).getValue()) {
            new ControlIconDisplay(
                    this,
                    (getWidth() - 16) / 2,
                    y,
                    analystManager.getIcons().getIconNoFire()
            ).addTooltip(
                    Translator.translateToLocal(
                            AnalystConstants.WOOD_KEY + ".fireproof"
                    )
            );
        } else {
            new ControlIconDisplay(
                    this,
                    (getWidth() - 16) / 2,
                    y,
                    analystManager.getIcons().getIconFire()
            ).addTooltip(
                    Translator.translateToLocal(
                            AnalystConstants.WOOD_KEY + ".flammable"
                    )
            );
        }

        y += 30;

        Collection<ItemStack> products = new UniqueItemStackSet();

        IAlleleTreeSpecies treeSpecies = genome.getPrimary();
        ItemStack stackWood = treeSpecies.getWoodProvider().getWoodStack();

        if (!stackWood.isEmpty()) {
            products.add(stackWood);
        }

        if (!products.isEmpty()) {
            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.WOOD_KEY + ".logs"
                    )
            ).setColor(getColor());

            y += 10;

            int width = products.size() * 18 - 2;
            int index = 0;

            for (ItemStack stack : products) {
                ControlItemDisplay display = new ControlItemDisplay(
                        this,
                        (getWidth() - width) / 2 + 18 * index,
                        y
                );

                display.setTooltip();
                display.setItemStack(stack);

                index++;
            }

            y += 26;
        }

        Collection<ItemStack> allProducts = new UniqueItemStackSet();
        allProducts.addAll(products);

        Collection<ItemStack> refinedProducts = new UniqueItemStackSet();
        refinedProducts.addAll(
                analystManager.getAllProductsAndFluids(allProducts)
        );

        if (!refinedProducts.isEmpty()) {
            y = analystManager.drawRefined(
                    this,
                    Translator.translateToLocal(
                            AnalystConstants.WOOD_KEY + ".refined"
                    ),
                    y,
                    refinedProducts
            );

            y += 8;
        }

        if (products.isEmpty()) {
            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.WOOD_KEY + ".noFruits"
                    )
            ).setColor(getColor());

            y += 28;
        }

        setSize(new Point(getWidth(), y + 8));
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.WOOD_KEY + ".title"
        );
    }
}

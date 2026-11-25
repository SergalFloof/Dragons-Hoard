
package dragonshoard.binnie.extratrees.genetics.gui.analyst;


import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.arboriculture.IAlleleFruit;
import dragonshoard.forestry.api.arboriculture.ITree;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.arboriculture.FruitProviderPod;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.utils.datastructures.UniqueItemStackSet;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collection;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class AnalystPageFruit extends Control implements ITitledWidget {

    public AnalystPageFruit(
            IWidget parent,
            IArea area,
            ITree ind,
            IAnalystManager analystManager) {

        super(parent, area);

        setColor(13382400);

        ITreeGenome genome = ind.getGenome();

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 12;

        IBreedingSystem treeSystem =
        		ForestryManagerBase.getManager(ManagerGenetics.class).getSystem(TreeManager.treeRoot);

        String yieldAlleleName = treeSystem.getAlleleName(
                EnumTreeChromosome.YIELD,
                genome.getActiveAllele(EnumTreeChromosome.YIELD)
        );

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.ITALIC
                        + Translator.translateToLocal(
                                AnalystConstants.FRUIT_KEY + ".yield"
                        )
                        + ": "
                        + yieldAlleleName
        ).setColor(getColor());

        y += 20;

        Collection<ItemStack> products = new UniqueItemStackSet();
        Collection<ItemStack> specialties = new UniqueItemStackSet();

        products.addAll(ind.getProducts().keySet());
        specialties.addAll(ind.getSpecialties().keySet());

        // Pod providers expose their drops through getProducts().
        if (genome.getFruitProvider() instanceof FruitProviderPod pod) {
            products.addAll(pod.getProducts().keySet());
        }

        if (!products.isEmpty()) {
            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.FRUIT_KEY + ".natural"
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

        if (!specialties.isEmpty()) {
            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.FRUIT_KEY + ".specialty"
                    )
            ).setColor(getColor());

            y += 10;

            int width = specialties.size() * 18 - 2;
            int index = 0;

            for (ItemStack stack : specialties) {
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
        allProducts.addAll(specialties);

        Collection<ItemStack> refinedProducts =
                new UniqueItemStackSet();

        refinedProducts.addAll(
                analystManager.getAllProductsAndFluids(allProducts)
        );

        if (!refinedProducts.isEmpty()) {
            y = analystManager.drawRefined(
                    this,
                    Translator.translateToLocal(
                            AnalystConstants.FRUIT_KEY + ".refined"
                    ),
                    y,
                    refinedProducts
            );

            y += 8;
        }

        if (products.isEmpty() && specialties.isEmpty()) {
            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.FRUIT_KEY + ".noFruits"
                    )
            ).setColor(getColor());

            y += 28;
        }

        new ControlTextCentered(
                this,
                y,
                Translator.translateToLocal(
                        AnalystConstants.FRUIT_KEY + ".possible"
                )
        ).setColor(getColor());

        y += 12;

        List<IAllele> fruitAlleles =
                dragonshoard.forestry.core.modules.ForestryManagerBase
                        .getManager(
                                dragonshoard.forestry.core.genetics.ManagerGenetics.class
                        )
                        .getChromosomeMap(TreeManager.treeRoot)
                        .get(EnumTreeChromosome.FRUITS);

        for (IFruitFamily family : genome.getPrimary().getSuitableFruit()) {
            Collection<ItemStack> stacks = new UniqueItemStackSet();

            for (IAllele allele : fruitAlleles) {
                if (!(allele instanceof IAlleleFruit fruitAllele)) {
                    continue;
                }

                if (fruitAllele.getProvider().getFamily() != family) {
                    continue;
                }

                stacks.addAll(
                        fruitAllele.getProvider().getProducts().keySet()
                );

                stacks.addAll(
                        fruitAllele.getProvider().getSpecialty().keySet()
                );

                if (allele.getUID().contains("fruitCocoa")) {
                    stacks.add(new ItemStack(Items.COCOA_BEANS));
                } else if (fruitAllele.getProvider() instanceof FruitProviderPod pod) {
                    stacks.addAll(pod.getProducts().keySet());
                }
            }

            y = analystManager.drawRefined(
                    this,
                    ChatFormatting.ITALIC + family.getName(),
                    y,
                    stacks
            );

            y += 2;
        }

        setSize(new Point(getWidth(), y + 8));
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.FRUIT_KEY + ".title"
        );
    }
}

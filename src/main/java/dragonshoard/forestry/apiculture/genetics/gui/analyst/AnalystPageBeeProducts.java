
package dragonshoard.forestry.apiculture.genetics.gui.analyst;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.apiculture.ModuleApiculture;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.ControlFluidDisplay;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.CraftGUIUtil;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.utils.FluidStackUtil;
import dragonshoard.forestry.core.utils.ForestryRecipeUtil;
import dragonshoard.forestry.core.utils.TimeUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.utils.datastructures.UniqueItemStackSet;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.modules.ForestryManagerBase;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.FluidStack;

public class AnalystPageBeeProducts extends Control
        implements ITitledWidget {

    public AnalystPageBeeProducts(
            IWidget parent,
            IArea area,
            IBee ind,
            IAnalystManager analystManager
    ) {
        super(parent, area);

        setColor(0xcc3300);

        IBeeGenome genome = ind.getGenome();
        float speed = genome.getSpeed();

        float modeSpeed = BeeManager.beeRoot
                .getBeekeepingMode(Window.get(this).getWorld())
                .getBeeModifier()
                .getProductionModifier(genome, 1.0F);

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 12;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.ITALIC
                        + Translator.translateToLocal(
                                AnalystConstants.PRODUCTS_KEY + ".rate"
                        )
                        + ": "
                        + ForestryManagerBase
                        .getManager(ManagerGenetics.class)
                        .getSystem(BeeManager.beeRoot)
                        .getAlleleName(
                                EnumBeeChromosome.SPEED,
                                genome.getActiveAllele(EnumBeeChromosome.SPEED)
                        )
        ).setColor(getColor());

        y += 20;

        Collection<ItemStack> refinedProducts =
                new UniqueItemStackSet();

        Collection<ItemStack> productList =
                new UniqueItemStackSet();

        Map<ItemStack, Float> products = new HashMap<>();

        products.putAll(genome.getPrimary().getProductChances());

        for (Map.Entry<ItemStack, Float> entry :
                genome.getSecondary().getProductChances().entrySet()) {

            products.merge(
                    entry.getKey(),
                    entry.getValue(),
                    Float::sum
            );
        }

        if (!products.isEmpty()) {
            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.PRODUCTS_KEY + ".natural"
                    )
            ).setColor(getColor());

            y += 12;

            for (Map.Entry<ItemStack, Float> entry : products.entrySet()) {
                if (!productList.add(entry.getKey())) {
                    continue;
                }

                refinedProducts.addAll(
                        analystManager.getAllProducts(entry.getKey())
                );

                createProductEntry(
                        entry.getKey(),
                        entry.getValue(),
                        y,
                        speed * modeSpeed
                );

                y += 18;
            }

            y += 12;
        }

        products = genome.getPrimary().getSpecialtyChances();

        if (!products.isEmpty()) {
            new ControlTextCentered(
                    this,
                    y,
                    Translator.translateToLocal(
                            AnalystConstants.PRODUCTS_KEY + ".specialty"
                    )
            ).setColor(getColor());

            y += 12;

            for (Map.Entry<ItemStack, Float> entry : products.entrySet()) {
                refinedProducts.addAll(
                        analystManager.getAllProducts(entry.getKey())
                );

                createProductEntry(
                        entry.getKey(),
                        entry.getValue(),
                        y,
                        speed * modeSpeed
                );

                y += 18;
            }

            y += 12;
        }

        new ControlTextCentered(
                this,
                y,
                Translator.translateToLocal(
                        AnalystConstants.PRODUCTS_KEY + ".refined"
                )
        ).setColor(getColor());

        y += 12;

        Collection<ItemStack> level2Products =
                new UniqueItemStackSet();

        for (ItemStack stack : refinedProducts) {
            level2Products.addAll(
                    analystManager.getAllProducts(stack)
            );
        }

        refinedProducts.addAll(level2Products);

        level2Products = new UniqueItemStackSet();

        for (ItemStack stack : refinedProducts) {
            level2Products.addAll(
                    analystManager.getAllProducts(stack)
            );
        }

        refinedProducts.addAll(level2Products);

        NonNullList<FluidStack> allFluids =
                analystManager.getAllFluidsFromItems(refinedProducts);

        int maxBiomePerLine = (int) (
                (getWidth() + 2.0F - 16.0F) / 18.0F
        );

        int biomeListX = (
                getWidth()
                        - (
                                Math.min(
                                        maxBiomePerLine,
                                        allFluids.size() + refinedProducts.size()
                                ) * 18 - 2
                        )
        ) / 2;

        int dx = 0;
        int dy = 0;

        for (ItemStack stack : refinedProducts) {
            if (dx >= 18 * maxBiomePerLine) {
                dx = 0;
                dy += 18;
            }

            ControlItemDisplay display =
                    new ControlItemDisplay(this, biomeListX + dx, y + dy);

            display.setItemStack(stack);
            display.setTooltip();

            dx += 18;
        }

        for (FluidStack fluidStack : allFluids) {
            if (dx >= 18 * maxBiomePerLine) {
                dx = 0;
                dy += 18;
            }

            ItemStack container =
                    FluidStackUtil.getContainer(fluidStack);

            if (container == null) {
                ControlFluidDisplay display =
                        new ControlFluidDisplay(this, biomeListX + dx, y + dy);

                display.setFluidStack(fluidStack);
                display.setTooltip();
            } else {
                ControlItemDisplay display =
                        new ControlItemDisplay(this, biomeListX + dx, y + dy);

                display.setItemStack(container);
                display.setTooltip();
            }

            dx += 18;
        }

        setSize(new Point(getWidth(), y + dy + 18 + 8));
    }

    private void createProductEntry(
            ItemStack key,
            Float value,
            int y,
            float speed
    ) {
        ControlItemDisplay item =
                new BeeProductItem(this, y, key);

        item.setTooltip();

        ControlText textWidget =
                new ControlTextCentered(this, y + 4, "");

        textWidget.setColor(getColor());

        CraftGUIUtil.moveWidget(
                textWidget,
                new Point(12, 0)
        );

        item.setItemStack(key);

        int time = (int) (
                ModuleApiculture.ticksPerBeeWorkCycle * 100.0
                        / (speed * value)
        );

        textWidget.setValue(
                Translator.translateToLocal(
                        AnalystConstants.PRODUCTS_KEY + ".every"
                )
                        + ' '
                        + TimeUtil.getTimeString(time)
        );
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                AnalystConstants.PRODUCTS_KEY + ".title"
        );
    }

    private static class BeeProductItem extends ControlItemDisplay {

        private final ItemStack key;

        public BeeProductItem(
                AnalystPageBeeProducts parent,
                int y,
                ItemStack key
        ) {
            super(parent, 16, y);
            this.key = key;
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void getTooltip(
                Tooltip tooltip,
                TooltipFlag tooltipFlag
        ) {
            super.getTooltip(tooltip, tooltipFlag);

            NonNullList<ItemStack> centrifugeProducts =
                    NonNullList.create();

            ForestryRecipeUtil.getCentrifugeOutputs(
                    key,
                    centrifugeProducts
            );

            if (!centrifugeProducts.isEmpty()) {
                tooltip.add(
                        Translator.translateToLocal(
                                AnalystConstants.PRODUCTS_KEY + ".centrifuges"
                        ) + ": "
                );

                for (ItemStack product : centrifugeProducts) {
                    tooltip.add(
                            product,
                            product.getHoverName().getString()
                    );
                }
            }

            NonNullList<ItemStack> squeezerProducts =
                    NonNullList.create();

            ForestryRecipeUtil.getSqueezerOutputs(
                    key,
                    squeezerProducts
            );

            if (!squeezerProducts.isEmpty()) {
                tooltip.add(
                        Translator.translateToLocal(
                                AnalystConstants.PRODUCTS_KEY + ".squeezes"
                        ) + ": "
                );

                for (ItemStack product : squeezerProducts) {
                    tooltip.add(
                            product,
                            product.getHoverName().getString()
                    );
                }
            }
        }
    }
}

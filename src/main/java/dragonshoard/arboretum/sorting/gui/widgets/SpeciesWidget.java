package dragonshoard.arboretum.sorting.gui.widgets;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.gui.GuiUtil;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.gui.widgets.Widget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.sorting.gui.GuiGeneticFilter;
import dragonshoard.arboretum.sorting.gui.ISelectableProvider;
import dragonshoard.core.util.SoundUtil;

public class SpeciesWidget extends Widget implements ISelectableProvider<IAlleleSpecies> {

    private static final ImmutableMap<IAlleleSpecies, ItemStack> ITEMS = createEntries();

    private final ImmutableSet<IAlleleSpecies> entries;
    private final Direction facing;
    private final int index;
    private final boolean active;
    private final GuiGeneticFilter gui;

    public SpeciesWidget(
            WidgetManager manager,
            int xPos,
            int yPos,
            Direction facing,
            int index,
            boolean active,
            GuiGeneticFilter gui
    ) {
        super(manager, xPos, yPos);
        this.facing = facing;
        this.index = index;
        this.active = active;
        this.gui = gui;

        ImmutableSet.Builder<IAlleleSpecies> entries = ImmutableSet.builder();

        for (ISpeciesRoot root : AlleleManager.alleleRegistry.getSpeciesRoot().values()) {
            IBreedingTracker tracker = root.getBreedingTracker(
                    manager.minecraft.level,
                    manager.minecraft.player.getGameProfile()
            );

            for (String uid : tracker.getDiscoveredSpecies()) {
                IAllele allele = AlleleManager.alleleRegistry.getAllele(uid);

                if (allele instanceof IAlleleSpecies species) {
                    entries.add(species);
                }
            }
        }

        this.entries = entries.build();
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        int x = xPos + startX;
        int y = yPos + startY;

        IFilterLogic logic = gui.getLogic();
        IAlleleSpecies allele = (IAlleleSpecies) logic.getGenomeFilter(facing, index, active);

        if (allele != null) {
            GuiUtil.drawItemStack(graphics, ITEMS.getOrDefault(allele, ItemStack.EMPTY), x, y);
        }

        if (gui.selection.isSame(this)) {
            graphics.blit(SelectionWidget.TEXTURE, x - 1, y - 1, 212, 0, 18, 18);
        }
    }

    @Override
    public ImmutableSet<IAlleleSpecies> getEntries() {
        return entries;
    }

    @Override
    public void onSelect(@Nullable IAlleleSpecies selectable) {
        IFilterLogic logic = gui.getLogic();

        if (logic.setGenomeFilter(facing, index, active, selectable)) {
            logic.sendToServer(facing, index, active, selectable);
        }

        if (gui.selection.isSame(this)) {
            gui.onModuleClick(this);
        }

        SoundUtil.playButtonClick();
    }

    @Override
    public void draw(GuiGraphics graphics, IAlleleSpecies selectable, int x, int y) {
        GuiUtil.drawItemStack(graphics, ITEMS.getOrDefault(selectable, ItemStack.EMPTY), x, y);
    }

    @Override
    public String getName(IAlleleSpecies selectable) {
        return selectable.getAlleleName();
    }

    @Nullable
    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        IFilterLogic logic = gui.getLogic();
        IAlleleSpecies allele = (IAlleleSpecies) logic.getGenomeFilter(facing, index, active);

        if (allele == null) {
            return null;
        }

        ToolTip tooltip = new ToolTip();
        tooltip.add(getName(allele));
        return tooltip;
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        ItemStack stack = Minecraft.getInstance().player.containerMenu.getCarried();

        if (!stack.isEmpty()) {
            IIndividual individual = AlleleManager.alleleRegistry.getIndividual(stack);

            if (individual != null) {
                IGenome genome = individual.getGenome();
                onSelect(mouseButton == 0 ? genome.getPrimary() : genome.getSecondary());
                return;
            }
        }

        if (mouseButton == 1) {
            onSelect(null);
        } else {
            SoundUtil.playButtonClick();
            gui.onModuleClick(this);
        }
    }

    private static ImmutableMap<IAlleleSpecies, ItemStack> createEntries() {
        ImmutableMap.Builder<IAlleleSpecies, ItemStack> entries = ImmutableMap.builder();

        for (ISpeciesRoot root : AlleleManager.alleleRegistry.getSpeciesRoot().values()) {
            for (IIndividual individual : root.getIndividualTemplates()) {
                IAlleleSpecies species = individual.getGenome().getPrimary();
                ItemStack itemStack = root.getMemberStack(
                        root.templateAsIndividual(root.getTemplate(species)),
                        root.getIconType()
                );

                entries.put(species, itemStack);
            }
        }

        return entries.build();
    }
    
    
}
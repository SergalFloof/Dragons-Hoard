
package dragonshoard.arboretum.genetics.machine.craftgui;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.core.IControlValue;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.genetics.GeneTracker;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ControlGeneScroll extends Control
        implements IControlValue<IBreedingSystem> {

    private String filter;

    @Nullable
    private IBreedingSystem system;

    protected ControlGeneScroll(
            final IWidget parent,
            final int x,
            final int y,
            final int w,
            final int h
    ) {
        super(parent, x, y, w, h);
        this.filter = "";
        this.system = null;
    }

    public void setFilter(final String filter) {
        this.filter = filter.toLowerCase();
        this.refresh();
    }

    public void setGenes(final IBreedingSystem system) {
        this.system = system;
        this.refresh();
    }

    public void refresh() {
        if (this.system == null) {
            return;
        }

        this.deleteAllChildren();

        Window window = Window.get(this);

        if (!(window.getWorld() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }

        GeneTracker tracker = GeneTracker.getClientTracker(
                window.getUsername()
        );

        ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        Map<IChromosomeType, List<IAllele>> genes =
                genetics.getChromosomeMap(this.system.getSpeciesRoot());

        int x = 0;
        int y = 0;

        boolean master = ((WindowGeneBank) window).isMaster();

        for (Map.Entry<IChromosomeType, List<IAllele>> entry
                : genes.entrySet()) {

            List<IAllele> discovered = new ArrayList<>();

            for (IAllele allele : entry.getValue()) {
                Gene gene = new Gene(
                        allele,
                        entry.getKey(),
                        this.system.getSpeciesRoot()
                );

                if ((master || tracker.isSequenced(gene))
                        && gene.getName().toLowerCase().contains(this.filter)) {
                    discovered.add(allele);
                }
            }

            if (discovered.isEmpty()) {
                continue;
            }

            x = 0;

            new ControlText(
                    this,
                    new Point(x, y),
                    this.system.getChromosomeName(entry.getKey())
            );

            y += 12;

            for (IAllele allele : discovered) {
                if (x + 18 > this.getSize().xPos()) {
                    y += 20;
                    x = 0;
                }

                new ControlGene(
                        this,
                        x,
                        y,
                        new Gene(
                                allele,
                                entry.getKey(),
                                this.system.getSpeciesRoot()
                        )
                );

                x += 18;
            }

            y += 24;
        }

        this.setSize(new Point(this.getSize().xPos(), y));
    }

    @Override
    public IBreedingSystem getValue() {
        return this.system;
    }

    @Override
    public void setValue(final IBreedingSystem system) {
        this.setGenes(system);
    }
}

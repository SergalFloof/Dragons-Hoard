
package dragonshoard.arboretum.genetics.machine.craftgui;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.events.EventHandlerOrigin;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.ControlText;
import dragonshoard.arboretum.core.gui.controls.ControlTextEdit;
import dragonshoard.arboretum.core.gui.controls.scroll.ControlScrollableContent;
import dragonshoard.arboretum.core.gui.controls.tab.ControlTabBar;
import dragonshoard.arboretum.core.gui.events.EventTextEdit;
import dragonshoard.arboretum.core.gui.events.EventValueChanged;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlTabIcon;
import dragonshoard.arboretum.core.gui.window.Panel;
import dragonshoard.arboretum.core.gui.window.WindowMachine;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.genetics.genetics.Engineering;
import dragonshoard.arboretum.genetics.genetics.GeneTracker;

public class WindowGeneBank extends WindowMachine {

    private final boolean master;
    private ControlGeneScroll genes;

    public WindowGeneBank(
            final Player player,
            final Container inventory,
            final Dist side
    ) {
        this(player, inventory, side, false);
    }

    public WindowGeneBank(
            final Player player,
            final Container inventory,
            final Dist side,
            final boolean master
    ) {
        super(320, 224, player, inventory, side);
        this.master = master;
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        super.receiveGuiNBTOnServer(player, name, nbt);

        if (!name.equals("gene-select")) {
            return;
        }

        Gene gene = new Gene(nbt.getCompound("gene"));

        ItemStack held = player.containerMenu.getCarried();
        ItemStack converted = Engineering.addGene(held, gene);

        player.containerMenu.setCarried(converted);
        player.containerMenu.broadcastChanges();
    }

    @Override
    public void initialiseServer() {
        if (!(this.getWorld() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }

        GeneTracker tracker = GeneTracker.getTracker(
                serverLevel,
                this.getUsername()
        );

        tracker.synchToPlayer(
                (net.minecraft.server.level.ServerPlayer) this.getPlayer()
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        super.initialiseClient();

        this.addEventHandler(
                EventValueChanged.class,
                event -> {
                    if (event.getValue() instanceof IBreedingSystem system) {
                        this.genes.setValue(system);
                    }
                }
        );

        int x = 16;
        final int y = 32;

        new ControlPlayerInventory(this, x, y);
        x += 124;

        int boxX = x;
        final int geneBoxWidth = 120;

        new Panel(
                this,
                boxX + 24,
                32,
                geneBoxWidth,
                120,
                MinecraftGUI.PanelType.BLACK
        );

        new Panel(
                this,
                boxX + 24 + geneBoxWidth,
                32,
                14,
                120,
                MinecraftGUI.PanelType.GRAY
        );

        final ControlScrollableContent<ControlGeneScroll> scroll =
                new ControlScrollableContent<>(
                        this,
                        boxX + 24 + 2,
                        34,
                        geneBoxWidth + 10,
                        116,
                        12
                );

        final ControlTextEdit edit = new ControlTextEdit(
                this,
                boxX + 27 + geneBoxWidth - 70,
                18,
                80,
                12
        );

        this.addEventHandler(
                EventTextEdit.class,
                EventHandlerOrigin.SELF,
                edit,
                event -> {
                    String value = event.getValue();

                    if (value == null) {
                        value = "";
                    }

                    this.genes.setFilter(value);
                }
        );

        this.genes = new ControlGeneScroll(
                scroll,
                1,
                1,
                geneBoxWidth,
                116
        );

        scroll.setScrollableContent(this.genes);

        ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        IBreedingSystem firstSystem = genetics.getFirstActiveSystem();

        this.genes.setGenes(firstSystem);

        final ControlTabBar<IBreedingSystem> tabBar =
                new GeneBankTabBar(this, boxX);

        tabBar.setValue(firstSystem);

        boxX -= 8;

        new ControlTabBar<>(
                this,
                boxX + 8,
                160,
                16,
                50,
                Alignment.LEFT,
                Arrays.asList("Info", "Stats", "Ranking")
        );

        final Panel panelProject = new Panel(
                this,
                boxX + 24,
                160,
                geneBoxWidth + 20,
                50,
                MinecraftGUI.PanelType.BLACK
        );

        int totalGenes = 0;
        int seqGenes = 0;

        GeneTracker tracker = GeneTracker.getClientTracker(
                this.getUsername()
        );

        for (IBreedingSystem system : genetics.getActiveSystems()) {
            Map<IChromosomeType, List<IAllele>> chromosomeMap =
                    genetics.getChromosomeMap(system.getSpeciesRoot());

            for (Map.Entry<IChromosomeType, List<IAllele>> entry
                    : chromosomeMap.entrySet()) {

                totalGenes += entry.getValue().size();

                for (IAllele allele : entry.getValue()) {
                    Gene gene = new Gene(
                            allele,
                            entry.getKey(),
                            system.getSpeciesRoot()
                    );

                    if (tracker.isSequenced(gene)) {
                        seqGenes++;
                    }
                }
            }
        }

        new ControlText(
                panelProject,
                new Point(4, 4),
                "§nFull Genome Project"
        );

        new ControlText(
                panelProject,
                new Point(4, 18),
                "§oSequenced §r"
                        + seqGenes
                        + '/'
                        + totalGenes
                        + " §oGenes"
        );
    }

    @Override
    public String getTitle() {
        return "Gene Bank";
    }

    @Override
    protected String getModId() {
        return Constants.ASSETS;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "gene_bank";
    }

    public boolean isMaster() {
        return this.master;
    }

    // TODO: why is this unused?
    public static class ChromosomeType {

        IChromosomeType chromosome;
        IBreedingSystem system;

        public ChromosomeType(
                final IChromosomeType chromosome,
                final IBreedingSystem system
        ) {
            this.chromosome = chromosome;
            this.system = system;
        }

        @Override
        public String toString() {
            return this.system.getChromosomeName(this.chromosome);
        }
    }

    private static class GeneBankTabBar
            extends ControlTabBar<IBreedingSystem> {

        public GeneBankTabBar(
                final WindowGeneBank windowGeneBank,
                final int boxX
        ) {
            super(
                    windowGeneBank,
                    boxX,
                    32,
                    24,
                    120,
                    Alignment.LEFT,
                    ForestryManagerBase
                            .getManager(ManagerGenetics.class)
                            .getActiveSystems(),
                    (x, y, w, h, value) ->
                            new GeneBankTab(
                                    windowGeneBank,
                                    x,
                                    y,
                                    w,
                                    h,
                                    value
                            )
            );
        }

        private static class GeneBankTab
                extends ControlTabIcon<IBreedingSystem> {

            private final WindowGeneBank windowGeneBank;

            public GeneBankTab(
                    final WindowGeneBank windowGeneBank,
                    final int x,
                    final int y,
                    final int w,
                    final int h,
                    final IBreedingSystem value
            ) {
                super(x, y, w, h, value);
                this.windowGeneBank = windowGeneBank;
            }

            @Override
            public void getTooltip(
                    final Tooltip tooltip,
                    final TooltipFlag tooltipFlag
            ) {
                tooltip.add(this.getValue().toString());

                int totalGenes = 0;
                int seqGenes = 0;

                GeneTracker tracker = GeneTracker.getClientTracker(
                        this.windowGeneBank.getUsername()
                );

                ManagerGenetics genetics =
                        ForestryManagerBase.getManager(ManagerGenetics.class);

                Map<IChromosomeType, List<IAllele>> chromosomeMap =
                        genetics.getChromosomeMap(
                                this.getValue().getSpeciesRoot()
                        );

                for (Map.Entry<IChromosomeType, List<IAllele>> entry
                        : chromosomeMap.entrySet()) {

                    totalGenes += entry.getValue().size();

                    for (IAllele allele : entry.getValue()) {
                        Gene gene = new Gene(
                                allele,
                                entry.getKey(),
                                this.getValue().getSpeciesRoot()
                        );

                        if (tracker.isSequenced(gene)) {
                            seqGenes++;
                        }
                    }
                }

                tooltip.add(seqGenes + "/" + totalGenes + " Genes");
            }
        }
    }
}

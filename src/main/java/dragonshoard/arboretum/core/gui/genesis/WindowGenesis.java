package dragonshoard.arboretum.core.gui.genesis;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.core.gui.events.EventHandlerOrigin;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.BreedingSystem;
import dragonshoard.arboretum.core.genetics.Gene;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlGenesisOption;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlListBox;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlTextOption;
import dragonshoard.arboretum.core.gui.controls.tab.ControlTabBar;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.events.EventValueChanged;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftGUI;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlTabIcon;
import dragonshoard.arboretum.core.gui.window.Panel;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.core.util.Translator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WindowGenesis extends Window {

    private static final String ACTION_GENESIS = "genesis";

    private ISpeciesRoot root;
    private IAllele[] template;

    private ControlListBox<Gene> geneList;
    private ControlListBox<Gene> geneOptions;

    private Panel panelPickup;

    public WindowGenesis(
            final Player player,
            @Nullable final net.minecraft.world.Container inventory,
            final Dist side
    ) {
        super(342, 228, player, inventory, side);
    }

    @Override
    protected String getModId() {
        return Constants.MOD_ID;
    }

    @Override
    protected String getBackgroundTextureName() {
        return "Genesis";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        new ControlPlayerInventory(this);

        this.setTitle(Translator.translateToLocal("dragonshoard.forestry.gui.genesis.title"));

        final ControlTabBar<IBreedingSystem> tabSystems =
                new GenesisTabSystems(this);

        this.root = ForestryManagerBase
                .getManager(ManagerGenetics.class)
                .getFirstActiveSystem()
                .getSpeciesRoot();

        this.template = this.root.getDefaultTemplate();

        final Area one = new Area(32, 28, 170, 100);
        final Area two = new Area(214, 28, 100, 100);

        new Panel(this, one.outset(1), MinecraftGUI.PanelType.BLACK);
        new Panel(this, two.outset(1), MinecraftGUI.PanelType.BLACK);

        this.geneList = new GeneList(this, one);
        this.geneOptions = new GeneOptions(this, two);

        this.panelPickup = new Panel(
                this,
                16,
                140,
                60,
                42,
                MinecraftGUI.PanelType.BLACK
        );

        tabSystems.addEventHandler(
                EventValueChanged.class,
                EventHandlerOrigin.SELF,
                tabSystems,
                event -> {
                    final Object value = event.getValue();

                    if (!(value instanceof BreedingSystem breedingSystem)) {
                        return;
                    }

                    this.root = breedingSystem.getSpeciesRoot();
                    this.template = this.root.getDefaultTemplate();

                    this.refreshTemplate(null);
                }
        );

        this.geneList.addEventHandler(
                EventValueChanged.class,
                EventHandlerOrigin.SELF,
                this.geneList,
                event -> {
                    final Object value = event.getValue();

                    if (!(value instanceof Gene gene)) {
                        return;
                    }

                    final ManagerGenetics genetics =
                            ForestryManagerBase.getManager(ManagerGenetics.class);

                    final Map<IChromosomeType, List<IAllele>> map =
                            genetics.getChromosomeMap(this.root);

                    final List<Gene> options = new ArrayList<>();

                    final IChromosomeType chromosomeType =
                            gene.getChromosome();

                    final List<IAllele> alleles = map.get(chromosomeType);

                    if (alleles == null) {
                        this.geneOptions.setOptions(options);
                        return;
                    }

                    for (final IAllele allele : alleles) {
                        options.add(
                                new Gene(allele, chromosomeType, this.root)
                        );
                    }

                    this.geneOptions.setOptions(options);
                }
        );

        this.geneOptions.addEventHandler(
                EventValueChanged.class,
                EventHandlerOrigin.SELF,
                this.geneOptions,
                event -> {
                    final Object value = event.getValue();

                    if (!(value instanceof Gene gene)) {
                        return;
                    }

                    final IChromosomeType chromosomeType =
                            gene.getChromosome();

                    final ISpeciesRoot speciesRoot =
                            gene.getSpeciesRoot();

                    final IAllele allele = gene.getAllele();

                    if (chromosomeType
                            == speciesRoot.getSpeciesChromosomeType()) {
                        this.template = speciesRoot.getTemplate(
                                allele.getUID()
                        );
                    } else {
                        this.template[chromosomeType.ordinal()] = allele;
                    }

                    this.refreshTemplate(chromosomeType);
                }
        );

        this.refreshTemplate(null);
    }

    private void refreshTemplate(
            @Nullable final IChromosomeType selection
    ) {
        final List<Gene> genes = new ArrayList<>();

        final ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        final IChromosomeType[] chromosomeTypes =
                genetics.getChromosomeMap(this.root)
                        .keySet()
                        .toArray(new IChromosomeType[0]);

        for (final IChromosomeType type : chromosomeTypes) {
            final IAllele allele = this.template[type.ordinal()];

            if (allele == null) {
                throw new NullPointerException(
                        "Allele missing for Chromosome " + type.getName()
                );
            }

            genes.add(new Gene(allele, type, this.root));
        }

        this.geneList.setOptions(genes);

        if (selection != null) {
            this.geneList.setValue(
                    new Gene(
                            this.template[selection.ordinal()],
                            selection,
                            this.root
                    )
            );
        } else {
            this.geneOptions.setOptions(new ArrayList<>());
        }

        this.refreshPickup();
    }

    private void refreshPickup() {
        this.panelPickup.deleteAllChildren();

        int i = 0;

        final ManagerGenetics genetics =
                ForestryManagerBase.getManager(ManagerGenetics.class);

        final IBreedingSystem system = genetics.getSystem(this.root);

        for (final ISpeciesType type : system.getActiveTypes()) {
            final IIndividual individual =
                    this.root.templateAsIndividual(this.template);

            individual.analyze();

            final ItemStack stack =
                    this.root.getMemberStack(individual, type);

            final ControlItemDisplay display = new ControlItemDisplay(
                    this.panelPickup,
                    4 + i % 3 * 18,
                    4 + i / 3 * 18
            );

            display.setItemStack(stack);
            display.setTooltip();

            display.addEventHandler(
                    EventMouse.Down.class,
                    EventHandlerOrigin.SELF,
                    display,
                    event -> {
                        final CompoundTag tag = stack.save(new CompoundTag());

                        Window.get(event.getOrigin()).sendClientAction(
                                ACTION_GENESIS,
                                tag
                        );
                    }
            );

            i++;
        }
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        super.receiveGuiNBTOnServer(player, name, nbt);

        if (!name.equals(ACTION_GENESIS)) {
            return;
        }

        final ItemStack stack = ItemStack.of(nbt);

        if (stack.isEmpty()) {
            return;
        }

        final ItemStack playerStack = player.containerMenu.getCarried();

        if (playerStack.isEmpty()) {
            player.containerMenu.setCarried(stack);
        } else if (ItemStack.isSameItemSameTags(playerStack, stack)) {
            final int combinedCount =
                    playerStack.getCount() + stack.getCount();

            if (combinedCount <= playerStack.getMaxStackSize()) {
                final ItemStack mergedStack = playerStack.copy();
                mergedStack.grow(stack.getCount());

                player.containerMenu.setCarried(mergedStack);
            }
        }

        player.containerMenu.broadcastChanges();
    }

    private static class GenesisTabSystems
            extends ControlTabBar<IBreedingSystem> {

        public GenesisTabSystems(final WindowGenesis windowGenesis) {
            super(
                    windowGenesis,
                    8,
                    28,
                    23,
                    100,
                    Alignment.LEFT,
                    ForestryManagerBase.getManager(ManagerGenetics.class)
                    .getActiveSystems(),
                    GenesisTabIcon::new
            );
        }

        private static class GenesisTabIcon
                extends ControlTabIcon<IBreedingSystem> {

            public GenesisTabIcon(
                    final int x,
                    final int y,
                    final int width,
                    final int height,
                    final IBreedingSystem value
            ) {
                super(x, y, width, height, value);
            }

            @Override
            public ItemStack getItemStack() {
                final ISpeciesType type = this.value.getDefaultType();
                final IIndividual individual =
                        this.value.getDefaultIndividual();

                return this.value.getSpeciesRoot()
                        .getMemberStack(individual, type);
            }

            @Override
            public String getName() {
                return this.value.getName();
            }

            @Override
            public int getOutlineColour() {
                return this.value.getColour();
            }

            @Override
            public boolean hasOutline() {
                return true;
            }
        }
    }

    private static class GeneList extends ControlListBox<Gene> {

        public GeneList(
                final WindowGenesis windowGenesis,
                final Area area
        ) {
            super(
                    windowGenesis,
                    area.xPos(),
                    area.yPos(),
                    area.width(),
                    area.height(),
                    10
            );
        }

        @Override
        public IWidget createOption(final Gene value, final int y) {
            return new ControlGenesisOption(
                    this.getContent(),
                    value,
                    y
            );
        }
    }

    private static class GeneOptions extends ControlListBox<Gene> {

        public GeneOptions(
                final WindowGenesis windowGenesis,
                final Area area
        ) {
            super(
                    windowGenesis,
                    area.xPos(),
                    area.yPos(),
                    area.width(),
                    area.height(),
                    10
            );
        }

        @Override
        public IWidget createOption(final Gene value, final int y) {
            return new ControlTextOption<>(
                    this.getContent(),
                    value,
                    y
            );
        }
    }
}
package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystPagePlugin;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.Widget;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.scroll.ControlScrollableContent;
import dragonshoard.arboretum.core.gui.events.EventKey;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.InventoryType;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.WindowInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlPlayerInventory;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlide;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlSlot;
import dragonshoard.arboretum.core.gui.window.Panel;
import dragonshoard.arboretum.core.machines.inventory.SlotValidator;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.genetics.Genetics;
import dragonshoard.arboretum.genetics.core.GeneticsGUI;
import dragonshoard.arboretum.genetics.item.GeneticsItems;
import dragonshoard.arboretum.genetics.modules.ModuleMachine;
import dragonshoard.core.util.Translator;

import com.mojang.authlib.GameProfile;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WindowAnalyst extends Window {

    private static final Logger LOGGER = LogManager.getLogger();

    @Nullable
    private IWidget baseWidget;

    private ControlScrollableContent leftPage;
    private ControlScrollableContent rightPage;

    @Nullable
    private Control tabBar;

    private Panel analystPanel;

    private final List<ITitledWidget> analystPages;

    @Nullable
    private IArea analystPageSize;

    private final boolean isDatabase;
    private final boolean isMaster;
    private final boolean lockedSearch;

    @Nullable
    private IIndividual current;

    @Nullable
    private IBreedingSystem currentSystem;

    private Control analystNone;
    private ControlSlide slideUpInv;

    public WindowAnalyst(
            Player player,
            @Nullable Container inventory,
            Dist side,
            boolean database,
            boolean master
    ) {
        super(312, 230, player, inventory, side);

        analystPages = new ArrayList<>();
        isDatabase = database;
        isMaster = master;
        lockedSearch = isDatabase;
    }

    public static GeneticsGUI.WindowFactory create(
            boolean database,
            boolean master
    ) {
        return (player, inventory, side) ->
                new WindowAnalyst(player, inventory, side, database, master);
    }

    @Override
    protected String getModId() {
        return Genetics.instance.getModId();
    }

    @Override
    protected String getBackgroundTextureName() {
        return "Analyst";
    }

    private ManagerGenetics getGeneticsManager() {
        return ForestryManagerBase.getManager(ManagerGenetics.class);
    }

    private void setupValidators() {
        if (!isDatabase) {
            getWindowInventory().setValidator(
                    0,
                    new AnalystSlotValidator(this)
            );

            getWindowInventory().setValidator(
                    1,
                    new SlotValidator.Item(
                            GeneticsItems.DNADye.get(1),
                            ModuleMachine.getSpriteDye()
                    )
            );
        }
    }

    @Override
    public void initialiseServer() {
        Collection<IBreedingSystem> activeSystems =
                getGeneticsManager().getActiveSystems();

        for (IBreedingSystem system : activeSystems) {
            ISpeciesRoot root = system.getSpeciesRoot();

            if (root != null) {
                IBreedingTracker tracker =
                        root.getBreedingTracker(getWorld(), getUsername());

                if (tracker != null) {
                    tracker.synchToPlayer(getPlayer());
                }
            }
        }

        getWindowInventory().createSlot(0);
        getWindowInventory().createSlot(1);

        setupValidators();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        setTitle(
                isDatabase
                        ? (isMaster
                                ? Translator.translateToLocal(
                                        "genetics.gui.registry.master.title"
                                )
                                : Translator.translateToLocal(
                                        "genetics.gui.registry.title"
                                ))
                        : Translator.translateToLocal(
                                "genetics.gui.analyst.title"
                        )
        );

        getWindowInventory().createSlot(0);

        baseWidget = new Widget(this);

        int x = 16;
        int y = 28;

        Collection<IBreedingSystem> activeSystems =
                getGeneticsManager().getActiveSystems();

        if (isDatabase) {
            for (IBreedingSystem system : activeSystems) {
                new ControlSystemButton(x, y, this, system);
                x += 22;
            }
        } else {
            new ControlSlot.Builder(this, x, y + 1)
                    .assign(InventoryType.WINDOW, 0);

            x += 22;

            new ControlSlot.Builder(this, x, y + 1)
                    .assign(InventoryType.WINDOW, 1);

            x += 26;

            setupValidators();
        }

        tabBar = new Control(
                this,
                x,
                28,
                getWidth() - 16 - x,
                20
        );

        analystPanel = new AnalystPanel(this);

        if (!isDatabase) {
            slideUpInv = new ControlSlide(
                    this,
                    (getSize().xPos() - 244) / 2,
                    getSize().yPos() - 80 + 1,
                    244,
                    80,
                    Alignment.BOTTOM
            );

            new ControlPlayerInventory(slideUpInv, true);
            slideUpInv.setSlide(false);
        }

        addEventHandler(EventKey.Down.class, event -> {
            if (event.getKey() == 205) {
                shiftPages(true);
            }

            if (event.getKey() == 203) {
                shiftPages(false);
            }
        });

        if (!isDatabase) {
            analystNone = new AnalystNoneControl(this);
        }

        setIndividual(null);

        IBreedingSystem first = getGeneticsManager().getFirstActiveSystem();
        setSystem(first);
    }

    @OnlyIn(Dist.CLIENT)
    public void updatePages(boolean systemChange) {
        int oldLeft = -1;
        int oldRight = -1;

        if (!systemChange) {
            oldLeft = analystPages.indexOf(leftPage.getContent());
            oldRight = analystPages.indexOf(rightPage.getContent());
        }

        ITitledWidget databasePage = null;

        if (isDatabase && !systemChange) {
            databasePage = analystPages.isEmpty()
                    ? null
                    : analystPages.get(0);
        }

        analystPages.clear();

        setPage(leftPage, null);
        setPage(rightPage, null);

        createPages(databasePage);

        tabBar.deleteAllChildren();

        if (!analystPages.isEmpty()) {
            int width = tabBar.getWidth() / analystPages.size();
            int x = 0;

            for (ITitledWidget page : analystPages) {
                new ControlAnalystButton(
                        tabBar,
                        x,
                        0,
                        width,
                        tabBar.getHeight(),
                        this,
                        page
                );

                x += width;
            }

            setPage(leftPage, analystPages.get(Math.max(oldLeft, 0)));

            if (analystPages.size() > 1) {
                setPage(
                        rightPage,
                        analystPages.get(oldRight >= 0 ? oldRight : 1)
                );
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void createPages(@Nullable ITitledWidget databasePage) {
        if (isDatabase) {
            analystPages.add(
                    databasePage != null
                            ? databasePage
                            : new AnalystPageDatabase(
                                    analystPanel,
                                    analystPageSize,
                                    currentSystem,
                                    isMaster
                            )
            );
        }

        if (current != null) {
            analystPages.add(
                    new AnalystPageDescription(
                            analystPanel,
                            analystPageSize,
                            current
                    )
            );

            analystPages.add(
                    new AnalystPageGenome(
                            analystPanel,
                            analystPageSize,
                            true,
                            current
                    )
            );

            if (!isDatabase) {
                analystPages.add(
                        new AnalystPageGenome(
                                analystPanel,
                                analystPageSize,
                                false,
                                current
                        )
                );

                analystPages.add(
                        new AnalystPageKaryogram(
                                analystPanel,
                                analystPageSize,
                                current
                        )
                );
            }

            createPages(
                    current,
                    analystPanel,
                    analystPageSize,
                    analystPages
            );

            analystPages.add(
                    new AnalystPageMutations(
                            analystPanel,
                            analystPageSize,
                            current,
                            isMaster
                    )
            );
        }

        for (ITitledWidget page : analystPages) {
            page.hide();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static <T extends IIndividual> void createPages(
            T individual,
            IWidget parent,
            IArea pageSize,
            List<ITitledWidget> analystPages
    ) {
        IAnalystPagePlugin<T> analystPageFactory =
                Genetics.getAnalystManager()
                        .getAnalystPagePlugin(individual);

        if (analystPageFactory != null) {
            analystPageFactory.addAnalystPages(
                    individual,
                    parent,
                    pageSize,
                    analystPages,
                    Genetics.getAnalystManager()
            );
        } else {
            LOGGER.error(
                    "Could not find IAnalystPagePlugin for {}",
                    individual.getClass()
            );
        }
    }

    public void shiftPages(boolean right) {
        if (analystPages.size() < 2) {
            return;
        }

        int leftIndex = analystPages.indexOf(leftPage.getContent());
        int rightIndex = analystPages.indexOf(rightPage.getContent());

        if (right && rightIndex + 1 >= analystPages.size()) {
            return;
        }

        if (!lockedSearch && !right && leftIndex <= 0) {
            return;
        }

        if (!lockedSearch && !right && rightIndex <= 1) {
            return;
        }

        int newRightIndex = rightIndex + (right ? 1 : -1);
        int newLeftIndex = lockedSearch ? 0 : newRightIndex - 1;

        float oldRightPercent = 0;
        float oldLeftPercent = 0;

        if (newLeftIndex == rightIndex) {
            oldRightPercent = rightPage.getPercentageIndex();
        }

        if (newRightIndex == leftIndex) {
            oldLeftPercent = leftPage.getPercentageIndex();
        }

        setPage(leftPage, null);
        setPage(rightPage, null);

        setPage(leftPage, analystPages.get(newLeftIndex));
        setPage(rightPage, analystPages.get(newRightIndex));

        analystPages.get(newLeftIndex).show();

        if (oldRightPercent != 0) {
            leftPage.setPercentageIndex(oldRightPercent);
        }

        if (oldLeftPercent != 0) {
            rightPage.setPercentageIndex(oldLeftPercent);
        }
    }

    public void setPage(
            ControlScrollableContent side,
            @Nullable IWidget page
    ) {
        IWidget existingPage = side.getContent();

        if (existingPage != null) {
            existingPage.hide();
            side.setScrollableContent(null);
        }

        if (page != null) {
            page.show();

            side.setScrollableContent(page);
            side.setPercentageIndex(0);
            page.setPosition(side.getPosition().add(1, 1));
        }
    }

    @Override
    public void onWindowInventoryChanged() {
        super.onWindowInventoryChanged();

        WindowInventory inventory = getWindowInventory();
        ItemStack stack = inventory.getItem(0);

        if (!stack.isEmpty() && !ManagerGenetics.isAnalysed(stack)) {
            inventory.setItem(
                    0,
                    ManagerGenetics.analyse(
                            stack,
                            getWorld(),
                            getUsername()
                    )
            );

            inventory.removeItem(1, 1);
        }

        if (isClient()) {
            setStack(stack);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void setStack(ItemStack stack) {
        IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(stack);

        setIndividual(individual);
    }

    @Nullable
    public IIndividual getIndividual() {
        return current;
    }

    @OnlyIn(Dist.CLIENT)
    public void setIndividual(@Nullable IIndividual individual) {
        if (!isDatabase) {
            if (individual == null) {
                analystNone.show();
                slideUpInv.hide();
            } else {
                analystNone.hide();
                slideUpInv.show();
            }
        }

        if (individual != current
                && (individual == null
                        || current == null
                        || !individual.isGeneticEqual(current))) {

            current = individual;

            boolean systemChange = current != null
                    && current.getGenome().getSpeciesRoot()
                            != getSystem().getSpeciesRoot();

            if (systemChange) {
                currentSystem = getGeneticsManager().getSystem(
                        individual.getGenome().getSpeciesRoot()
                );
            }

            updatePages(systemChange);
        }
    }

    @Nullable
    public IBreedingSystem getSystem() {
        return currentSystem;
    }

    @OnlyIn(Dist.CLIENT)
    public void setSystem(IBreedingSystem system) {
        if (system == currentSystem) {
            return;
        }

        currentSystem = system;
        current = null;

        updatePages(true);
    }

    public ControlScrollableContent getLeftPage() {
        return leftPage;
    }

    public void setLeftPage(ControlScrollableContent leftPage) {
        this.leftPage = leftPage;
    }

    public ControlScrollableContent getRightPage() {
        return rightPage;
    }

    public void setRightPage(ControlScrollableContent rightPage) {
        this.rightPage = rightPage;
    }

    public void setAnalystPageSize(IArea analystPageSize) {
        this.analystPageSize = analystPageSize;
    }

    public List<ITitledWidget> getAnalystPages() {
        return analystPages;
    }

    public boolean isDatabase() {
        return isDatabase;
    }

    private static class AnalystSlotValidator extends SlotValidator.Individual {

        private final WindowAnalyst windowAnalyst;

        public AnalystSlotValidator(WindowAnalyst windowAnalyst) {
            this.windowAnalyst = windowAnalyst;
        }

        @Override
        public boolean isValid(ItemStack itemStack) {
            if (ManagerGenetics.isAnalysed(itemStack)) {
                return true;
            }

            if (ManagerGenetics.isAnalysable(itemStack)) {
                WindowInventory inventory =
                        windowAnalyst.getWindowInventory();

                return !inventory.getItem(1).isEmpty();
            }

            return false;
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static class AnalystNoneControl extends Control {

        public AnalystNoneControl(WindowAnalyst windowAnalyst) {
            super(
                    windowAnalyst.analystPanel,
                    0,
                    0,
                    windowAnalyst.analystPanel.getWidth(),
                    windowAnalyst.analystPanel.getHeight()
            );

            new ControlTextCentered(
                    this,
                    20,
                    Translator.translateToLocal(
                            "genetics.gui.analyst.desc"
                    )
            ).setColor(4473924);

            new ControlPlayerInventory(this);
        }
    }
}
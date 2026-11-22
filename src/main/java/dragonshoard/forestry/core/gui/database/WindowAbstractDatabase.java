package dragonshoard.forestry.core.gui.database;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.core.gui.events.EventHandlerOrigin;
import dragonshoard.forestry.core.gui.database.PageAbstract;
import dragonshoard.forestry.core.gui.events.EventTextEdit;
import dragonshoard.forestry.core.gui.events.EventValueChanged;
import dragonshoard.forestry.core.gui.controls.ControlTextEdit;
import dragonshoard.forestry.core.gui.controls.listbox.ControlListBox;
import dragonshoard.forestry.core.gui.controls.listbox.ControlTextOption;
import dragonshoard.forestry.core.gui.controls.page.ControlPage;
import dragonshoard.forestry.core.gui.controls.page.ControlPages;
import dragonshoard.forestry.core.gui.controls.tab.ControlTab;
import dragonshoard.forestry.core.gui.controls.tab.ControlTabBar;
import dragonshoard.forestry.core.gui.geometry.CraftGUIUtil;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.MinecraftGUI;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.gui.minecraft.control.ControlHelp;
import dragonshoard.forestry.core.gui.window.Panel;
import dragonshoard.binnie.core.util.I18N;

import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IClassification;

import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public abstract class WindowAbstractDatabase extends Window {

    private final boolean master;
    private int selectionBoxWidth;

    private final Map<IDatabaseMode, ModeWidgets> modes;
    private final IBreedingSystem system;

    @Nullable
    private Panel panelInformation;

    @Nullable
    private Panel panelSearch;

    @Nullable
    private ControlPages<IDatabaseMode> modePages;

    @Nullable
    private IAlleleSpecies gotoSpecies;

    public WindowAbstractDatabase(
            final Player player,
            final Dist side,
            final boolean master,
            final IBreedingSystem system,
            final int wid
    ) {
        super(100, 192, player, null, side);

        this.selectionBoxWidth = wid;
        this.modes = new HashMap<>();

        this.panelInformation = null;
        this.panelSearch = null;
        this.modePages = null;
        this.gotoSpecies = null;

        this.master = master;
        this.system = system;
    }

    public void changeMode(final IDatabaseMode mode) {
        if (this.modePages != null) {
            this.modePages.setValue(mode);
        }
    }

    public ControlPages<DatabaseTab> getInfoPages(final IDatabaseMode mode) {
        final ModeWidgets modeWidgets = this.modes.get(mode);
        return modeWidgets.getInfoPages();
    }

    @Nullable
    public ControlPages<IDatabaseMode> getModePages() {
        return this.modePages;
    }

    @Nullable
    public Panel getPanelSearch() {
        return this.panelSearch;
    }

    @Nullable
    public Panel getPanelInformation() {
        return this.panelInformation;
    }

    public boolean isMaster() {
        return this.master;
    }

    public IBreedingSystem getBreedingSystem() {
        return this.system;
    }

    protected ModeWidgets createMode(
            final IDatabaseMode mode,
            final ModeWidgets widgets
    ) {
        this.modes.put(mode, widgets);
        return widgets;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initialiseClient() {
        this.setSize(
                new Point(
                        176 + this.selectionBoxWidth + 22 + 8,
                        208
                )
        );

        this.addEventHandler(EventValueChanged.class, event -> {
            final Object value = event.getValue();
            final IWidget eventOriginParent =
                    event.getOrigin().getParent();

            if (eventOriginParent instanceof ControlPage
                    && !(value instanceof DatabaseTab)) {

                final ControlPage<?> parent =
                        (ControlPage<?>) eventOriginParent;

                if (parent.getValue() instanceof IDatabaseMode) {
                    for (final IWidget child : parent.getChildren()) {
                        if (child instanceof ControlPages<?>) {
                            if (value == null) {
                                child.hide();
                            } else {
                                child.show();

                                for (final IWidget widget : child.getChildren()) {
                                    if (widget instanceof PageAbstract pageAbstract) {
                                        pageAbstract.onValueChanged(value);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });

        this.addEventHandler(
                EventTextEdit.class,
                EventHandlerOrigin.DIRECT_CHILD,
                this,
                event -> {
                    for (final ModeWidgets widgets : this.modes.values()) {
                        widgets.getListBox().setValidator(object -> {
                            if (Objects.equals(event.getValue(), "")) {
                                return true;
                            }

                            final ControlTextOption<?> option =
                                    (ControlTextOption<?>) object;

                            return option.getText()
                                    .toLowerCase()
                                    .contains(event.getValue().toLowerCase());
                        });
                    }
                }
        );

        new ControlHelp(this, 4, 4);

        this.panelInformation = new Panel(
                this,
                24,
                24,
                144,
                176,
                MinecraftGUI.PanelType.BLACK
        );
        this.panelInformation.setColor(860416);

        this.panelSearch = new Panel(
                this,
                176,
                24,
                this.selectionBoxWidth,
                160,
                MinecraftGUI.PanelType.BLACK
        );
        this.panelSearch.setColor(860416);

        this.modePages = new ControlPages<>(
                this,
                0,
                0,
                this.getSize().xPos(),
                this.getSize().yPos()
        );

        new ControlTextEdit(
                this,
                176,
                184,
                this.selectionBoxWidth,
                16
        );

        this.createMode(
                Mode.SPECIES,
                new ModeWidgets(
                        Mode.SPECIES,
                        this,
                        (area, modePage) -> {
                            final GameProfile playerName = this.getUsername();

                            final Collection<IAlleleSpecies> speciesList =
                                    this.master
                                            ? this.system.getAllSpecies()
                                            : this.system.getDiscoveredSpecies(
                                                    this.getWorld(),
                                                    playerName
                                            );

                            final ControlSpeciesBox speciesBox =
                                    new ControlSpeciesBox(
                                            modePage,
                                            area.xPos(),
                                            area.yPos(),
                                            area.width(),
                                            area.height()
                                    );

                            speciesBox.setOptions(speciesList);
                            return speciesBox;
                        }
                )
        );

        this.createMode(
                Mode.BRANCHES,
                new ModeWidgets(
                        Mode.BRANCHES,
                        this,
                        (area, modePage) -> {
                            final Player player = this.getPlayer();
                            final GameProfile playerName =
                                    player.getGameProfile();

                            final Collection<IClassification> branches =
                                    this.master
                                            ? this.system.getAllBranches()
                                            : this.system.getDiscoveredBranches(
                                                    this.getWorld(),
                                                    playerName
                                            );

                            final ControlBranchBox branchBox =
                                    new ControlBranchBox(
                                            modePage,
                                            area.xPos(),
                                            area.yPos(),
                                            area.width(),
                                            area.height()
                                    );

                            branchBox.setOptions(branches);
                            return branchBox;
                        }
                )
        );

        this.createMode(
                Mode.BREEDER,
                new ModeWidgets(
                        Mode.BREEDER,
                        this,
                        (area, modePage) ->
                                new ControlListBox<>(
                                        modePage,
                                        area.xPos(),
                                        area.yPos(),
                                        area.width(),
                                        area.height(),
                                        12
                                )
                )
        );

        this.addTabs();

        final ControlTabBar<IDatabaseMode> tab =
                new ControlTabBar<>(
                        this,
                        176 + this.selectionBoxWidth,
                        24,
                        22,
                        176,
                        Alignment.RIGHT,
                        this.modePages.getValues(),
                        DatabaseControlTab::new
                );

        CraftGUIUtil.linkWidgets(tab, this.modePages);

        this.changeMode(Mode.SPECIES);

        for (final IDatabaseMode mode : this.modes.keySet()) {
            final ModeWidgets modeWidgets = this.modes.get(mode);

            modeWidgets.setInfoTabs(
                    new ControlTabBar<>(
                            modeWidgets.getModePage(),
                            8,
                            24,
                            16,
                            176,
                            Alignment.LEFT,
                            modeWidgets.getInfoPages().getValues()
                    )
            );

            CraftGUIUtil.linkWidgets(
                    modeWidgets.getInfoTabs(),
                    modeWidgets.getInfoPages()
            );
        }
    }

    @Override
    public void initialiseServer() {
        final IBreedingTracker tracker =
                this.system.getSpeciesRoot().getBreedingTracker(
                        this.getWorld(),
                        this.getUsername()
                );

        if (tracker != null) {
            tracker.synchToPlayer(this.getPlayer());
        }
    }

    @OnlyIn(Dist.CLIENT)
    protected void addTabs() {
    }

    public void gotoSpecies(final IAlleleSpecies value) {
        if (value != null && this.modePages != null) {
            this.modePages.setValue(Mode.SPECIES);
            this.changeMode(Mode.SPECIES);

            final ModeWidgets widgets =
                    this.modes.get(this.modePages.getValue());

            if (widgets != null) {
                widgets.getListBox().setValue(value);
            }
        }
    }

    public void gotoSpeciesDelayed(final IAlleleSpecies species) {
        this.gotoSpecies = species;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        super.onUpdateClient();

        if (this.gotoSpecies != null) {
            this.gotoSpecies(this.gotoSpecies);
            this.gotoSpecies = null;
        }
    }

    public enum Mode implements IDatabaseMode {
        SPECIES,
        BRANCHES,
        BREEDER;

        @Override
        public String getName() {
            return I18N.localise(
                    DatabaseConstants.MODE_KEY
                            + '.'
                            + this.name().toLowerCase()
            );
        }
    }

    private static class DatabaseControlTab
            extends ControlTab<IDatabaseMode> {

        public DatabaseControlTab(
                final int x,
                final int y,
                final int w,
                final int h,
                final IDatabaseMode value
        ) {
            super(x, y, w, h, value);
        }

        @Override
        public String getName() {
            return this.value.getName();
        }
    }
}
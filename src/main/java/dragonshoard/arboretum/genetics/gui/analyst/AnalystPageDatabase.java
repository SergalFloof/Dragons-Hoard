package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.ControlIndividualDisplay;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.ControlTextEdit;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.scroll.ControlScrollBar;
import dragonshoard.arboretum.core.gui.controls.scroll.ControlScrollableContent;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftGUI;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.gui.window.Panel;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;

@OnlyIn(Dist.CLIENT)
public class AnalystPageDatabase extends Control implements ITitledWidget {

    private final ControlScrollableContent scroll;
    private final boolean master;

    public AnalystPageDatabase(
            IWidget parent,
            IArea area,
            IBreedingSystem system,
            boolean master) {

        super(parent, area);

        this.master = master;
        setColor(getColor(system));

        int y = 4;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 16;

        new SpeciesSearch(this, y, system);

        y += 22;

        new Panel(
                this,
                3,
                y - 1,
                getWidth() - 6,
                getHeight() - y - 8 + 2,
                MinecraftGUI.PanelType.TAB_OUTLINE
        ).setColor(getColor());

        Collection<IAlleleSpecies> options = getSpecies(system);

        scroll = new ControlScrollableContent(
                this,
                4,
                y,
                getWidth() - 8,
                getHeight() - y - 8,
                0
        );

        scroll.setScrollableContent(getItemScrollList(system, options));

        new DatabaseScrollBar(this);
    }

    private static int getColor(IBreedingSystem system) {
        int systemColor = system.getColour();

        int red = (systemColor & 0xFF0000) >> 16;
        int green = (systemColor & 0xFF00) >> 8;
        int blue = systemColor & 0xFF;

        float brightness =
                0.1f * blue / 255.0f
                + 0.35f * red / 255.0f
                + 0.55f * green / 255.0f;

        brightness = 0.3f / brightness;

        if (brightness > 1.0f) {
            brightness = 1.0f;
        }

        return (int) (red * brightness) * 65536
                + (int) (green * brightness) * 256
                + (int) (blue * brightness);
    }

    private IWidget getItemScrollList(
            IBreedingSystem system,
            Collection<IAlleleSpecies> options) {

        return new ItemScrollList(this, options, system);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(
                "genetics.gui.analyst.registry.title"
        );
    }

    private Collection<IAlleleSpecies> getSpecies(IBreedingSystem system) {
        return new ArrayList<>(
                master
                        ? system.getAllSpecies()
                        : system.getDiscoveredSpecies(
                                getWindow().getWorld(),
                                getWindow().getPlayer().getGameProfile()
                        )
        );
    }

    private static class SpeciesSearch extends ControlTextEdit {

        private final IBreedingSystem system;
        private final AnalystPageDatabase analystPageDatabase;

        public SpeciesSearch(
                AnalystPageDatabase analystPageDatabase,
                int y,
                IBreedingSystem system) {

            super(
                    analystPageDatabase,
                    20,
                    y,
                    analystPageDatabase.getWidth() - 40,
                    16
            );

            this.system = system;
            this.analystPageDatabase = analystPageDatabase;
        }

        @Override
        public void onTextEdit(String value) {
            Collection<IAlleleSpecies> options = new ArrayList<>();

            String search = value == null
                    ? ""
                    : value.toLowerCase(Locale.ROOT);

            for (IAlleleSpecies species : analystPageDatabase.getSpecies(system)) {
                if (search.isEmpty()
                        || species.getAlleleName()
                                .toLowerCase(Locale.ROOT)
                                .contains(search)) {

                    options.add(species);
                }
            }

            analystPageDatabase.scroll.deleteAllChildren();

            analystPageDatabase.scroll.setScrollableContent(
                    analystPageDatabase.getItemScrollList(system, options)
            );
        }

        @Override
        public void onRenderBackground(int guiWidth, int guiHeight) {
            RenderUtil.setColour(5592405);

            CraftGUI.RENDER.texture(
                    CraftGUITexture.TAB_SOLID,
                    getArea().inset(1)
            );

            RenderUtil.setColour(analystPageDatabase.getColor());

            CraftGUI.RENDER.texture(
                    CraftGUITexture.TAB_OUTLINE,
                    getArea()
            );

            renderTextField();
        }
    }

    private static class DatabaseScrollBar extends ControlScrollBar {

        private final AnalystPageDatabase analystPageDatabase;

        public DatabaseScrollBar(AnalystPageDatabase analystPageDatabase) {
            super(
                    analystPageDatabase,
                    analystPageDatabase.scroll.getXPos()
                            + analystPageDatabase.scroll.getWidth() - 6,
                    analystPageDatabase.scroll.getYPos() + 3,
                    3,
                    analystPageDatabase.scroll.getHeight() - 6,
                    analystPageDatabase.scroll
            );

            this.analystPageDatabase = analystPageDatabase;
        }

        @Override
        public void onRenderBackground(int guiWidth, int guiHeight) {
            if (!isEnabled()) {
                return;
            }

            RenderUtil.drawGradientRect(
                    getArea(),
                    1140850688 + analystPageDatabase.getColor(),
                    1140850688 + analystPageDatabase.getColor()
            );

            RenderUtil.drawSolidRect(
                    getRenderArea(),
                    analystPageDatabase.getColor()
            );
        }
    }

    private static class ItemScrollList extends Control {

        private final Collection<IAlleleSpecies> options;
        private final IBreedingSystem system;
        private final AnalystPageDatabase analystPageDatabase;

        public ItemScrollList(
                AnalystPageDatabase analystPageDatabase,
                Collection<IAlleleSpecies> options,
                IBreedingSystem system) {

            super(
                    analystPageDatabase.scroll,
                    0,
                    0,
                    analystPageDatabase.scroll.getWidth(),
                    analystPageDatabase.scroll.getHeight()
            );

            this.options = options;
            this.system = system;
            this.analystPageDatabase = analystPageDatabase;

            int maxSpeciesPerLine = (getWidth() - 4 + 2) / 18;
            int speciesListX =
                    -6 + (getWidth() - (maxSpeciesPerLine * 18 - 2)) / 2;

            int dx = 0;
            int dy = 0;

            for (IAlleleSpecies species : options) {
                IIndividual individual =
                        system.getSpeciesRoot().templateAsIndividual(
                                system.getSpeciesRoot().getTemplate(species)
                        );

                new SpeciesIndividualDisplay(
                        this,
                        speciesListX,
                        dx,
                        dy,
                        individual,
                        species
                );

                dx += 18;

                if (dx >= 18 * maxSpeciesPerLine) {
                    dx = 0;
                    dy += 18;
                }
            }

            setSize(new Point(getWidth(), 4 + dy + 18));
        }

        private static class SpeciesIndividualDisplay
                extends ControlIndividualDisplay {

            private final IIndividual individual;
            private final IAlleleSpecies species;
            private final ItemScrollList itemScrollList;

            public SpeciesIndividualDisplay(
                    ItemScrollList itemScrollList,
                    int speciesListX,
                    int dx,
                    int dy,
                    IIndividual individual,
                    IAlleleSpecies species) {

                super(
                        itemScrollList,
                        speciesListX + dx,
                        2 + dy,
                        individual
                );

                this.individual = individual;
                this.species = species;
                this.itemScrollList = itemScrollList;

                addSelfEventHandler(EventMouse.Down.class, event -> {
                    if (event.getButton() != 0) {
                        return;
                    }

                    WindowAnalyst window =
                            (WindowAnalyst) itemScrollList
                                    .analystPageDatabase
                                    .getTopParent();

                    window.setIndividual(individual);
                });
            }

            @Override
            public void onRenderBackground(int guiWidth, int guiHeight) {
                WindowAnalyst window =
                        (WindowAnalyst) itemScrollList
                                .analystPageDatabase
                                .getTopParent();

                if (window.getIndividual() != null
                        && window.getIndividual().getGenome().getPrimary()
                                == species) {

                    RenderUtil.setColour(15658734);

                    CraftGUI.RENDER.texture(
                            CraftGUITexture.TAB_SOLID,
                            getArea().outset(1)
                    );

                    RenderUtil.setColour(
                            itemScrollList.analystPageDatabase.getColor()
                    );

                    CraftGUI.RENDER.texture(
                            CraftGUITexture.TAB_OUTLINE,
                            getArea().outset(1)
                    );

                } else if (calculateIsMouseOver()) {

                    RenderUtil.setColour(15658734);

                    CraftGUI.RENDER.texture(
                            CraftGUITexture.TAB_SOLID,
                            getArea().outset(1)
                    );
                }

                super.onRenderBackground(guiWidth, guiHeight);
            }
        }
    }
}
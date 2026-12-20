package dragonshoard.arboretum.core.gui.controls;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.genetics.ManagerGenetics;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.database.DatabaseConstants;
import dragonshoard.arboretum.core.gui.database.EnumDiscoveryState;
import dragonshoard.arboretum.core.gui.database.WindowAbstractDatabase;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.core.util.Translator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class ControlIndividualDisplay extends ControlItemDisplay implements ITooltip {

    private EnumDiscoveryState discovered;

    @Nullable
    private IAlleleSpecies species;

    public ControlIndividualDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final IIndividual individual
    ) {
        this(parent, x, y, 16, individual);
    }

    public ControlIndividualDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final int size,
            final IIndividual individual
    ) {
        super(parent, x, y, size);

        this.species = null;
        this.discovered = EnumDiscoveryState.SHOW;

        final IBreedingSystem system = ForestryManagerBase.getManager(ManagerGenetics.class).getSystem(
                individual.getGenome().getSpeciesRoot()
        );

        if (system != null) {
            this.setItemStack(
                    system.getSpeciesRoot().getMemberStack(
                            individual,
                            system.getDefaultType()
                    )
            );
        }

        this.setTooltip();
        this.addSpeciesClickHandler();
    }

    public ControlIndividualDisplay(
            final IWidget parent,
            final int x,
            final int y
    ) {
        this(parent, x, y, 16);
    }

    public ControlIndividualDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final int size
    ) {
        super(parent, x, y, size);

        this.species = null;
        this.discovered = EnumDiscoveryState.SHOW;

        this.addSpeciesClickHandler();
    }

    private void addSpeciesClickHandler() {
        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            if (event.getButton() == 0
                    && this.species != null
                    && this.discovered == EnumDiscoveryState.SHOW) {

                if (this.getTopParent() instanceof WindowAbstractDatabase database) {
                    database.gotoSpeciesDelayed(this.species);
                }
            }
        });
    }

    public void setSpecies(final IAlleleSpecies species) {
        this.setSpecies(species, EnumDiscoveryState.SHOW);
    }

    public void setSpecies(
            final IAlleleSpecies species,
            EnumDiscoveryState state
    ) {
        final ISpeciesRoot speciesRoot =
        		ForestryManagerBase.getManager(ManagerGenetics.class).getSpeciesRoot(species);

        final IBreedingSystem system =
        		ForestryManagerBase.getManager(ManagerGenetics.class).getSystem(speciesRoot);

        if (system == null) {
            this.species = null;
            this.setItemStack(ItemStack.EMPTY);
            return;
        }

        final IAllele[] template =
                system.getSpeciesRoot().getTemplate(species);

        final IIndividual individual =
                system.getSpeciesRoot().templateAsIndividual(template);

        this.setItemStack(
                system.getSpeciesRoot().getMemberStack(
                        individual,
                        system.getDefaultType()
                )
        );

        this.species = species;

        final Window window = Window.get(this);
        final GameProfile username = window.getUsername();

        if (state == EnumDiscoveryState.UNDETERMINED) {
            state = system.isSpeciesDiscovered(
                    species,
                    window.getWorld(),
                    username
            )
                    ? EnumDiscoveryState.DISCOVERED
                    : EnumDiscoveryState.UNDISCOVERED;
        }

        if (window instanceof WindowAbstractDatabase database
                && database.isMaster()) {
            state = EnumDiscoveryState.SHOW;
        }

        this.discovered = state;
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderForeground(
            final int guiWidth,
            final int guiHeight
    ) {
        if (this.species == null) {
            return;
        }

        final IBreedingSystem system =
        		ForestryManagerBase.getManager(ManagerGenetics.class).getSystem(this.species.getRoot());

        if (system == null) {
            return;
        }

        final TextureAtlasSprite icon;

        switch (this.discovered) {
            case SHOW -> {
                super.onRenderForeground(guiWidth, guiHeight);
                return;
            }

            case DISCOVERED -> icon = system.getDiscoveredIcon();

            case UNDISCOVERED -> icon = system.getUndiscoveredIcon();

            default -> {
                return;
            }
        }

        if (icon != null) {
            RenderUtil.drawGuiSprite(Point.ZERO, icon);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        if (this.species != null) {
            switch (this.discovered) {
                case SHOW ->
                        tooltip.add(this.species.getAlleleName());

                case DISCOVERED ->
                        tooltip.add(Translator.translateToLocal(
                                DatabaseConstants.DISCOVERED_KEY + ".discovered"
                        ));

                case UNDISCOVERED ->
                        tooltip.add(Translator.translateToLocal(
                                DatabaseConstants.DISCOVERED_KEY + ".undiscovered"
                        ));

                default -> {
                }
            }

            return;
        }

        final ItemStack stack = this.getItemStack();

        if (stack.isEmpty()) {
            return;
        }

        final IIndividual individual =
                AlleleManager.alleleRegistry.getIndividual(stack);

        if (individual == null) {
            return;
        }

        tooltip.add(
                individual.getGenome().getPrimary().getAlleleName()
        );
    }

    public void setDiscovered(final EnumDiscoveryState discovered) {
        this.discovered = discovered;
    }

    public EnumDiscoveryState getDiscovered() {
        return this.discovered;
    }
}
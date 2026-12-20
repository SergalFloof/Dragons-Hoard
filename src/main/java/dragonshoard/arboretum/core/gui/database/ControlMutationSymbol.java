package dragonshoard.arboretum.core.gui.database;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITextureSheet;
import dragonshoard.arboretum.core.gui.resource.textures.StandardTexture;
import dragonshoard.arboretum.core.gui.resource.textures.Texture;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
class ControlMutationSymbol extends Control implements ITooltip {

    private static final Texture MUTATION_PLUS =
            new StandardTexture(
                    2, 94, 16, 16,
                    CraftGUITextureSheet.CONTROLS
            );

    private static final Texture MUTATION_ARROW =
            new StandardTexture(
                    20, 94, 32, 16,
                    CraftGUITextureSheet.CONTROLS
            );

    private IMutation value;
    private boolean discovered;
    private final int type;

    protected ControlMutationSymbol(
            final IWidget parent,
            final int x,
            final int y,
            final int type
    ) {
        super(parent, x, y, 16 + type * 16, 16);

        this.value = null;
        this.discovered = false;
        this.type = type;

        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        super.onRenderBackground(guiWidth, guiHeight);

        if (this.type == 0) {
            CraftGUI.RENDER.texture(
                    MUTATION_PLUS,
                    Point.ZERO
            );
        } else {
            CraftGUI.RENDER.texture(
                    MUTATION_ARROW,
                    Point.ZERO
            );
        }
    }

    public void setValue(final IMutation value) {
        this.value = value;

        final WindowAbstractDatabase database =
                (WindowAbstractDatabase) this.getTopParent();

        final IBreedingSystem system = database.getBreedingSystem();

        this.discovered = database.isMaster()
                || system.isMutationDiscovered(
                        value,
                        Window.get(this).getWorld(),
                        Window.get(this).getUsername()
                );

        this.setColor(this.discovered ? 16777215 : 7829367);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        if (this.type != 1 || !this.discovered || this.value == null) {
            return;
        }

        final IAlleleSpecies species1 = this.value.getAllele0();
        final IAlleleSpecies species2 = this.value.getAllele1();

        final IBreedingSystem system =
                ((WindowAbstractDatabase) this.getTopParent())
                        .getBreedingSystem();

        final float chance = system.getChance(
                this.value,
                Window.get(this).getPlayer(),
                species1,
                species2
        );

        tooltip.add(
        		Translator.translateToLocalFormatted(
                        DatabaseConstants.CONTROL_KEY + ".chance",
                        chance
                )
        );

        for (final String condition : this.value.getSpecialConditions()) {
            tooltip.add(condition);
        }
    }
}
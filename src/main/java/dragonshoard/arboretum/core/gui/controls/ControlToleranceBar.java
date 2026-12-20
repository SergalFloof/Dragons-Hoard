package dragonshoard.arboretum.core.gui.controls;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.EnumSet;

import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.genetics.Tolerance;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Border;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;

@OnlyIn(Dist.CLIENT)
public abstract class ControlToleranceBar<T extends Enum<T>>
        extends Control implements ITooltip {

    private final EnumSet<T> tolerated;
    private final EnumSet<T> fullSet;
    private final Class<T> enumClass;

    public ControlToleranceBar(
            final IWidget parent,
            final int x,
            final int y,
            final int width,
            final int height,
            final Class<T> clss
    ) {
        super(parent, x, y, width, height);

        this.addAttribute(Attribute.MOUSE_OVER);

        this.enumClass = clss;
        this.tolerated = EnumSet.noneOf(this.enumClass);
        this.fullSet = EnumSet.allOf(this.enumClass);

        if (this.enumClass == EnumTemperature.class) {
            this.fullSet.remove(this.enumClass.cast(EnumTemperature.NONE));
        }
    }

    @Override
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        final int types = this.fullSet.size();

        if (types == 0) {
            return;
        }

        final int segmentWidth = this.getSize().xPos() / types;

        if (segmentWidth <= 0) {
            return;
        }

        final int type = this.getRelativeMousePosition().xPos() / segmentWidth;

        for (final T tol : this.fullSet) {
            if (tol.ordinal()
                    - (this.enumClass == EnumTemperature.class ? 1 : 0) == type) {

                final String name = this.tolerated.contains(tol)
                        ? this.getName(tol)
                        : ChatFormatting.DARK_GRAY + this.getName(tol);

                tooltip.add(name);
                break;
            }
        }
    }

    protected abstract String getName(T value);

    protected abstract int getColour(T value);

    @Override
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        RenderUtil.drawGradientRect(
                this.getArea(),
                -1431655766,
                -1431655766
        );

        final int segmentWidth = this.getArea().width() / this.fullSet.size();

        int index = 0;

        for (final T value : this.fullSet) {
            final boolean isTolerated = this.tolerated.contains(value);

            final int colour = (isTolerated ? -16777216 : 855638016)
                    + this.getColour(value);

            final Border inset = new Border(isTolerated ? 1 : 3);

            RenderUtil.drawGradientRect(
                    new Area(
                            segmentWidth * index,
                            0,
                            segmentWidth,
                            this.getHeight()
                    ).inset(inset),
                    colour,
                    colour
            );

            index++;
        }
    }

    public void setValues(
            final T value,
            final dragonshoard.arboretum.api.genetics.EnumTolerance enumTol
    ) {
        this.tolerated.clear();

        final Tolerance tolerance = Tolerance.get(enumTol);
        final int[] bounds = tolerance.getBounds();

        for (final T full : this.fullSet) {
            if (full.ordinal() > value.ordinal() + bounds[1]) {
                continue;
            }

            if (full.ordinal() < value.ordinal() + bounds[0]) {
                continue;
            }

            this.tolerated.add(full);
        }
    }
}
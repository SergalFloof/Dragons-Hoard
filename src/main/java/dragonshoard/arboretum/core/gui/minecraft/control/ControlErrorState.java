package dragonshoard.arboretum.core.gui.minecraft.control;

import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.CustomSlot;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftTooltip;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.machines.errors.ErrorState;

import java.util.Collection;

public class ControlErrorState extends Control implements ITooltip {

    @Nullable
    private ErrorState errorState;

    private int type;

    public ControlErrorState(final IWidget parent, final int x, final int y) {
        super(parent, x, y, 16, 16);
        this.type = 0;
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        Object texture = CraftGUITexture.STATE_WARNING;

        if (this.errorState == null) {
            texture = CraftGUITexture.STATE_NONE;
        } else if (this.type == 0) {
            texture = CraftGUITexture.STATE_ERROR;
        }

        CraftGUI.RENDER.texture(texture, Point.ZERO);
        super.onRenderBackground(guiWidth, guiHeight);
    }

    @Nullable
    public ErrorState getError() {
        return Window.get(this).getContainer().getErrorState();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public final void onUpdateClient() {
        this.errorState = this.getError();
        this.type = Window.get(this).getContainer().getErrorType();

        ControlSlot.highlighting.get(EnumHighlighting.ERROR).clear();
        ControlSlot.highlighting.get(EnumHighlighting.WARNING).clear();
        ControlLiquidTank.tankError.clear();
        ControlEnergyBar.isError = false;

        if (!this.isMouseOver() || this.errorState == null) {
            return;
        }

        ControlEnergyBar.isError = this.errorState.isPowerError();

        if (this.errorState.isItemError()) {
            Collection<CustomSlot> slots = this.errorState.getCustomSlots(
                    Window.get(this).getContainer()
            );

            for (CustomSlot slot : slots) {
                if (this.type == 0) {
                    ControlSlot.highlighting
                            .get(EnumHighlighting.ERROR)
                            .add(slot.index);
                } else {
                    ControlSlot.highlighting
                            .get(EnumHighlighting.WARNING)
                            .add(slot.index);
                }
            }
        }

        if (this.errorState.isTankError()) {
            for (int slot : this.errorState.getData()) {
                ControlLiquidTank.tankError.add(slot);
            }
        }
    }

    @Override
    public void getTooltip(final Tooltip tooltipOrig, TooltipFlag tooltipFlag) {
        MinecraftTooltip tooltip = (MinecraftTooltip) tooltipOrig;

        if (this.errorState == null) {
            return;
        }

        if (this.type == 0) {
            tooltip.setType(MinecraftTooltip.Type.ERROR);
        } else {
            tooltip.setType(MinecraftTooltip.Type.WARNING);
        }

        tooltip.add(this.errorState.toString());

        String errorStateTooltip;

        if (this.errorState.isItemError()) {
            errorStateTooltip = this.errorState.getTooltip(
                    Window.get(this).getContainer()
            );
        } else {
            errorStateTooltip = this.errorState.getTooltip();
        }

        if (!errorStateTooltip.isEmpty()) {
            tooltip.add(errorStateTooltip);
        }
    }
}
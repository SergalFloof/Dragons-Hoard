package dragonshoard.arboretum.core.gui.minecraft.control;


import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.inventory.IChargedSlots;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.text.NumberFormat;

public class ControlSlotCharge extends Control {

    private final int slot;

    public ControlSlotCharge(
            final IWidget parent,
            final int x,
            final int y,
            final int slot
    ) {
        super(parent, x, y, 4, 18);
        this.slot = slot;
    }

    float getCharge() {
        final IChargedSlots slots = Machine.getInterface(
                IChargedSlots.class,
                Window.get(this).getInventory()
        );

        return slots == null ? 0.0f : slots.getCharge(this.slot);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        CraftGUI.RENDER.texture(
                CraftGUITexture.PANEL_BLACK,
                this.getArea()
        );

        CraftGUI.RENDER.texturePercentage(
                CraftGUI.RENDER.getTexture(CraftGUITexture.SLOT_CHARGE),
                this.getArea().inset(1),
                Alignment.BOTTOM,
                this.getCharge()
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getHelpTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        NumberFormat percentFormat = Translator.getPercentFormat();
        String chargePercent = percentFormat.format(this.getCharge());

        tooltip.add(
        		Translator.translateToLocalFormatted(
        				Constants.ARBORETUM_LANG_PREFIX + "." +
                        "gui.charge.remaining.percent",
                        chargePercent
                )
        );
    }
}
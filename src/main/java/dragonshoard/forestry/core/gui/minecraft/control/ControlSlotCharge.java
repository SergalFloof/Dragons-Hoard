package dragonshoard.forestry.core.gui.minecraft.control;


import dragonshoard.forestry.api.core.gui.Alignment;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.IChargedSlots;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.minecraft.Window;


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
        				Constants.FORESTRY_LANG_PREFIX + "." +
                        "gui.charge.remaining.percent",
                        chargePercent
                )
        );
    }
}
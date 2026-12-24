package dragonshoard.core.gui.elem;

import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.IGuiElement;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.Slot;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GuiElementSlotMover extends GuiElementSimple {

    public final IExpressionNode.INodeBoolean visible;
    public final Slot toMove;

    public GuiElementSlotMover(
            BuildCraftGui gui,
            IGuiPosition pos,
            IExpressionNode.INodeBoolean visible,
            Slot toMove
    ) {
        super(gui, IGuiArea.create(pos, 18.0D, 18.0D));
        this.visible = visible;
        this.toMove = toMove;
    }

    @Override
    public void drawBackground(GuiGraphics graphics, float partialTicks) {
        if (this.visible.evaluate()) {
            this.toMove.x = 1 + (int) Math.round(getX());
            this.toMove.y = 1 + (int) Math.round(getY());
        } else {
            this.toMove.x = -10000;
            this.toMove.y = -10000;
        }
    }
}

package dragonshoard.core.gui.statement;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.IStatementParameter.DrawType;
import dragonshoard.core.gui.GuiIcon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Specialised class for rendering {@link IStatementParameter}. */
public class ParameterRenderer {

    public static void draw(
            GuiGraphics graphics,
            IStatementParameter param,
            double x,
            double y
    ) {
        if (param instanceof IDrawingParameter drawingParameter) {
            drawingParameter.getDrawable().drawAt(graphics, x, y);
            return;
        }

        GuiElementStatement.SLOT_COLOUR.drawAt(graphics, x, y);

        DrawType type = param.getDrawType();

        switch (type) {
            case SPRITE_ONLY ->
                    drawSprite(graphics, param, x, y);

            case STACK_ONLY ->
                    drawStack(graphics, param, x, y, false);

            case STACK_ONLY_OR_QUESTION_MARK ->
                    drawStack(graphics, param, x, y, true);

            case SPRITE_STACK -> {
                drawSprite(graphics, param, x, y);
                drawStack(graphics, param, x, y, false);
            }

            case STACK_SPRITE -> {
                drawStack(graphics, param, x, y, false);
                drawSprite(graphics, param, x, y);
            }

            case SPRITE_STACK_OR_QUESTION_MARK -> {
                drawSprite(graphics, param, x, y);
                drawStack(graphics, param, x, y, true);
            }

            case STACK_OR_QUESTION_MARK_THEN_SPRITE -> {
                drawStack(graphics, param, x, y, true);
                drawSprite(graphics, param, x, y);
            }
        }
    }

    private static void drawSprite(
            GuiGraphics graphics,
            IStatementParameter param,
            double x,
            double y
    ) {
        ISprite sprite = param.getSprite();

        if (sprite != null) {
            GuiIcon.drawAt(
                    graphics,
                    sprite,
                    x + 1,
                    y + 1,
                    16,
                    16
            );
        }
    }

    private static void drawStack(
            GuiGraphics graphics,
            IStatementParameter param,
            double x,
            double y,
            boolean orQuestionMark
    ) {
        ItemStack stack = param.getItemStack();

        if (!stack.isEmpty()) {
            graphics.renderItem(
                    stack,
                    (int) x + 1,
                    (int) y + 1
            );

            graphics.renderItemDecorations(
                    Minecraft.getInstance().font,
                    stack,
                    (int) x + 1,
                    (int) y + 1
            );
        } else if (orQuestionMark) {
            GuiElementStatement.ICON_SLOT_NOT_SET.drawAt(
                    graphics,
                    x + 1,
                    y + 1
            );
        }
    }
}

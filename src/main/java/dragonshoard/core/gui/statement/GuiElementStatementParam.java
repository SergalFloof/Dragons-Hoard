
package dragonshoard.core.gui.statement;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.api.statements.IGuiSlot;
import dragonshoard.api.statements.IStatement;
import dragonshoard.api.statements.IStatementContainer;
import dragonshoard.api.statements.IStatementParameter;
import dragonshoard.api.statements.StatementMouseClick;

import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.IInteractionElement;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.gui.pos.IGuiPosition;
import dragonshoard.core.statements.FullStatement;
import dragonshoard.core.util.data.IReference;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

public class GuiElementStatementParam
        extends GuiElementSimple
        implements IInteractionElement, IReference<IStatementParameter> {

    private final IStatementContainer container;
    private final FullStatement<?> ref;
    private final int paramIndex;
    private final boolean draw;

    public GuiElementStatementParam(
            BuildCraftGui gui,
            IGuiArea element,
            IStatementContainer container,
            FullStatement<?> ref,
            int index,
            boolean draw) {

        super(gui, element);

        this.container = container;
        this.ref = ref;
        this.paramIndex = index;
        this.draw = draw;
    }

    public IStatementParameter get() {
        return this.ref.get(this.paramIndex);
    }

    public void set(IStatementParameter to) {
        this.ref.set(this.paramIndex, to);
        this.ref.postSetFromGui(this.paramIndex);
    }

    public boolean canSet(IStatementParameter value) {
        return this.ref.canSet(this.paramIndex, value);
    }

    public Class<IStatementParameter> getHeldType() {
        return IStatementParameter.class;
    }

    @Override
    public void addToolTips(List<ToolTip> tooltips) {
        if (contains((IGuiPosition) this.gui.mouse)) {
            IStatementParameter parameter = get();

            if (parameter != null) {
                tooltips.add(new ToolTip(parameter.getTooltip()));
            }
        }
    }

    @Override
    public void drawBackground(
            net.minecraft.client.gui.GuiGraphics graphics,
            float partialTicks) {

        if (!this.draw) {
            return;
        }

        IStatement statement = this.ref.get();
        int max = statement == null ? 0 : statement.maxParameters();

        double x = getX();
        double y = getY();

        if (this.paramIndex >= max) {
            GuiElementStatement.SLOT_COLOUR.drawAt(graphics, x, y);
            GuiElementStatement.ICON_SLOT_BLOCKED.drawAt(graphics, x, y);
            return;
        }

        IStatementParameter parameter = get();
        GuiElementStatementSource.drawGuiSlot(
                graphics,
                (IGuiSlot) parameter,
                x,
                y
        );
    }

    @Override
    public void onMouseClicked(int button) {
        if (!this.ref.canInteract
                || !contains((IGuiPosition) this.gui.mouse)
                || button != 0) {
            return;
        }

        IStatementParameter parameter = get();

        if (parameter == null) {
            return;
        }

        ItemStack heldStack = Minecraft.getInstance().player == null
                ? ItemStack.EMPTY
                : Minecraft.getInstance().player.getMainHandItem();

        StatementMouseClick clickEvent =
                new StatementMouseClick(0, false);

        IStatementParameter replacement = parameter.onClick(
                this.container,
                this.ref.get(),
                heldStack,
                clickEvent
        );

        if (replacement != null) {
            set(replacement);
            return;
        }

        IStatementParameter[] possible =
                parameter.getPossible(this.container);

        if (!parameter.isPossibleOrdered()) {
            List<IStatementParameter> filtered = new ArrayList<>();

            for (IStatementParameter candidate : possible) {
                if (candidate != null) {
                    filtered.add(candidate);
                }
            }

            possible = filtered.toArray(new IStatementParameter[0]);
        }

        this.gui.currentMenu = GuiElementStatementVariant.create(
                this.gui,
                this,
                this,
                possible
        );
    }
}

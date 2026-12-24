
package dragonshoard.core.gui.statement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dragonshoard.api.statements.IStatement;
import dragonshoard.core.client.sprite.BCLibSprites;
import dragonshoard.core.client.sprite.SpriteNineSliced;
import dragonshoard.core.client.sprite.SpriteRaw;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiElementSimple;
import dragonshoard.core.gui.GuiIcon;
import dragonshoard.core.gui.IInteractionElement;
import dragonshoard.core.gui.elem.ToolTip;
import dragonshoard.core.gui.pos.IGuiArea;
import dragonshoard.core.statements.FullStatement;
import dragonshoard.core.statements.StatementContext;
import dragonshoard.core.statements.StatementContext.StatementGroup;
import dragonshoard.core.util.data.IReference;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

public class GuiElementStatement<S extends IStatement>
        extends GuiElementSimple
        implements IInteractionElement, IReference<S> {

    public static final ResourceLocation TEXTURE_SELECTOR =
    		new ResourceLocation(
    		        "dragons_hoard",
    		        "textures/gui/misc_slots.png"
    		);

    public static final GuiIcon SLOT_COLOUR =
            new GuiIcon(TEXTURE_SELECTOR, 0, 0, 18, 18);

    public static final GuiIcon ICON_SLOT_BLOCKED =
            SLOT_COLOUR.offset(18, 0);

    public static final GuiIcon ICON_SLOT_NOT_SET =
            ICON_SLOT_BLOCKED.offset(18, 0);

    public static final SpriteRaw ICON_SELECT_HOVER =
            new SpriteRaw(
                    TEXTURE_SELECTOR,
                    18,
                    18,
                    36,
                    36,
                    256
            );

    public static final SpriteNineSliced SELECTION_HOVER =
            new SpriteNineSliced(
                    ICON_SELECT_HOVER,
                    8,
                    8,
                    28,
                    28,
                    36
            );

    private final FullStatement<S> ref;
    private final StatementContext<?> ctx;
    private final boolean draw;

    public GuiElementStatement(
            BuildCraftGui gui,
            IGuiArea element,
            FullStatement<S> ref,
            StatementContext<?> ctx,
            boolean draw
    ) {
        super(gui, element);
        this.ref = ref;
        this.ctx = ctx;
        this.draw = draw;
    }

    @Override
    public S get() {
        return ref.get();
    }

    @Override
    public void set(S to) {
        ref.set(to);
        ref.postSetFromGui(-1);
    }

    @Override
    public boolean canSet(S value) {
        return ref.canSet(value);
    }

    @Override
    public S convertToType(Object value) {
        return ref.convertToType(value);
    }

    @Override
    public Class<S> getHeldType() {
        return ref.getHeldType();
    }

    @Override
    public void addToolTips(List<ToolTip> tooltips) {
        if (contains(gui.mouse)) {
            S statement = get();

            if (statement != null) {
                tooltips.add(new ToolTip(statement.getTooltip()));
            }
        }
    }

    @Override
    public void drawBackground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        if (!draw) {
            return;
        }

        S statement = ref.get();
        double x = getX();
        double y = getY();

        GuiElementStatementSource.drawGuiSlot(
        		graphics,
                statement,
                x,
                y
        );

        if (!ref.canInteract) {
        	GuiIcon.drawAt(
        	        graphics,
        	        BCLibSprites.LOCK,
        	        x + 1,
        	        y + 1,
        	        16,
        	        16
        	);
        }
    }

    @Override
    public void onMouseClicked(int button) {
        if (!contains(gui.mouse)) {
            return;
        }

        if (!ref.canInteract || button != 0) {
            return;
        }

        if (Screen.hasShiftDown()) {
            set(null);
            return;
        }

        S statement = get();

        if (statement == null) {
            return;
        }

        List<IStatement> possible = new ArrayList<>();
        Collections.addAll(possible, statement.getPossible());

        if (!statement.isPossibleOrdered()) {
            List<IStatement> unordered = new ArrayList<>();
            unordered.add(null);

            for (IStatement candidate : possible) {
                if (candidate != null) {
                    unordered.add(candidate);
                }
            }

            possible = unordered;
        }

        if (ctx != null) {
            possible.removeIf(candidate -> {
                for (StatementGroup<?> group : ctx.getAllPossible()) {
                    if (group.getValues().contains(candidate)) {
                        return false;
                    }
                }

                return true;
            });
        }

        gui.currentMenu = GuiElementStatementVariant.create(
                gui,
                this,
                this,
                possible.toArray(new IStatement[0])
        );
    }
}

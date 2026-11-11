package dragonshoard.forestry.sorting.gui.widgets;

import com.google.common.collect.ImmutableSet;

import java.util.Collection;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IFilterLogic;
import dragonshoard.forestry.api.genetics.IFilterRuleType;
import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.gui.widgets.Widget;
import dragonshoard.forestry.core.gui.widgets.WidgetManager;
import dragonshoard.forestry.core.utils.SoundUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.sorting.gui.GuiGeneticFilter;
import dragonshoard.forestry.sorting.gui.ISelectableProvider;

public class RuleWidget extends Widget implements ISelectableProvider<IFilterRuleType> {
    private static final ImmutableSet<IFilterRuleType> ENTRIES = createEntries();

    private final Direction facing;
    private final GuiGeneticFilter gui;

    public RuleWidget(
            WidgetManager manager,
            int xPos,
            int yPos,
            Direction facing,
            GuiGeneticFilter gui
    ) {
        super(manager, xPos, yPos);
        this.facing = facing;
        this.gui = gui;
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        int x = startX + xPos;
        int y = startY + yPos;

        IFilterLogic logic = gui.getLogic();
        IFilterRuleType rule = logic.getRule(facing);

        draw(graphics, rule, x, y);

        if (gui.selection.isSame(this)) {
            graphics.blit(SelectionWidget.TEXTURE, x - 1, y - 1, 212, 0, 18, 18);
        }
    }

    @Override
    public Collection<IFilterRuleType> getEntries() {
        return ENTRIES;
    }

    @Override
    public void draw(GuiGraphics graphics, IFilterRuleType selectable, int x, int y) {
        graphics.blit(x, y, 0, 16, 16, selectable.getSprite());
    }

    @Override
    public String getName(IFilterRuleType selectable) {
        return Translator.translateToLocal("for.gui.filter." + selectable.getUID());
    }

    @Override
    public void onSelect(IFilterRuleType selectable) {
        IFilterLogic logic = gui.getLogic();

        if (logic.setRule(facing, selectable)) {
            logic.sendToServer(facing, selectable);
        }

        if (gui.selection.isSame(this)) {
            gui.onModuleClick(this);
        }

        SoundUtil.playButtonClick();
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 1) {
            onSelect(AlleleManager.filterRegistry.getDefaultRule());
        } else {
            SoundUtil.playButtonClick();
            gui.onModuleClick(this);
        }
    }

    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        IFilterLogic logic = gui.getLogic();
        IFilterRuleType rule = logic.getRule(facing);

        ToolTip tooltip = new ToolTip();
        tooltip.add(getName(rule));
        return tooltip;
    }

    private static ImmutableSet<IFilterRuleType> createEntries() {
        ImmutableSet.Builder<IFilterRuleType> entries = ImmutableSet.builder();

        for (IFilterRuleType rule : AlleleManager.filterRegistry.getRules()) {
            entries.add(rule);
        }

        return entries.build();
    }
}
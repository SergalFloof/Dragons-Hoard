package dragonshoard.arboretum.farming.gui;

import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.gui.tooltips.ToolTip;
import dragonshoard.arboretum.core.gui.widgets.Widget;
import dragonshoard.arboretum.core.gui.widgets.WidgetManager;
import dragonshoard.arboretum.farming.multiblock.IFarmControllerInternal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class FarmLogicSlot extends Widget {

    private final IFarmControllerInternal farmController;
    private final FarmDirection farmDirection;

    public FarmLogicSlot(
            IFarmControllerInternal farmController,
            WidgetManager manager,
            int xPos,
            int yPos,
            FarmDirection farmDirection
    ) {
        super(manager, xPos, yPos);
        this.farmController = farmController;
        this.farmDirection = farmDirection;
    }

    private IFarmLogic getLogic() {
        return farmController.getFarmLogic(farmDirection);
    }

    private ItemStack getStackIndex() {
        return getLogic().getIconItemStack();
    }

    @Override
    public void draw(GuiGraphics graphics, int startX, int startY) {
        ItemStack itemStack = getStackIndex();

        if (!itemStack.isEmpty()) {
            graphics.renderItem(
                    itemStack,
                    startX + xPos,
                    startY + yPos
            );
        }
    }

    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        return isMouseOver(mouseX, mouseY) ? toolTip : null;
    }

    protected final ToolTip toolTip = new ToolTip(250) {
        @Override
        public void refresh() {
            toolTip.clear();

            IFarmLogic logic = getLogic();

            toolTip.add(logic.getName());
            toolTip.add(
                    "Fertilizer: " + Math.round(
                            logic.getFertilizerConsumption()
                                    * Config.fertilizerModifier
                    )
            );
            toolTip.add(
                    "Water: " + logic.getWaterConsumption(
                            farmController.getFarmLedgerDelegate()
                                    .getHydrationModifier()
                    )
            );
        }
    };
}
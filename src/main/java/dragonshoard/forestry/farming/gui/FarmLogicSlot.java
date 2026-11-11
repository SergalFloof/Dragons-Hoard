package dragonshoard.forestry.farming.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.api.farming.IFarmLogic;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.gui.widgets.Widget;
import dragonshoard.forestry.core.gui.widgets.WidgetManager;
import dragonshoard.forestry.farming.multiblock.IFarmControllerInternal;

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
package dragonshoard.arboretum.apiculture.gui;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.GuiForestryTitled;
import dragonshoard.arboretum.core.render.EnumTankLevel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiBeeHousing<C extends dragonshoard.arboretum.core.gui.ContainerForestry & IContainerBeeHousing>
        extends GuiForestryTitled<C> {

    private final IGuiBeeHousingDelegate delegate;

    public enum Icon {
        APIARY("/apiary.png"),
        BEE_HOUSE("/alveary.png");

        private final String path;

        Icon(String path) {
            this.path = path;
        }
    }

    public GuiBeeHousing(
            IGuiBeeHousingDelegate delegate,
            C container,
            Inventory inventory,
            Component title,
            Icon icon
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + icon.path,
                container,
                inventory,
                title,
                delegate
        );

        this.delegate = delegate;
        this.imageHeight = 190;

        // GuiForestryTitled draws the centered title in the top bar.
        // Hide the vanilla title and inventory labels to avoid duplicates.
        this.titleLabelY = -1000;
        this.inventoryLabelY = -1000;
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        int health = delegate.getHealthScaled(46);
        EnumTankLevel rated = EnumTankLevel.rateTankLevel(
                delegate.getHealthScaled(100)
        );

        drawHealthMeter(
                graphics,
                leftPos + 20,
                topPos + 37,
                health,
                rated
        );
    }

    private void drawHealthMeter(
            GuiGraphics graphics,
            int x,
            int y,
            int height,
            EnumTankLevel rated
    ) {
        int textureX = 176 + rated.getLevelScaled(16);
        int textureY = 46 - height;

        graphics.blit(
                textureFile,
                x,
                y + 46 - height,
                textureX,
                textureY,
                4,
                height
        );
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(delegate);
        addClimateLedger(delegate);
        addHintLedger(delegate.getHintKey());
        addOwnerLedger(delegate);
    }
}

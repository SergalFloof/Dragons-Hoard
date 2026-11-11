package forestry.apiculture.gui;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.apiculture.ModuleApiculture;
import forestry.apiculture.genetics.BeeGenome;
import forestry.apiculture.inventory.ItemInventoryImprinter;
import forestry.apiculture.items.ItemBeeGE;
import forestry.core.config.Constants;
import forestry.core.gui.GuiForestry;
import forestry.core.gui.GuiUtil;
import forestry.core.network.packets.PacketGuiSelectRequest;
import forestry.core.render.ColourProperties;
import forestry.core.utils.NetworkUtil;
import forestry.registration.ItemRegistration;

public class GuiImprinter extends GuiForestry<ContainerImprinter> {
    private final ItemInventoryImprinter itemInventory;

    private final Map<String, ItemStack> iconStacks = new HashMap<>();

    public GuiImprinter(Inventory inventory, ItemInventoryImprinter itemInventory) {
        super(
                Constants.TEXTURE_PATH_GUI + "/imprinter.png",
                new ContainerImprinter(inventory, itemInventory),
                inventory,
                Component.translatable("for.gui.imprinter.name")
        );

        this.itemInventory = itemInventory;

        this.imageWidth = 176;
        this.imageHeight = 185;

        NonNullList<ItemStack> beeList = NonNullList.create();
        ((ItemBeeGE) ItemRegistration.BEE_DRONE_GE.get())
        .addCreativeItems(beeList, false);

        for (ItemStack beeStack : beeList) {
            IAlleleBeeSpecies species = BeeGenome.getSpecies(beeStack);

            if (species != null) {
                iconStacks.put(species.getUID(), beeStack);
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);

        int textColor = ColourProperties.INSTANCE.get("gui.screen");

        Component title = Component.translatable("for.gui.imprinter.name");
        int offset = (138 - font.width(title)) / 2;

        graphics.drawString(
                font,
                title,
                8 + offset,
                16,
                textColor,
                false
        );

        IAlleleBeeSpecies primary = itemInventory.getPrimary();

        if (primary != null) {
            drawBeeSpeciesIcon(graphics, primary, 12, 32);

            graphics.drawString(
                    font,
                    primary.getAlleleName(),
                    32,
                    36,
                    textColor,
                    false
            );
        }

        IAlleleBeeSpecies secondary = itemInventory.getSecondary();

        if (secondary != null) {
            drawBeeSpeciesIcon(graphics, secondary, 12, 52);

            graphics.drawString(
                    font,
                    secondary.getAlleleName(),
                    32,
                    56,
                    textColor,
                    false
            );
        }

        Component youCheater = Component.translatable("for.gui.imprinter.cheater");
        offset = (138 - font.width(youCheater)) / 2;

        graphics.drawString(
                font,
                youCheater,
                8 + offset,
                76,
                textColor,
                false
        );
    }

    private void drawBeeSpeciesIcon(
            GuiGraphics graphics,
            IAlleleBeeSpecies bee,
            int x,
            int y
    ) {
        ItemStack stack = iconStacks.get(bee.getUID());

        if (stack != null) {
            GuiUtil.drawItemStack(graphics, this, stack, x, y);
        }
    }

    private static int getHabitatSlotAtPosition(int x, int y) {
        int[] xPos = {12, 12};
        int[] yPos = {32, 52};

        for (int i = 0; i < xPos.length; i++) {
            if (x >= xPos[i] && x <= xPos[i] + 16
                    && y >= yPos[i] && y <= yPos[i] + 16) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (super.mouseClicked(mouseX, mouseY, mouseButton)) {
            return true;
        }

        int slot = getHabitatSlotAtPosition(
                (int) mouseX - leftPos,
                (int) mouseY - topPos
        );

        if (slot < 0) {
            return false;
        }

        if (mouseButton == 0) {
            advanceSelection(slot);
        } else {
            regressSelection(slot);
        }

        return true;
    }

    private static void advanceSelection(int index) {
        sendSelectionChange(index, 0);
    }

    private static void regressSelection(int index) {
        sendSelectionChange(index, 1);
    }

    private static void sendSelectionChange(int index, int advance) {
        NetworkUtil.sendToServer(new PacketGuiSelectRequest(index, advance));
    }

    @Override
    protected void addLedgers() {
    }
}
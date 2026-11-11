
package dragonshoard.forestry.core.circuits;

import java.util.Locale;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.circuits.CircuitSocketType;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.circuits.ICircuitSocketType;
import dragonshoard.forestry.api.farming.FarmDirection;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiForestry;
import dragonshoard.forestry.core.gui.GuiUtil;
import dragonshoard.forestry.core.inventory.ItemInventorySolderingIron;
import dragonshoard.forestry.core.render.ColourProperties;
import dragonshoard.forestry.core.utils.Translator;

public class GuiSolderingIron extends GuiForestry<ContainerSolderingIron> {

    private final ItemInventorySolderingIron itemInventory;

    public GuiSolderingIron(
            Player player,
            ItemInventorySolderingIron itemInventory
    ) {
        this(
                new ContainerSolderingIron(player, itemInventory),
                player.getInventory(),
                Component.empty()
        );
    }

    public GuiSolderingIron(
            ContainerSolderingIron menu,
            Inventory playerInventory,
            Component title
    ) {
        super(
                Constants.TEXTURE_PATH_GUI + "/solder.png",
                menu,
                playerInventory,
                title
        );

        this.itemInventory = menu.getItemInventory();

        this.imageWidth = 176;
        this.imageHeight = 205;
    }

    @Override
    protected void init() {
        super.init();

        addRenderableWidget(
                Button.builder(
                        Component.literal("<"),
                        button -> ContainerSolderingIron.regressSelection(0)
                )
                .bounds(leftPos + 12, topPos + 10, 12, 18)
                .build()
        );

        addRenderableWidget(
                Button.builder(
                        Component.literal(">"),
                        button -> ContainerSolderingIron.advanceSelection(0)
                )
                .bounds(leftPos + 130, topPos + 10, 12, 18)
                .build()
        );
    }

    @Override
    protected void renderLabels(
            GuiGraphics graphics,
            int mouseX,
            int mouseY
    ) {
        ledgerManager.drawTooltips(graphics, mouseX, mouseY);

        if (minecraft != null
                && minecraft.player != null
                && minecraft.player.containerMenu.getCarried().isEmpty()) {
            GuiUtil.drawToolTips(
                    graphics,
                    this,
                    widgetManager.getWidgets(),
                    mouseX,
                    mouseY
            );

            GuiUtil.drawToolTips(
                    graphics,
                    this,
                    menu.slots,
                    mouseX,
                    mouseY
            );

            window.drawTooltip(graphics, mouseX, mouseY);
        }

        ICircuitLayout layout = container.getLayout();
        String title = layout.getName();

        int fontColor = ColourProperties.INSTANCE.get("gui.screen");

        graphics.drawString(
                font,
                title,
                8 + textLayout.getCenteredOffset(title, 138),
                16,
                fontColor,
                false
        );

        for (int i = 0; i < 4; i++) {
            String description;

            ItemStack tube = itemInventory.getItem(i + 2);

            CircuitRecipe recipe =
                    SolderManager.getMatchingRecipe(layout, tube);

            if (recipe == null) {
                description = "("
                        + Translator.translateToLocal("for.gui.noeffect")
                        + ")";
            } else {
                description = recipe.getCircuit().getLocalizedName();
            }

            int row = i * 20;

            graphics.drawString(
                    font,
                    description,
                    32,
                    36 + row,
                    fontColor,
                    false
            );

            if (tube.isEmpty()) {
                ICircuitSocketType socketType = layout.getSocketType();

                if (CircuitSocketType.FARM.equals(socketType)) {
                    FarmDirection farmDirection = FarmDirection.values()[i];

                    String farmDirectionString =
                            farmDirection.name().toLowerCase(Locale.ENGLISH);

                    String localizedDirection = Translator.translateToLocal(
                            "for.gui.solder." + farmDirectionString
                    );

                    graphics.drawString(
                            font,
                            localizedDirection,
                            17,
                            36 + row,
                            fontColor,
                            false
                    );
                }
            }
        }
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(itemInventory);
        addHintLedger("soldering.iron");
    }
}

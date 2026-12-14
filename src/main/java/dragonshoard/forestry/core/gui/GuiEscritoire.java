
package dragonshoard.forestry.core.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.ChatFormatting;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.widgets.GameTokenWidget;
import dragonshoard.forestry.core.gui.widgets.ProbeButton;
import dragonshoard.forestry.core.gui.widgets.Widget;
import dragonshoard.forestry.core.render.ColourProperties;
import dragonshoard.forestry.core.tiles.EscritoireGame;
import dragonshoard.forestry.core.tiles.EscritoireTextSource;
import dragonshoard.forestry.core.tiles.TileEscritoire;
import dragonshoard.forestry.core.utils.Translator;

public class GuiEscritoire extends GuiForestry<ContainerEscritoire> {

    private final ItemStack levelItem = new ItemStack(Items.PAPER);
    private final EscritoireTextSource textSource = new EscritoireTextSource();
    private final TileEscritoire tile;

    public GuiEscritoire(
            ContainerEscritoire container,
            Inventory inventory,
            Component title
    ) {
        this(container, inventory, title, container.getTile());
    }

    public GuiEscritoire(
            ContainerEscritoire container,
            Inventory inventory,
            Component title,
            TileEscritoire tile
    ) {
        super(Constants.TEXTURE_PATH_GUI + "/escritoire.png",
                container, inventory, title);

        this.tile = tile;
        this.imageWidth = 228;
        this.imageHeight = 235;

        this.widgetManager.add(new ProbeButton(this, widgetManager, 14, 16));

        EscritoireGame game = tile.getGame();

        // Inner ring
        addTokenWidget(game, 115, 51, 0);
        addTokenWidget(game, 115, 77, 1);
        addTokenWidget(game, 94, 90, 2);
        addTokenWidget(game, 73, 77, 3);
        addTokenWidget(game, 73, 51, 4);
        addTokenWidget(game, 94, 38, 5);

        // Outer ring
        addTokenWidget(game, 115, 25, 6);
        addTokenWidget(game, 136, 38, 7);
        addTokenWidget(game, 136, 64, 8);
        addTokenWidget(game, 136, 90, 9);
        addTokenWidget(game, 115, 103, 10);
        addTokenWidget(game, 94, 116, 11);
        addTokenWidget(game, 73, 103, 12);
        addTokenWidget(game, 52, 90, 13);
        addTokenWidget(game, 52, 64, 14);
        addTokenWidget(game, 52, 38, 15);
        addTokenWidget(game, 73, 25, 16);
        addTokenWidget(game, 94, 12, 17);

        // Corners
        addTokenWidget(game, 52, 12, 18);
        addTokenWidget(game, 136, 12, 19);
        addTokenWidget(game, 52, 116, 20);
        addTokenWidget(game, 136, 116, 21);
    }

    private void addTokenWidget(
            EscritoireGame game,
            int x,
            int y,
            int index
    ) {
        Widget gameTokenWidget =
                new GameTokenWidget(game, widgetManager, x, y, index);
        widgetManager.add(gameTokenWidget);
    }

    @Override
    protected void renderBg(
            GuiGraphics graphics,
            float partialTick,
            int mouseX,
            int mouseY
    ) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);

        for (int i = 0; i <= tile.getGame().getBountyLevel() / 4; i++) {
            GuiUtil.drawItemStack(
                    graphics,
                    levelItem,
                    leftPos + 170 + i * 8,
                    topPos + 7
            );
        }

        textLayout.startPage();

        graphics.pose().pushPose();
        graphics.pose().translate(leftPos + 170, topPos + 10, 0.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);

        textLayout.newLine();
        textLayout.newLine();

        String format = ChatFormatting.UNDERLINE.toString()
                + ChatFormatting.ITALIC;

        int attemptNo = EscritoireGame.BOUNTY_MAX
                - tile.getGame().getBountyLevel();

        String attemptNoString = Translator.translateToLocalFormatted(
                "for.gui.escritoire.attempt.number",
                attemptNo
        );

        textLayout.drawLine(
                format + attemptNoString,
                170,
                ColourProperties.INSTANCE.get("gui.escritoire.text")
        );

        textLayout.newLine();

        String escritoireText = textSource.getText(tile.getGame());

        textLayout.drawSplitLine(
                escritoireText,
                170,
                90,
                ColourProperties.INSTANCE.get("gui.escritoire.text")
        );

        graphics.pose().popPose();
        textLayout.endPage();
    }

    @Override
    protected void addLedgers() {
        addErrorLedger(tile);
        addHintLedger("escritoire");
    }
}

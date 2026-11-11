
package dragonshoard.forestry.core.gui.widgets;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.gui.GuiUtil;
import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.network.packets.PacketGuiSelectRequest;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.tiles.EscritoireGame;
import dragonshoard.forestry.core.tiles.EscritoireGameToken;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.core.utils.SoundUtil;

public class GameTokenWidget extends Widget {
    private static final ItemStack HIDDEN_TOKEN = new ItemStack(Items.BOOK);

    private final EscritoireGame game;
    private final int index;

    public GameTokenWidget(
            EscritoireGame game,
            WidgetManager manager,
            int xPos,
            int yPos,
            int index
    ) {
        super(manager, xPos, yPos);
        this.game = game;
        this.index = index;
    }

    @Nullable
    private EscritoireGameToken getToken() {
        return game.getToken(index);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void draw(GuiGraphics graphics, int startX, int startY) {
        EscritoireGameToken token = getToken();
        if (token == null) {
            return;
        }

        int drawX = startX + xPos;
        int drawY = startY + yPos;

        int tokenColour = token.getTokenColour();
        float colorR = (tokenColour >> 16 & 255) / 255.0F;
        float colorG = (tokenColour >> 8 & 255) / 255.0F;
        float colorB = (tokenColour & 255) / 255.0F;

        graphics.setColor(colorR, colorG, colorB, 1.0F);
        graphics.blit(
                manager.gui.textureFile,
                drawX,
                drawY,
                228,
                0,
                22,
                22
        );
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);

        ItemStack tokenStack = token.isVisible()
                ? token.getTokenStack()
                : HIDDEN_TOKEN;

        GuiUtil.drawItemStack(
                graphics,
                tokenStack,
                drawX + 3,
                drawY + 3
        );

        TextureManagerForestry.getInstance().bindGuiTextureMap();

        for (String ident : token.getOverlayIcons()) {
            TextureAtlasSprite icon =
                    TextureManagerForestry.getInstance().getDefault(ident);

            graphics.blit(
                    drawX + 3,
                    drawY + 3,
                    0,
                    16,
                    16,
                    icon
            );
        }
    }

    @Override
    public ToolTip getToolTip(int mouseX, int mouseY) {
        EscritoireGameToken token = getToken();
        if (token == null || !token.isVisible()) {
            return null;
        }

        ToolTip tooltip = new ToolTip();
        tooltip.add(token.getTooltip());
        return tooltip;
    }

    @Override
    public void handleMouseClick(int mouseX, int mouseY, int mouseButton) {
        game.choose(index);
        NetworkUtil.sendToServer(new PacketGuiSelectRequest(index, 0));
        SoundUtil.playButtonClick();
    }
}

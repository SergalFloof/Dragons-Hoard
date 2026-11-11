
package dragonshoard.forestry.core.gui.ledgers;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import dragonshoard.forestry.core.owner.IOwnedTile;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.core.utils.PlayerUtil;
import dragonshoard.forestry.core.utils.Translator;

/**
 * Ledger displaying ownership information.
 */
public class OwnerLedger extends Ledger {
    @Nullable
    private final GameProfile owner;

    public OwnerLedger(LedgerManager manager, IOwnedTile tile) {
        super(manager, "owner");

        this.owner = tile.getOwnerHandler().getOwner();
        this.maxHeight = 40;
    }

    @Override
    public boolean isVisible() {
        return owner != null;
    }

    @Override
    public void draw(int x, int y) {
        // Rendering is handled by the GuiGraphics overload.
    }

    public void draw(GuiGraphics graphics, int x, int y) {
        drawBackground(graphics, x, y);

        TextureAtlasSprite accessIcon =
                TextureManagerForestry.getInstance().getDefault("misc/access.shared");
        drawSprite(graphics, accessIcon, x + 3, y + 4);

        if (isFullyOpened()) {
            drawHeader(graphics, Translator.translateToLocal("for.gui.owner"), x + 22, y + 8);
            drawText(graphics, PlayerUtil.getOwnerName(owner), x + 22, y + 20);
        }
    }

    @Override
    public String getTooltip() {
        return Translator.translateToLocal("for.gui.owner") + ": "
                + PlayerUtil.getOwnerName(owner);
    }
}

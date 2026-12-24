package dragonshoard.core.gui.ledger;

import com.mojang.authlib.GameProfile;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.gui.BuildCraftGui;
import dragonshoard.core.gui.GuiIcon;
import dragonshoard.core.gui.config.GuiConfigManager;
import dragonshoard.core.tile.TileBC_Neptune;
import dragonshoard.core.util.LocaleUtil;
import dragonshoard.core.util.SpriteUtil;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class LedgerOwnership extends Ledger_Neptune {

    private final TileBC_Neptune tile;

    public LedgerOwnership(
            BuildCraftGui gui,
            TileBC_Neptune tile,
            boolean expandPositive
    ) {
        super(gui, -2035457, expandPositive);

        this.tile = tile;
        this.title = LocaleUtil.localize("gui.ledger.ownership");

        appendText(this::getOwnerName, 0);

        calculateMaxSize();

        setOpenProperty(
                GuiConfigManager.getOrAddBoolean(
                        new ResourceLocation("buildcraftlib", "base"),
                        "ledger.owner.is_open",
                        false
                )
        );
    }

    private String getOwnerName() {
        GameProfile owner = this.tile.getOwner();

        if (owner == null) {
            return "no-one";
        }

        return owner.getName();
    }

    @Override
    public void drawForeground(
            GuiGraphics graphics,
            float partialTicks
    ) {
        super.drawForeground(graphics, partialTicks);

        ISprite sprite = SpriteUtil.getFaceSprite(this.tile.getOwner());

        GuiIcon.draw(
                graphics,
                sprite,
                this.positionLedgerIconStart.getX(),
                this.positionLedgerIconStart.getY(),
                this.positionLedgerIconStart.getX() + 16.0D,
                this.positionLedgerIconStart.getY() + 16.0D
        );

        sprite = SpriteUtil.getFaceOverlaySprite(this.tile.getOwner());

        if (sprite != null) {
            double x = this.positionLedgerIconStart.getX();
            double y = this.positionLedgerIconStart.getY();

            GuiIcon.draw(
                    graphics,
                    sprite,
                    x - 0.5D,
                    y - 0.5D,
                    x + 17.0D,
                    y + 17.0D
            );
        }
    }
}
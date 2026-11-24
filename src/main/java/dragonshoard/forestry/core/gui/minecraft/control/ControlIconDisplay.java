
package dragonshoard.forestry.core.gui.minecraft.control;

import dragonshoard.forestry.api.core.gui.IForestrySprite;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

@OnlyIn(Dist.CLIENT)
public class ControlIconDisplay extends Control {

    @Nullable
    private final TextureAtlasSprite sprite;

    public ControlIconDisplay(
            final IWidget parent,
            final int x,
            final int y
    ) {
        super(parent, x, y, 16, 16);
        this.sprite = null;
    }

    public ControlIconDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final ResourceLocation icon
    ) {
        super(parent, x, y, 16, 16);
        this.sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(icon);
    }

    public ControlIconDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final IForestrySprite sprite
    ) {
        super(parent, x, y, 16, 16);
        this.sprite = sprite.getSprite();
    }

    @Override
    public void onRenderForeground(
            final int guiWidth,
            final int guiHeight
    ) {
        RenderUtil.drawSprite(Point.ZERO, this.sprite);
    }
}

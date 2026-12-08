package dragonshoard.forestry.arboriculture.gui.database;

import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlBlockIconDisplay extends Control {

    private final TextureAtlasSprite icon;

    public ControlBlockIconDisplay(
            final IWidget parent,
            final int x,
            final int y,
            final TextureAtlasSprite icon
    ) {
        super(parent, x, y, 18, 18);
        this.icon = icon;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        RenderUtil.drawSprite(Point.ZERO, this.icon);
    }
}
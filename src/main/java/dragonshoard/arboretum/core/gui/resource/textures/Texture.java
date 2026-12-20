package dragonshoard.arboretum.core.gui.resource.textures;


import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IBorder;
import dragonshoard.arboretum.api.core.gui.IForestryTexture;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Border;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class Texture implements ITexture {

    private final Area area;
    private final Border padding;
    private final Border border;
    private final IForestryTexture texture;

    public Texture(
            final Area area,
            final Border padding,
            final Border border,
            final IForestryTexture binnieTexture
    ) {
        this.area = new Area(area);
        this.padding = new Border(padding);
        this.border = new Border(border);
        this.texture = binnieTexture;
    }

    @Override
    public Area getArea() {
        return this.area;
    }

    @Override
    public IBorder getBorder() {
        return this.border;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ResourceLocation getResourceLocation() {
        return this.texture.getTexture().getResourceLocation();
    }

    @Override
    public IBorder getTotalPadding() {
        return this.padding.add(this.border);
    }

    @Override
    public int width() {
        return this.getArea().width();
    }

    @Override
    public int height() {
        return this.getArea().height();
    }

    @Override
    public ITexture crop(final Alignment anchor, final int dist) {
        return this.crop(new Border(anchor.opposite(), dist));
    }

    @Override
    public ITexture crop(final IBorder crop) {
        final Texture copy = new Texture(
                this.area,
                this.padding,
                this.border,
                this.texture
        );

        if (crop.getBottom() > 0) {
            copy.border.setBottom(0);
            copy.padding.setBottom(
                    copy.padding.getBottom()
                            - Math.min(crop.getBottom(), copy.padding.getBottom())
            );
            copy.area.setHeight(copy.area.height() - crop.getBottom());
        }

        if (crop.getTop() > 0) {
            copy.border.setTop(0);
            copy.padding.setTop(
                    copy.padding.getTop()
                            - Math.min(crop.getTop(), copy.padding.getTop())
            );
            copy.area.setHeight(copy.area.height() - crop.getTop());
            copy.area.setYPos(copy.area.yPos() + crop.getTop());
        }

        if (crop.getRight() > 0) {
            copy.border.setRight(0);
            copy.padding.setRight(
                    copy.padding.getRight()
                            - Math.min(crop.getRight(), copy.padding.getRight())
            );
            copy.area.setWidth(copy.area.width() - crop.getRight());
        }

        if (crop.getLeft() > 0) {
            copy.border.setLeft(0);
            copy.padding.setLeft(
                    copy.padding.getLeft()
                            - Math.min(crop.getLeft(), copy.padding.getLeft())
            );
            copy.area.setWidth(copy.area.width() - crop.getLeft());
            copy.area.setXPos(copy.area.xPos() + crop.getLeft());
        }

        return copy;
    }

    @Override
    public String toString() {
        String out = "Texture[" + this.area;

        if (!this.padding.isNonZero()) {
            out += " padding:" + this.padding;
        }

        if (!this.border.isNonZero()) {
            out += " border:" + this.border;
        }

        return out + ']';
    }
}
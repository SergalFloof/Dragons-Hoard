package dragonshoard.arboretum.core.gui.geometry;

import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IBorder;
import dragonshoard.arboretum.api.core.gui.IPoint;

public final class Area implements IArea {
    private IPoint position;
    private IPoint size;

    public Area(Area area) {
        this(area.position, area.size);
    }

    public Area(IPoint position, IPoint size) {
        this(position.xPos(), position.yPos(), size.xPos(), size.yPos());
    }

    public Area(int xywh) {
        this(xywh, xywh, xywh, xywh);
    }

    public Area(int xy, int wh) {
        this(xy, xy, wh, wh);
    }

    public Area(int x, int y, int wh) {
        this(x, y, wh, wh);
    }

    public Area(int x, int y, int width, int height) {
        this.position = new Point(x, y);
        this.size = new Point(width, height);
    }

    @Override
    public IPoint pos() {
        return this.position;
    }

    @Override
    public IPoint getPosition() {
        return this.position;
    }

    @Override
    public void setPosition(IPoint position) {
        this.position = position.copy();
    }

    @Override
    public IPoint size() {
        return this.size;
    }

    @Override
    public IPoint getSize() {
        return this.size;
    }

    @Override
    public void setSize(IPoint size) {
        this.size = size.copy();
    }

    @Override
    public boolean contains(IPoint point) {
        return point.xPos() >= xPos() && point.yPos() >= yPos()
                && point.xPos() <= xPos() + width()
                && point.yPos() <= yPos() + height();
    }

    @Override
    public int xPos() {
        return this.position.xPos();
    }

    @Override
    public int yPos() {
        return this.position.yPos();
    }

    @Override
    public int width() {
        return this.size.xPos();
    }

    @Override
    public int height() {
        return this.size.yPos();
    }

    @Override
    public void setXPos(int xPos) {
        this.position = new Point(xPos, this.position.yPos());
    }

    @Override
    public void setYPos(int yPos) {
        this.position = new Point(this.position.xPos(), yPos);
    }

    @Override
    public void setWidth(int width) {
        this.size = new Point(width, this.size.yPos());
    }

    @Override
    public void setHeight(int height) {
        this.size = new Point(this.size.xPos(), height);
    }

    @Override
    public IArea inset(IBorder border) {
        return new Area(xPos() + border.getLeft(), yPos() + border.getTop(),
                width() - border.getLeft() - border.getRight(),
                height() - border.getTop() - border.getBottom());
    }

    @Override
    public IArea outset(int amount) {
        return outset(new Border(amount));
    }

    @Override
    public IArea outset(IBorder border) {
        return new Area(xPos() - border.getLeft(), yPos() - border.getTop(),
                width() + border.getLeft() + border.getRight(),
                height() + border.getTop() + border.getBottom());
    }

    @Override
    public IArea inset(int amount) {
        return inset(new Border(amount));
    }

    @Override
    public IArea shift(int dx, int dy) {
        return new Area(xPos() + dx, yPos() + dy, width(), height());
    }

    @Override
    public String toString() {
        return width() + "x" + height() + "@" + xPos() + "," + yPos();
    }
}

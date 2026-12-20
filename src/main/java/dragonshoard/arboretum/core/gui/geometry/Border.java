package dragonshoard.arboretum.core.gui.geometry;

import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IBorder;

public class Border implements IBorder {
    public static final Border ZERO = new Border(0);

    private int top;
    private int bottom;
    private int left;
    private int right;

    public Border(int padding) {
        this(padding, padding, padding, padding);
    }

    public Border(int topBottom, int rightLeft) {
        this(topBottom, rightLeft, topBottom, rightLeft);
    }

    public Border(int top, int rightLeft, int bottom) {
        this(top, rightLeft, bottom, rightLeft);
    }

    public Border(int top, int right, int bottom, int left) {
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.left = left;
    }

    public Border(Alignment edge, int amount) {
        this(edge == Alignment.TOP ? amount : 0,
                edge == Alignment.RIGHT ? amount : 0,
                edge == Alignment.BOTTOM ? amount : 0,
                edge == Alignment.LEFT ? amount : 0);
    }

    public Border(IBorder border) {
        this(border.getTop(), border.getRight(), border.getBottom(), border.getLeft());
    }

    @Override
    public int getTop() {
        return this.top;
    }

    @Override
    public int getBottom() {
        return this.bottom;
    }

    @Override
    public int getLeft() {
        return this.left;
    }

    @Override
    public int getRight() {
        return this.right;
    }

    @Override
    public void setTop(int amount) {
        this.top = amount;
    }

    @Override
    public void setBottom(int amount) {
        this.bottom = amount;
    }

    @Override
    public void setLeft(int amount) {
        this.left = amount;
    }

    @Override
    public void setRight(int amount) {
        this.right = amount;
    }

    @Override
    public boolean isNonZero() {
        return this.top != 0 || this.bottom != 0 || this.left != 0 || this.right != 0;
    }

    @Override
    public IBorder add(IBorder other) {
        return new Border(this.top + other.getTop(), this.right + other.getRight(),
                this.bottom + other.getBottom(), this.left + other.getLeft());
    }

    @Override
    public String toString() {
        return this.top + "-" + this.right + "-" + this.bottom + "-" + this.left;
    }
}

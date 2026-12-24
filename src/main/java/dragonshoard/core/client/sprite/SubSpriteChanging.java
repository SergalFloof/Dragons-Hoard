
package dragonshoard.core.client.sprite;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.expression.api.IExpressionNode;
import dragonshoard.core.gui.pos.IGuiArea;

public class SubSpriteChanging implements ISprite {

    private final ISprite delegate;
    private final IExpressionNode.INodeDouble uMin;
    private final IExpressionNode.INodeDouble vMin;
    private final IExpressionNode.INodeDouble uMax;
    private final IExpressionNode.INodeDouble vMax;

    public SubSpriteChanging(
            ISprite delegate,
            IExpressionNode.INodeDouble uMin,
            IExpressionNode.INodeDouble vMin,
            IExpressionNode.INodeDouble uMax,
            IExpressionNode.INodeDouble vMax
    ) {
        this.delegate = delegate;
        this.uMin = uMin;
        this.vMin = vMin;
        this.uMax = uMax;
        this.vMax = vMax;
    }

    public SubSpriteChanging(ISprite delegate, IGuiArea area) {
        this(delegate, area::getX, area::getY, area::getEndX, area::getEndY);
    }

    @Override
    public void bindTexture() {
        delegate.bindTexture();
    }

    @Override
    public double getInterpU(double u) {
        double interpolatedU = uMin.evaluate() * (1.0D - u)
                + uMax.evaluate() * u;
        return delegate.getInterpU(interpolatedU);
    }

    @Override
    public double getInterpV(double v) {
        double interpolatedV = vMin.evaluate() * (1.0D - v)
                + vMax.evaluate() * v;
        return delegate.getInterpV(interpolatedV);
    }
}

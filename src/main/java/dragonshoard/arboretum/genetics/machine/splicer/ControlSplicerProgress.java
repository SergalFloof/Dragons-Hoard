
package dragonshoard.arboretum.genetics.machine.splicer;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlProgressBase;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlSplicerProgress extends ControlProgressBase {

    public ControlSplicerProgress(
            final IWidget parent,
            final int x,
            final int y,
            final int w,
            final int h
    ) {
        super(parent, x, y, w, h);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        final float progress = this.getProcess().getCurrentProgress() / 100.0F;
        final float n = this.getProcess().getProcessTime() / 12.0F;

        final int spacing = 10;
        final float range = this.getWidth();
        final int h = 8;

        final float ooy = -((n - 1.0F) * spacing) - range / 2.0F;
        final float ddy = (n - 1.0F) * spacing + range;

        final int oy = Math.round(ooy + ddy * progress);

        final int[] colours = {
                10027008,
                30464,
                255,
                10057472
        };

        for (int i = 0; i < n; ++i) {
            final int c1 = colours[
                    (int) Math.abs(
                            13.0 * Math.sin(i)
                                    + 48.0 * Math.cos(i)
                                    + 25.0 * Math.sin(7 * i)
                    ) % 4
            ];

            final int c2 = colours[
                    (int) Math.abs(
                            23.0 * Math.sin(i)
                                    + 28.0 * Math.cos(i)
                                    + 15.0 * Math.sin(7 * i)
                    ) % 4
            ];

            final int c3 = colours[
                    (int) Math.abs(
                            43.0 * Math.sin(i)
                                    + 38.0 * Math.cos(i)
                                    + 55.0 * Math.sin(7 * i)
                    ) % 4
            ];

            final int c4 = colours[
                    (int) Math.abs(
                            3.0 * Math.sin(i)
                                    + 18.0 * Math.cos(i)
                                    + 35.0 * Math.sin(7 * i)
                    ) % 4
            ];

            final int y = oy + i * spacing;

            if (y > -range / 2.0F && y < range / 2.0F) {
                final float percentView = (float) Math.sqrt(
                        1.0F - Math.abs(2.0F * y / range)
                );

                final float offMovement =
                        (this.getHeight() - 2.0F * h) / 2.0F;

                final int alpha =
                        16777216 * (int) (255.0F * percentView);

                final int color1 = c1 + alpha;
                final int color2 = c2 + alpha;
                final int color3 = c3 + alpha;
                final int color4 = c4 + alpha;

                final int viewAmount =
                        Math.round(offMovement * percentView);

                RenderUtil.drawSolidRectWithAlpha(
                        new Area(this.getWidth() / 2 + y, viewAmount, 4, h / 2),
                        color1
                );

                RenderUtil.drawSolidRectWithAlpha(
                        new Area(this.getWidth() / 2 + y, viewAmount + 4, 4, h / 2),
                        y < 0 ? color2 : color3
                );

                RenderUtil.drawSolidRectWithAlpha(
                        new Area(
                                this.getWidth() / 2 + y,
                                this.getHeight() - viewAmount - 8,
                                4,
                                h / 2
                        ),
                        y < 0 ? color3 : color2
                );

                RenderUtil.drawSolidRectWithAlpha(
                        new Area(
                                this.getWidth() / 2 + y,
                                this.getHeight() - viewAmount - 4,
                                4,
                                h / 2
                        ),
                        color4
                );
            }
        }
    }
}

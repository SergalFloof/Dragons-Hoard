package dragonshoard.arboretum.botany.genetics.gui.analyst;


import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.botany.genetics.IFlowerType;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.analyst.AnalystConstants;
import dragonshoard.arboretum.botany.gui.database.ControlColorDisplay;
import dragonshoard.arboretum.botany.models.FlowerSpriteManager;
import dragonshoard.arboretum.core.gui.controls.ControlTextCentered;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;

public class AnalystPageAppearance extends Control implements ITitledWidget {

    public AnalystPageAppearance(IWidget parent, IArea area, IFlower flower) {
        super(parent, area);

        setColor(3355443);

        int y = 4;
        IFlowerGenome genome = flower.getGenome();

        new ControlTextCentered(this, y, ChatFormatting.UNDERLINE + getTitle())
            .setColor(getColor());

        y += 12;

        ControlColorDisplay primary = new ControlColorDisplay(
            this, getWidth() / 2 - 28, y, genome.getPrimaryColor()
        );
        primary.addTooltip(Translator.translateToLocal(
            AnalystConstants.APPEARANCE_KEY + ".primary"
        ));

        ControlColorDisplay secondary = new ControlColorDisplay(
            this, getWidth() / 2 - 8, y, genome.getSecondaryColor()
        );
        secondary.addTooltip(Translator.translateToLocal(
            AnalystConstants.APPEARANCE_KEY + ".secondary"
        ));

        ControlColorDisplay stem = new ControlColorDisplay(
            this, getWidth() / 2 + 12, y, genome.getStemColor()
        );
        stem.addTooltip(Translator.translateToLocal(
            AnalystConstants.APPEARANCE_KEY + ".stem"
        ));

        y += 26;

        IFlowerType type = genome.getType();
        int sections = type.getSections();
        int width = sections > 1 ? 50 : 100;

        new FlowerIconDisplay(this, width, y, sections, flower, type);
    }

    @Override
    public String getTitle() {
        return Translator.translateToLocal(AnalystConstants.APPEARANCE_KEY + ".title");
    }

    private static class FlowerIconDisplay extends ControlIconDisplay {

        private final int width;
        private final int sections;
        private final IFlower flower;
        private final IFlowerType type;

        public FlowerIconDisplay(
            AnalystPageAppearance parent,
            int width,
            int y,
            int sections,
            IFlower flower,
            IFlowerType type
        ) {
            super(parent, (parent.getWidth() - width) / 2, y);

            this.width = width;
            this.sections = sections;
            this.flower = flower;
            this.type = type;
        }

        @Override
        public void onRenderForeground(int guiWidth, int guiHeight) {
            GuiGraphics graphics = RenderUtil.getGuiGraphics();

            if (graphics == null) {
                return;
            }

            graphics.pose().pushPose();

            float scale = width / 16.0F;
            int dy = sections > 1 ? 16 : 0;

            graphics.pose().scale(scale, scale, 1.0F);

            RenderUtil.setColour(
                flower.getGenome().getStemColor().getColor(false)
            );

            if (sections > 1) {
                RenderUtil.drawSprite(
                    Point.ZERO,
                    FlowerSpriteManager.getStem(type, 1, true)
                );
            }

            RenderUtil.drawSprite(
                new Point(0, dy),
                FlowerSpriteManager.getStem(type, 0, true)
            );

            RenderUtil.setColour(
                flower.getGenome().getPrimaryColor().getColor(false)
            );

            if (sections > 1) {
                RenderUtil.drawSprite(
                    Point.ZERO,
                    FlowerSpriteManager.getPetal(type, 1, true)
                );
            }

            RenderUtil.drawSprite(
                new Point(0, dy),
                FlowerSpriteManager.getPetal(type, 0, true)
            );

            RenderUtil.setColour(
                flower.getGenome().getSecondaryColor().getColor(false)
            );

            if (sections > 1) {
                RenderUtil.drawSprite(
                    Point.ZERO,
                    FlowerSpriteManager.getVariant(type, 1, true)
                );
            }

            RenderUtil.drawSprite(
                new Point(0, dy),
                FlowerSpriteManager.getVariant(type, 0, true)
            );

            graphics.pose().popPose();
        }
    }
}
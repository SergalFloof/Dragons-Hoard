package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.AnalystConstants;
import dragonshoard.forestry.core.genetics.ManagerGenetics;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.utils.Translator;


import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AnalystPageGenome extends Control implements ITitledWidget {

    private final boolean active;

    public AnalystPageGenome(
            IWidget parent,
            IArea area,
            boolean active,
            IIndividual ind) {

        super(parent, area);

        this.active = active;

        setColor(26265);

        int y = 4;
        int width = getWidth();
        int center = width / 2;

        new ControlTextCentered(
                this,
                y,
                ChatFormatting.UNDERLINE + getTitle()
        ).setColor(getColor());

        y += 16;

        IBreedingSystem system =
                dragonshoard.forestry.core.modules.ForestryManagerBase
                        .getManager(ManagerGenetics.class)
                        .getSystem(ind.getGenome().getSpeciesRoot());

        Control scaled = new Scaled(this, y);

        int rowY = 0;

        for (IChromosomeType chromosome : system.getActiveKaryotype()) {

            IAllele allele = active
                    ? ind.getGenome().getActiveAllele(chromosome)
                    : ind.getGenome().getInactiveAllele(chromosome);

            String alleleName = system.getAlleleName(chromosome, allele);

            int height = CraftGUI.RENDER.textHeight(
                    alleleName,
                    center - 2
            );

            new ControlText(
                    scaled,
                    new Area(
                            0,
                            rowY + (height - 9) / 2,
                            center - 2,
                            0
                    ),
                    system.getChromosomeShortName(chromosome) + " :",
                    TextJustification.TOP_RIGHT
            ).setColor(getColor());

            new ControlText(
                    scaled,
                    new Area(
                            center + 2,
                            rowY,
                            center - 2,
                            0
                    ),
                    alleleName,
                    TextJustification.TOP_LEFT
            ).setColor(getColor());

            rowY += 3 + height;
        }

        setSize(new Point(width, y + rowY + 8));
    }

    @Override
    public String getTitle() {
        String stateKey = AnalystConstants.GENOME_KEY
                + (active ? ".active" : ".inactive");

        return Translator.translateToLocalFormatted(
                AnalystConstants.GENOME_KEY + ".title",
                Translator.translateToLocal(stateKey)
        );
    }

    private static class Scaled extends Control {

        public Scaled(AnalystPageGenome analystPageGenome, int y) {
            super(analystPageGenome, 0, y, 0, 0);
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderBackground(int guiWidth, int guiHeight) {
            GuiGraphics graphics = RenderUtil.getGuiGraphics();

            if (graphics == null) {
                return;
            }

            PoseStack poseStack = graphics.pose();

            poseStack.pushPose();
            poseStack.translate(10.0F, -15.0F, 0.0F);
            poseStack.scale(0.9F, 0.95F, 1.0F);
        }

        @Override
        @OnlyIn(Dist.CLIENT)
        public void onRenderForeground(int guiWidth, int guiHeight) {
            GuiGraphics graphics = RenderUtil.getGuiGraphics();

            if (graphics != null) {
                graphics.pose().popPose();
            }
        }
    }
}
package dragonshoard.arboretum.core.gui.minecraft.control;

import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.MinecraftTooltip;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.power.IProcess;
import dragonshoard.core.util.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.text.NumberFormat;

public class ControlEnergyBar extends Control implements ITooltip {

    public static boolean isError;

    private final Alignment direction;

    public ControlEnergyBar(
            final IWidget parent,
            final int x,
            final int y,
            final int width,
            final int height,
            final Alignment direction
    ) {
        super(parent, x, y, width, height);
        this.direction = direction;
        this.addAttribute(Attribute.MOUSE_OVER);
    }

    public float getPercentage() {
        float maxEnergy = this.getMaxEnergy();

        if (maxEnergy <= 0.0F) {
            return 0.0F;
        }

        float percentage = 100.0F * this.getStoredEnergy() / maxEnergy;
        return Math.min(percentage, 100.0F);
    }

    private float getStoredEnergy() {
        return Window.get(this).getContainer().getPowerInfo().getStoredEnergy();
    }

    private float getMaxEnergy() {
        return Window.get(this).getContainer().getPowerInfo().getMaxEnergy();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(final Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(Translator.translateToLocal(Constants.ARBORETUM_LANG_PREFIX + "." + "gui.energy.bar"));

        NumberFormat numberFormat = Translator.getNumberFormat();
        String storedEnergy = numberFormat.format(this.getStoredEnergy());
        String maxEnergy = numberFormat.format(this.getMaxEnergy());

        tooltip.add(ChatFormatting.GRAY + storedEnergy + '/' + maxEnergy + " RF");
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getHelpTooltip(final Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(Translator.translateToLocal(Constants.ARBORETUM_LANG_PREFIX + "." + "gui.energy.bar"));

        if (tooltipFlag.isAdvanced()) {
            String currentFormat = Translator.translateToLocal(Constants.ARBORETUM_LANG_PREFIX + "." + "gui.energy.amount.current");
            NumberFormat numberFormat = Translator.getNumberFormat();

            String currentString = currentFormat
                    .replace("$MAX$", numberFormat.format(this.getStoredEnergy()))
                    .replace(
                            "$PERCENT$",
                            Translator.getPercentFormat().format(this.getPercentage() / 100.0)
                    );

            tooltip.add(ChatFormatting.GRAY + currentString);

            String maxEnergy = numberFormat.format(this.getMaxEnergy());
            tooltip.add(
                    ChatFormatting.GRAY
                            + Translator.translateToLocalFormatted(
                                    Constants.ARBORETUM_LANG_PREFIX + ".gui.energy.capacity",
                                    maxEnergy
                            )
            );

            IProcess process = Machine.getInterface(
                    IProcess.class,
                    Window.get(this).getInventory()
            );

            if (process != null) {
                String energyPerTick = numberFormat.format(
                        (int) process.getEnergyPerTick()
                );

                tooltip.add(
                        ChatFormatting.GRAY
                                + Translator.translateToLocalFormatted(
                                        Constants.ARBORETUM_LANG_PREFIX + ".gui.energy.cost.per.tick",
                                        energyPerTick
                                )
                );
            }
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(CraftGUITexture.ENERGY_BAR_BACK, this.getArea());

        float percentage = this.getPercentage() / 100.0F;
        int colourFromPercentage = this.getColourFromPercentage(percentage);

        RenderUtil.setColour(colourFromPercentage);

        IArea area = this.getArea();

        switch (this.direction) {
            case TOP:
            case BOTTOM: {
                IPoint fullSize = area.size();
                int height = Math.round(fullSize.yPos() * percentage);

                area.setSize(new Point(fullSize.xPos(), height));
                area.setYPos(fullSize.yPos() - height);
                break;
            }

            case LEFT:
            case RIGHT: {
                int width = Math.round(area.size().xPos() * percentage);

                area.setSize(new Point(width, area.size().yPos()));
                break;
            }
        }

        if (this.isMouseOver() && Window.get(this).getGui().isHelpMode()) {
            int colour = -1442840576
                    + MinecraftTooltip.getOutline(Tooltip.Type.HELP);

            RenderUtil.drawGradientRect(
                    this.getArea().inset(1),
                    colour,
                    colour
            );
        } else if (isError) {
            int colour = -1442840576
                    + MinecraftTooltip.getOutline(MinecraftTooltip.Type.ERROR);

            RenderUtil.drawGradientRect(
                    this.getArea().inset(1),
                    colour,
                    colour
            );
        }

        CraftGUI.RENDER.texture(CraftGUITexture.ENERGY_BAR_GLOW, area);

        GuiGraphics graphics = RenderUtil.getGuiGraphics();
        if (graphics != null) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }

        CraftGUI.RENDER.texture(CraftGUITexture.ENERGY_BAR_GLASS, this.getArea());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderForeground(int guiWidth, int guiHeight) {
        if (this.isMouseOver() && Window.get(this).getGui().isHelpMode()) {
            IArea area = this.getArea();

            RenderUtil.setColour(
                    MinecraftTooltip.getOutline(Tooltip.Type.HELP)
            );

            CraftGUI.RENDER.texture(
                    CraftGUITexture.OUTLINE,
                    area.outset(1)
            );
        } else if (isError) {
            IArea area = this.getArea();

            RenderUtil.setColour(
                    MinecraftTooltip.getOutline(MinecraftTooltip.Type.ERROR)
            );

            CraftGUI.RENDER.texture(
                    CraftGUITexture.OUTLINE,
                    area.outset(1)
            );
        }
    }

    public int getColourFromPercentage(final float percentage) {
        if (percentage > 0.5F) {
            int red = (int) ((1.0F - 2.0F * (percentage - 0.5F)) * 255.0F);
            return (red << 16) + 65280;
        } else {
            int green = (int) (255.0F * (2.0F * percentage));
            return 16711680 + (green << 8);
        }
    }
}
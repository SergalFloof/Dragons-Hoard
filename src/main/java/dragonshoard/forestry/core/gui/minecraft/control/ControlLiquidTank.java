package dragonshoard.forestry.core.gui.minecraft.control;


import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.inventory.MachineSide;
import dragonshoard.forestry.core.machines.inventory.TankSlot;
import dragonshoard.forestry.core.machines.power.ITankMachine;
import dragonshoard.forestry.core.machines.power.TankInfo;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.ITooltip;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.events.EventMouse;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.GuiCraftGUI;
import dragonshoard.forestry.core.gui.minecraft.MinecraftTooltip;
import dragonshoard.forestry.core.gui.minecraft.Window;


import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class ControlLiquidTank extends Control implements ITooltip {

    public static final List<Integer> tankError = new ArrayList<>();

    private final int tankID;
    private final boolean horizontal;

    public ControlLiquidTank(
            IWidget parent,
            int x,
            int y,
            int tankID
    ) {
        this(parent, x, y, tankID, false);
    }

    public ControlLiquidTank(
            IWidget parent,
            int x,
            int y,
            int tankID,
            boolean horizontal
    ) {
        super(
                parent,
                x,
                y,
                horizontal ? 60 : 18,
                horizontal ? 18 : 60
        );

        this.tankID = tankID;
        this.horizontal = horizontal;

        this.addAttribute(Attribute.MOUSE_OVER);

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            if (event.getButton() == 0) {
                final net.minecraft.nbt.CompoundTag nbt =
                        new net.minecraft.nbt.CompoundTag();

                nbt.putByte("id", (byte) this.tankID);

                Window.get(this.getWidget())
                        .sendClientAction("tank-click", nbt);
            }
        });
    }

    private TankInfo getTank() {
        return Window.get(this)
                .getContainer()
                .getTankInfo(this.tankID);
    }

    public boolean isTankValid() {
        return !this.getTank().isEmpty();
    }

    public int getTankCapacity() {
        return (int) this.getTank().getCapacity();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(
                this.horizontal
                        ? CraftGUITexture.HORIZONTAL_LIQUID_TANK
                        : CraftGUITexture.LIQUID_TANK,
                Point.ZERO
        );

        GuiCraftGUI gui = Window.get(this).getGui();

        if (this.isMouseOver() && gui.isHelpMode()) {
            int color = -1442840576
                    + MinecraftTooltip.getOutline(Tooltip.Type.HELP);

            RenderUtil.drawGradientRect(
                    this.getArea().inset(1),
                    color,
                    color
            );
        } else if (tankError.contains(this.tankID)) {
            int color = -1442840576
                    + MinecraftTooltip.getOutline(MinecraftTooltip.Type.ERROR);

            RenderUtil.drawGradientRect(
                    this.getArea().inset(1),
                    color,
                    color
            );
        } else if (this.getTopParent().getMousedOverWidget() == this) {
            if (!gui.getDraggedItem().isEmpty()) {
                RenderUtil.drawGradientRect(
                        this.getArea().inset(1),
                        -1426089575,
                        -1426089575
                );
            } else {
                RenderUtil.drawGradientRect(
                        this.getArea().inset(1),
                        -2130706433,
                        -2130706433
                );
            }
        }

        if (this.isTankValid()) {
            this.renderFluid(guiWidth, guiHeight);
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void renderFluid(int guiWidth, int guiHeight) {
        TankInfo tank = this.getTank();

        float capacity = tank.getCapacity();
        if (capacity <= 0.0F) {
            return;
        }

        int height = this.horizontal ? 16 : 58;
        int filledHeight = Math.round(
                height * (tank.getAmount() / capacity)
        );

        filledHeight = Math.max(0, Math.min(height, filledHeight));

        if (filledHeight <= 0) {
            return;
        }

        int yOffset = height - filledHeight;

        IArea limited = this.getArea().inset(1);

        if (this.horizontal) {
            limited.setSize(
                    new Point(
                            limited.width() - 1,
                            limited.height()
                    )
            );
        }

        Point absolutePosition = new Point(
                this.getAbsolutePosition().xPos(),
                this.getAbsolutePosition().yPos()
        );

        Area scissorArea = new Area(
                limited.pos().add(absolutePosition).add(
                        new Point(0, yOffset)
                ),
                limited.size().sub(new Point(0, yOffset))
        );

        GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics == null) {
            return;
        }

        graphics.enableScissor(
                scissorArea.pos().xPos(),
                scissorArea.pos().yPos(),
                scissorArea.pos().xPos() + scissorArea.size().xPos(),
                scissorArea.pos().yPos() + scissorArea.size().yPos()
        );

        try {
            int width = this.horizontal ? 58 : 16;

            for (int y = 0; y < height; y += 16) {
                for (int x = 0; x < width; x += 16) {
                    RenderUtil.drawFluid(
                            new Point(1 + x, 1 + y),
                            tank.getLiquid()
                    );
                }
            }
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderForeground(int guiWidth, int guiHeight) {
        CraftGUI.RENDER.texture(
                this.horizontal
                        ? CraftGUITexture.HORIZONTAL_LIQUID_TANK_OVERLAY
                        : CraftGUITexture.LIQUID_TANK_OVERLAY,
                Point.ZERO
        );

        GuiCraftGUI gui = Window.get(this).getGui();

        if (this.isMouseOver() && gui.isHelpMode()) {
            IArea area = this.getArea();

            RenderUtil.setColour(
                    MinecraftTooltip.getOutline(Tooltip.Type.HELP)
            );

            CraftGUI.RENDER.texture(
                    CraftGUITexture.OUTLINE,
                    area.outset(1)
            );
        }

        if (tankError.contains(this.tankID)) {
            IArea area = this.getArea();

            RenderUtil.setColour(
                    MinecraftTooltip.getOutline(MinecraftTooltip.Type.ERROR)
            );

            CraftGUI.RENDER.texture(
                    CraftGUITexture.OUTLINE,
                    area.outset(1)
            );
        }

        GuiGraphics graphics = RenderUtil.getGuiGraphics();

        if (graphics != null) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getHelpTooltip(
            final Tooltip tooltip,
            TooltipFlag tooltipFlag
    ) {
        TankSlot slot = this.getTankSlot();

        if (slot != null) {
            tooltip.add(slot.getName());

            NumberFormat numberFormat = Translator.getNumberFormat();

            tooltip.add(
            		Translator.translateToLocalFormatted(
            				"dragonshoard.forestry." +
                            "gui.tank.capacity",
                            numberFormat.format(this.getTankCapacity())
                    )
            );

            if (tooltipFlag.isAdvanced()) {
                Collection<Direction> inputSides = slot.getInputSides();

                if (!inputSides.isEmpty()) {
                    tooltip.add(
                            ChatFormatting.GRAY
                                    + Translator.translateToLocalFormatted(
                                    		"dragonshoard.forestry." +
                                            "gui.side.insert",
                                            MachineSide.asString(inputSides)
                                    )
                    );
                }

                Collection<Direction> outputSides = slot.getOutputSides();

                if (!outputSides.isEmpty()) {
                    tooltip.add(
                            ChatFormatting.GRAY
                                    + Translator.translateToLocalFormatted(
                                    		"dragonshoard.forestry." +
                                            "gui.side.extract",
                                            MachineSide.asString(outputSides)
                                    )
                    );
                }

                if (slot.isReadOnly()) {
                    tooltip.add(
                            ChatFormatting.GRAY
                                    + Translator.translateToLocal(
                                    		"dragonshoard.forestry." +
                                            "gui.tank.output"
                                    )
                    );
                }
            }
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            TooltipFlag tooltipFlag
    ) {
        if (this.isTankValid()) {
            TankInfo tank = this.getTank();

            NumberFormat numberFormat = Translator.getNumberFormat();
            NumberFormat percentFormat = Translator.getPercentFormat();

            float percentage = tank.getCapacity() <= 0.0F
                    ? 0.0F
                    : tank.getAmount() / tank.getCapacity();

            tooltip.add(tank.getName());

            String percentFull = percentFormat.format(percentage);

            tooltip.add(
            		Translator.translateToLocalFormatted(
            				"dragonshoard.forestry." +
                            "gui.tank.percent.full",
                            percentFull
                    )
            );

            String tankAmount = numberFormat.format(
                    (int) tank.getAmount()
            );

            tooltip.add(
            		Translator.translateToLocalFormatted(
                            "dragonshoard.forestry." +
                            "gui.tank.amount",
                            tankAmount
                    )
            );

            return;
        }

        tooltip.add("Empty");
    }

    @Nullable
    private TankSlot getTankSlot() {
        ITankMachine tankMachine = Machine.getInterface(
                ITankMachine.class,
                Window.get(this).getInventory()
        );

        return tankMachine != null
                ? tankMachine.getTankSlot(this.tankID)
                : null;
    }

    @Nullable
    @Override
    public Object getIngredient() {
        return this.getTank().getLiquid();
    }

    @Override
    public boolean showBasicHelpTooltipsByDefault() {
        return this.getIngredient() == null;
    }
}
package dragonshoard.arboretum.core.gui.minecraft.control;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.events.EventWidget;
import dragonshoard.arboretum.core.gui.geometry.Area;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;

import java.util.ArrayList;
import java.util.List;

public abstract class ControlSlotBase extends Control implements ITooltip {

    private final ControlItemDisplay itemDisplay;

    public ControlSlotBase(final IWidget parent, final int x, final int y) {
        this(parent, x, y, 18);
    }

    public ControlSlotBase(
            final IWidget parent,
            final int x,
            final int y,
            final int size
    ) {
        super(parent, x, y, size, size);

        this.addAttribute(Attribute.MOUSE_OVER);

        this.itemDisplay = new ControlItemDisplay(
                this,
                1,
                1,
                size - 2
        );

        this.addSelfEventHandler(EventWidget.ChangeSize.class, event -> {
            this.itemDisplay.setSize(
                    this.getSize().sub(new Point(2, 2))
            );
        });
    }

    protected void setRotating() {
        this.itemDisplay.setRotating();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(final int guiWidth, final int guiHeight) {
        CraftGUI.RENDER.texture(
                CraftGUITexture.SLOT,
                this.getArea()
        );

        if (this.getTopParent().getMousedOverWidget() == this) {
            Area area = new Area(
                    new Point(1, 1),
                    this.getArea().size().sub(new Point(2, 2))
            );

            RenderUtil.drawGradientRect(
                    area,
                    -2130706433,
                    -2130706433
            );
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onUpdateClient() {
        super.onUpdateClient();
        this.itemDisplay.setItemStack(this.getItemStack());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        final ItemStack stack = this.getItemStack();

        if (stack.isEmpty()) {
            return;
        }

        List<net.minecraft.network.chat.Component> itemTooltip =
                stack.getTooltipLines(
                        Minecraft.getInstance().player,
                        tooltipFlag
                );

        List<String> tooltipLines = new ArrayList<>(itemTooltip.size());

        for (int i = 0; i < itemTooltip.size(); i++) {
            String line = itemTooltip.get(i).getString();

            if (i == 0) {
            	ChatFormatting rarityColor = switch (stack.getRarity()) {
                case COMMON -> ChatFormatting.WHITE;
                case UNCOMMON -> ChatFormatting.GREEN;
                case RARE -> ChatFormatting.AQUA;
                case EPIC -> ChatFormatting.LIGHT_PURPLE;
            };

            line = rarityColor + line;
            } else {
                line = ChatFormatting.GRAY + line;
            }

            tooltipLines.add(line);
        }

        tooltip.add(tooltipLines);
        tooltip.setItemStack(stack);
    }

    public abstract ItemStack getItemStack();

    @Nullable
    @Override
    public Object getIngredient() {
        return this.getItemStack();
    }

    @Override
    public boolean showBasicHelpTooltipsByDefault() {
        return this.getItemStack().isEmpty();
    }
}
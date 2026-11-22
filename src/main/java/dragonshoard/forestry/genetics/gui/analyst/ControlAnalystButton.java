package dragonshoard.forestry.genetics.gui.analyst;

import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.Tooltip;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.events.EventMouse;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import dragonshoard.forestry.core.gui.resource.textures.CraftGUITexture;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

public class ControlAnalystButton extends Control {

    private final ITitledWidget value;
    private final WindowAnalyst window;

    public ControlAnalystButton(
            IWidget parent,
            int x,
            int y,
            int width,
            int height,
            WindowAnalyst window,
            ITitledWidget page
    ) {
        super(parent, x, y, width, height);

        this.window = window;
        this.value = page;

        addAttribute(Attribute.MOUSE_OVER);

        addSelfEventHandler(EventMouse.Down.class, event -> {
            List<ITitledWidget> pages = window.getAnalystPages();

            int currentIndex = pages.indexOf(window.getRightPage().getContent());
            int clickedIndex = pages.indexOf(value);

            if (window.isDatabase()) {
                if (clickedIndex != 0 && clickedIndex != currentIndex) {
                    window.setPage(window.getRightPage(), value);
                }
            } else {
                if (clickedIndex < 0) {
                    clickedIndex = 0;
                }

                if (clickedIndex < currentIndex) {
                    ++clickedIndex;
                }

                window.setPage(window.getRightPage(), null);
                window.setPage(window.getLeftPage(), null);

                window.setPage(window.getRightPage(), pages.get(clickedIndex));
                window.setPage(window.getLeftPage(), pages.get(clickedIndex - 1));
            }
        });
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(value.getTitle());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        boolean active = value == window.getLeftPage().getContent()
                || value == window.getRightPage().getContent();

        RenderUtil.setColour(
                (active ? -16777216 : 1140850688) + value.getColor()
        );

        RenderSystem.enableBlend();
        CraftGUI.RENDER.texture(
                CraftGUITexture.TAB_SOLID,
                getArea().inset(1)
        );
        RenderSystem.disableBlend();

        RenderUtil.setColour(value.getColor());

        CraftGUI.RENDER.texture(
                CraftGUITexture.TAB_OUTLINE,
                getArea().inset(1)
        );

        super.onRenderBackground(guiWidth, guiHeight);
    }
}
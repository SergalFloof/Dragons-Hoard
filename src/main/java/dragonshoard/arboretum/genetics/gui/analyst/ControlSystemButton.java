
package dragonshoard.arboretum.genetics.gui.analyst;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlSystemButton extends Control {

    private final IBreedingSystem system;
    private final WindowAnalyst window;

    public ControlSystemButton(int xPos, int yPos, WindowAnalyst window, IBreedingSystem system) {
        super(window, xPos, yPos, 20, 20);
        this.system = system;
        this.window = window;

        addAttribute(Attribute.MOUSE_OVER);
        addSelfEventHandler(EventMouse.Down.class, event -> {
            window.setSystem(system);
        });
    }

    @Override
    public void getTooltip(Tooltip tooltip, TooltipFlag tooltipFlag) {
        tooltip.add(system.getName());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(int guiWidth, int guiHeight) {
        RenderUtil.setColour(system.getColour());

        int outset = (window.getSystem() == system) ? 1 : 0;
        CraftGUI.RENDER.texture(CraftGUITexture.TAB_OUTLINE, getArea().outset(outset));

        if (window.getSystem() == system) {
            RenderUtil.setColour(1140850688 + system.getColour());
            CraftGUI.RENDER.texture(CraftGUITexture.TAB_SOLID, getArea().outset(outset));
        }

        RenderUtil.drawItem(new Point(2, 2), system.getItemStackRepresentitive());
    }
}

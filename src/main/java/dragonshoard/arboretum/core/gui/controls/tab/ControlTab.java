package dragonshoard.arboretum.core.gui.controls.tab;


import dragonshoard.arboretum.api.core.gui.Alignment;
import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.ITooltip;
import dragonshoard.arboretum.core.gui.Tooltip;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.core.IControlValue;
import dragonshoard.arboretum.core.gui.events.EventMouse;
import dragonshoard.arboretum.core.gui.events.EventValueChanged;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlTabIcon;
import dragonshoard.arboretum.core.gui.renderer.RenderUtil;
import dragonshoard.arboretum.core.gui.resource.textures.CraftGUITexture;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ControlTab<T> extends Control implements ITooltip, IControlValue<T> {

    protected T value;
    private ControlTabBar<T> tabBar;

    public ControlTab(
            final int x,
            final int y,
            final int w,
            final int h,
            final T value
    ) {
        super(null, x, y, w, h);

        this.value = value;
        this.addAttribute(Attribute.MOUSE_OVER);

        this.addSelfEventHandler(EventMouse.Down.class, event -> {
            this.callEvent(new EventValueChanged<Object>(
                    this.getWidget(),
                    this.getValue()
            ));
        });
    }

    public void setTabBar(final ControlTabBar<T> tabBar) {
        super.setParent(tabBar);
        this.tabBar = tabBar;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void getTooltip(
            final Tooltip tooltip,
            final TooltipFlag tooltipFlag
    ) {
        final String name = this.getName();

        if (name != null && !name.isEmpty()) {
            tooltip.add(name);
        }

        if (this.value instanceof ITooltip valueTooltip) {
            valueTooltip.getTooltip(tooltip, tooltipFlag);
        }
    }

    @Override
    public T getValue() {
        return this.value;
    }

    @Override
    public void setValue(final T value) {
        this.value = value;
    }

    public boolean isCurrentSelection() {
        return this.getValue().equals(this.tabBar.getValue());
    }

    public Alignment getTabPosition() {
        return this.tabBar.getDirection();
    }

    public String getName() {
        return this.value.toString();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void onRenderBackground(
            final int guiWidth,
            final int guiHeight
    ) {
        Object texture = CraftGUITexture.TAB_DISABLED;

        if (this.isMouseOver()) {
            texture = CraftGUITexture.TAB_HIGHLIGHTED;
        } else if (this.isCurrentSelection()) {
            texture = CraftGUITexture.TAB;
        }

        final ITexture lTexture = CraftGUI.RENDER.getTexture(texture);
        final Alignment alignment = this.getTabPosition();

        ITexture iTexture = lTexture.crop(alignment, 8);
        final IArea area = this.getArea();

        if (texture == CraftGUITexture.TAB_DISABLED) {
            if (alignment == Alignment.TOP || alignment == Alignment.LEFT) {
                area.setPosition(
                        area.getPosition().sub(
                                new Point(
                                        4 * alignment.x(),
                                        4 * alignment.y()
                                )
                        )
                );

                area.setSize(
                        area.getSize().add(
                                new Point(
                                        4 * alignment.x(),
                                        4 * alignment.y()
                                )
                        )
                );
            } else {
                area.setSize(
                        area.getSize().sub(
                                new Point(
                                        4 * alignment.x(),
                                        4 * alignment.y()
                                )
                        )
                );
            }
        }

        CraftGUI.RENDER.texture(iTexture, area);

        if (this instanceof ControlTabIcon icon) {
            final ControlItemDisplay item =
                    (ControlItemDisplay) this.getFirstChild();

            if (texture == CraftGUITexture.TAB_DISABLED) {
                item.setColor(-1431655766);
            } else {
                item.setColor(-1);
            }

            if (icon.hasOutline()) {
                iTexture = CraftGUI.RENDER.getTexture(
                        CraftGUITexture.TAB_OUTLINE
                );

                iTexture = iTexture.crop(alignment, 8);

                RenderUtil.setColour(icon.getOutlineColour());
                CraftGUI.RENDER.texture(iTexture, area.inset(2));
            }
        }
    }
}
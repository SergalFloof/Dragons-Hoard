
package dragonshoard.arboretum.core.gui.database;

import dragonshoard.arboretum.core.gui.Attribute;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlList;
import dragonshoard.arboretum.core.gui.controls.listbox.ControlTextOption;
import dragonshoard.arboretum.core.gui.geometry.CraftGUIUtil;
import dragonshoard.arboretum.core.gui.geometry.Point;
import dragonshoard.arboretum.core.gui.minecraft.control.ControlItemDisplay;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlItemStackOption extends ControlTextOption<ItemStack> {

    private final ControlItemDisplay itemDisplay;

    public ControlItemStackOption(
            final ControlList<ItemStack> controlList,
            final ItemStack option,
            final int y
    ) {
        super(
                controlList,
                option,
                option.getHoverName().getString(),
                y
        );

        this.setSize(new Point(this.getSize().xPos(), 20));

        this.itemDisplay = new ControlItemDisplay(this, 2, 2);
        this.itemDisplay.setItemStack(option);

        this.addAttribute(Attribute.MOUSE_OVER);

        CraftGUIUtil.moveWidget(
                this.textWidget,
                new Point(22, 0)
        );

        this.textWidget.setSize(
                this.textWidget.getSize().sub(new Point(24, 0))
        );

        final int textHeight = CraftGUI.RENDER.textHeight(
                this.textWidget.getValue(),
                this.textWidget.getSize().xPos()
        );

        final int height = Math.max(20, textHeight + 6);

        this.setSize(new Point(this.getSize().xPos(), height));

        this.textWidget.setSize(
                new Point(this.textWidget.getSize().xPos(), height)
        );

        this.itemDisplay.setPosition(
                new Point(
                        this.itemDisplay.getPosition().xPos(),
                        (height - 18) / 2
                )
        );
    }
}

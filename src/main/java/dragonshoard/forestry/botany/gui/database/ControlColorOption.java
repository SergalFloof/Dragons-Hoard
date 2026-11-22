package dragonshoard.forestry.botany.gui.database;

import dragonshoard.forestry.core.gui.Attribute;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.listbox.ControlList;
import dragonshoard.forestry.core.gui.controls.listbox.ControlTextOption;
import dragonshoard.forestry.core.gui.geometry.CraftGUIUtil;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ControlColorOption extends ControlTextOption<IAlleleFlowerColor> {

    private final ControlColorDisplay controlBee;
    private final Point boxPosition;

    public ControlColorOption(
            ControlList<IAlleleFlowerColor> controlList,
            IAlleleFlowerColor option,
            int y
    ) {
        super(controlList, option, option.getColorName(), y);

        setSize(new Point(getSize().xPos(), 20));

        controlBee = new ControlColorDisplay(this, 2, 2, option);

        addAttribute(Attribute.MOUSE_OVER);

        CraftGUIUtil.moveWidget(textWidget, new Point(22, 0));
        textWidget.setSize(textWidget.getSize().sub(new Point(24, 0)));

        int textHeight = CraftGUI.RENDER.textHeight(
                textWidget.getValue(),
                textWidget.getSize().xPos()
        );

        int height = Math.max(20, textHeight + 6);

        setSize(new Point(getSize().xPos(), height));
        textWidget.setSize(new Point(textWidget.getSize().xPos(), height));

        boxPosition = new Point(2, (height - 18) / 2);
    }
}
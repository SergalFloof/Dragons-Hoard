
package dragonshoard.core.gui;


import java.util.List;

import dragonshoard.core.gui.elem.ToolTip;

@FunctionalInterface
public interface ITooltipElement {
    void addToolTips(List<ToolTip> tooltips);
}

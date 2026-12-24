
package dragonshoard.core.gui;

import dragonshoard.core.gui.help.ElementHelpInfo;
import java.util.List;

@FunctionalInterface
public interface IHelpElement {
    void addHelpElements(List<ElementHelpInfo.HelpPosition> elements);
}

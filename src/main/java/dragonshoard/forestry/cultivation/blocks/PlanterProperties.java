
package dragonshoard.forestry.cultivation.blocks;

import dragonshoard.forestry.core.blocks.MachineProperties;
import dragonshoard.forestry.cultivation.tiles.TilePlanter;

public class PlanterProperties<T extends TilePlanter> extends MachineProperties<T> {

    PlanterProperties(Class<T> teClass, String name) {
        super(teClass, name);
    }

    
}

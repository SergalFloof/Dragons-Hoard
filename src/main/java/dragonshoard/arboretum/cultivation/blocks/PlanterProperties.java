
package dragonshoard.arboretum.cultivation.blocks;

import dragonshoard.arboretum.core.blocks.MachineProperties;
import dragonshoard.arboretum.cultivation.tiles.TilePlanter;

public class PlanterProperties<T extends TilePlanter> extends MachineProperties<T> {

    PlanterProperties(Class<T> teClass, String name) {
        super(teClass, name);
    }

    
}

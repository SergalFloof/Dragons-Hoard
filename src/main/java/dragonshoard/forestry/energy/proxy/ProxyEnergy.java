package forestry.energy.proxy;

import forestry.core.blocks.MachinePropertiesTesr;
import forestry.core.tiles.TileEngine;

public class ProxyEnergy {
    public <T extends TileEngine> void setRenderDefaultEngine(
            MachinePropertiesTesr<T> machineProperties,
            String gfxBase) {
    }
}

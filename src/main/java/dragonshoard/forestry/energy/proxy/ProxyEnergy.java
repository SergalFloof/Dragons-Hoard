package dragonshoard.forestry.energy.proxy;

import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.tiles.TileEngine;

public class ProxyEnergy {
    public <T extends TileEngine> void setRenderDefaultEngine(
            MachinePropertiesTesr<T> machineProperties,
            String gfxBase) {
    }
}

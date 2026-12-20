package dragonshoard.arboretum.energy.proxy;

import dragonshoard.arboretum.core.blocks.MachinePropertiesTesr;
import dragonshoard.arboretum.core.tiles.TileEngine;

public class ProxyEnergy {
    public <T extends TileEngine> void setRenderDefaultEngine(
            MachinePropertiesTesr<T> machineProperties,
            String gfxBase) {
    }
}

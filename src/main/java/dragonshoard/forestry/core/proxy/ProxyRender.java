
package dragonshoard.forestry.core.proxy;

import net.minecraft.world.level.block.Block;

import dragonshoard.forestry.core.blocks.MachinePropertiesTesr;
import dragonshoard.forestry.core.fluids.Fluids;
import dragonshoard.forestry.core.tiles.TileAnalyzer;
import dragonshoard.forestry.core.tiles.TileBase;
import dragonshoard.forestry.core.tiles.TileEscritoire;
import dragonshoard.forestry.core.tiles.TileMill;
import dragonshoard.forestry.core.tiles.TileNaturalistChest;

/**
 * Common-side rendering proxy.
 *
 * Client-specific rendering functionality is implemented by
 * {@link ProxyRenderClient}.
 */
public class ProxyRender {

    public boolean fancyGraphicsEnabled() {
        return false;
    }

    public void initRendering() {
    }

    public void setRenderDefaultMachine(
            MachinePropertiesTesr<? extends TileBase> machineProperties,
            String gfxBase) {
    }

    public void setRenderMill(
            MachinePropertiesTesr<? extends TileMill> machineProperties,
            String gfxBase) {
    }

    public void setRenderMill(
            MachinePropertiesTesr<? extends TileMill> machineProperties,
            String gfxBase,
            byte charges) {
    }

    public void setRenderEscritoire(
            MachinePropertiesTesr<? extends TileEscritoire> machineProperties) {
    }

    public void setRendererAnalyzer(
            MachinePropertiesTesr<? extends TileAnalyzer> machineProperties) {
    }

    public void setRenderChest(
            MachinePropertiesTesr<? extends TileNaturalistChest> machineProperties,
            String textureName) {
    }

    public void registerModels() {
    }

    public void registerItemAndBlockColors() {
    }

    public void registerFluidStateMapper(Block block, Fluids fluid) {
    }
}

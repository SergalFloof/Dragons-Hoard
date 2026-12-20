
package dragonshoard.arboretum.core.blocks;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.tiles.TileForestry;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;


import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class MachinePropertiesTesr<T extends TileForestry>
        extends MachineProperties<T>
        implements IMachinePropertiesTesr<T> {

    @Nullable
    @OnlyIn(Dist.CLIENT)
    private BlockEntityRendererProvider<T> rendererProvider;

    private final String particleTextureLocation;
    private final boolean isFullCube;

    public MachinePropertiesTesr(
            Class<T> teClass,
            String name,
            String particleTextureLocation) {
        this(teClass, name, particleTextureLocation, true);
    }

    public MachinePropertiesTesr(
            Class<T> teClass,
            String name,
            AABB boundingBox,
            String particleTextureLocation) {
        this(teClass, name, boundingBox, particleTextureLocation, true);
    }

    public MachinePropertiesTesr(
            Class<T> teClass,
            String name,
            String particleTextureLocation,
            boolean isFullCube) {
        super(teClass, name);
        this.particleTextureLocation = particleTextureLocation;
        this.isFullCube = isFullCube;
    }

    public MachinePropertiesTesr(
            Class<T> teClass,
            String name,
            AABB boundingBox,
            String particleTextureLocation,
            boolean isFullCube) {
        super(teClass, name, boundingBox);
        this.particleTextureLocation = particleTextureLocation;
        this.isFullCube = isFullCube;
    }

    @OnlyIn(Dist.CLIENT)
    public void setRenderer(BlockEntityRendererProvider<T> rendererProvider) {
        this.rendererProvider = rendererProvider;
    }

    @Nullable
    @OnlyIn(Dist.CLIENT)
    public BlockEntityRendererProvider<T> getRendererProvider() {
        return rendererProvider;
    }

    @Override
    public void registerTileEntity() {
        super.registerTileEntity();
    }

    @Override
    public String getParticleTextureLocation() {
        return particleTextureLocation;
    }

    @Override
    public boolean isFullCube(net.minecraft.world.level.block.state.BlockState state) {
        return isFullCube;
    }
}

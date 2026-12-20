
package dragonshoard.arboretum.core.render;

import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.blocks.IBlockType;
import dragonshoard.arboretum.core.blocks.IMachineProperties;
import dragonshoard.arboretum.core.blocks.IMachinePropertiesTesr;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class MachineParticleCallback<
        P extends Enum<P> & IBlockType & StringRepresentable
> extends ParticleHelper.DefaultCallback<BlockBase> {

    private final P blockType;

    public MachineParticleCallback(BlockBase block, P blockType) {
        super(block);
        this.blockType = blockType;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void setTexture(
            ParticleHelper.ForestryTerrainParticle particle,
            ClientLevel level,
            BlockPos pos,
            BlockState state
    ) {
        IMachineProperties<?> machineProperties = blockType.getMachineProperties();

        if (machineProperties instanceof IMachinePropertiesTesr<?> tesrProperties) {
            String textureLocation = tesrProperties.getParticleTextureLocation();
            ResourceLocation resourceLocation = ResourceLocation.tryParse(textureLocation);

            if (resourceLocation != null) {
                TextureAtlasSprite particleTexture = Minecraft.getInstance()
                        .getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)
                        .apply(resourceLocation);

                particle.setParticleSprite(particleTexture);
            }
        } else {
            super.setTexture(particle, level, pos, state);
        }
    }
}

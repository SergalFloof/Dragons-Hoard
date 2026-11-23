
package dragonshoard.binnie.extratrees.models;

import com.google.common.base.Preconditions;

import dragonshoard.binnie.extratrees.blocks.BlockETDefaultLeaves;
import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.core.models.ModelBlockCached;
import dragonshoard.forestry.core.models.baker.ModelBaker;
import dragonshoard.forestry.core.proxy.Proxies;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;

@OnlyIn(Dist.CLIENT)
public class ModelDefaultETLeaves
        extends ModelBlockCached<BlockETDefaultLeaves, ETTreeDefinition> {

    public ModelDefaultETLeaves() {
        super(BlockETDefaultLeaves.class);
    }

    @Override
    protected ETTreeDefinition getInventoryKey(final ItemStack stack) {
        final Block block = Block.byItem(stack.getItem());

        Preconditions.checkArgument(
                block instanceof BlockETDefaultLeaves,
                "ItemStack must be for default leaves."
        );

        final BlockETDefaultLeaves leavesBlock =
                (BlockETDefaultLeaves) block;

        return leavesBlock.getTreeType(stack.getDamageValue());
    }

    @Override
    protected ETTreeDefinition getWorldKey(
            final BlockState state,
            final ModelData extraData
    ) {
        final Block block = state.getBlock();

        Preconditions.checkArgument(
                block instanceof BlockETDefaultLeaves,
                "State must be for default leaves."
        );

        final BlockETDefaultLeaves leavesBlock =
                (BlockETDefaultLeaves) block;

        final ETTreeDefinition treeDefinition =
                leavesBlock.getTreeDefinition(state);

        return Preconditions.checkNotNull(treeDefinition);
    }

    private static TextureAtlasSprite getSprite(
            final ResourceLocation location
    ) {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(location);
    }

    @Override
    protected void bakeBlock(
            final BlockETDefaultLeaves block,
            final ModelData extraData,
            final ETTreeDefinition treeDefinition,
            final ModelBaker baker,
            final boolean inventory
    ) {
        final ITreeGenome genome = treeDefinition.getGenome();
        final IAlleleTreeSpecies species = genome.getPrimary();
        final ILeafSpriteProvider leafSpriteProvider =
                species.getLeafSpriteProvider();

        final ResourceLocation leafSpriteLocation =
                leafSpriteProvider.getSprite(
                        false,
                        Proxies.common.fancyGraphicsEnabled()
                );

        final TextureAtlasSprite leafSprite =
                getSprite(leafSpriteLocation);

        // Render the plain leaf block.
        baker.addBlockModel(
                null,
                leafSprite,
                BlockAbstractLeaves.FOLIAGE_COLOR_INDEX
        );

        // Set the particle sprite.
        baker.setParticleSprite(leafSprite);
    }
}


package dragonshoard.forestry.arboriculture.models;

import com.google.common.base.Preconditions;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeaves;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.core.models.ModelBlockCached;
import dragonshoard.forestry.core.models.baker.ModelBaker;
import dragonshoard.forestry.core.proxy.Proxies;

@OnlyIn(Dist.CLIENT)
public class ModelDefaultLeaves extends ModelBlockCached<BlockDefaultLeaves, ModelDefaultLeaves.Key> {

    public ModelDefaultLeaves() {
        super(BlockDefaultLeaves.class);
    }

    public static class Key {
        public final TreeDefinition definition;
        public final boolean fancy;

        private final int hashCode;

        public Key(TreeDefinition definition, boolean fancy) {
            this.definition = definition;
            this.fancy = fancy;
            this.hashCode = Objects.hash(definition, fancy);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }

            if (!(other instanceof Key otherKey)) {
                return false;
            }

            return otherKey.definition == definition
                    && otherKey.fancy == fancy;
        }

        @Override
        public int hashCode() {
            return hashCode;
        }
    }

    @Override
    protected Key getInventoryKey(ItemStack stack) {
        Block block = Block.byItem(stack.getItem());

        Preconditions.checkArgument(
                block instanceof BlockDefaultLeaves,
                "ItemStack must be for default leaves."
        );

        BlockDefaultLeaves leavesBlock = (BlockDefaultLeaves) block;

        return new Key(
                leavesBlock.getTreeType(stack.getDamageValue()),
                Proxies.common.fancyGraphicsEnabled()
        );
    }

    @Override
    protected Key getWorldKey(BlockState state, ModelData extraData) {
        Block block = state.getBlock();

        Preconditions.checkArgument(
                block instanceof BlockDefaultLeaves,
                "State must be for default leaves."
        );

        BlockDefaultLeaves leavesBlock = (BlockDefaultLeaves) block;

        TreeDefinition treeDefinition = leavesBlock.getTreeDefinition(state);

        Preconditions.checkNotNull(treeDefinition);

        return new Key(
                treeDefinition,
                Proxies.common.fancyGraphicsEnabled()
        );
    }

    private static TextureAtlasSprite getSprite(ResourceLocation location) {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(location);
    }

    @Override
    protected void bakeBlock(
            BlockDefaultLeaves block,
            ModelData extraData,
            Key key,
            ModelBaker baker,
            boolean inventory
    ) {
        TreeDefinition treeDefinition = key.definition;

        ITreeGenome genome = treeDefinition.getGenome();
        IAlleleTreeSpecies species = genome.getPrimary();
        ILeafSpriteProvider leafSpriteProvider = species.getLeafSpriteProvider();

        ResourceLocation leafSpriteLocation =
                leafSpriteProvider.getSprite(false, key.fancy);

        TextureAtlasSprite leafSprite = getSprite(leafSpriteLocation);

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

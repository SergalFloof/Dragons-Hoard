
package dragonshoard.arboretum.arboriculture.models;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.core.IModelBaker;
import dragonshoard.arboretum.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.arboretum.arboriculture.blocks.BlockDecorativeLeaves;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.core.models.ModelBlockCached;
import dragonshoard.arboretum.core.proxy.Proxies;

import java.util.Objects;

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
public class ModelDecorativeLeaves extends ModelBlockCached<BlockDecorativeLeaves, ModelDecorativeLeaves.Key> {

    public ModelDecorativeLeaves() {
        super(BlockDecorativeLeaves.class);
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
                block instanceof BlockDecorativeLeaves,
                "ItemStack must be for decorative leaves."
        );

        BlockDecorativeLeaves leavesBlock = (BlockDecorativeLeaves) block;

        return new Key(
                leavesBlock.getTreeType(stack.getDamageValue()),
                Proxies.common.fancyGraphicsEnabled()
        );
    }

    @Override
    protected Key getWorldKey(BlockState state, ModelData extraData) {
        Block block = state.getBlock();

        Preconditions.checkArgument(
                block instanceof BlockDecorativeLeaves,
                "State must be for decorative leaves."
        );

        BlockDecorativeLeaves leavesBlock = (BlockDecorativeLeaves) block;

        return new Key(
                state.getValue(leavesBlock.getVariant()),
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
            BlockDecorativeLeaves block,
            ModelData extraData,
            Key key,
            IModelBaker baker,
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

        // Render the fruit overlay when this tree has decorative fruit.
        ResourceLocation fruitSpriteLocation =
                genome.getFruitProvider().getDecorativeSprite();

        if (fruitSpriteLocation != null) {
            TextureAtlasSprite fruitSprite = getSprite(fruitSpriteLocation);

            baker.addBlockModel(
                    null,
                    fruitSprite,
                    BlockAbstractLeaves.FRUIT_COLOR_INDEX
            );
        }

        // Set the particle sprite.
        baker.setParticleSprite(leafSprite);
    }
}

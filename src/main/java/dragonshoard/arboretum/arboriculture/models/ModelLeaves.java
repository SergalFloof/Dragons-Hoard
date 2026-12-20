
package dragonshoard.arboretum.arboriculture.models;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.arboriculture.ITree;
import dragonshoard.arboretum.api.core.IModelBaker;
import dragonshoard.arboretum.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.arboretum.arboriculture.blocks.BlockForestryLeaves;
import dragonshoard.arboretum.arboriculture.genetics.Tree;
import dragonshoard.arboretum.arboriculture.genetics.TreeDefinition;
import dragonshoard.arboretum.arboriculture.genetics.TreeRoot;
import dragonshoard.arboretum.arboriculture.tiles.TileLeaves;
import dragonshoard.arboretum.core.models.ModelBlockCached;
import dragonshoard.arboretum.core.models.baker.ModelBaker;
import dragonshoard.arboretum.core.proxy.Proxies;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.InventoryMenu;

import net.minecraftforge.client.model.data.ModelData;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModelLeaves extends ModelBlockCached<BlockForestryLeaves, ModelLeaves.Key> {

    public static class Key {
        public final TextureAtlasSprite leafSprite;

        @Nullable
        public final TextureAtlasSprite fruitSprite;

        public final boolean fancy;

        private final int hashCode;

        public Key(
                TextureAtlasSprite leafSprite,
                @Nullable TextureAtlasSprite fruitSprite,
                boolean fancy
        ) {
            this.leafSprite = leafSprite;
            this.fruitSprite = fruitSprite;
            this.fancy = fancy;
            this.hashCode = Objects.hash(leafSprite, fruitSprite, fancy);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }

            if (!(other instanceof Key otherKey)) {
                return false;
            }

            return otherKey.leafSprite == leafSprite
                    && otherKey.fruitSprite == fruitSprite
                    && otherKey.fancy == fancy;
        }

        @Override
        public int hashCode() {
            return hashCode;
        }
    }

    private static TextureAtlasSprite getSprite(ResourceLocation location) {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(location);
    }

    @Override
    protected Key getInventoryKey(ItemStack itemStack) {
        ITree tree = null;

        if (itemStack.hasTag()
                && itemStack.getTag().contains("ContainedTree")) {
            tree = new Tree(
                    itemStack.getTag().getCompound("ContainedTree")
            );
        }

        if (tree == null) {
            tree = TreeRoot.treeTemplates.get(0);
        }

        boolean fancy = Proxies.common.fancyGraphicsEnabled();
        IAlleleTreeSpecies species = tree.getGenome().getPrimary();

        ResourceLocation leafLocation = species
                .getLeafSpriteProvider()
                .getSprite(false, fancy);
        ResourceLocation fruitLocation = tree.getGenome()
                .getFruitProvider()
                .getDecorativeSprite();

        return new Key(
                getSprite(leafLocation),
                fruitLocation == null ? null : getSprite(fruitLocation),
                fancy
        );
    }

    @Override
    protected Key getWorldKey(BlockState state, ModelData extraData) {
        boolean fancy = Proxies.common.fancyGraphicsEnabled();
        IAlleleTreeSpecies species = extraData.get(TileLeaves.MODEL_SPECIES);

        if (species == null) {
            species = TreeDefinition.Oak
                    .getIndividual()
                    .getGenome()
                    .getPrimary();
        }

        boolean pollinated = Boolean.TRUE.equals(
                extraData.get(TileLeaves.MODEL_POLLINATED)
        );

        ResourceLocation leafLocation = species
                .getLeafSpriteProvider()
                .getSprite(pollinated, fancy);
        ResourceLocation fruitLocation = extraData.get(
                TileLeaves.MODEL_FRUIT_SPRITE
        );

        return new Key(
                getSprite(leafLocation),
                fruitLocation == null ? null : getSprite(fruitLocation),
                fancy
        );
    }

    @Override
    protected void bakeBlock(
            BlockForestryLeaves block,
            ModelData extraData,
            Key key,
            IModelBaker baker,
            boolean inventory
    ) {
        // Render the plain leaf block.
        baker.addBlockModel(
                null,
                key.leafSprite,
                BlockAbstractLeaves.FOLIAGE_COLOR_INDEX
        );

        // Render the fruit overlay when the tree has fruit.
        if (key.fruitSprite != null) {
            baker.addBlockModel(
                    null,
                    key.fruitSprite,
                    BlockAbstractLeaves.FRUIT_COLOR_INDEX
            );
        }

        // Set the particle sprite.
        baker.setParticleSprite(key.leafSprite);
    }

    public ModelLeaves() {
        super(BlockForestryLeaves.class);
    }
}

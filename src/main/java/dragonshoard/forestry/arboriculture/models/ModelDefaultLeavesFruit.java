
package dragonshoard.forestry.arboriculture.models;

import com.google.common.base.Preconditions;

import java.util.Objects;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.ChunkRenderTypeSet;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.arboriculture.blocks.BlockDefaultLeavesFruit;
import dragonshoard.forestry.arboriculture.blocks.PropertyTreeTypeFruit;
import dragonshoard.forestry.arboriculture.genetics.TreeDefinition;
import dragonshoard.forestry.core.models.ModelBlockCached;
import dragonshoard.forestry.core.models.baker.ModelBaker;
import dragonshoard.forestry.core.proxy.Proxies;

@OnlyIn(Dist.CLIENT)
public class ModelDefaultLeavesFruit extends ModelBlockCached<BlockDefaultLeavesFruit, ModelDefaultLeavesFruit.Key> {

    public ModelDefaultLeavesFruit() {
        super(BlockDefaultLeavesFruit.class);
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
                block instanceof BlockDefaultLeavesFruit,
                "ItemStack must be for default fruit leaves."
        );

        BlockDefaultLeavesFruit leavesBlock = (BlockDefaultLeavesFruit) block;

        return new Key(
                leavesBlock.getTreeType(stack.getDamageValue()).definition,
                Proxies.common.fancyGraphicsEnabled()
        );
    }

    @Override
    protected Key getWorldKey(BlockState state, ModelData extraData) {
        Block block = state.getBlock();

        Preconditions.checkArgument(
                block instanceof BlockDefaultLeavesFruit,
                "State must be for default fruit leaves."
        );

        BlockDefaultLeavesFruit leavesBlock = (BlockDefaultLeavesFruit) block;

        PropertyTreeTypeFruit.LeafVariant leafVariant =
                leavesBlock.getLeafVariant(state);

        Preconditions.checkNotNull(leafVariant);

        return new Key(
                leafVariant.definition,
                Proxies.common.fancyGraphicsEnabled()
        );
    }

    private static TextureAtlasSprite getSprite(ResourceLocation location) {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(location);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(
            BlockState state,
            RandomSource random,
            ModelData data
    ) {
        return ChunkRenderTypeSet.of(RenderType.cutoutMipped());
    }

    @Override
    protected void bakeBlock(
            BlockDefaultLeavesFruit block,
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

        // Render the fruit overlay.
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

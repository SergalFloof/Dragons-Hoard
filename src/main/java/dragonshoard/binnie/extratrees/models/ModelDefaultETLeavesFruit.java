
package dragonshoard.binnie.extratrees.models;

import com.google.common.base.Preconditions;

import java.util.Objects;

import dragonshoard.binnie.extratrees.blocks.BlockETDefaultLeavesFruit;
import dragonshoard.binnie.extratrees.blocks.property.PropertyETTypeFruit;
import dragonshoard.binnie.extratrees.genetics.ETTreeDefinition;

import dragonshoard.forestry.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.forestry.api.arboriculture.ILeafSpriteProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.arboriculture.blocks.BlockAbstractLeaves;
import dragonshoard.forestry.core.models.ModelBlockCached;
import dragonshoard.forestry.core.models.baker.ModelBaker;
import dragonshoard.forestry.core.proxy.Proxies;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.data.ModelData;

@OnlyIn(Dist.CLIENT)
public class ModelDefaultETLeavesFruit
        extends ModelBlockCached<
                BlockETDefaultLeavesFruit,
                ModelDefaultETLeavesFruit.Key
        > {

    public ModelDefaultETLeavesFruit() {
        super(BlockETDefaultLeavesFruit.class);
    }

    public static class Key {
        public final ETTreeDefinition definition;
        public final boolean fancy;

        private final int hashCode;

        public Key(
                final ETTreeDefinition definition,
                final boolean fancy
        ) {
            this.definition = definition;
            this.fancy = fancy;
            this.hashCode = Objects.hash(definition, fancy);
        }

        @Override
        public boolean equals(final Object other) {
            if (this == other) {
                return true;
            }

            if (!(other instanceof Key otherKey)) {
                return false;
            }

            return otherKey.definition == this.definition
                    && otherKey.fancy == this.fancy;
        }

        @Override
        public int hashCode() {
            return this.hashCode;
        }
    }

    @Override
    protected Key getInventoryKey(final ItemStack stack) {
        final Block block = Block.byItem(stack.getItem());

        Preconditions.checkArgument(
                block instanceof BlockETDefaultLeavesFruit,
                "ItemStack must be for default fruit leaves."
        );

        final BlockETDefaultLeavesFruit leavesBlock =
                (BlockETDefaultLeavesFruit) block;

        return new Key(
                leavesBlock.getTreeType(stack.getDamageValue()).definition,
                Proxies.common.fancyGraphicsEnabled()
        );
    }

    @Override
    protected Key getWorldKey(
            final BlockState state,
            final ModelData extraData
    ) {
        final Block block = state.getBlock();

        Preconditions.checkArgument(
                block instanceof BlockETDefaultLeavesFruit,
                "State must be for default fruit leaves."
        );

        final BlockETDefaultLeavesFruit leavesBlock =
                (BlockETDefaultLeavesFruit) block;

        final PropertyETTypeFruit.LeafVariant leafVariant =
                leavesBlock.getLeafVariant(state);

        Preconditions.checkNotNull(leafVariant);

        return new Key(
                leafVariant.definition,
                Proxies.common.fancyGraphicsEnabled()
        );
    }

    private static TextureAtlasSprite getSprite(
            final ResourceLocation location
    ) {
        return Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(location);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(
            final BlockState state,
            final RandomSource random,
            final ModelData data
    ) {
        return ChunkRenderTypeSet.of(RenderType.cutoutMipped());
    }

    @Override
    protected void bakeBlock(
            final BlockETDefaultLeavesFruit block,
            final ModelData extraData,
            final Key key,
            final ModelBaker baker,
            final boolean inventory
    ) {
        final ETTreeDefinition treeDefinition = key.definition;

        final ITreeGenome genome = treeDefinition.getGenome();
        final IAlleleTreeSpecies species = genome.getPrimary();
        final ILeafSpriteProvider leafSpriteProvider =
                species.getLeafSpriteProvider();

        final ResourceLocation leafSpriteLocation =
                leafSpriteProvider.getSprite(false, key.fancy);

        final TextureAtlasSprite leafSprite =
                getSprite(leafSpriteLocation);

        // Render the plain leaf block.
        baker.addBlockModel(
                null,
                leafSprite,
                BlockAbstractLeaves.FOLIAGE_COLOR_INDEX
        );

        // Render the fruit overlay.
        final ResourceLocation fruitSpriteLocation =
                genome.getFruitProvider().getDecorativeSprite();

        if (fruitSpriteLocation != null) {
            final TextureAtlasSprite fruitSprite =
                    getSprite(fruitSpriteLocation);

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

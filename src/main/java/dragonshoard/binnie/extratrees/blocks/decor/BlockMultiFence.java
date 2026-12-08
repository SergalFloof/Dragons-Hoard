
package dragonshoard.binnie.extratrees.blocks.decor;

import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.binnie.extratrees.wood.planks.IPlankType;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.core.blocks.BlockMetadata;
import dragonshoard.forestry.core.blocks.IBlockMetadata;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.models.BlockModelEntry;
import dragonshoard.forestry.core.models.ModelManager;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.decor.IBlockFence;
import dragonshoard.forestry.decor.multifence.ModelMultiFence;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import java.util.List;

public class BlockMultiFence extends FenceBlock
implements EntityBlock, IBlockMetadata, IStateMapperRegister,
IItemModelRegister, IBlockFence {

    public BlockMultiFence() {
        super(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(2.0F, 5.0F)
                        .sound(SoundType.WOOD)
        );
    }

    public FenceDescription getDescription(final int meta) {
        return WoodManager.getFenceDescription(meta);
    }

    /*
     * Block entity
     */

    @Nullable
    @Override
    public BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state
    ) {
        return new TileEntityMetadata(pos, state);
    }

    /*
     * Metadata
     */

    @Override
    public int getPlacedMeta(
            ItemStack stack,
            Level level,
            BlockPos pos,
            Direction clickedFace
    ) {
        return TileEntityMetadata.getItemDamage(stack);
    }

    @Override
    public int getDroppedMeta(
            BlockState state,
            int tileMetadata
    ) {
        return tileMetadata;
    }

    @Override
    public String getDisplayName(ItemStack itemStack) {
        int meta = TileEntityMetadata.getItemDamage(itemStack);

        FenceDescription description = getDescription(meta);

        IPlankType firstType = description.getPlankType();
        IPlankType secondType = description.getSecondaryPlankType();

        boolean twoTypes = firstType != secondType;

        FenceType fenceType = description.getFenceType();

        return Translator.translateToLocalFormatted(
                "extratrees.block.multifence"
                        + (twoTypes ? "2" : "")
                        + ".grammar",
                fenceType.getPrefix(),
                firstType.getDesignMaterialName(),
                secondType.getDesignMaterialName()
        );
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            HitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player
    ) {
        return BlockMetadata.getPickBlock(level, pos);
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder builder
    ) {
        BlockEntity blockEntity =
                builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);

        if (!(blockEntity instanceof TileEntityMetadata metadata)
                || metadata.hasDroppedBlock()) {
            return List.of();
        }

        ItemStack drop = TileEntityMetadata.getItemStack(
                this,
                metadata.getTileMetadata()
        );

        return drop.isEmpty() ? List.of() : List.of(drop);
    }

    /*
     * Fence behavior
     */

    @Override
    public boolean connectsTo(
            BlockState state,
            boolean isSideSolid,
            Direction direction
    ) {
        if (state.is(this)) {
            return true;
        }

        if (state.getBlock() instanceof IBlockFence) {
            return true;
        }

        if (state.getBlock() instanceof FenceBlock
                || state.getBlock() instanceof FenceGateBlock) {
            return true;
        }

        if (state.is(Blocks.MELON)
                || state.is(Blocks.PUMPKIN)
                || state.is(Blocks.CARVED_PUMPKIN)
                || state.is(Blocks.JACK_O_LANTERN)) {
            return false;
        }

        return isSideSolid;
    }

    /*
     * Fire properties
     */

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction
    ) {
        return 20;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction
    ) {
        return 5;
    }

    /*
     * Custom model
     */

    @OnlyIn(Dist.CLIENT)
    @Nullable
    public TextureAtlasSprite getSprite(
            int meta,
            boolean secondary
    ) {
        FenceDescription description = getDescription(meta);

        if (description == null) {
            return null;
        }

        IPlankType plankType = secondary
                ? description.getSecondaryPlankType()
                : description.getPlankType();

        return plankType.getSprite();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerStateMapper() {
        ResourceLocation registryName =
                BuiltInRegistries.BLOCK.getKey(this);

        ModelResourceLocation blockModelLocation =
                new ModelResourceLocation(registryName, "normal");

        ModelResourceLocation itemModelLocation =
                new ModelResourceLocation(registryName, "inventory");

        ModelManager.registerCustomBlockModel(
                new BlockModelEntry(
                        blockModelLocation,
                        itemModelLocation,
                        new ModelMultiFence(),
                        this
                )
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(
            Item item,
            IModelManager manager
    ) {
        manager.registerItemModel(
                item,
                0,
                Constants.EXTRA_TREES_MOD_ID,
                "multifence"
        );
    }
}

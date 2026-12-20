
package dragonshoard.arboretum.decor.multifence;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.api.core.IStateMapperRegister;
import dragonshoard.arboretum.core.blocks.BlockMetadata;
import dragonshoard.arboretum.core.blocks.IBlockMetadata;
import dragonshoard.arboretum.core.blocks.TileEntityMetadata;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.decor.IBlockFence;
import dragonshoard.arboretum.design.carpentry.CarpentryWoodMaterial;
import dragonshoard.core.client.model.BlockModelEntry;
import dragonshoard.core.util.Translator;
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
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

public class BlockMultiFence extends FenceBlock
implements EntityBlock, IBlockMetadata,
IStateMapperRegister, IItemModelRegister, IBlockFence {

    public BlockMultiFence() {
        super(
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(2.0F, 5.0F)
                        .sound(SoundType.WOOD)
        );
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
                Constants.ASSETS,
                "multifence"
        );
    }

    @Nullable
    public FenceDescription getDescription(int metadata) {
        return MultiFenceManager.getDescription(metadata);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityMetadata(pos, state);
    }

    public int getPlacedMeta(
            ItemStack stack,
            Level level,
            BlockPos pos,
            Direction clickedFace
    ) {
        return TileEntityMetadata.getItemDamage(stack);
    }

    public int getDroppedMeta(BlockState state, int tileMetadata) {
        return tileMetadata;
    }

    public String getDisplayName(ItemStack stack) {
        FenceDescription description =
                getDescription(TileEntityMetadata.getItemDamage(stack));

        if (description == null) {
            return Translator.translateToLocal("block.arboretum.multifence");
        }

        CarpentryWoodMaterial primary =
                description.getPrimaryMaterial();

        CarpentryWoodMaterial secondary =
                description.getSecondaryMaterial();

        boolean twoTypes = primary != secondary;

        return Translator.translateToLocalFormatted(
                "dragonshoard.arboretum.block.multifence"
                        + (twoTypes ? "2" : "")
                        + ".grammar",
                description.getFenceType().getPrefix(),
                primary.getDesignMaterialName(),
                secondary.getDesignMaterialName()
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
}

package dragonshoard.forestry.botany.blocks;


import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.botany.EnumHelper;
import dragonshoard.forestry.core.blocks.BlockMetadata;
import dragonshoard.forestry.core.blocks.IBlockMetadata;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.storage.loot.LootParams;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class BlockStainedGlass extends BlockMetadata
    implements IBlockMetadata, IColoredBlock, IItemModelRegister {

    public BlockStainedGlass() {
        super(BlockBehaviour.Properties.of()
            .strength(0.3F)
            .sound(SoundType.GLASS)
            .noOcclusion()
        );
    }

    /**
     * Stained glass must use the translucent render layer.
     */
    @Override
    public void registerStateMapper() {
        super.registerStateMapper();
        ItemBlockRenderTypes.setRenderLayer(this, RenderType.translucent());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
            manager.registerItemModel(
                item,
                color.ordinal(),
                String.valueOf(color.getFlowerColorAllele().getID())
            );
        }
    }

    @Override
    public boolean skipRendering(
        BlockState state,
        BlockState adjacentState,
        Direction direction
    ) {
        return adjacentState.getBlock() == this;
    }

    @Override
    public List<ItemStack> getDrops(
        BlockState state,
        LootParams.Builder builder
    ) {
        return List.of();
    }

    @Override
    public void setPlacedBy(
        Level level,
        BlockPos pos,
        BlockState state,
        @Nullable LivingEntity placer,
        ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack);

        TileEntityMetadata tile = TileEntityMetadata.getTile(level, pos);
        if (tile != null) {
            int metadata = getPlacedMeta(stack, level, pos, Direction.UP);
            tile.setTileMetadata(metadata, true);
        }
    }

    @Override
    public void playerWillDestroy(
        Level level,
        BlockPos pos,
        BlockState state,
        Player player
    ) {
        if (!level.isClientSide
            && EnchantmentHelper.getItemEnchantmentLevel(
                Enchantments.SILK_TOUCH,
                player.getMainHandItem()
            ) > 0
        ) {
            ItemStack drop = BlockMetadata.getBlockDropped(this, level, pos);

            if (!drop.isEmpty()) {
                popResource(level, pos, drop);

                TileEntityMetadata tile = TileEntityMetadata.getTile(level, pos);
                if (tile != null) {
                    tile.dropBlock();
                }
            }
        }

        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public int getPlacedMeta(
        ItemStack stack,
        Level level,
        BlockPos pos,
        Direction clickedBlock
    ) {
        return TileEntityMetadata.getItemDamage(stack);
    }

    @Override
    public int getDroppedMeta(BlockState state, int tileMetadata) {
        return tileMetadata;
    }

    @Override
    public String getDisplayName(ItemStack itemStack) {
        EnumFlowerColor color = EnumFlowerColor.get(
            TileEntityMetadata.getItemDamage(itemStack)
        );

        return Translator.translateToLocalUnformatted("botany.pigmented.glass.name")
            .replace("%s", EnumHelper.getLocalisedName(color, false));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
        BlockState state,
        @Nullable BlockAndTintGetter world,
        @Nullable BlockPos pos,
        int tintIndex
    ) {
        if (world == null || pos == null) {
            return 0;
        }

        EnumFlowerColor color = EnumFlowerColor.get(
            TileEntityMetadata.getTileMetadata(world, pos)
        );

        return color.getFlowerColorAllele().getColor(false);
    }
}
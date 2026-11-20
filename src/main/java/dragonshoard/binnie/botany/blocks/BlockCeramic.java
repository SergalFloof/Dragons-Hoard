package dragonshoard.binnie.botany.blocks;

import dragonshoard.binnie.botany.CreativeTabBotany;
import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.tile.TileCeramic;
import dragonshoard.binnie.core.util.TileUtil;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class BlockCeramic extends Block implements IColoredBlock, IItemModelRegister, EntityBlock {

    public BlockCeramic() {
        super(Properties.of().mapColor(MapColor.STONE).strength(1.0F, 5.0F));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
            manager.registerItemModel(item, color.ordinal());
        }
    }

    @Override
    public void getDrops(
            BlockState state,
            net.minecraft.world.level.storage.loot.LootContext.Builder lootContext,
            List<ItemStack> drops
    ) {
        // The ceramic block drops its stored item through player destruction handling.
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileCeramic(pos, state);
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

        if (!level.isClientSide) {
            TileCeramic ceramic = TileUtil.getTile(level, pos, TileCeramic.class);
            if (ceramic != null) {
                int colorIndex = stack.getDamageValue();
                if (colorIndex >= 0 && colorIndex < EnumFlowerColor.VALUES.length) {
                    ceramic.setColor(EnumFlowerColor.VALUES[colorIndex]);
                }
            }
        }
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state,
            BlockHitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player
    ) {
        TileCeramic ceramic = TileUtil.getTile(level, pos, TileCeramic.class);
        if (ceramic != null) {
            return ceramic.getStack();
        }

        return super.getCloneItemStack(state, target, level, pos, player);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getTintColor(BlockState state, @Nullable BlockGetter level, @Nullable BlockPos pos, int tintIndex) {
        if (level != null && pos != null) {
            TileCeramic ceramic = TileUtil.getTile(level, pos, TileCeramic.class);
            if (ceramic != null) {
                return ceramic.getColor().getFlowerColorAllele().getColor(false);
            }
        }

        return EnumFlowerColor.get(0).getFlowerColorAllele().getColor(false);
    }
}

package dragonshoard.arboretum.botany.blocks;

import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.botany.tile.TileCeramic;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.core.client.render.IColoredBlock;
import dragonshoard.core.world.CoreBlockEntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class BlockCeramic extends Block implements IColoredBlock, IItemModelRegister, EntityBlock {

    public BlockCeramic() {
        super(Properties.of()
                .mapColor(MapColor.STONE)
                .strength(1.0F, 5.0F));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
        	manager.registerItemModel(
        	        item,
        	        color.ordinal(),
        	        Constants.ASSETS,
        	        "ceramic"
        	);
        }
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder lootContext
    ) {
        BlockEntity blockEntity = lootContext.getOptionalParameter(
                LootContextParams.BLOCK_ENTITY
        );

        if (blockEntity instanceof TileCeramic ceramic) {
            return List.of(ceramic.getStack());
        }

        return List.of();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileCeramic(
        		BlockEntityRegistration.TILE_CERAMIC.get(),
                pos,
                state
        );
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
            TileCeramic ceramic = CoreBlockEntityUtil.getTile(
                    level,
                    pos,
                    TileCeramic.class
            );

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
            HitResult target,
            BlockGetter level,
            BlockPos pos,
            Player player
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof TileCeramic ceramic) {
            return ceramic.getStack();
        }

        return super.getCloneItemStack(state, target, level, pos, player);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        if (level != null && pos != null) {
            BlockEntity blockEntity = level.getBlockEntity(pos);

            if (blockEntity instanceof TileCeramic ceramic) {
                return ceramic.getColor()
                        .getFlowerColorAllele()
                        .getColor(false);
            }
        }

        return EnumFlowerColor.get(0)
                .getFlowerColorAllele()
                .getColor(false);
    }
}

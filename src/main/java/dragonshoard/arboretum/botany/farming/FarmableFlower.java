package dragonshoard.arboretum.botany.farming;


import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.botany.genetics.EnumFlowerStage;
import dragonshoard.arboretum.api.botany.genetics.IFlower;
import dragonshoard.arboretum.api.botany.genetics.IFlowerRoot;
import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.botany.core.BotanyCore;
import dragonshoard.arboretum.botany.modules.ModuleFlowers;
import dragonshoard.arboretum.botany.tile.TileEntityFlower;

public class FarmableFlower implements IFarmable {

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() == ModuleFlowers.flower;
    }

    @Override
    public boolean isSaplingAt(Level level, BlockPos pos, BlockState blockState) {
        return blockState.getBlock() == ModuleFlowers.flower;
    }

    @Nullable
    @Override
    public ICrop getCropAt(Level level, BlockPos pos, BlockState blockState) {
        IFlower flower = null;

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof TileEntityFlower flowerTile) {
            flower = flowerTile.getFlower();
        }

        // TODO: Look at TileEntityFlower::onShear logic.
        if (flower != null && flower.getAge() > 1) {
            IFlowerRoot flowerRoot = BotanyCore.getFlowerRoot();

            ItemStack mature = flowerRoot.getMemberStack(
                flower,
                EnumFlowerStage.FLOWER
            );

            ItemStack seed = flowerRoot.getMemberStack(
                flower,
                EnumFlowerStage.SEED
            );

            if (!mature.isEmpty() && !seed.isEmpty()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                return new FlowerCrop(pos, mature, seed);
            }
        }

        return null;
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        EnumFlowerStage stage = BotanyCore.getFlowerRoot().getType(itemstack);

        return stage == EnumFlowerStage.FLOWER
            || stage == EnumFlowerStage.SEED;
    }

    @Override
    public boolean isWindfall(ItemStack itemstack) {
        return false;
    }

    @Override
    public boolean plantSaplingAt(
        Player player,
        ItemStack germling,
        Level level,
        BlockPos pos
    ) {
        IFlowerRoot flowerRoot = BotanyCore.getFlowerRoot();
        IFlower flower = flowerRoot.getMember(germling);

        if (flower != null) {
            flowerRoot.plant(level, pos, flower, player.getGameProfile());
            return true;
        }

        return false;
    }
}
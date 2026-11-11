
package dragonshoard.forestry.farming.logic.crops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.genetics.IFruitBearer;
import dragonshoard.forestry.core.network.packets.PacketFXSignal;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.NetworkUtil;

public class CropFruit extends Crop {

    public CropFruit(Level level, BlockPos position) {
        super(level, position);
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        IFruitBearer bearer = TileUtil.getTile(level, pos, IFruitBearer.class);

        return bearer != null
                && bearer.hasFruit()
                && bearer.getRipeness() >= 0.9F;
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        IFruitBearer tile = TileUtil.getTile(level, pos, IFruitBearer.class);

        if (tile == null) {
            return NonNullList.create();
        }

        BlockState blockState = level.getBlockState(pos);

        PacketFXSignal packet = new PacketFXSignal(
                PacketFXSignal.VisualFXType.BLOCK_BREAK,
                PacketFXSignal.SoundFXType.BLOCK_BREAK,
                pos,
                blockState
        );

        NetworkUtil.sendNetworkPacket(packet, pos, level);

        return tile.pickFruit(ItemStack.EMPTY);
    }
}


package dragonshoard.arboretum.farming.logic.crops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.genetics.IFruitBearer;
import dragonshoard.arboretum.core.network.packets.PacketFXSignal;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class CropFruit extends Crop {

    public CropFruit(Level level, BlockPos position) {
        super(level, position);
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        IFruitBearer bearer = CoreBlockEntityUtil.getTile(level, pos, IFruitBearer.class);

        return bearer != null
                && bearer.hasFruit()
                && bearer.getRipeness() >= 0.9F;
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        IFruitBearer tile = CoreBlockEntityUtil.getTile(level, pos, IFruitBearer.class);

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

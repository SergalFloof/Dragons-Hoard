
package dragonshoard.binnie.botany.tile;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.blocks.BlockCeramicBrick;
import dragonshoard.binnie.botany.ceramic.brick.CeramicBrickPair;
import dragonshoard.binnie.botany.ceramic.brick.CeramicBrickType;
import dragonshoard.binnie.botany.modules.ModuleCeramic;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileCeramicBrick extends BlockEntity {

    private EnumFlowerColor colorFirst = EnumFlowerColor.Black;
    private EnumFlowerColor colorSecond = EnumFlowerColor.White;

    public TileCeramicBrick(
            BlockEntityType<TileCeramicBrick> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    public void setColors(EnumFlowerColor colorFirst, EnumFlowerColor colorSecond) {
        this.colorFirst = colorFirst;
        this.colorSecond = colorSecond;

        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(
                    worldPosition,
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }
    }

    public boolean hasTwoColors() {
        return getBrickType().canDouble() && colorSecond != colorFirst;
    }

    public ItemStack getStack(int count) {
        return pair().getStack(count);
    }

    public CeramicBrickPair pair() {
        return new CeramicBrickPair(
                colorFirst,
                colorSecond,
                getBrickType()
        );
    }

    private CeramicBrickType getBrickType() {
        return getBlockState().getValue(BlockCeramicBrick.TYPE);
    }

    public EnumFlowerColor getColorFirst() {
        return colorFirst;
    }

    public EnumFlowerColor getColorSecond() {
        return colorSecond;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("First", colorFirst.ordinal());
        tag.putInt("Second", colorSecond.ordinal());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("First")) {
            colorFirst = EnumFlowerColor.get(tag.getInt("First"));
        }

        if (tag.contains("Second")) {
            colorSecond = EnumFlowerColor.get(tag.getInt("Second"));
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

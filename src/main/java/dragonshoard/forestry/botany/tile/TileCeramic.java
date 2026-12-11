package dragonshoard.forestry.botany.tile;


import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.registration.BlockRegistration;

public class TileCeramic extends BlockEntity {

    private static final String TAG_COLOR = "Color";

    protected EnumFlowerColor color = EnumFlowerColor.Black;

    public TileCeramic(
            BlockEntityType<TileCeramic> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    public EnumFlowerColor getColor() {
        return color;
    }

    public void setColor(EnumFlowerColor color) {
        this.color = color;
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

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt(TAG_COLOR, color.getFlowerColorAllele().getID());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        int colorId = tag.getInt(TAG_COLOR);

        for (EnumFlowerColor flowerColor : EnumFlowerColor.VALUES) {
            if (flowerColor.getFlowerColorAllele().getID() == colorId) {
                color = flowerColor;
                return;
            }
        }

        color = EnumFlowerColor.Black;
    }

    public ItemStack getStack() {
        return getStack(1);
    }

    public ItemStack getStack(int amount) {
        ItemStack stack = new ItemStack(
                BlockRegistration.BOTANY_CERAMIC.get(),
                amount
        );
        stack.setDamageValue(color.ordinal());
        return stack;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
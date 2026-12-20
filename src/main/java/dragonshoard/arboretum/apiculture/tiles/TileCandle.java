package dragonshoard.arboretum.apiculture.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class TileCandle extends BlockEntity {

    private static final String COLOUR_TAG = "colour";
    private static final String LIT_TAG = "lit";

    private int colour = 0xFFFFFF;
    private boolean lit;

    public TileCandle(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt(COLOUR_TAG, colour);
        tag.putBoolean(LIT_TAG, lit);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        colour = tag.getInt(COLOUR_TAG);
        lit = tag.getBoolean(LIT_TAG);
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public void onDataPacket(
            Connection connection,
            ClientboundBlockEntityDataPacket packet
    ) {
        CompoundTag tag = packet.getTag();

        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    public void onPacketUpdate(int colour, boolean isLit) {
        this.colour = colour;
        this.lit = isLit;
        setChanged();
    }

    public boolean isLit() {
        return lit;
    }

    public void setLit(boolean lit) {
        if (this.lit != lit) {
            this.lit = lit;
            setChanged();
        }
    }

    public int getColour() {
        return colour;
    }

    public void setColour(int value) {
        if (this.colour != value) {
            this.colour = value;
            setChanged();
        }
    }

    public void addColour(int colour2) {
        int[] myColour = fromIntColour(this.colour);
        int[] addColour = fromIntColour(colour2);

        this.colour = toIntColour(
                (myColour[0] + addColour[0]) / 2,
                (myColour[1] + addColour[1]) / 2,
                (myColour[2] + addColour[2]) / 2
        );

        setChanged();
    }

    private static int[] fromIntColour(int value) {
        return new int[] {
                (value >> 16) & 0xFF,
                (value >> 8) & 0xFF,
                value & 0xFF
        };
    }

    private static int toIntColour(int red, int green, int blue) {
        return (red << 16) | (green << 8) | blue;
    }
}
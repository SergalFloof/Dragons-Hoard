package dragonshoard.arboretum.core.blocks;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.design.blocks.BlockDesign;
import dragonshoard.arboretum.registration.BlockEntityRegistration;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

import javax.annotation.Nullable;

public class TileEntityMetadata extends BlockEntity {

    private int meta;
    private boolean droppedBlock;
    
    public static final ModelProperty<Integer> DESIGN_METADATA =
            new ModelProperty<>();

    public TileEntityMetadata() {
        super(BlockEntityRegistration.METADATA.get(), BlockPos.ZERO, null);
        this.droppedBlock = false;
    }

    @Nullable
    public static TileEntityMetadata getTile(
            final BlockGetter world,
            final BlockPos pos
    ) {
        final BlockEntity tile = world.getBlockEntity(pos);

        if (!(tile instanceof TileEntityMetadata metadata)) {
            return null;
        }

        return metadata;
    }

    public static ItemStack getItemStack(final Block block, final int damage) {
        Item item = Item.byBlock(block);

        // Forestry's metadata design blocks use custom ItemDesign items,
        // not vanilla BlockItems. Item.byBlock therefore resolves to AIR.
        if (block instanceof BlockDesign) {
            if (block == BlockRegistration.CARPENTRY.get()) {
                item = ItemRegistration.CARPENTRY.get();
            } else if (block == BlockRegistration.CARPENTRY_PANEL.get()) {
                item = ItemRegistration.CARPENTRY_PANEL.get();
            } else if (block == BlockRegistration.STAINED_GLASS.get()) {
                item = ItemRegistration.STAINED_GLASS.get();
            } else if (block == BlockRegistration.BOTANY_CERAMIC_PATTERN.get()) {
                item = ItemRegistration.BOTANY_CERAMIC_PATTERN.get();
            }
        }

        Preconditions.checkState(
                item != net.minecraft.world.item.Items.AIR,
                "Could not resolve an item for metadata block %s",
                block
        );

        final ItemStack itemStack = new ItemStack(item);
        setItemDamage(itemStack, damage);

        return itemStack;
    }

    public static void setItemDamage(final ItemStack item, final int value) {
        final int clampedValue = Math.min(value, 16387);

        final CompoundTag tag = item.getOrCreateTag();
        tag.putInt("meta", value);

        // Preserve the legacy damage value where the item supports durability.
        if (item.isDamageableItem()) {
            item.setDamageValue(clampedValue);
        }
    }

    public static int getItemDamage(final ItemStack item) {
        final CompoundTag tag = item.getTag();

        if (tag != null && tag.contains("meta")) {
            return tag.getInt("meta");
        }

        return item.getDamageValue();
    }

    public static int getTileMetadata(final BlockGetter world, final BlockPos pos) {
        final TileEntityMetadata tile = getTile(world, pos);
        return tile == null ? 0 : tile.getTileMetadata();
    }

    @Override
    public boolean triggerEvent(final int id, final int type) {
        if (id == 42) {
            this.meta = type;
            setChanged();
            return true;
        }

        return super.triggerEvent(id, type);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public void load(final CompoundTag nbt) {
        super.load(nbt);

        this.meta = nbt.getInt("meta");
        this.droppedBlock = nbt.getBoolean("droppedBlock");
    }

    @Override
    protected void saveAdditional(final CompoundTag nbt) {
        super.saveAdditional(nbt);

        nbt.putInt("meta", this.meta);
        nbt.putBoolean("droppedBlock", this.droppedBlock);
    }

    public int getTileMetadata() {
        return this.meta;
    }

    public void setTileMetadata(final int meta, final boolean notify) {
        if (this.meta != meta) {
            this.meta = meta;
            setChanged();
            requestModelDataUpdate();

            if (notify && this.level != null && !this.level.isClientSide) {
                final BlockState state = this.level.getBlockState(this.worldPosition);
                this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
            }
        }
    }

    @Override
    @Nullable
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public boolean onlyOpCanSetNbt() {
        return false;
    }

    public boolean hasDroppedBlock() {
        return this.droppedBlock;
    }

    public void dropBlock() {
        this.droppedBlock = true;
        setChanged();
    }
    
    public TileEntityMetadata(BlockPos pos, BlockState state) {
        super(BlockEntityRegistration.METADATA.get(), pos, state);
        this.droppedBlock = false;
    }
    
    @Override
    public ModelData getModelData() {
        return ModelData.builder()
                .with(DESIGN_METADATA, this.meta)
                .build();
    }
}
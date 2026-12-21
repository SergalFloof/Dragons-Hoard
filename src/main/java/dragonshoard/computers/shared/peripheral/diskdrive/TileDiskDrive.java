package dragonshoard.computers.shared.peripheral.diskdrive;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.filesystem.IWritableMount;
import dragonshoard.computers.api.media.IMedia;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.peripheral.common.BlockPeripheral;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;
import dragonshoard.computers.shared.util.InventoryUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkHooks;
import dragonshoard.computers.shared.registry.MenuRegistration;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class TileDiskDrive extends TilePeripheralBase
    implements Container
{
    private static final int BLOCKEVENT_PLAY_RECORD = 0;
    private static final int BLOCKEVENT_STOP_RECORD = 1;

    private static class MountInfo
    {
        public String mountPath;
    }

    private final Map<IComputerAccess, MountInfo> m_computers =
        new HashMap<>();

    @Nonnull
    private ItemStack m_diskStack = ItemStack.EMPTY;

    private final IItemHandlerModifiable m_itemHandler =
        new InvWrapper(this);

    private final LazyOptional<IItemHandlerModifiable> m_itemHandlerCapability =
        LazyOptional.of(() -> m_itemHandler);

    private IMount m_diskMount;

    private boolean m_recordQueued;
    private boolean m_recordPlaying;
    private boolean m_restartRecord;
    private boolean m_ejectQueued;

    public TileDiskDrive(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);
    }

    // ---------------------------------------------------------------------
    // Block interaction
    // ---------------------------------------------------------------------

    @Override
    public boolean onActivate(
        Player player,
        Direction side,
        float hitX,
        float hitY,
        float hitZ
    )
    {
        if (level == null)
        {
            return false;
        }

        if (player.isShiftKeyDown())
        {
            if (!level.isClientSide)
            {
                ItemStack held = player.getItemInHand(
                    InteractionHand.MAIN_HAND
                );

                if (!held.isEmpty()
                    && m_diskStack.isEmpty()
                    && DragonsComputers.getMedia(held) != null)
                {
                    ItemStack disk = held.copyWithCount(1);

                    setItem(0, disk);

                    held.shrink(1);

                    if (held.isEmpty())
                    {
                        player.setItemInHand(
                            InteractionHand.MAIN_HAND,
                            ItemStack.EMPTY
                        );
                    }

                    return true;
                }
            }

            return false;
        }

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer)
        {
            MenuProvider provider = new SimpleMenuProvider(
                (containerId, inventory, menuPlayer) ->
                    new ContainerDiskDrive(
                        MenuRegistration.DISK_DRIVE.get(),
                        containerId,
                        inventory,
                        this
                    ),
                Component.translatable("gui.dragons_computers.disk_drive")
            );

            NetworkHooks.openScreen(
                serverPlayer,
                provider,
                buffer -> buffer.writeBlockPos(getBlockPos())
            );
        }

        return true;
    }

    // ---------------------------------------------------------------------
    // Direction
    // ---------------------------------------------------------------------

    @Override
    public Direction getDirection()
    {
        return getBlockState().getValue(
            BlockPeripheral.Properties.FACING
        );
    }

    @Override
    public void setDirection(Direction direction)
    {
        if (direction.getAxis() == Direction.Axis.Y)
        {
            direction = Direction.NORTH;
        }

        setWorldBlockState(
            getBlockState().setValue(
                BlockPeripheral.Properties.FACING,
                direction
            )
        );
    }

    // ---------------------------------------------------------------------
    // Block entity ticking
    // ---------------------------------------------------------------------

    @Override
    public void update()
    {
        super.update();

        if (level == null || level.isClientSide)
        {
            return;
        }

        synchronized (this)
        {
            if (m_ejectQueued)
            {
                ejectContents(false);
                m_ejectQueued = false;
            }

            if (m_recordPlaying != m_recordQueued || m_restartRecord)
            {
                m_restartRecord = false;

                if (m_recordQueued)
                {
                    IMedia media = getDiskMedia();

                    SoundEvent record = media != null
                        ? media.getAudio(m_diskStack)
                        : null;

                    if (record != null)
                    {
                        m_recordPlaying = true;
                        sendBlockEvent(BLOCKEVENT_PLAY_RECORD);
                    }
                    else
                    {
                        m_recordQueued = false;
                    }
                }
                else
                {
                    sendBlockEvent(BLOCKEVENT_STOP_RECORD);
                    m_recordPlaying = false;
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Container
    // ---------------------------------------------------------------------

    @Override
    public int getContainerSize()
    {
        return 1;
    }

    @Override
    public boolean isEmpty()
    {
        return m_diskStack.isEmpty();
    }

    @Nonnull
    @Override
    public ItemStack getItem(int slot)
    {
        if (slot != 0)
        {
            return ItemStack.EMPTY;
        }

        return m_diskStack;
    }

    @Nonnull
    @Override
    public ItemStack removeItem(int slot, int amount)
    {
        if (slot != 0 || m_diskStack.isEmpty() || amount <= 0)
        {
            return ItemStack.EMPTY;
        }

        if (m_diskStack.getCount() <= amount)
        {
            return removeItemNoUpdate(slot);
        }

        ItemStack result = m_diskStack.split(amount);

        if (m_diskStack.isEmpty())
        {
            setItem(slot, ItemStack.EMPTY);
        }
        else
        {
            setChanged();
        }

        return result;
    }

    @Nonnull
    @Override
    public ItemStack removeItemNoUpdate(int slot)
    {
        if (slot != 0)
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = m_diskStack;

        m_diskStack = ItemStack.EMPTY;
        m_diskMount = null;

        setChanged();
        updateAnim();

        return result;
    }

    @Override
    public void setItem(int slot, @Nonnull ItemStack stack)
    {
        if (slot != 0)
        {
            return;
        }

        if (level == null)
        {
            m_diskStack = stack;
            m_diskMount = null;
            return;
        }

        if (level.isClientSide)
        {
            m_diskStack = stack;
            m_diskMount = null;
            setChanged();
            updateAnim();
            return;
        }

        synchronized (this)
        {
            if (InventoryUtil.areItemsStackable(stack, m_diskStack))
            {
                m_diskStack = stack;
                setChanged();
                return;
            }

            // Unmount the previous disk.
            if (!m_diskStack.isEmpty())
            {
                for (IComputerAccess computer : m_computers.keySet())
                {
                    unmountDisk(computer);
                }
            }

            // Stop playback before changing disks.
            if (m_recordPlaying)
            {
                sendBlockEvent(BLOCKEVENT_STOP_RECORD);

                m_recordPlaying = false;
                m_recordQueued = false;
                m_restartRecord = false;
            }

            m_diskStack = stack;
            m_diskMount = null;

            setChanged();
            updateAnim();

            // Mount the replacement disk.
            if (!m_diskStack.isEmpty())
            {
                for (IComputerAccess computer : m_computers.keySet())
                {
                    mountDisk(computer);
                }
            }
        }
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public void setChanged()
    {
        super.setChanged();
    }

    @Override
    public boolean stillValid(Player player)
    {
        return isUsable(player, false);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack)
    {
        return slot == 0;
    }

    @Override
    public void clearContent()
    {
        synchronized (this)
        {
            setItem(0, ItemStack.EMPTY);
        }
    }

    // ---------------------------------------------------------------------
    // Disk access
    // ---------------------------------------------------------------------

    public ItemStack getDiskStack()
    {
        synchronized (this)
        {
            return m_diskStack;
        }
    }

    public void setDiskStack(@Nonnull ItemStack stack)
    {
        synchronized (this)
        {
            setItem(0, stack);
        }
    }

    public IMedia getDiskMedia()
    {
        return DragonsComputers.getMedia(getDiskStack());
    }

    public String getDiskMountPath(IComputerAccess computer)
    {
        synchronized (this)
        {
            MountInfo info = m_computers.get(computer);

            return info == null ? null : info.mountPath;
        }
    }

    // ---------------------------------------------------------------------
    // Computer attachment
    // ---------------------------------------------------------------------

    public void mount(IComputerAccess computer)
    {
        synchronized (this)
        {
            m_computers.put(computer, new MountInfo());
            mountDisk(computer);
        }
    }

    public void unmount(IComputerAccess computer)
    {
        synchronized (this)
        {
            unmountDisk(computer);
            m_computers.remove(computer);
        }
    }

    // ---------------------------------------------------------------------
    // Audio controls
    // ---------------------------------------------------------------------

    public void playDiskAudio()
    {
        synchronized (this)
        {
            IMedia media = getDiskMedia();

            if (media != null
                && media.getAudioTitle(m_diskStack) != null)
            {
                m_recordQueued = true;
                m_restartRecord = m_recordPlaying;
            }
        }
    }

    public void stopDiskAudio()
    {
        synchronized (this)
        {
            m_recordQueued = false;
            m_restartRecord = false;
        }
    }

    // ---------------------------------------------------------------------
    // Ejection
    // ---------------------------------------------------------------------

    public void ejectDisk()
    {
        synchronized (this)
        {
            m_ejectQueued = true;
        }
    }

    private synchronized void ejectContents(boolean destroyed)
    {
        if (level == null || level.isClientSide || m_diskStack.isEmpty())
        {
            return;
        }

        ItemStack disk = m_diskStack;

        setItem(0, ItemStack.EMPTY);

        int xOffset = 0;
        int zOffset = 0;

        if (!destroyed)
        {
            Direction direction = getDirection();

            xOffset = direction.getStepX();
            zOffset = direction.getStepZ();
        }

        BlockPos pos = getBlockPos();

        double x = pos.getX() + 0.5 + xOffset * 0.5;
        double y = pos.getY() + 0.75;
        double z = pos.getZ() + 0.5 + zOffset * 0.5;

        ItemEntity entity = new ItemEntity(
            level,
            x,
            y,
            z,
            disk
        );

        entity.setDeltaMovement(
            xOffset * 0.15,
            0.0,
            zOffset * 0.15
        );

        level.addFreshEntity(entity);

        if (!destroyed)
        {
            level.levelEvent(1000, pos, 0);
        }
    }

    // ---------------------------------------------------------------------
    // Mount handling
    // ---------------------------------------------------------------------

    private synchronized void mountDisk(IComputerAccess computer)
    {
        if (m_diskStack.isEmpty())
        {
            return;
        }

        MountInfo info = m_computers.get(computer);

        if (info == null)
        {
            return;
        }

        IMedia media = getDiskMedia();

        if (media != null)
        {
            if (m_diskMount == null && level != null)
            {
                // Creating a writable disk mount may assign a new disk ID
                // to the ItemStack. Persist that updated stack in this
                // block entity, otherwise the ID is lost on world reload
                // and the disk is assigned a different save directory.
                m_diskMount = media.createDataMount(m_diskStack, level);
                setChanged();
            }

            if (m_diskMount != null)
            {
                int number = 1;

                while (info.mountPath == null)
                {
                    String name = number == 1
                        ? "disk"
                        : "disk" + number;

                    if (m_diskMount instanceof IWritableMount writableMount)
                    {
                        info.mountPath = computer.mountWritable(
                            name,
                            writableMount
                        );
                    }
                    else
                    {
                        info.mountPath = computer.mount(
                            name,
                            m_diskMount
                        );
                    }

                    number++;
                }
            }
        }

        computer.queueEvent(
            "disk",
            new Object[] { computer.getAttachmentName() }
        );
    }

    private synchronized void unmountDisk(IComputerAccess computer)
    {
        if (m_diskStack.isEmpty())
        {
            return;
        }

        MountInfo info = m_computers.get(computer);

        if (info != null)
        {
            if (info.mountPath != null)
            {
                computer.unmount(info.mountPath);
                info.mountPath = null;
            }
        }

        computer.queueEvent(
            "disk_eject",
            new Object[] { computer.getAttachmentName() }
        );
    }

    // ---------------------------------------------------------------------
    // Animation
    // ---------------------------------------------------------------------

    private synchronized void updateAnim()
    {
        if (m_diskStack.isEmpty())
        {
            setAnim(0);
        }
        else if (getDiskMedia() != null)
        {
            setAnim(2);
        }
        else
        {
            setAnim(1);
        }
    }

    // ---------------------------------------------------------------------
    // Block events
    // ---------------------------------------------------------------------

    @Override
    public void onBlockEvent(int eventID, int eventParameter)
    {
        super.onBlockEvent(eventID, eventParameter);

        switch (eventID)
        {
            case BLOCKEVENT_PLAY_RECORD:
                playRecord();
                break;

            case BLOCKEVENT_STOP_RECORD:
                stopRecord();
                break;

            default:
                break;
        }
    }

    private void playRecord()
    {
        IMedia media = getDiskMedia();

        SoundEvent record = media != null
            ? media.getAudio(m_diskStack)
            : null;

        String title = media != null
            ? media.getAudioTitle(m_diskStack)
            : null;

        DragonsComputers.proxy.playRecord(
            record,
            title,
            level,
            getBlockPos()
        );
    }

    private void stopRecord()
    {
        DragonsComputers.proxy.playRecord(
            null,
            null,
            level,
            getBlockPos()
        );
    }

    // ---------------------------------------------------------------------
    // Peripheral
    // ---------------------------------------------------------------------

    @Nullable
    @Override
    public IPeripheral getPeripheral(Direction side)
    {
        return new DiskDrivePeripheral(this);
    }

    // ---------------------------------------------------------------------
    // NBT
    // ---------------------------------------------------------------------

    @Override
    public void load(@Nonnull CompoundTag tag)
    {
        super.load(tag);

        if (tag.contains("item"))
        {
            m_diskStack = ItemStack.of(tag.getCompound("item"));
        }
        else
        {
            m_diskStack = ItemStack.EMPTY;
        }

        m_diskMount = null;
        updateAnim();
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag tag)
    {
        super.saveAdditional(tag);

        if (!m_diskStack.isEmpty())
        {
            tag.put("item", m_diskStack.save(new CompoundTag()));
        }
    }

    @Override
    protected void readDescription(@Nonnull CompoundTag tag)
    {
        super.readDescription(tag);

        if (tag.contains("item"))
        {
            m_diskStack = ItemStack.of(tag.getCompound("item"));
        }
        else
        {
            m_diskStack = ItemStack.EMPTY;
        }

        m_diskMount = null;
        updateAnim();
    }

    @Override
    protected void writeDescription(@Nonnull CompoundTag tag)
    {
        super.writeDescription(tag);

        if (!m_diskStack.isEmpty())
        {
            tag.put("item", m_diskStack.save(new CompoundTag()));
        }
    }

    // ---------------------------------------------------------------------
    // Destruction
    // ---------------------------------------------------------------------

    public void destroy()
    {
        ejectContents(true);

        synchronized (this)
        {
            if (m_recordPlaying)
            {
                sendBlockEvent(BLOCKEVENT_STOP_RECORD);
                m_recordPlaying = false;
                m_recordQueued = false;
            }

            for (IComputerAccess computer : m_computers.keySet())
            {
                unmountDisk(computer);
            }

            m_computers.clear();
        }
    }

    // ---------------------------------------------------------------------
    // Forge item-handler capability
    // ---------------------------------------------------------------------

    @Override
    public <T> LazyOptional<T> getCapability(
        Capability<T> capability,
        @Nullable Direction side
    )
    {
        if (capability == ForgeCapabilities.ITEM_HANDLER)
        {
            return m_itemHandlerCapability.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps()
    {
        super.invalidateCaps();
        m_itemHandlerCapability.invalidate();
    }
    

    public boolean isUsableByPlayer(Player player)
    {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this)
        {
            return false;
        }

        return player.distanceToSqr(
            this.worldPosition.getX() + 0.5,
            this.worldPosition.getY() + 0.5,
            this.worldPosition.getZ() + 0.5
        ) <= 64.0;
    }
}
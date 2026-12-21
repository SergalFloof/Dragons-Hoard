package dragonshoard.computers.shared.computer.blocks;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.core.terminal.Terminal;
import dragonshoard.computers.shared.common.BlockGeneric;
import dragonshoard.computers.shared.common.IDirectionalTile;
import dragonshoard.computers.shared.common.ITerminal;
import dragonshoard.computers.shared.common.TileGeneric;
import dragonshoard.computers.shared.computer.core.ClientComputer;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.IComputer;
import dragonshoard.computers.shared.computer.core.ServerComputer;
import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.common.IPeripheralItem;
import dragonshoard.computers.shared.util.InputDebugLog;
import dragonshoard.computers.shared.util.DirectionUtil;
import dragonshoard.computers.shared.util.PeripheralUtil;
import dragonshoard.computers.shared.util.RedstoneUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public abstract class TileComputerBase extends TileGeneric
    implements IComputerTile, IDirectionalTile, ITerminal
{
    protected int m_instanceID;
    protected int m_computerID;
    protected String m_label;
    protected boolean m_on;
    protected boolean m_startOn;

    protected TileComputerBase(
        net.minecraft.world.level.block.entity.BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);

        m_instanceID = -1;
        m_computerID = -1;
        m_label = null;
        m_on = false;
        m_startOn = false;
    }

    @Override
    public BlockComputerBase getBlock()
    {
        BlockGeneric block = super.getBlock();

        if (block instanceof BlockComputerBase computerBlock)
        {
            return computerBlock;
        }

        return null;
    }

    protected void unload()
    {
        if (m_instanceID >= 0)
        {
            if (level != null && !level.isClientSide)
            {
                DragonsComputers.serverComputerRegistry.remove(m_instanceID);
            }

            m_instanceID = -1;
        }
    }

    @Override
    public void destroy()
    {
        unload();

        if (level != null)
        {
            for (Direction direction : Direction.values())
            {
                RedstoneUtil.propagateRedstoneOutput(
                    level,
                    getBlockPos(),
                    direction
                );
            }
        }
    }

    @Override
    public void setRemoved()
    {
        unload();
        super.setRemoved();
    }

    public abstract void openGUI(Player player);

    protected boolean canNameWithTag(Player player)
    {
        return false;
    }

    protected boolean onDefaultComputerInteract(Player player)
    {
        if (level != null && !level.isClientSide)
        {
            if (isUsable(player, false))
            {
                ServerComputer computer = createServerComputer();
                computer.turnOn();

                // Update the physical computer screen immediately. Waiting
                // for the next block-entity tick leaves the screen showing
                // its previous state when the GUI is reopened.
                updateComputerBlockState(computer);

                openGUI(player);
            }
        }

        return true;
    }

    @Override
    public boolean onActivate(
        Player player,
        Direction side,
        float hitX,
        float hitY,
        float hitZ
    )
    {
        var currentItem = player.getItemInHand(
            net.minecraft.world.InteractionHand.MAIN_HAND
        );

        // Let modem items reach their BlockItem placement logic instead of
        // opening the computer GUI and consuming the interaction first.
        if (currentItem.getItem() instanceof IPeripheralItem peripheralItem)
        {
            PeripheralType type = peripheralItem.getPeripheralType(currentItem);

            if (type == PeripheralType.WirelessModem
                || type == PeripheralType.WiredModem
                || type == PeripheralType.AdvancedModem)
            {
                return false;
            }
        }

        if (!currentItem.isEmpty()
            && currentItem.is(net.minecraft.world.item.Items.NAME_TAG)
            && canNameWithTag(player))
        {
            if (level != null && !level.isClientSide)
            {
                setLabel(
                    currentItem.hasCustomHoverName()
                        ? currentItem.getHoverName().getString()
                        : null
                );

                currentItem.shrink(1);
            }

            return true;
        }
        else if (!player.isShiftKeyDown())
        {
            return onDefaultComputerInteract(player);
        }

        return false;
    }

    @Override
    public boolean getRedstoneConnectivity(@Nullable Direction side)
    {
        if (side == null)
        {
            return false;
        }

        int localDir = remapLocalSide(
            DirectionUtil.toLocal(this, side.getOpposite())
        );

        return !isRedstoneBlockedOnSide(localDir);
    }

    @Override
    public int getRedstoneOutput(@Nullable Direction side)
    {
        if (side == null)
        {
            return 0;
        }

        int localDir = remapLocalSide(
            DirectionUtil.toLocal(this, side)
        );

        if (!isRedstoneBlockedOnSide(localDir))
        {
            if (level != null && !level.isClientSide)
            {
                ServerComputer computer = getServerComputer();

                if (computer != null)
                {
                    return computer.getRedstoneOutput(localDir);
                }
            }
        }

        return 0;
    }

    @Override
    public boolean getBundledRedstoneConnectivity(
        @Nonnull Direction side
    )
    {
        int localDir = remapLocalSide(
            DirectionUtil.toLocal(this, side)
        );

        return !isRedstoneBlockedOnSide(localDir);
    }

    @Override
    public int getBundledRedstoneOutput(@Nonnull Direction side)
    {
        int localDir = remapLocalSide(
            DirectionUtil.toLocal(this, side)
        );

        if (!isRedstoneBlockedOnSide(localDir))
        {
            if (level != null && !level.isClientSide)
            {
                ServerComputer computer = getServerComputer();

                if (computer != null)
                {
                    return computer.getBundledRedstoneOutput(localDir);
                }
            }
        }

        return 0;
    }

    @Override
    public void onNeighbourChange()
    {
        updateInput();
    }

    @Override
    public void onNeighbourTileEntityChange(@Nonnull BlockPos neighbour)
    {
        updateInput(neighbour);
    }

    public static void tick(
        Level level,
        BlockPos pos,
        BlockState state,
        TileComputerBase computerTile
    )
    {
        computerTile.tick();
    }

    protected void tick()
    {
        if (level == null)
        {
            return;
        }

        if (!level.isClientSide)
        {
            ServerComputer computer = createServerComputer();

            if (computer != null)
            {
                if (m_startOn)
                {
                    computer.turnOn();
                    m_startOn = false;
                }

                computer.keepAlive();

                if (computer.hasOutputChanged())
                {
                    updateOutput();
                }

                m_computerID = computer.getID();
                m_label = computer.getLabel();
                m_on = computer.isOn();

                updateComputerBlockState(computer);
            }
        }
        else
        {
            ClientComputer computer = createClientComputer();

            if (computer != null && computer.hasOutputChanged())
            {
                updateBlock();
            }
        }
    }

    /**
     * Updates the computer's front texture to reflect its current state.
     */
    private void updateComputerBlockState(ServerComputer computer)
    {
        BlockState state = getBlockState();

        if (!(state.getBlock() instanceof BlockComputer)
            || !state.hasProperty(BlockComputer.Properties.STATE))
        {
            return;
        }

        ComputerState computerState;

        if (!computer.isOn())
        {
            computerState = ComputerState.Off;
        }
        else
        {
            // Keep the animated model selected for the whole time the
            // computer is running. The texture's .mcmeta controls the
            // cursor blink frames. Switching between On and Blinking
            // every few ticks restarts the texture animation before it
            // can play smoothly.
            computerState = ComputerState.Blinking;
        }

        if (state.getValue(BlockComputer.Properties.STATE) != computerState)
        {
            setWorldBlockState(
                state.setValue(BlockComputer.Properties.STATE, computerState)
            );
        }
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag tag)
    {
        super.saveAdditional(tag);

        if (m_computerID >= 0)
        {
            tag.putInt("computerID", m_computerID);
        }

        if (m_label != null)
        {
            tag.putString("label", m_label);
        }

        tag.putBoolean("on", m_on);
    }

    @Override
    public void load(@Nonnull CompoundTag tag)
    {
        super.load(tag);

        int id = -1;

        if (tag.contains("computerID"))
        {
            id = tag.getInt("computerID");
        }
        else if (tag.contains("userDir"))
        {
            String userDir = tag.getString("userDir");

            try
            {
                id = Integer.parseInt(userDir);
            }
            catch (NumberFormatException ignored)
            {
                // Ignore badly formatted legacy data.
            }
        }

        m_computerID = id;

        if (tag.contains("label"))
        {
            m_label = tag.getString("label");
        }
        else
        {
            m_label = null;
        }

        m_startOn = tag.getBoolean("on");
        m_on = m_startOn;
    }

    protected boolean isPeripheralBlockedOnSide(int localSide)
    {
        return false;
    }

    protected boolean isRedstoneBlockedOnSide(int localSide)
    {
        return false;
    }

    protected int remapLocalSide(int localSide)
    {
        return localSide;
    }

    private void updateSideInput(
        ServerComputer computer,
        Direction direction,
        BlockPos offset
    )
    {
        Direction offsetSide = direction.getOpposite();

        int localDir = remapLocalSide(
            DirectionUtil.toLocal(this, direction)
        );

        if (!isRedstoneBlockedOnSide(localDir))
        {
            computer.setRedstoneInput(
                localDir,
                RedstoneUtil.getRedstoneOutput(level, offset, offsetSide)
            );

            computer.setBundledRedstoneInput(
                localDir,
                RedstoneUtil.getBundledRedstoneOutput(
                    level,
                    offset,
                    offsetSide
                )
            );
        }

        if (!isPeripheralBlockedOnSide(localDir))
        {
            computer.setPeripheral(
                localDir,
                PeripheralUtil.getPeripheral(level, offset, offsetSide)
            );
        }
    }

    public void updateInput()
    {
        if (level == null || level.isClientSide)
        {
            return;
        }

        ServerComputer computer = getServerComputer();

        if (computer != null)
        {
            BlockPos pos = computer.getPosition();

            for (Direction direction : Direction.values())
            {
                updateSideInput(
                    computer,
                    direction,
                    pos.relative(direction)
                );
            }
        }
    }

    public void updateInput(BlockPos neighbour)
    {
        if (level == null || level.isClientSide)
        {
            return;
        }

        ServerComputer computer = getServerComputer();

        if (computer != null)
        {
            BlockPos pos = computer.getPosition();

            for (Direction direction : Direction.values())
            {
                BlockPos offset = pos.relative(direction);

                if (offset.equals(neighbour))
                {
                    updateSideInput(computer, direction, offset);
                    break;
                }
            }
        }
    }

    public void updateOutput()
    {
        updateBlock();

        if (level != null)
        {
            for (Direction direction : Direction.values())
            {
                RedstoneUtil.propagateRedstoneOutput(
                    level,
                    getBlockPos(),
                    direction
                );
            }
        }
    }

    protected abstract ServerComputer createComputer(
        int instanceID,
        int id
    );

    @Override
    @Nullable
    public Terminal getTerminal()
    {
        IComputer computer = getComputer();
        return computer != null ? computer.getTerminal() : null;
    }
    
    @Override
    public boolean isColour()
    {
        IComputer computer = getComputer();
        return computer != null && computer.isColour();
    }

    @Override
    public void setComputerID(int id)
    {
        if (level != null && !level.isClientSide && m_computerID != id)
        {
            m_computerID = id;

            ServerComputer computer = getServerComputer();

            if (computer != null)
            {
                computer.setID(m_computerID);
            }

            setChanged();
        }
    }

    @Override
    public void setLabel(String label)
    {
        if (level != null && !level.isClientSide)
        {
            createServerComputer().setLabel(label);
        }
    }

    @Override
    public IComputer createComputer()
    {
        if (level == null)
        {
            return null;
        }

        if (level.isClientSide)
        {
            return createClientComputer();
        }

        return createServerComputer();
    }

    @Override
    @Nullable
    public IComputer getComputer()
    {
        if (level == null)
        {
            return null;
        }

        if (level.isClientSide)
        {
            return getClientComputer();
        }

        return getServerComputer();
    }

    @Override
    public ComputerFamily getFamily()
    {
        BlockComputerBase block = getBlock();

        if (block != null && level != null)
        {
            return block.getFamily(level, getBlockPos());
        }

        return ComputerFamily.Normal;
    }

    @Nullable
    public ServerComputer createServerComputer()
    {
        if (level == null || level.isClientSide)
        {
            return null;
        }

        boolean changed = false;

        if (m_instanceID < 0)
        {
            int previousInstanceID = m_instanceID;
            m_instanceID =
                DragonsComputers.serverComputerRegistry.getUnusedInstanceID();

            InputDebugLog.log(
                "SERVER assigned instanceID=" + m_instanceID
                    + " (previous=" + previousInstanceID + ")"
                    + ", computerID=" + m_computerID
                    + ", pos=" + getBlockPos()
            );
            changed = true;
        }

        if (!DragonsComputers.serverComputerRegistry.contains(m_instanceID))
        {
            ServerComputer computer = createComputer(
                m_instanceID,
                m_computerID
            );

            DragonsComputers.serverComputerRegistry.add(
                m_instanceID,
                computer
            );

            changed = true;
        }

        if (changed)
        {
            InputDebugLog.log(
                "SERVER computer registry ready; instanceID=" + m_instanceID
                    + ", computerID=" + m_computerID
                    + ", registered=" + DragonsComputers.serverComputerRegistry.contains(m_instanceID)
                    + ", pos=" + getBlockPos()
            );
            updateBlock();
            updateInput();
        }

        return DragonsComputers.serverComputerRegistry.get(m_instanceID);
    }

    @Nullable
    public ServerComputer getServerComputer()
    {
        if (level != null && !level.isClientSide)
        {
            return DragonsComputers.serverComputerRegistry.get(m_instanceID);
        }

        return null;
    }

    @Nullable
    public ClientComputer createClientComputer()
    {
        InputDebugLog.log(
            "CLIENT createComputer; instanceID=" + m_instanceID
                + ", computerID=" + m_computerID
                + ", level=" + (level == null ? "null" : level.isClientSide ? "client" : "server")
                + ", registryContains=" + (m_instanceID >= 0 && DragonsComputers.clientComputerRegistry.contains(m_instanceID))
                + ", pos=" + getBlockPos()
        );

        if (level != null && level.isClientSide && m_instanceID >= 0)
        {
            if (!DragonsComputers.clientComputerRegistry.contains(m_instanceID))
            {
                DragonsComputers.clientComputerRegistry.add(
                    m_instanceID,
                    new ClientComputer(m_instanceID)
                );
            }

            ClientComputer clientComputer =
                DragonsComputers.clientComputerRegistry.get(m_instanceID);
            InputDebugLog.log(
                "CLIENT createComputer result=" + (clientComputer != null)
                    + ", instanceID=" + m_instanceID
                    + ", pos=" + getBlockPos()
            );
            return clientComputer;
        }

        InputDebugLog.log(
            "CLIENT createComputer FAILED; instanceID=" + m_instanceID
                + ", pos=" + getBlockPos()
        );
        return null;
    }

    @Nullable
    public ClientComputer getClientComputer()
    {
        if (level != null && level.isClientSide)
        {
            return DragonsComputers.clientComputerRegistry.get(m_instanceID);
        }

        return null;
    }

    @Override
    public void writeDescription(@Nonnull CompoundTag tag)
    {
        super.writeDescription(tag);

        ServerComputer computer = createServerComputer();

        if (computer != null)
        {
            tag.putInt("instanceID", computer.getInstanceID());
        }
    }

    @Override
    public void readDescription(@Nonnull CompoundTag tag)
    {
        super.readDescription(tag);

        // A missing instanceID must not be read as zero. Zero is a valid
        // runtime ID, and assigning it by default makes every computer
        // whose first update omits this field point at the same instance.
        if (tag.contains("instanceID"))
        {
            int previousInstanceID = m_instanceID;
            m_instanceID = tag.getInt("instanceID");
            InputDebugLog.log(
                (level != null && level.isClientSide ? "CLIENT" : "SERVER")
                    + " readDescription instanceID=" + m_instanceID
                    + " (previous=" + previousInstanceID + ")"
                    + ", computerID=" + m_computerID
                    + ", pos=" + getBlockPos()
            );
        }
        else if (level != null && level.isClientSide && m_instanceID < 0)
        {
            // The initial block-entity update may arrive before the server
            // has assigned an instance. Ask for a fresh update containing it.
            InputDebugLog.log(
                "CLIENT readDescription missing instanceID; requesting update"
                    + ", computerID=" + m_computerID
                    + ", pos=" + getBlockPos()
            );
            requestTileEntityUpdate();
        }
    }

    protected void transferStateFrom(TileComputerBase copy)
    {
        if (copy.m_computerID != m_computerID
            || copy.m_instanceID != m_instanceID)
        {
            unload();

            m_instanceID = copy.m_instanceID;
            m_computerID = copy.m_computerID;
            m_label = copy.m_label;
            m_on = copy.m_on;
            m_startOn = copy.m_startOn;

            updateBlock();
        }

        copy.m_instanceID = -1;
    }
}
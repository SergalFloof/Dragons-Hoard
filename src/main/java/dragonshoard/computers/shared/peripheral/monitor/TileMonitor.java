package dragonshoard.computers.shared.peripheral.monitor;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.core.terminal.Terminal;
import dragonshoard.computers.shared.common.ClientTerminal;
import dragonshoard.computers.shared.common.ITerminal;
import dragonshoard.computers.shared.common.ITerminalTile;
import dragonshoard.computers.shared.common.ServerTerminal;
import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.common.BlockPeripheral;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

public class TileMonitor extends TilePeripheralBase implements ITerminalTile
{
    public static final double RENDER_BORDER = 2.0 / 16.0;
    public static final double RENDER_MARGIN = 0.5 / 16.0;
    public static final double RENDER_PIXEL_SCALE = 1.0 / 64.0;

    private static final int MAX_WIDTH = 8;
    private static final int MAX_HEIGHT = 6;

    private ServerTerminal m_serverTerminal;
    private ClientTerminal m_clientTerminal;

    // Cached on the server thread so peripheral coroutines never access the world.
    @Nullable
    private volatile TileMonitor m_originMonitor;
    private final Set<IComputerAccess> m_computers;

    public long m_lastRenderFrame = -1;
    public int m_renderDisplayList = -1;

    private boolean m_destroyed;
    private boolean m_ignoreMe;
    private boolean m_changed;

    private int m_textScale;
    private int m_width;
    private int m_height;
    private int m_xIndex;
    private int m_yIndex;

    private int m_dir;
    private boolean m_sizeChangedQueued;

    public TileMonitor(
        BlockEntityType<?> type,
        BlockPos pos,
        net.minecraft.world.level.block.state.BlockState state
    )
    {
        super(type, pos, state);

        m_computers = new HashSet<>();

        m_destroyed = false;
        m_ignoreMe = false;
        m_textScale = 2;

        m_width = 1;
        m_height = 1;
        m_xIndex = 0;
        m_yIndex = 0;
        m_changed = false;

        // A newly placed monitor is its own origin until it joins a multiblock.
        // expand() may run before the first server tick populates this cache.
        m_originMonitor = this;

        m_dir = 2;
    }

    @Override
    public void destroy()
    {
        if (!m_destroyed)
        {
            m_destroyed = true;

            if (level != null && !level.isClientSide)
            {
                contractNeighbours();
            }
        }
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
        if (!player.isShiftKeyDown() && getFront() == side)
        {
            if (level != null && !level.isClientSide)
            {
                monitorTouched(hitX, hitY, hitZ);
            }

            return true;
        }

        return false;
    }

    // NBT

    @Override
    public void load(@Nonnull CompoundTag tag)
    {
        super.load(tag);

        m_xIndex = tag.getInt("xIndex");
        m_yIndex = tag.getInt("yIndex");
        m_width = tag.getInt("width");
        m_height = tag.getInt("height");
        m_dir = tag.getInt("dir");
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag tag)
    {
        super.saveAdditional(tag);

        tag.putInt("xIndex", m_xIndex);
        tag.putInt("yIndex", m_yIndex);
        tag.putInt("width", m_width);
        tag.putInt("height", m_height);
        tag.putInt("dir", m_dir);
    }

    // Tick

    @Override
    public void update()
    {
        super.update();

        if (level == null || level.isClientSide)
        {
            return;
        }

        // Resolve the multiblock origin on the server thread. ComputerCraft
        // peripheral methods may run on coroutine threads, where Level block
        // entity lookups are not safe.
        TileMonitor origin = getNeighbour(0, 0);
        if (origin != null)
        {
            m_originMonitor = origin;
        }

        if (m_sizeChangedQueued)
        {
            for (IComputerAccess computer : m_computers)
            {
                computer.queueEvent(
                    "monitor_resize",
                    new Object[] { computer.getAttachmentName() }
                );
            }

            m_sizeChangedQueued = false;
        }

        if (m_serverTerminal != null)
        {
            m_serverTerminal.update();

            if (m_serverTerminal.hasTerminalChanged())
            {
                updateBlock();
            }
        }

        if (m_clientTerminal != null)
        {
            m_clientTerminal.update();
        }
    }

    public boolean pollChanged()
    {
        if (m_changed)
        {
            m_changed = false;
            return true;
        }

        return false;
    }

    // Peripheral

    @Override
    public IPeripheral getPeripheral(Direction side)
    {
        return new MonitorPeripheral(this);
    }

    public void setTextScale(int scale)
    {
        TileMonitor origin = getOrigin();

        if (origin != null)
        {
            synchronized (origin)
            {
                if (origin.m_textScale != scale)
                {
                    origin.m_textScale = scale;
                    origin.rebuildTerminal();
                    origin.updateBlock();
                }
            }
        }
    }

    // Networking

    @Override
    protected void writeDescription(@Nonnull CompoundTag tag)
    {
        super.writeDescription(tag);

        tag.putInt("xIndex", m_xIndex);
        tag.putInt("yIndex", m_yIndex);
        tag.putInt("width", m_width);
        tag.putInt("height", m_height);
        tag.putInt("textScale", m_textScale);
        tag.putInt("monitorDir", m_dir);

        ServerTerminal serverTerminal = getLocalServerTerminal();
        serverTerminal.writeDescription(tag);

        Terminal terminal = serverTerminal.getTerminal();
        DragonsComputers.log.info(
            "Monitor sync SEND at {}: terminal={}, firstLine={}",
            getBlockPos(),
            terminal != null,
            terminal == null ? "<null>" : terminal.getLine(0).toString()
        );
    }

    @Override
    protected final void readDescription(@Nonnull CompoundTag tag)
    {
        super.readDescription(tag);

        int oldXIndex = m_xIndex;
        int oldYIndex = m_yIndex;
        int oldWidth = m_width;
        int oldHeight = m_height;
        int oldTextScale = m_textScale;
        int oldDir = m_dir;

        m_xIndex = tag.getInt("xIndex");
        m_yIndex = tag.getInt("yIndex");
        m_width = tag.getInt("width");
        m_height = tag.getInt("height");
        m_textScale = tag.getInt("textScale");
        m_dir = tag.getInt("monitorDir");

        ClientTerminal clientTerminal = getLocalClientTerminal();
        clientTerminal.readDescription(tag);

        Terminal terminal = clientTerminal.getTerminal();
        DragonsComputers.log.info(
            "Monitor sync RECEIVE at {}: hasTerminalTag={}, terminal={}, firstLine={}",
            getBlockPos(),
            tag.contains("terminal", CompoundTag.TAG_COMPOUND),
            terminal != null,
            terminal == null ? "<null>" : terminal.getLine(0).toString()
        );

        m_changed = true;

        if (oldXIndex != m_xIndex ||
            oldYIndex != m_yIndex ||
            oldWidth != m_width ||
            oldHeight != m_height ||
            oldTextScale != m_textScale ||
            oldDir != m_dir)
        {
            updateBlock();
        }
    }

    // Terminal

    @Override
    @Nullable
    public Terminal getTerminal()
    {
        TileMonitor origin = getOrigin();

        // A standalone monitor is its own origin. If a multiblock has become
        // temporarily inconsistent while its neighbours are being updated,
        // do not let peripheral calls receive a null terminal.
        if (origin == null)
        {
            origin = this;
        }

        // A peripheral may have initialized a standalone terminal before
        // this monitor joined a multiblock. Move that terminal to the newly
        // established origin so the renderer and peripheral share one owner.
        if (origin != this && m_serverTerminal != null)
        {
            ServerTerminal localTerminal = getLocalServerTerminal();
            ServerTerminal originTerminal = origin.getLocalServerTerminal();

            if (localTerminal.getTerminal() != null &&
                originTerminal.getTerminal() == null)
            {
                localTerminal.moveTo(originTerminal);
                origin.updateBlock();
            }
        }

        // Peripheral methods execute against the server terminal. The client
        // terminal may legitimately be null until its first description packet.
        ServerTerminal serverTerminal = origin.getLocalServerTerminal();

        if (serverTerminal.getTerminal() == null)
        {
            origin.rebuildTerminal();
        }

        // Keep the peripheral contract non-null even if a resize/rebuild was
        // interrupted by a monitor layout update.
        if (serverTerminal.getTerminal() == null)
        {
            serverTerminal.resize(
                Math.max(1, origin.m_width),
                Math.max(1, origin.m_height)
            );
        }

        return serverTerminal.getTerminal();
    }

    public ITerminal getLocalTerminal()
    {
        if (level != null && !level.isClientSide)
        {
            return getLocalServerTerminal();
        }

        return getLocalClientTerminal();
    }

    private ServerTerminal getLocalServerTerminal()
    {
        if (m_serverTerminal == null)
        {
            m_serverTerminal = new ServerTerminal(
                getPeripheralType() == PeripheralType.AdvancedMonitor
            );
        }

        return m_serverTerminal;
    }

    private ClientTerminal getLocalClientTerminal()
    {
        if (m_clientTerminal == null)
        {
            m_clientTerminal = new ClientTerminal(
                getPeripheralType() == PeripheralType.AdvancedMonitor
            );
        }

        return m_clientTerminal;
    }
    
    public ClientTerminal getClientTerminal()
    {
        return getLocalClientTerminal();
    }

    // Sizing

    public double getTextScale()
    {
        return (double) m_textScale * 0.5;
    }

    private void rebuildTerminal()
    {
        // The terminal is created here, so do not require getTerminal()
        // to return a value before its first initialization.
        ServerTerminal serverTerminal = getLocalServerTerminal();
        Terminal oldTerm = serverTerminal.getTerminal();

        int oldWidth = oldTerm != null ? oldTerm.getWidth() : -1;
        int oldHeight = oldTerm != null ? oldTerm.getHeight() : -1;

        double textScale = getTextScale();

        int termWidth = (int) Math.max(
            Math.round(
                ((double) m_width -
                    2.0 * (RENDER_BORDER + RENDER_MARGIN)) /
                    (textScale * 6.0 * RENDER_PIXEL_SCALE)
            ),
            1.0
        );

        int termHeight = (int) Math.max(
            Math.round(
                ((double) m_height -
                    2.0 * (RENDER_BORDER + RENDER_MARGIN)) /
                    (textScale * 9.0 * RENDER_PIXEL_SCALE)
            ),
            1.0
        );

        serverTerminal.resize(termWidth, termHeight);

        if (oldWidth != termWidth || oldHeight != termHeight)
        {
            Terminal resizedTerminal = serverTerminal.getTerminal();

            if (resizedTerminal != null)
            {
                resizedTerminal.clear();
            }

            for (int y = 0; y < m_height; ++y)
            {
                for (int x = 0; x < m_width; ++x)
                {
                    TileMonitor monitor = getNeighbour(x, y);

                    if (monitor != null)
                    {
                        monitor.queueSizeChangedEvent();
                    }
                }
            }
        }
    }

    private void destroyTerminal()
    {
        getLocalServerTerminal().delete();
    }

    // Direction

    @Override
    public Direction getDirection()
    {
        switch (getDir() % 6)
        {
            case 2:
                return Direction.NORTH;
            case 3:
                return Direction.SOUTH;
            case 4:
                return Direction.WEST;
            case 5:
                return Direction.EAST;
            default:
                return Direction.NORTH;
        }
    }

    public int getDir()
    {
        return m_dir;
    }

    public void setDir(int dir)
    {
        m_dir = dir;
        m_changed = true;
        setChanged();

        BlockState state = getBlockState();

        if (state.hasProperty(BlockPeripheral.Properties.FACING))
        {
            setWorldBlockState(
                state.setValue(
                    BlockPeripheral.Properties.FACING,
                    getDirection()
                )
            );
        }
    }

    public Direction getFront()
    {
        if (m_dir <= 5)
        {
            return Direction.from3DDataValue(m_dir);
        }

        return m_dir <= 11 ? Direction.DOWN : Direction.UP;
    }

    public Direction getRight()
    {
        switch (getDir() % 6)
        {
            case 2:
                return Direction.WEST;
            case 3:
                return Direction.EAST;
            case 4:
                return Direction.SOUTH;
            case 5:
                return Direction.NORTH;
            default:
                return Direction.WEST;
        }
    }

    private Direction getDown()
    {
        int dir = getDir();

        if (dir <= 5)
        {
            return Direction.UP;
        }

        switch (dir)
        {
            case 8:
                return Direction.NORTH;
            case 9:
                return Direction.SOUTH;
            case 10:
                return Direction.WEST;
            case 11:
                return Direction.EAST;

            case 14:
                return Direction.SOUTH;
            case 15:
                return Direction.NORTH;
            case 16:
                return Direction.EAST;
            case 17:
                return Direction.WEST;

            default:
                return Direction.NORTH;
        }
    }

    public int getWidth()
    {
        return m_width;
    }

    public int getHeight()
    {
        return m_height;
    }

    public int getXIndex()
    {
        return m_xIndex;
    }

    public int getYIndex()
    {
        return m_yIndex;
    }

    // Neighbour lookup

    @Nullable
    private TileMonitor getSimilarMonitorAt(BlockPos pos)
    {
        if (pos.equals(getBlockPos()))
        {
            return this;
        }

        Level world = level;

        if (world == null ||
            pos.getY() < world.getMinBuildHeight() ||
            pos.getY() >= world.getMaxBuildHeight() ||
            !world.hasChunkAt(pos))
        {
            return null;
        }

        if (world.getBlockEntity(pos) instanceof TileMonitor monitor)
        {
            if (monitor.getDir() == getDir() &&
                monitor.getLocalTerminal().isColour() ==
                    getLocalTerminal().isColour() &&
                !monitor.m_destroyed &&
                !monitor.m_ignoreMe)
            {
                return monitor;
            }
        }

        return null;
    }

    @Nullable
    private TileMonitor getNeighbour(int x, int y)
    {
        BlockPos pos = getBlockPos();

        Direction right = getRight();
        Direction down = getDown();

        int xOffset = -m_xIndex + x;
        int yOffset = -m_yIndex + y;

        return getSimilarMonitorAt(
            pos.relative(right, xOffset).relative(down, yOffset)
        );
    }

    @Nullable
    public TileMonitor getOrigin()
    {
        if (level != null && !level.isClientSide)
        {
            TileMonitor origin = m_originMonitor;
            return origin != null ? origin : null;
        }

        return getNeighbour(0, 0);
    }

    // Monitor layout

    private void resize(int width, int height)
    {
        BlockPos pos = getBlockPos();

        Direction right = getRight();
        Direction down = getDown();

        for (int y = 0; y < height; ++y)
        {
            for (int x = 0; x < width; ++x)
            {
                TileMonitor monitor = getSimilarMonitorAt(
                    pos.relative(right, x).relative(down, y)
                );

                if (monitor != null)
                {
                    monitor.m_xIndex = x;
                    monitor.m_yIndex = y;
                    monitor.m_width = width;
                    monitor.m_height = height;
                    monitor.m_originMonitor = this;

                    monitor.updateMonitorBlockState();
                    monitor.updateBlock();

                    if (x != 0 || y != 0)
                    {
                        monitor.destroyTerminal();
                    }
                }
            }
        }

        rebuildTerminal();
    }

    private void updateMonitorBlockState()
    {
        if (level == null || level.isClientSide)
        {
            return;
        }

        BlockState state = getBlockState();

        if (state.getBlock() instanceof BlockPeripheral block)
        {
            BlockState visualState = block.getVisualState(
                state,
                level,
                getBlockPos()
            );

            if (!visualState.equals(state))
            {
                setWorldBlockState(visualState);
            }
        }
    }

    private boolean mergeLeft()
    {
        TileMonitor left = getNeighbour(-1, 0);

        if (left != null &&
            left.m_yIndex == 0 &&
            left.m_height == m_height)
        {
            int width = left.m_width + m_width;

            if (width <= MAX_WIDTH)
            {
                TileMonitor origin = left.getOrigin();

                if (origin != null)
                {
                    origin.resize(width, m_height);
                }

                left.expand();
                return true;
            }
        }

        return false;
    }

    private boolean mergeRight()
    {
        TileMonitor right = getNeighbour(m_width, 0);

        if (right != null &&
            right.m_yIndex == 0 &&
            right.m_height == m_height)
        {
            int width = m_width + right.m_width;

            if (width <= MAX_WIDTH)
            {
                TileMonitor origin = getOrigin();

                if (origin != null)
                {
                    origin.resize(width, m_height);
                }

                expand();
                return true;
            }
        }

        return false;
    }

    private boolean mergeUp()
    {
        TileMonitor above = getNeighbour(0, m_height);

        if (above != null &&
            above.m_xIndex == 0 &&
            above.m_width == m_width)
        {
            int height = above.m_height + m_height;

            if (height <= MAX_HEIGHT)
            {
                TileMonitor origin = getOrigin();

                if (origin != null)
                {
                    origin.resize(m_width, height);
                }

                expand();
                return true;
            }
        }

        return false;
    }

    private boolean mergeDown()
    {
        TileMonitor below = getNeighbour(0, -1);

        if (below != null &&
            below.m_xIndex == 0 &&
            below.m_width == m_width)
        {
            int height = m_height + below.m_height;

            if (height <= MAX_HEIGHT)
            {
                TileMonitor origin = below.getOrigin();

                if (origin != null)
                {
                    origin.resize(m_width, height);
                }

                below.expand();
                return true;
            }
        }

        return false;
    }

    public void expand()
    {
        while (mergeLeft() || mergeRight() || mergeUp() || mergeDown())
        {
        }
    }

    public void contractNeighbours()
    {
        m_ignoreMe = true;

        if (m_xIndex > 0)
        {
            TileMonitor left = getNeighbour(m_xIndex - 1, m_yIndex);

            if (left != null)
            {
                left.contract();
            }
        }

        if (m_xIndex + 1 < m_width)
        {
            TileMonitor right = getNeighbour(m_xIndex + 1, m_yIndex);

            if (right != null)
            {
                right.contract();
            }
        }

        if (m_yIndex > 0)
        {
            TileMonitor below = getNeighbour(m_xIndex, m_yIndex - 1);

            if (below != null)
            {
                below.contract();
            }
        }

        if (m_yIndex + 1 < m_height)
        {
            TileMonitor above = getNeighbour(m_xIndex, m_yIndex + 1);

            if (above != null)
            {
                above.contract();
            }
        }

        m_ignoreMe = false;
    }

    public void contract()
    {
        int height = m_height;
        int width = m_width;

        TileMonitor origin = getOrigin();

        if (origin == null)
        {
            TileMonitor right = null;
            TileMonitor below = null;

            if (width > 1)
            {
                right = getNeighbour(1, 0);
            }

            if (height > 1)
            {
                below = getNeighbour(0, 1);
            }

            if (right != null)
            {
                right.resize(width - 1, 1);
            }

            if (below != null)
            {
                below.resize(width, height - 1);
            }

            if (right != null)
            {
                right.expand();
            }

            if (below != null)
            {
                below.expand();
            }

            return;
        }

        for (int y = 0; y < height; ++y)
        {
            for (int x = 0; x < width; ++x)
            {
                TileMonitor monitor = origin.getNeighbour(x, y);

                if (monitor == null)
                {
                    TileMonitor above = null;
                    TileMonitor left = null;
                    TileMonitor right = null;
                    TileMonitor below = null;

                    if (y > 0)
                    {
                        above = origin;
                        above.resize(width, y);
                    }

                    if (x > 0)
                    {
                        left = origin.getNeighbour(0, y);

                        if (left != null)
                        {
                            left.resize(x, 1);
                        }
                    }

                    if (x + 1 < width)
                    {
                        right = origin.getNeighbour(x + 1, y);

                        if (right != null)
                        {
                            right.resize(width - (x + 1), 1);
                        }
                    }

                    if (y + 1 < height)
                    {
                        below = origin.getNeighbour(0, y + 1);

                        if (below != null)
                        {
                            below.resize(width, height - (y + 1));
                        }
                    }

                    if (above != null)
                    {
                        above.expand();
                    }

                    if (left != null)
                    {
                        left.expand();
                    }

                    if (right != null)
                    {
                        right.expand();
                    }

                    if (below != null)
                    {
                        below.expand();
                    }

                    return;
                }
            }
        }
    }

    // Touch input

    public void monitorTouched(float xPos, float yPos, float zPos)
    {
        XYPair pair = convertToXY(xPos, yPos, zPos, getDir());

        pair = new XYPair(
            pair.x + m_xIndex,
            pair.y + m_height - m_yIndex - 1
        );

        if (pair.x > m_width - RENDER_BORDER ||
            pair.y > m_height - RENDER_BORDER ||
            pair.x < RENDER_BORDER ||
            pair.y < RENDER_BORDER)
        {
            return;
        }

        TileMonitor origin = getOrigin();

        if (origin == null)
        {
            return;
        }

        ITerminal terminalWrapper = origin.getLocalTerminal();

        if (terminalWrapper == null || !terminalWrapper.isColour())
        {
            return;
        }

        Terminal originTerminal = terminalWrapper.getTerminal();

        if (originTerminal == null)
        {
            return;
        }

        double xCharWidth =
            (m_width - (RENDER_BORDER + RENDER_MARGIN) * 2.0) /
                (double) originTerminal.getWidth();

        double yCharHeight =
            (m_height - (RENDER_BORDER + RENDER_MARGIN) * 2.0) /
                (double) originTerminal.getHeight();

        int xCharPos = (int) Math.min(
            originTerminal.getWidth(),
            Math.max(
                ((pair.x - RENDER_BORDER - RENDER_MARGIN) / xCharWidth) + 1.0,
                1.0
            )
        );

        int yCharPos = (int) Math.min(
            originTerminal.getHeight(),
            Math.max(
                ((pair.y - RENDER_BORDER - RENDER_MARGIN) / yCharHeight) + 1.0,
                1.0
            )
        );

        for (int y = 0; y < m_height; ++y)
        {
            for (int x = 0; x < m_width; ++x)
            {
                TileMonitor monitor = getNeighbour(x, y);

                if (monitor != null)
                {
                    monitor.queueTouchEvent(xCharPos, yCharPos);
                }
            }
        }
    }

    private void queueTouchEvent(int xCharPos, int yCharPos)
    {
        for (IComputerAccess computer : m_computers)
        {
            computer.queueEvent(
                "monitor_touch",
                new Object[]
                {
                    computer.getAttachmentName(),
                    xCharPos,
                    yCharPos
                }
            );
        }
    }

    private void queueSizeChangedEvent()
    {
        m_sizeChangedQueued = true;
    }

    private XYPair convertToXY(
        float xPos,
        float yPos,
        float zPos,
        int side)
    {
        switch (side)
        {
            case 2:
                return new XYPair(1 - xPos, 1 - yPos);
            case 3:
                return new XYPair(xPos, 1 - yPos);
            case 4:
                return new XYPair(zPos, 1 - yPos);
            case 5:
                return new XYPair(1 - zPos, 1 - yPos);
            case 8:
                return new XYPair(1 - xPos, zPos);
            case 9:
                return new XYPair(xPos, 1 - zPos);
            case 10:
                return new XYPair(zPos, xPos);
            case 11:
                return new XYPair(1 - zPos, 1 - xPos);
            case 14:
                return new XYPair(1 - xPos, 1 - zPos);
            case 15:
                return new XYPair(xPos, zPos);
            case 16:
                return new XYPair(zPos, 1 - xPos);
            case 17:
                return new XYPair(1 - zPos, xPos);
            default:
                return new XYPair(xPos, zPos);
        }
    }

    // Computer attachment

    public void addComputer(IComputerAccess computer)
    {
        synchronized (this)
        {
            if (m_computers.isEmpty())
            {
                TileMonitor origin = getOrigin();

                if (origin != null)
                {
                    origin.rebuildTerminal();
                }
            }

            m_computers.add(computer);
        }
    }

    public void removeComputer(IComputerAccess computer)
    {
        synchronized (this)
        {
            m_computers.remove(computer);
        }
    }

    public static class XYPair
    {
        public final float x;
        public final float y;

        private XYPair(float x, float y)
        {
            this.x = x;
            this.y = y;
        }
    }

    // Rendering bounds

    @Override
    @Nonnull
    public AABB getRenderBoundingBox()
    {
        TileMonitor start = getNeighbour(0, 0);
        TileMonitor end = getNeighbour(m_width - 1, m_height - 1);

        if (start != null && end != null)
        {
            BlockPos startPos = start.getBlockPos();
            BlockPos endPos = end.getBlockPos();

            int minX = Math.min(startPos.getX(), endPos.getX());
            int minY = Math.min(startPos.getY(), endPos.getY());
            int minZ = Math.min(startPos.getZ(), endPos.getZ());

            int maxX = Math.max(startPos.getX(), endPos.getX()) + 1;
            int maxY = Math.max(startPos.getY(), endPos.getY()) + 1;
            int maxZ = Math.max(startPos.getZ(), endPos.getZ()) + 1;

            return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        }

        BlockPos pos = getBlockPos();

        return new AABB(
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            pos.getX() + 1,
            pos.getY() + 1,
            pos.getZ() + 1
        );
    }
}

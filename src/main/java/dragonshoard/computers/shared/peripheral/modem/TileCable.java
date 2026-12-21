package dragonshoard.computers.shared.peripheral.modem;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.filesystem.IWritableMount;
import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.network.IPacketNetwork;
import dragonshoard.computers.api.network.IPacketReceiver;
import dragonshoard.computers.api.network.Packet;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.common.BlockGeneric;
import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.common.BlockCable;
import dragonshoard.computers.shared.peripheral.common.BlockCableModemVariant;
import dragonshoard.computers.shared.peripheral.common.PeripheralItemFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.io.File;
import java.util.*;
import static dragonshoard.computers.core.apis.ArgumentHelper.getString;
import dragonshoard.computers.shared.util.IDAssigner;
import dragonshoard.computers.shared.util.PeripheralUtil;

public class TileCable extends TileModemBase
    implements IPacketNetwork
{
    private static final double MIN = 0.375;
    private static final double MAX = 1.0 - MIN;

    private static final AABB BOX_CENTRE =
        new AABB(MIN, MIN, MIN, MAX, MAX, MAX);

    private static final AABB[] BOXES =
    {
        new AABB(MIN, 0, MIN, MAX, MIN, MAX),
        new AABB(MIN, MAX, MIN, MAX, 1, MAX),
        new AABB(MIN, MIN, 0, MAX, MAX, MIN),
        new AABB(MIN, MIN, MAX, MAX, MAX, 1),
        new AABB(0, MIN, MIN, MIN, MAX, MAX),
        new AABB(MAX, MIN, MIN, 1, MAX, MAX)
    };

    private static class Peripheral extends ModemPeripheral
    {
        private final TileCable m_entity;

        public Peripheral(TileCable entity)
        {
            m_entity = entity;
        }

        @Override
        public boolean isInterdimensional()
        {
            return false;
        }

        @Override
        public double getRange()
        {
            return 256.0;
        }

        @Override
        protected IPacketNetwork getNetwork()
        {
            return m_entity;
        }

        @Nonnull
        @Override
        public Level getWorld()
        {
            return m_entity.getLevel();
        }

        @Nonnull
        @Override
        public Vec3 getPosition()
        {
            Direction direction = m_entity.getDirection();
            BlockPos pos = m_entity.getBlockPos().relative(direction);

            return new Vec3(
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5
            );
        }
        
        @Override
        public boolean equals(@Nullable IPeripheral other)
        {
            return other instanceof Peripheral
                && ((Peripheral) other).m_entity == m_entity;
        }

        @Nonnull
        @Override
        public String[] getMethodNames()
        {
            String[] methods = super.getMethodNames();
            String[] remoteMethods = Arrays.copyOf(methods, methods.length + 5);
            remoteMethods[methods.length] = "getNamesRemote";
            remoteMethods[methods.length + 1] = "isPresentRemote";
            remoteMethods[methods.length + 2] = "getTypeRemote";
            remoteMethods[methods.length + 3] = "getMethodsRemote";
            remoteMethods[methods.length + 4] = "callRemote";
            return remoteMethods;
        }

        @Override
        public Object[] callMethod(
            @Nonnull IComputerAccess computer,
            @Nonnull ILuaContext context,
            int method,
            @Nonnull Object[] arguments
        ) throws LuaException, InterruptedException
        {
            String[] methods = super.getMethodNames();

            switch (method - methods.length)
            {
                case 0:
                {
                    synchronized (m_entity.m_peripheralsByName)
                    {
                        Map<Object, Object> names = new HashMap<>();
                        int index = 1;

                        for (String name : m_entity.m_peripheralWrappersByName.keySet())
                        {
                            names.put(index++, name);
                        }

                        return new Object[] { names };
                    }
                }

                case 1:
                {
                    return new Object[] {
                        m_entity.getTypeRemote(getString(arguments, 0)) != null
                    };
                }

                case 2:
                {
                    String type = m_entity.getTypeRemote(getString(arguments, 0));
                    return type == null ? null : new Object[] { type };
                }

                case 3:
                {
                    String[] remoteMethods =
                        m_entity.getMethodNamesRemote(getString(arguments, 0));

                    if (remoteMethods == null)
                    {
                        return null;
                    }

                    Map<Object, Object> names = new HashMap<>();

                    for (int i = 0; i < remoteMethods.length; i++)
                    {
                        names.put(i + 1, remoteMethods[i]);
                    }

                    return new Object[] { names };
                }

                case 4:
                {
                    String remoteName = getString(arguments, 0);
                    String methodName = getString(arguments, 1);
                    Object[] methodArguments =
                        Arrays.copyOfRange(arguments, 2, arguments.length);

                    return m_entity.callMethodRemote(
                        remoteName,
                        context,
                        methodName,
                        methodArguments
                    );
                }

                default:
                    return super.callMethod(computer, context, method, arguments);
            }
        }

        @Override
        public void attach(@Nonnull IComputerAccess computer)
        {
            super.attach(computer);

            synchronized (m_entity.m_peripheralsByName)
            {
                for (Map.Entry<String, IPeripheral> entry
                    : m_entity.m_peripheralsByName.entrySet())
                {
                    if (entry.getValue() != null)
                    {
                        m_entity.attachPeripheral(entry.getKey(), entry.getValue());
                    }
                }
            }
        }

        @Override
        public synchronized void detach(@Nonnull IComputerAccess computer)
        {
            synchronized (m_entity.m_peripheralsByName)
            {
                for (String name : new ArrayList<>(m_entity.m_peripheralsByName.keySet()))
                {
                    m_entity.detachPeripheral(name);
                }
            }

            super.detach(computer);
        }
    }

    private static int s_nextUniqueSearchID = 1;

    private final Set<IPacketReceiver> m_receivers;
    private final Queue<PacketWrapper> m_transmitQueue;

    private boolean m_peripheralAccessAllowed;
    private int m_attachedPeripheralID;

    private final Map<String, IPeripheral> m_peripheralsByName;
    private final Map<String, RemotePeripheralWrapper> m_peripheralWrappersByName;

    private boolean m_peripheralsKnown;
    private boolean m_destroyed;

    private int m_lastSearchID;

    public TileCable(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);

        m_receivers = new HashSet<>();
        m_transmitQueue = new LinkedList<>();

        m_peripheralAccessAllowed = false;
        m_attachedPeripheralID = -1;

        m_peripheralsByName = new HashMap<>();
        m_peripheralWrappersByName = new HashMap<>();

        m_peripheralsKnown = false;
        m_destroyed = false;

        m_lastSearchID = 0;
    }

    @Override
    protected ModemPeripheral createPeripheral()
    {
        return new Peripheral(this);
    }

    @Override
    public void onLoad()
    {
        super.onLoad();
        networkChanged();
    }

    @Override
    public void getDroppedItems(@Nonnull List<ItemStack> drops, boolean creative)
    {
        if (creative)
        {
            return;
        }

        PeripheralType type = getPeripheralType();

        if (type == PeripheralType.Cable || type == PeripheralType.WiredModem)
        {
            drops.add(PeripheralItemFactory.create(type, getLabel(), 1));
        }
        else if (type == PeripheralType.WiredModemWithCable)
        {
            drops.add(PeripheralItemFactory.create(PeripheralType.WiredModem, getLabel(), 1));
            drops.add(PeripheralItemFactory.create(PeripheralType.Cable, null, 1));
        }
    }

    @Nullable
    @Override
    public ItemStack getPickedItem()
    {
        if (getPeripheralType() == PeripheralType.WiredModemWithCable)
        {
            return PeripheralItemFactory.create(PeripheralType.WiredModem, getLabel(), 1);
        }

        return super.getPickedItem();
    }

    @Override
    public void onNeighbourChange()
    {
        Level level = getLevel();

        if (level == null)
        {
            return;
        }

        PeripheralType type = getPeripheralType();

        if (type == PeripheralType.Cable)
        {
            return;
        }

        Direction direction = getDirection();
        BlockPos supportPos = getBlockPos().relative(direction);

        if (level.getBlockState(supportPos).isFaceSturdy(
            level,
            supportPos,
            direction.getOpposite()
        ))
        {
            return;
        }

        if (type == PeripheralType.WiredModem)
        {
            BlockGeneric block = getBlock();

            if (block != null)
            {
                block.dropAllItems(level, getBlockPos(), false);
            }

            level.removeBlock(getBlockPos(), false);
        }
        else
        {
            BlockGeneric block = getBlock();

            if (block != null)
            {
                block.dropItem(
                    level,
                    getBlockPos(),
                    PeripheralItemFactory.create(
                        PeripheralType.WiredModem,
                        getLabel(),
                        1
                    )
                );
            }

            setLabel(null);
            m_peripheralAccessAllowed = false;
            setWorldBlockState(
                getBlockState().setValue(
                    BlockCable.Properties.MODEM,
                    BlockCableModemVariant.None
                )
            );
            updateAnim();
            networkChanged();
        }
    }

    private AABB getModemBounds()
    {
        return super.getBounds();
    }

    private AABB getCableBounds()
    {
        double minX = MIN;
        double minY = MIN;
        double minZ = MIN;
        double maxX = MAX;
        double maxY = MAX;
        double maxZ = MAX;

        BlockPos pos = getBlockPos();
        Level level = getLevel();

        if (level != null)
        {
            if (BlockCable.isCable(level, pos.west())) minX = 0.0;
            if (BlockCable.isCable(level, pos.east())) maxX = 1.0;
            if (BlockCable.isCable(level, pos.below())) minY = 0.0;
            if (BlockCable.isCable(level, pos.above())) maxY = 1.0;
            if (BlockCable.isCable(level, pos.north())) minZ = 0.0;
            if (BlockCable.isCable(level, pos.south())) maxZ = 1.0;
        }

        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Nonnull
    @Override
    public AABB getBounds()
    {
        switch (getPeripheralType())
        {
            case Cable:
                return getCableBounds();

            case WiredModemWithCable:
                return getModemBounds().minmax(getCableBounds());

            case WiredModem:
            default:
                return getModemBounds();
        }
    }

    @Override
    public void getCollisionBounds(@Nonnull List<AABB> bounds)
    {
        PeripheralType type = getPeripheralType();

        if (type == PeripheralType.WiredModem
            || type == PeripheralType.WiredModemWithCable)
        {
            bounds.add(getModemBounds());
        }

        if (type == PeripheralType.Cable
            || type == PeripheralType.WiredModemWithCable)
        {
            bounds.add(BOX_CENTRE);

            Level level = getLevel();

            if (level != null)
            {
                BlockPos pos = getBlockPos();

                for (Direction direction : Direction.values())
                {
                    if (BlockCable.isCable(level, pos.relative(direction)))
                    {
                        bounds.add(BOXES[direction.ordinal()]);
                    }
                }
            }
        }
    }

    @Override
    public Direction getDirection()
    {
        BlockCableModemVariant modem =
            getBlockState().getValue(BlockCable.Properties.MODEM);

        return modem != BlockCableModemVariant.None
            ? modem.getFacing()
            : Direction.NORTH;
    }
    
    private static class SearchLoc
    {
        private final Level world;
        private final BlockPos pos;
        private final int distanceTravelled;

        private SearchLoc(Level world, BlockPos pos, int distanceTravelled)
        {
            this.world = world;
            this.pos = pos;
            this.distanceTravelled = distanceTravelled;
        }
    }
    
    private interface ICableVisitor
    {
        void visit(TileCable modem, int distance);
    }
    
    private static void enqueue(
    	    Queue<SearchLoc> queue,
    	    Level world,
    	    BlockPos pos,
    	    int distanceTravelled
    	)
    	{
    	    if (world.isInWorldBounds(pos)
    	        && BlockCable.isCable(world, pos))
    	    {
    	        queue.offer(
    	            new SearchLoc(world, pos, distanceTravelled)
    	        );
    	    }
    	}
    
    private static void visitBlock(
    	    Queue<SearchLoc> queue,
    	    SearchLoc location,
    	    int searchID,
    	    ICableVisitor visitor
    	)
    	{
    	    if (location.distanceTravelled >= 256)
    	    {
    	        return;
    	    }

    	    if (location.world.getBlockEntity(location.pos)
    	        instanceof TileCable modem)
    	    {
    	        if (!modem.m_destroyed
    	            && modem.m_lastSearchID != searchID)
    	        {
    	            modem.m_lastSearchID = searchID;

    	            visitor.visit(
    	                modem,
    	                location.distanceTravelled + 1
    	            );

    	            int nextDistance = location.distanceTravelled + 1;

    	            for (Direction direction : Direction.values())
    	            {
    	                enqueue(
    	                    queue,
    	                    location.world,
    	                    location.pos.relative(direction),
    	                    nextDistance
    	                );
    	            }
    	        }
    	    }
    	}
    
    private void searchNetwork(ICableVisitor visitor)
    {
        int searchID = ++s_nextUniqueSearchID;

        Queue<SearchLoc> queue = new LinkedList<>();

        enqueue(
            queue,
            getLevel(),
            getBlockPos(),
            1
        );

        while (!queue.isEmpty())
        {
            SearchLoc location = queue.remove();

            visitBlock(
                queue,
                location,
                searchID,
                visitor
            );
        }
    }

    @Override
    public void setDirection(Direction direction)
    {
        BlockState state = getBlockState();

        BlockCableModemVariant modem =
            state.getValue(BlockCable.Properties.MODEM);

        if (modem != BlockCableModemVariant.None)
        {
            setWorldBlockState(
                state.setValue(
                    BlockCable.Properties.MODEM,
                    BlockCableModemVariant.fromFacing(direction)
                )
            );
            updateAnim();
            networkChanged();
        }
    }

    @Override
    public void destroy()
    {
        if (!m_destroyed)
        {
            m_destroyed = true;
            networkChanged();
        }

        super.destroy();
    }

    @Override
    public boolean isSolidOnSide(int side)
    {
        return false;
    }

    @Override
    protected void updateAnim()
    {
        int anim = 0;

        if (m_modem != null && m_modem.isActive())
        {
            anim++;
        }

        if (m_peripheralAccessAllowed)
        {
            anim += 2;
        }

        BlockState state = getBlockState();
        BlockState animatedState =
            ((BlockCable) state.getBlock()).getAnimatedState(state, anim);

        if (animatedState != state)
        {
            setWorldBlockState(animatedState);
        }

        setAnim(anim);
    }

    @Override
    public IPeripheral getPeripheral(@Nullable Direction side)
    {
        if (getPeripheralType() == PeripheralType.Cable)
        {
            return null;
        }

        return super.getPeripheral(side);
    }

    @Override
    public void update()
    {
        super.update();

        Level level = getLevel();

        if (level == null || level.isClientSide || m_destroyed)
        {
            return;
        }

        synchronized (m_peripheralsByName)
        {
            if (!m_peripheralsKnown)
            {
                findPeripherals();
                m_peripheralsKnown = true;
            }
        }

        synchronized (m_transmitQueue)
        {
            while (!m_transmitQueue.isEmpty())
            {
                dispatchPacket(m_transmitQueue.remove());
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
        if (player == null || player.isShiftKeyDown()
            || getPeripheralType() != PeripheralType.WiredModemWithCable)
        {
            return false;
        }

        if (getLevel() == null || getLevel().isClientSide)
        {
            return getLevel() != null && getLevel().isClientSide;
        }

        String previousName = getConnectedPeripheralName();
        togglePeripheralAccess();
        String currentName = getConnectedPeripheralName();

        if (Objects.equals(previousName, currentName))
        {
            return false;
        }

        if (previousName != null)
        {
            player.displayClientMessage(
                Component.translatable(
                    "gui.dragons_computers:wired_modem.peripheral_disconnected",
                    previousName
                ),
                true
            );
        }

        if (currentName != null)
        {
            player.displayClientMessage(
                Component.translatable(
                    "gui.dragons_computers:wired_modem.peripheral_connected",
                    currentName
                ),
                true
            );
        }

        return true;
    }

    @Override
    public void load(@Nonnull net.minecraft.nbt.CompoundTag tag)
    {
        super.load(tag);
        m_peripheralAccessAllowed = tag.getBoolean("peripheralAccess");
        m_attachedPeripheralID = tag.getInt("peripheralID");
        m_peripheralsKnown = false;
    }

    @Override
    protected void saveAdditional(@Nonnull net.minecraft.nbt.CompoundTag tag)
    {
        super.saveAdditional(tag);
        tag.putBoolean("peripheralAccess", m_peripheralAccessAllowed);
        tag.putInt("peripheralID", m_attachedPeripheralID);
    }

    public void togglePeripheralAccess()
    {
        if (!m_peripheralAccessAllowed)
        {
            m_peripheralAccessAllowed = true;

            if (getConnectedPeripheral() == null)
            {
                m_peripheralAccessAllowed = false;
                return;
            }
        }
        else
        {
            m_peripheralAccessAllowed = false;
        }

        setChanged();
        updateAnim();
        networkChanged();
    }

    public String getConnectedPeripheralName()
    {
        IPeripheral peripheral = getConnectedPeripheral();

        if (peripheral == null)
        {
            return null;
        }

        String type = peripheral.getType();

        if (m_attachedPeripheralID < 0)
        {
            File idFile = new File(
                DragonsComputers.getWorldDir(getLevel()),
                "computer/lastid_" + type + ".txt"
            );

            m_attachedPeripheralID = IDAssigner.getNextIDFromFile(idFile);
            setChanged();
        }

        return type + "_" + m_attachedPeripheralID;
    }

    private IPeripheral getConnectedPeripheral()
    {
        Level level = getLevel();

        if (!m_peripheralAccessAllowed
            || level == null
            || level.isClientSide
            || getPeripheralType() != PeripheralType.WiredModemWithCable)
        {
            return null;
        }

        Direction facing = getDirection();
        BlockPos neighbour = getBlockPos().relative(facing);

        return PeripheralUtil.getPeripheral(
            level,
            neighbour,
            facing.getOpposite()
        );
    }

    private void attachPeripheral(String name, IPeripheral peripheral)
    {
        if (m_modem == null || m_modem.getComputer() == null
            || m_peripheralWrappersByName.containsKey(name))
        {
            return;
        }

        RemotePeripheralWrapper wrapper = new RemotePeripheralWrapper(
            peripheral,
            m_modem.getComputer(),
            name
        );

        m_peripheralWrappersByName.put(name, wrapper);
        wrapper.attach();
    }

    private void detachPeripheral(String name)
    {
        RemotePeripheralWrapper wrapper =
            m_peripheralWrappersByName.remove(name);

        if (wrapper != null)
        {
            wrapper.detach();
        }
    }

    private String getTypeRemote(String name)
    {
        synchronized (m_peripheralsByName)
        {
            RemotePeripheralWrapper wrapper = m_peripheralWrappersByName.get(name);
            return wrapper == null ? null : wrapper.getType();
        }
    }

    private String[] getMethodNamesRemote(String name)
    {
        synchronized (m_peripheralsByName)
        {
            RemotePeripheralWrapper wrapper = m_peripheralWrappersByName.get(name);
            return wrapper == null ? null : wrapper.getMethodNames();
        }
    }

    private Object[] callMethodRemote(
        String remoteName,
        ILuaContext context,
        String method,
        Object[] arguments
    ) throws LuaException, InterruptedException
    {
        RemotePeripheralWrapper wrapper;

        synchronized (m_peripheralsByName)
        {
            wrapper = m_peripheralWrappersByName.get(remoteName);
        }

        if (wrapper == null)
        {
            throw new LuaException("No peripheral: " + remoteName);
        }

        return wrapper.callMethod(context, method, arguments);
    }

    private void findPeripherals()
    {
        synchronized (m_peripheralsByName)
        {
            Map<String, IPeripheral> discovered = new HashMap<>();

            if (getPeripheralType() == PeripheralType.WiredModemWithCable)
            {
                searchNetwork((modem, distance) ->
                {
                    if (modem != this)
                    {
                        IPeripheral peripheral = modem.getConnectedPeripheral();
                        String name = modem.getConnectedPeripheralName();

                        if (peripheral != null && name != null)
                        {
                            discovered.put(name, peripheral);
                        }
                    }
                });
            }

            Iterator<String> existing = m_peripheralsByName.keySet().iterator();

            while (existing.hasNext())
            {
                String name = existing.next();

                if (!discovered.containsKey(name))
                {
                    detachPeripheral(name);
                    existing.remove();
                }
            }

            for (Map.Entry<String, IPeripheral> entry : discovered.entrySet())
            {
                if (!m_peripheralsByName.containsKey(entry.getKey()))
                {
                    m_peripheralsByName.put(entry.getKey(), entry.getValue());

                    if (isAttached())
                    {
                        attachPeripheral(entry.getKey(), entry.getValue());
                    }
                }
            }
        }
    }

    @Override
    public boolean isWireless()
    {
        return false;
    }
    
    private static class PacketWrapper
    {
        private final Packet m_packet;
        private final double m_range;

        private PacketWrapper(Packet packet, double range)
        {
            m_packet = packet;
            m_range = range;
        }
    }
    
    @Override
    public void addReceiver(@Nonnull IPacketReceiver receiver)
    {
        synchronized (m_receivers)
        {
            m_receivers.add(receiver);
        }
    }

    @Override
    public void removeReceiver(@Nonnull IPacketReceiver receiver)
    {
        synchronized (m_receivers)
        {
            m_receivers.remove(receiver);
        }
    }

    @Override
    public void transmitSameDimension(@Nonnull Packet packet, double range)
    {
        synchronized (m_transmitQueue)
        {
            m_transmitQueue.offer(new PacketWrapper(packet, range));
        }
    }

    @Override
    public void transmitInterdimensional(@Nonnull Packet packet)
    {
        synchronized (m_transmitQueue)
        {
            m_transmitQueue.offer(
                new PacketWrapper(packet, Double.MAX_VALUE)
            );
        }
    }
    
    private void dispatchPacket(PacketWrapper packet)
    {
        searchNetwork((modem, distance) ->
        {
            if (distance <= packet.m_range)
            {
                modem.receivePacket(packet.m_packet, distance);
            }
        });
    }

    private void receivePacket(Packet packet, int distanceTravelled)
    {
        synchronized (m_receivers)
        {
            for (IPacketReceiver receiver : m_receivers)
            {
                receiver.receiveSameDimension(packet, distanceTravelled);
            }
        }
    }
    
    public void networkChanged()
    {
        Level level = getLevel();

        if (level == null || level.isClientSide)
        {
            return;
        }

        if (!m_destroyed)
        {
            searchNetwork((modem, distance) ->
            {
                synchronized (modem.m_peripheralsByName)
                {
                    modem.m_peripheralsKnown = false;
                }
            });
        }
        else
        {
            for (Direction direction : Direction.values())
            {
                BlockPos offset = getBlockPos().relative(direction);

                if (!level.isInWorldBounds(offset)
                    || !BlockCable.isCable(level, offset))
                {
                    continue;
                }

                if (level.getBlockEntity(offset) instanceof TileCable modem)
                {
                    modem.networkChanged();
                }
            }
        }
    }
    
    private static class RemotePeripheralWrapper implements IComputerAccess
    {
        private final IPeripheral m_peripheral;
        private final IComputerAccess m_computer;
        private final String m_name;

        private final String m_type;
        private final String[] m_methods;
        private final Map<String, Integer> m_methodMap;

        public RemotePeripheralWrapper(
            IPeripheral peripheral,
            IComputerAccess computer,
            String name
        )
        {
            m_peripheral = peripheral;
            m_computer = computer;
            m_name = name;

            m_type = peripheral.getType();
            m_methods = peripheral.getMethodNames();

            m_methodMap = new HashMap<>();

            for (int i = 0; i < m_methods.length; i++)
            {
                if (m_methods[i] != null)
                {
                    m_methodMap.put(m_methods[i], i);
                }
            }
        }

        public void attach()
        {
            m_peripheral.attach(this);

            m_computer.queueEvent(
                "peripheral",
                new Object[] { getAttachmentName() }
            );
        }

        public void detach()
        {
            m_peripheral.detach(this);

            m_computer.queueEvent(
                "peripheral_detach",
                new Object[] { getAttachmentName() }
            );
        }

        public String getType()
        {
            return m_type;
        }

        public String[] getMethodNames()
        {
            return m_methods;
        }

        public Object[] callMethod(
            ILuaContext context,
            String methodName,
            Object[] arguments
        ) throws LuaException, InterruptedException
        {
            Integer method = m_methodMap.get(methodName);

            if (method != null)
            {
                return m_peripheral.callMethod(
                    this,
                    context,
                    method,
                    arguments
                );
            }

            throw new LuaException("No such method " + methodName);
        }

        @Override
        public String mount(
            @Nonnull String desiredLocation,
            @Nonnull IMount mount
        )
        {
            return m_computer.mount(desiredLocation, mount, m_name);
        }

        @Override
        public String mount(
            @Nonnull String desiredLocation,
            @Nonnull IMount mount,
            @Nonnull String driveName
        )
        {
            return m_computer.mount(desiredLocation, mount, driveName);
        }

        @Override
        public String mountWritable(
            @Nonnull String desiredLocation,
            @Nonnull IWritableMount mount
        )
        {
            return m_computer.mountWritable(desiredLocation, mount, m_name);
        }

        @Override
        public String mountWritable(
            @Nonnull String desiredLocation,
            @Nonnull IWritableMount mount,
            @Nonnull String driveName
        )
        {
            return m_computer.mountWritable(
                desiredLocation,
                mount,
                driveName
            );
        }

        @Override
        public void unmount(String location)
        {
            m_computer.unmount(location);
        }

        @Override
        public int getID()
        {
            return m_computer.getID();
        }

        @Override
        public void queueEvent(
            @Nonnull String event,
            Object[] arguments
        )
        {
            m_computer.queueEvent(event, arguments);
        }

        @Nonnull
        @Override
        public String getAttachmentName()
        {
            return m_name;
        }
    }
}
package dragonshoard.computers.shared.peripheral.cardsystem;

import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.peripheral.IComputerAccess;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;
import dragonshoard.computers.shared.registry.ItemRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

public class TileRFIDReader extends TilePeripheralBase
{
    public static final double EXTENDED_RADIUS = 16.0;
    public static final double RADIUS = 5.0;
    public static final double MIN_RADIUS = 1.0;

    // Temporary default. We will connect this to the mod configuration.
    public static int TICKS_PER_SCAN = 20;

    private int m_ticksRemaining = 0;
    private int m_scanTicks = 0;
    private double m_scanRadius = RADIUS;

    @Nullable
    private IComputerAccess m_scanningComputer;

    public TileRFIDReader(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);
    }

    // ---------------------------------------------------------------------
    // Peripheral
    // ---------------------------------------------------------------------

    @Nullable
    @Override
    public IPeripheral getPeripheral(Direction side)
    {
        return new RFIDReaderPeripheral(this);
    }

    // ---------------------------------------------------------------------
    // Scanning
    // ---------------------------------------------------------------------

    public Object[] scan(
    	    IComputerAccess computer,
    	    Object[] arguments
    	) throws LuaException
    {
        if (m_ticksRemaining > 0)
        {
            throw new LuaException(
                "Already scanning"
            );
        }

        double radius = RADIUS;

        if (arguments.length > 0 && arguments[0] instanceof Number number)
        {
            radius = number.doubleValue();
        }

        if (radius < MIN_RADIUS)
        {
            throw new LuaException(
                "Radius too low, minimum is " + MIN_RADIUS
            );
        }

        if (radius > EXTENDED_RADIUS)
        {
            throw new LuaException(
                "Radius too high, maximum is " + EXTENDED_RADIUS
            );
        }

        m_scanRadius = radius;
        m_scanTicks = Math.max(
            1,
            (int)(TICKS_PER_SCAN * radius / RADIUS)
        );

        m_ticksRemaining = m_scanTicks;
        m_scanningComputer = computer;

        return new Object[] { true };
    }

    public double getProgress()
    {
        if (m_ticksRemaining <= 0)
        {
            return -1;
        }

        return 1.0 - m_ticksRemaining / (double)m_scanTicks;
    }

    public boolean isScanning()
    {
        return m_ticksRemaining > 0;
    }

    public void detach(IComputerAccess computer)
    {
        if (computer == m_scanningComputer)
        {
            m_scanningComputer = null;
            m_ticksRemaining = 0;
            m_scanTicks = 0;
        }
    }

    // ---------------------------------------------------------------------
    // Block entity ticking
    // ---------------------------------------------------------------------

    @Override
    public void tick()
    {
        super.tick();

        if (level == null || level.isClientSide)
        {
            return;
        }

        if (m_ticksRemaining <= 0)
        {
            return;
        }

        m_ticksRemaining--;

        if (m_ticksRemaining == 0 && m_scanningComputer != null)
        {
            doScan(m_scanningComputer);
            m_scanningComputer = null;
        }
    }

    // ---------------------------------------------------------------------
    // Scan implementation
    // ---------------------------------------------------------------------

    private void doScan(IComputerAccess computer)
    {
        if (level == null)
        {
            return;
        }

        BlockPos pos = getBlockPos();

        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.5;
        double centerZ = pos.getZ() + 0.5;

        AABB bounds = new AABB(
            centerX - m_scanRadius,
            centerY - m_scanRadius,
            centerZ - m_scanRadius,
            centerX + m_scanRadius,
            centerY + m_scanRadius,
            centerZ + m_scanRadius
        );

        for (Player player : level.getEntitiesOfClass(Player.class, bounds))
        {
            if (player.distanceToSqr(centerX, centerY, centerZ)
                <= m_scanRadius * m_scanRadius)
            {
                scanContainer(computer, player.getInventory(), player);
            }
        }

        for (AbstractMinecartContainer minecart :
            level.getEntitiesOfClass(AbstractMinecartContainer.class, bounds))
        {
            if (minecart.distanceToSqr(centerX, centerY, centerZ)
                <= m_scanRadius * m_scanRadius)
            {
                scanContainer(computer, minecart, minecart);
            }
        }

        computer.queueEvent(
            "rfid_scan_done",
            new Object[] { computer.getAttachmentName() }
        );
    }

    private void scanContainer(
        IComputerAccess computer,
        Container inventory,
        Entity entity
    )
    {
        double distance = Math.sqrt(
            entity.distanceToSqr(
                getBlockPos().getX() + 0.5,
                getBlockPos().getY() + 0.5,
                getBlockPos().getZ() + 0.5
            )
        );

        for (int slot = 0; slot < inventory.getContainerSize(); slot++)
        {
            ItemStack stack = inventory.getItem(slot);

            if (stack.isEmpty()
                || !stack.is(ItemRegistration.RFID_CARD.get()))
            {
                continue;
            }

            if (!stack.hasTag() || !stack.getTag().contains("data"))
            {
                continue;
            }

            String data = distance <= RADIUS
                ? stack.getTag().getString("data")
                : "";

            computer.queueEvent(
                "rfid_detected",
                new Object[]
                {
                    data,
                    distance,
                    computer.getAttachmentName()
                }
            );
        }
    }
}
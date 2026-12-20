package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.shared.common.TileGeneric;
import dragonshoard.computers.shared.peripheral.PeripheralType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public abstract class TilePeripheralBase extends TileGeneric
    implements IPeripheralTile
{
    private Direction m_dir;
    private int m_anim;
    private boolean m_changed;
    private String m_label;

    protected TilePeripheralBase(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);

        m_dir = Direction.NORTH;
        m_anim = 0;
        m_changed = false;
        m_label = null;
    }

    @Override
    public BlockPeripheralBase getBlock()
    {
        return (BlockPeripheralBase)super.getBlock();
    }

    @Override
    public void getDroppedItems(
        @Nonnull List<ItemStack> drops,
        boolean creative
    )
    {
        if (!creative)
        {
            drops.add(PeripheralItemFactory.create(this));
        }
    }

    @Nullable
    @Override
    public ItemStack getPickedItem()
    {
        return PeripheralItemFactory.create(this);
    }

    // IPeripheralTile implementation

    @Override
    public final PeripheralType getPeripheralType()
    {
        return getBlock().getPeripheralType(getBlockState());
    }

    @Override
    @Nullable
    public IPeripheral getPeripheral(Direction side)
    {
        return null;
    }

    @Override
    @Nullable
    public String getLabel()
    {
        if (m_label != null && !m_label.isEmpty())
        {
            return m_label;
        }

        return null;
    }

    public void setLabel(String label)
    {
        m_label = label;
        setChanged();
    }

    // IDirectionalTile implementation

    
    protected boolean allowsVerticalDirection()
    {
        return false;
    }
    
    @Override
    public Direction getDirection()
    {
        return m_dir;
    }

    @Override
    public void setDirection(Direction dir)
    {
        if (dir.getAxis() == Direction.Axis.Y
            && !allowsVerticalDirection())
        {
            dir = Direction.NORTH;
        }

        if (dir != m_dir)
        {
            m_dir = dir;
            m_changed = true;

            BlockState state = getBlockState();

            if (state.hasProperty(BlockPeripheral.Properties.FACING)
                && dir.getAxis() != Direction.Axis.Y)
            {
                setWorldBlockState(
                    state.setValue(BlockPeripheral.Properties.FACING, dir)
                );
            }
        }
    }

    public synchronized int getAnim()
    {
        return m_anim;
    }

    public synchronized void setAnim(int anim)
    {
        if (anim != m_anim)
        {
            m_anim = anim;
            m_changed = true;
        }
    }

    /**
     * Called by the block entity ticker.
     * Subclasses can continue overriding update().
     */
    public void tick()
    {
        update();
    }

    public synchronized void update()
    {
        if (m_changed)
        {
            updateBlock();
            m_changed = false;
        }
    }

    // NBT

    @Override
    public void load(@Nonnull CompoundTag tag)
    {
        super.load(tag);

        if (tag.contains("dir"))
        {
            m_dir = Direction.from3DDataValue(tag.getInt("dir"));
        }

        if (tag.contains("anim"))
        {
            m_anim = tag.getInt("anim");
        }

        if (tag.contains("label"))
        {
            m_label = tag.getString("label");
        }
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag tag)
    {
        super.saveAdditional(tag);

        tag.putInt("dir", m_dir.get3DDataValue());
        tag.putInt("anim", m_anim);

        if (m_label != null)
        {
            tag.putString("label", m_label);
        }
    }

    @Override
    protected void readDescription(@Nonnull CompoundTag tag)
    {
        super.readDescription(tag);

        m_dir = Direction.from3DDataValue(tag.getInt("dir"));
        m_anim = tag.getInt("anim");

        if (tag.contains("label"))
        {
            m_label = tag.getString("label");
        }
        else
        {
            m_label = null;
        }
    }

    @Override
    protected void writeDescription(@Nonnull CompoundTag tag)
    {
        super.writeDescription(tag);

        tag.putInt("dir", m_dir.get3DDataValue());
        tag.putInt("anim", m_anim);

        if (m_label != null)
        {
            tag.putString("label", m_label);
        }
    }
}
package dragonshoard.computers.shared.peripheral.cardsystem;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.api.peripheral.IComputerAccess;

import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;
import dragonshoard.computers.shared.registry.ItemRegistration;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TileRFIDWriter extends TilePeripheralBase
    implements Container
{
    public static final int TICKS_TO_WRITE = 600;

    public static final int MAX_DATA_LENGTH = 80;
    public static final int MAX_LABEL_LENGTH = 20;

    private ItemStack m_contents = ItemStack.EMPTY;

    private int m_progress = 0;
    
 // ---------------------------------------------------------------------
 // RFID Writer visual animation
 // ---------------------------------------------------------------------

    private static final float LID_RATE = 0.04F;

    private float m_lidClosedAmount = 0.0F;
    private float m_previousLidClosedAmount = 0.0F;

    private int m_visualProgress = 0;
    private int m_heldCardColour = -1;
 
 

    private IComputerAccess m_computerToNotify;

    private String m_rfidData;
    private String m_label;

    private final RFIDWriterPeripheral m_peripheral;

    public TileRFIDWriter(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);

        m_peripheral = new RFIDWriterPeripheral(this);
    }

    // ---------------------------------------------------------------------
    // Card state
    // ---------------------------------------------------------------------

    public synchronized boolean isHoldingCard()
    {
        return !m_contents.isEmpty()
            && m_contents.is(ItemRegistration.RFID_CARD.get());
    }

    public synchronized boolean isHoldingCodedCard()
    {
        return isHoldingCard()
            && m_contents.hasTag()
            && m_contents.getTag().contains("data");
    }

    public synchronized boolean isPresent()
    {
        return !m_contents.isEmpty();
    }

    public synchronized boolean isCoded()
    {
        return isHoldingCodedCard();
    }
    
    public synchronized boolean erase()
    {
        if (isEncoding() || !isHoldingCodedCard())
        {
            return false;
        }

        CompoundTag tag = m_contents.getTag();

        tag.remove("data");
        tag.remove("line1");

        setChanged();

        return true;
    }

    public synchronized int getHeldCardColour()
    {
        return isHoldingCard()
            ? ItemCard.getColor(m_contents)
            : -1;
    }

    // ---------------------------------------------------------------------
    // Encoding
    // ---------------------------------------------------------------------

    public synchronized boolean canEncode()
    {
        return isHoldingCard() && !isHoldingCodedCard();
    }

    public synchronized boolean isEncoding()
    {
        return m_progress > 0;
    }

    public synchronized double getProgress()
    {
        if (m_progress <= 0)
        {
            return -1.0;
        }

        return 1.0 - m_progress / (double) TICKS_TO_WRITE;
    }

    public synchronized boolean encode(
        IComputerAccess computer,
        String data,
        String label
    )
    {
        if (m_progress > 0 || !canEncode())
        {
            return false;
        }

        m_rfidData = data;
        m_label = label;

        m_computerToNotify = computer;
        m_progress = TICKS_TO_WRITE;

        setChanged();

        return true;
    }

    // ---------------------------------------------------------------------
    // Ticking
    // ---------------------------------------------------------------------

    @Override
    public synchronized void update()
    {
        super.update();

        if (level == null)
        {
            return;
        }

        // Client-side visual animation.
        if (level.isClientSide)
        {
            m_previousLidClosedAmount = m_lidClosedAmount;

            if (getAnim() == 2)
            {
                m_lidClosedAmount = Math.min(
                    m_lidClosedAmount + LID_RATE,
                    1.0F
                );
            }
            else
            {
                m_lidClosedAmount = Math.max(
                    m_lidClosedAmount - LID_RATE,
                    0.0F
                );
            }

            return;
        }

        // Existing server-side encoding logic continues below.

        if (level.isClientSide)
        {
            m_previousLidClosedAmount = m_lidClosedAmount;

            if (getAnim() == 2)
            {
                m_lidClosedAmount = Math.min(
                    m_lidClosedAmount + LID_RATE,
                    1.0F
                );
            }
            else
            {
                m_lidClosedAmount = Math.max(
                    m_lidClosedAmount - LID_RATE,
                    0.0F
                );
            }

            return;
        }

        if (m_progress > 0 && canEncode())
        {
            m_progress--;

            if (m_progress == 0)
            {
                finishEncoding();
            }
        }
        else if (m_progress > 0)
        {
            cancelEncoding();
        }

        setAnim(
                m_progress > 0
                    ? 2
                    : isHoldingCard()
                        ? 1
                        : 0
            );

            int newProgress = m_progress > 0
                ? (int)(12 * getProgress())
                : isHoldingCodedCard() ? 11 : 0;

            int newCardColour = getHeldCardColour();

            if (m_visualProgress != newProgress
                || m_heldCardColour != newCardColour)
            {
                m_visualProgress = newProgress;
                m_heldCardColour = newCardColour;
                setChanged();
            }
    }

    private synchronized void finishEncoding()
    {
        if (!canEncode())
        {
            cancelEncoding();
            return;
        }

        CompoundTag tag = m_contents.getOrCreateTag();

        tag.putString("data", m_rfidData);
        tag.putString("line1", m_label);

        setChanged();

        if (m_computerToNotify != null)
        {
            m_computerToNotify.queueEvent(
                "rfid_written",
                new Object[] {
                    m_computerToNotify.getAttachmentName()
                }
            );
        }

        m_computerToNotify = null;
        m_rfidData = null;
        m_label = null;
    }

    private synchronized void cancelEncoding()
    {
        m_progress = 0;
        m_computerToNotify = null;
        m_rfidData = null;
        m_label = null;
    }

    public synchronized void detach(IComputerAccess computer)
    {
        if (computer == m_computerToNotify)
        {
            cancelEncoding();
        }
    }

    // ---------------------------------------------------------------------
    // Block interaction
    // ---------------------------------------------------------------------

    @Override
    public synchronized boolean onActivate(
        Player player,
        Direction side,
        float hitX,
        float hitY,
        float hitZ
    )
    {
        if (level == null || player.isShiftKeyDown())
        {
            return false;
        }

        ItemStack held = player.getMainHandItem();

        if (!level.isClientSide)
        {
            if (isEncoding())
            {
                return true;
            }

            if (held.is(ItemRegistration.RFID_CARD.get())
                && m_contents.isEmpty())
            {
                m_contents = held.copyWithCount(1);
                held.shrink(1);

                if (held.isEmpty())
                {
                    player.setItemInHand(
                        net.minecraft.world.InteractionHand.MAIN_HAND,
                        ItemStack.EMPTY
                    );
                }

                setChanged();
                return true;
            }

            if (held.isEmpty() && !m_contents.isEmpty())
            {
                if (!player.getInventory().add(m_contents))
                {
                    player.drop(m_contents, false);
                }

                m_contents = ItemStack.EMPTY;

                setChanged();
                setAnim(0);

                return true;
            }
        }

     // Client-side interaction prediction.
     // The server owns the actual card inventory.
     if (level.isClientSide)
     {
         return held.is(ItemRegistration.RFID_CARD.get())
             || held.isEmpty();
     }

     return false;
    }

    // ---------------------------------------------------------------------
    // Inventory
    // ---------------------------------------------------------------------

    @Override
    public int getContainerSize()
    {
        return 1;
    }

    @Override
    public synchronized boolean isEmpty()
    {
        return m_contents.isEmpty();
    }

    @Nonnull
    @Override
    public synchronized ItemStack getItem(int slot)
    {
        return slot == 0 ? m_contents : ItemStack.EMPTY;
    }

    @Nonnull
    @Override
    public synchronized ItemStack removeItem(int slot, int amount)
    {
        if (slot != 0 || amount <= 0 || m_contents.isEmpty()
            || isEncoding())
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = m_contents.split(amount);

        if (m_contents.isEmpty())
        {
            m_contents = ItemStack.EMPTY;
        }

        setChanged();

        return result;
    }

    @Nonnull
    @Override
    public synchronized ItemStack removeItemNoUpdate(int slot)
    {
        if (slot != 0 || isEncoding())
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = m_contents;
        m_contents = ItemStack.EMPTY;

        return result;
    }

    @Override
    public synchronized void setItem(int slot, @Nonnull ItemStack stack)
    {
        if (slot != 0 || isEncoding())
        {
            return;
        }

        if (!stack.isEmpty())
        {
            m_contents = stack.copyWithCount(1);
        }
        else
        {
            m_contents = ItemStack.EMPTY;
        }

        setChanged();
    }

    @Override
    public int getMaxStackSize()
    {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, @Nonnull ItemStack stack)
    {
        return slot == 0
            && stack.is(ItemRegistration.RFID_CARD.get());
    }

    @Override
    public synchronized void clearContent()
    {
        if (!isEncoding())
        {
            m_contents = ItemStack.EMPTY;
            setChanged();
        }
    }

    @Override
    public boolean stillValid(@Nonnull Player player)
    {
        return isUsable(player, false);
    }

    @Override
    public void startOpen(@Nonnull Player player)
    {
    }

    @Override
    public void stopOpen(@Nonnull Player player)
    {
    }

    // ---------------------------------------------------------------------
    // Peripheral
    // ---------------------------------------------------------------------

    @Nullable
    @Override
    public IPeripheral getPeripheral(Direction side)
    {
        return m_peripheral;
    }

    // ---------------------------------------------------------------------
    // Save and load
    // ---------------------------------------------------------------------

    @Override
    public synchronized void load(@Nonnull CompoundTag tag)
    {
        super.load(tag);

        if (tag.contains("item"))
        {
            m_contents = ItemStack.of(tag.getCompound("item"));
        }
        else
        {
            m_contents = ItemStack.EMPTY;
        }

        // Encoding operations deliberately do not survive world reloads.
        cancelEncoding();
    }

    @Override
    protected synchronized void saveAdditional(@Nonnull CompoundTag tag)
    {
        super.saveAdditional(tag);

        if (!m_contents.isEmpty())
        {
            tag.put("item", m_contents.save(new CompoundTag()));
        }
    }

    // ---------------------------------------------------------------------
    // Destruction
    // ---------------------------------------------------------------------

    @Override
    public synchronized void destroy()
    {
        cancelEncoding();

        if (level == null || level.isClientSide || m_contents.isEmpty())
        {
            return;
        }

        ItemEntity entity = new ItemEntity(
            level,
            getBlockPos().getX() + 0.5,
            getBlockPos().getY() + 0.75,
            getBlockPos().getZ() + 0.5,
            m_contents
        );

        level.addFreshEntity(entity);

        m_contents = ItemStack.EMPTY;
    }
    
    public synchronized float getLidClosedAmount(float partialTick)
    {
        return m_previousLidClosedAmount
            + (m_lidClosedAmount - m_previousLidClosedAmount) * partialTick;
    }

    public synchronized int getVisualProgress()
    {
        return m_visualProgress;
    }

    public synchronized int getVisualCardColour()
    {
        return m_heldCardColour;
    }
    
    @Override
    protected synchronized void writeDescription(CompoundTag tag)
    {
        super.writeDescription(tag);

        tag.putInt("visualProgress", m_visualProgress);
        tag.putInt("heldCardColour", m_heldCardColour);
    }

    @Override
    protected synchronized void readDescription(CompoundTag tag)
    {
        super.readDescription(tag);

        m_visualProgress = tag.getInt("visualProgress");
        m_heldCardColour = tag.getInt("heldCardColour");
    }
    
    @Override
    public boolean isSolidOnSide(int side)
    {
        // The RFID Writer is shorter than a full block.
        // Its top must not block skylight.
        return side != Direction.UP.ordinal();
    }
    
    @Override
    @Nonnull
    public AABB getBounds()
    {
        // RFID Writer occupies the bottom 9 pixels of the block.
        return new AABB(
            0.0, 0.0, 0.0,
            1.0, 9.0 / 16.0, 1.0
        );
    }
}
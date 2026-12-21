package dragonshoard.computers.shared.peripheral.printer;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.core.terminal.Terminal;
import dragonshoard.computers.shared.media.items.ItemPrintout;
import dragonshoard.computers.shared.peripheral.common.TilePeripheralBase;
import dragonshoard.computers.shared.util.InventoryUtil;
import dragonshoard.computers.shared.util.ColourUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.network.NetworkHooks;
import dragonshoard.computers.shared.registry.MenuRegistration;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TilePrinter extends TilePeripheralBase
    implements Container, WorldlyContainer
{
    private static final int[] BOTTOM_SLOTS =
        { 7, 8, 9, 10, 11, 12 };

    private static final int[] TOP_SLOTS =
        { 1, 2, 3, 4, 5, 6 };

    private static final int[] SIDE_SLOTS = { 0 };

    private final net.minecraft.core.NonNullList<ItemStack> m_inventory;

    private final IItemHandlerModifiable m_itemHandlerAll;

    private final IItemHandlerModifiable[] m_itemHandlerSides =
        new IItemHandlerModifiable[6];

    private final Terminal m_page;

    private String m_pageTitle;
    private boolean m_printing;

    public TilePrinter(
        BlockEntityType<?> type,
        BlockPos pos,
        BlockState state
    )
    {
        super(type, pos, state);

        m_inventory =
            net.minecraft.core.NonNullList.withSize(13, ItemStack.EMPTY);

        m_itemHandlerAll = new InvWrapper(this);

        m_page = new Terminal(
            ItemPrintout.LINE_MAX_LENGTH,
            ItemPrintout.LINES_PER_PAGE
        );

        m_pageTitle = "";
        m_printing = false;
    }

    // Lifecycle

    @Override
    public void destroy()
    {
        ejectContents();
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
        if (player.isShiftKeyDown())
        {
            return false;
        }

        if (level != null && !level.isClientSide && player instanceof ServerPlayer serverPlayer)
        {
            MenuProvider provider = new SimpleMenuProvider(
                (containerId, inventory, menuPlayer) ->
                    new ContainerPrinter(
                        MenuRegistration.PRINTER.get(),
                        containerId,
                        inventory,
                        this
                    ),
                Component.translatable("gui.dragons_computers.printer")
            );

            NetworkHooks.openScreen(
                serverPlayer,
                provider,
                buffer -> buffer.writeBlockPos(getBlockPos())
            );
        }

        return true;
    }

    // NBT

    @Override
    public void load(@Nonnull CompoundTag tag)
    {
        super.load(tag);

        synchronized (m_page)
        {
            m_printing = tag.getBoolean("printing");
            m_pageTitle = tag.getString("pageTitle");
            m_page.readFromNBT(tag);
        }

        synchronized (m_inventory)
        {
            m_inventory.clear();

            ListTag items = tag.getList("Items", 10);

            for (int i = 0; i < items.size(); i++)
            {
                CompoundTag itemTag = items.getCompound(i);
                int slot = itemTag.getByte("Slot") & 255;

                if (slot >= 0 && slot < m_inventory.size())
                {
                    m_inventory.set(slot, ItemStack.of(itemTag));
                }
            }
        }

        updateAnim();
    }

    @Override
    protected void saveAdditional(@Nonnull CompoundTag tag)
    {
        super.saveAdditional(tag);

        synchronized (m_page)
        {
            tag.putBoolean("printing", m_printing);
            tag.putString("pageTitle", m_pageTitle);
            m_page.writeToNBT(tag);
        }

        synchronized (m_inventory)
        {
            ListTag items = new ListTag();

            for (int i = 0; i < m_inventory.size(); i++)
            {
                ItemStack stack = m_inventory.get(i);

                if (!stack.isEmpty())
                {
                    CompoundTag itemTag = new CompoundTag();
                    itemTag.putByte("Slot", (byte) i);
                    stack.save(itemTag);
                    items.add(itemTag);
                }
            }

            tag.put("Items", items);
        }
    }

    @Override
    protected void writeDescription(@Nonnull CompoundTag tag)
    {
        super.writeDescription(tag);
    }

    @Override
    protected void readDescription(@Nonnull CompoundTag tag)
    {
        super.readDescription(tag);
        updateAnim();
    }

    // Printing state

    public boolean isPrinting()
    {
        return m_printing;
    }

    // Container

    @Override
    public int getContainerSize()
    {
        return m_inventory.size();
    }

    @Override
    public boolean isEmpty()
    {
        synchronized (m_inventory)
        {
            for (ItemStack stack : m_inventory)
            {
                if (!stack.isEmpty())
                {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    @Nonnull
    public ItemStack getItem(int slot)
    {
        synchronized (m_inventory)
        {
            return m_inventory.get(slot);
        }
    }

    @Override
    @Nonnull
    public ItemStack removeItem(int slot, int amount)
    {
        synchronized (m_inventory)
        {
            ItemStack stack = m_inventory.get(slot);

            if (stack.isEmpty())
            {
                return ItemStack.EMPTY;
            }

            ItemStack result;

            if (stack.getCount() <= amount)
            {
                result = stack;
                m_inventory.set(slot, ItemStack.EMPTY);
            }
            else
            {
                result = stack.split(amount);

                if (stack.isEmpty())
                {
                    m_inventory.set(slot, ItemStack.EMPTY);
                }
            }

            setChanged();
            updateAnim();

            return result;
        }
    }

    @Override
    @Nonnull
    public ItemStack removeItemNoUpdate(int slot)
    {
        synchronized (m_inventory)
        {
            ItemStack result = m_inventory.get(slot);
            m_inventory.set(slot, ItemStack.EMPTY);

            updateAnim();

            return result;
        }
    }

    @Override
    public void setItem(int slot, @Nonnull ItemStack stack)
    {
        synchronized (m_inventory)
        {
            if (stack.getCount() > getMaxStackSize())
            {
                stack.setCount(getMaxStackSize());
            }

            m_inventory.set(slot, stack);

            setChanged();
            updateAnim();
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

    @Override
    public boolean canPlaceItem(int slot, @Nonnull ItemStack stack)
    {
        if (slot == 0)
        {
            return isInk(stack);
        }

        if (slot >= 1 && slot < 7)
        {
            return isPaper(stack);
        }

        return false;
    }

    @Override
    public void clearContent()
    {
        synchronized (m_inventory)
        {
            m_inventory.clear();

            for (int i = 0; i < 13; i++)
            {
                m_inventory.add(ItemStack.EMPTY);
            }

            setChanged();
            updateAnim();
        }
    }

    // Sided inventory

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        if (side == Direction.DOWN)
        {
            return BOTTOM_SLOTS;
        }

        if (side == Direction.UP)
        {
            return TOP_SLOTS;
        }

        return SIDE_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(
        int slot,
        ItemStack stack,
        @Nullable Direction direction
    )
    {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(
        int slot,
        ItemStack stack,
        Direction direction
    )
    {
        return true;
    }

    // Peripheral

    @Override
    @Nullable
    public IPeripheral getPeripheral(Direction side)
    {
        return new PrinterPeripheral(this);
    }

    public Terminal getCurrentPage()
    {
        return m_printing ? m_page : null;
    }

    public boolean startNewPage()
    {
        synchronized (m_inventory)
        {
            if (!canInputPage())
            {
                return false;
            }

            if (m_printing && !outputPage())
            {
                return false;
            }

            return inputPage();
        }
    }

    public boolean endCurrentPage()
    {
        synchronized (m_inventory)
        {
            return m_printing && outputPage();
        }
    }

    public int getInkLevel()
    {
        synchronized (m_inventory)
        {
            ItemStack ink = m_inventory.get(0);

            if (!ink.isEmpty() && isInk(ink))
            {
                return ink.getCount();
            }
        }

        return 0;
    }

    public int getPaperLevel()
    {
        int count = 0;

        synchronized (m_inventory)
        {
            for (int i = 1; i < 7; i++)
            {
                ItemStack stack = m_inventory.get(i);

                if (!stack.isEmpty() && isPaper(stack))
                {
                    count += stack.getCount();
                }
            }
        }

        return count;
    }

    public void setPageTitle(String title)
    {
        synchronized (m_page)
        {
            if (m_printing)
            {
                m_pageTitle = title;
                setChanged();
            }
        }
    }

    // Input validation

    private boolean isInk(ItemStack stack)
    {
        return ColourUtils.getStackColour(stack) >= 0;
    }

    private boolean isPaper(ItemStack stack)
    {
        Item item = stack.getItem();

        return item == Items.PAPER
            || (item instanceof ItemPrintout
                && ItemPrintout.getType(stack) == ItemPrintout.Type.Single);
    }

    private boolean canInputPage()
    {
        ItemStack ink = m_inventory.get(0);

        return !ink.isEmpty()
            && isInk(ink)
            && getPaperLevel() > 0;
    }

    // Input page

    private boolean inputPage()
    {
        synchronized (m_inventory)
        {
            ItemStack inkStack = m_inventory.get(0);

            if (inkStack.isEmpty() || !isInk(inkStack))
            {
                return false;
            }

            for (int i = 1; i < 7; i++)
            {
                ItemStack paperStack = m_inventory.get(i);

                if (paperStack.isEmpty() || !isPaper(paperStack))
                {
                    continue;
                }

                int inkColour = ColourUtils.getStackColour(inkStack);
                if (inkColour < 0)
                {
                    return false;
                }

                m_page.setTextColour(inkColour);

                m_page.clear();

                if (paperStack.getItem() instanceof ItemPrintout)
                {
                    m_pageTitle = ItemPrintout.getTitle(paperStack);

                    String[] text = ItemPrintout.getText(paperStack);
                    String[] colours = ItemPrintout.getColours(paperStack);

                    for (int y = 0; y < m_page.getHeight(); y++)
                    {
                        String line = y < text.length ? text[y] : "";
                        String colour = y < colours.length
                            ? colours[y]
                            : "";

                        m_page.setLine(y, line, colour, "");
                    }
                }
                else
                {
                    m_pageTitle = "";
                }

                m_page.setCursorPos(0, 0);

                inkStack.shrink(1);

                if (inkStack.isEmpty())
                {
                    m_inventory.set(0, ItemStack.EMPTY);
                }

                paperStack.shrink(1);

                if (paperStack.isEmpty())
                {
                    m_inventory.set(i, ItemStack.EMPTY);
                }

                m_printing = true;

                setChanged();
                updateAnim();

                return true;
            }
        }

        return false;
    }

    // Output page

    private boolean outputPage()
    {
        synchronized (m_page)
        {
            int height = m_page.getHeight();

            String[] lines = new String[height];
            String[] colours = new String[height];

            for (int i = 0; i < height; i++)
            {
                lines[i] = m_page.getLine(i).toString();
                colours[i] = m_page.getTextColourLine(i).toString();
            }

            ItemStack stack =
                ItemPrintout.createSingleFromTitleAndText(
                    m_pageTitle,
                    lines,
                    colours
                );

            synchronized (m_inventory)
            {
                // Output slots are intentionally not valid player input slots.
                // Insert the finished printout directly rather than using
                // InvWrapper, which checks canPlaceItem() and rejects them.
                for (int slot = 7; slot < 13; slot++)
                {
                    if (m_inventory.get(slot).isEmpty())
                    {
                        m_inventory.set(slot, stack);
                        m_printing = false;
                        setChanged();
                        updateAnim();
                        return true;
                    }
                }
            }
        }

        return false;
    }

    // Eject inventory

    private void ejectContents()
    {
        if (level == null || level.isClientSide)
        {
            return;
        }

        synchronized (m_inventory)
        {
            for (int i = 0; i < m_inventory.size(); i++)
            {
                ItemStack stack = m_inventory.get(i);

                if (stack.isEmpty())
                {
                    continue;
                }

                m_inventory.set(i, ItemStack.EMPTY);

                double x = getBlockPos().getX() + 0.5;
                double y = getBlockPos().getY() + 0.75;
                double z = getBlockPos().getZ() + 0.5;

                ItemEntity entity = new ItemEntity(
                    level,
                    x,
                    y,
                    z,
                    stack
                );

                entity.setDeltaMovement(
                    level.random.nextDouble() * 0.2 - 0.1,
                    level.random.nextDouble() * 0.2 - 0.1,
                    level.random.nextDouble() * 0.2 - 0.1
                );

                level.addFreshEntity(entity);
            }
        }

        updateAnim();
    }

    // Block animation

    private void updateAnim()
    {
        synchronized (m_inventory)
        {
            int animation = 0;

            for (int i = 1; i < 7; i++)
            {
                ItemStack stack = m_inventory.get(i);

                if (!stack.isEmpty() && isPaper(stack))
                {
                    animation |= 1;
                    break;
                }
            }

            for (int i = 7; i < 13; i++)
            {
                ItemStack stack = m_inventory.get(i);

                if (!stack.isEmpty() && isPaper(stack))
                {
                    animation |= 2;
                    break;
                }
            }

            setAnim(animation);
        }
    }

    // Forge item handler

    @Override
    public <T> LazyOptional<T> getCapability(
        Capability<T> capability,
        @Nullable Direction side
    )
    {
        if (capability == ForgeCapabilities.ITEM_HANDLER)
        {
            IItemHandler handler;

            if (side == null)
            {
                handler = m_itemHandlerAll;
            }
            else
            {
                int index = side.get3DDataValue();

                if (m_itemHandlerSides[index] == null)
                {
                    m_itemHandlerSides[index] =
                        new SidedInvWrapper(this, side);
                }

                handler = m_itemHandlerSides[index];
            }

            return LazyOptional.of(() -> handler).cast();
        }

        return super.getCapability(capability, side);
    }
    
    public Component getDisplayName()
    {
        return getBlockState().getBlock().getName();
    }
}
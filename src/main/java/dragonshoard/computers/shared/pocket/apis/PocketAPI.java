package dragonshoard.computers.shared.pocket.apis;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.lua.ILuaContext;
import dragonshoard.computers.api.lua.LuaException;
import dragonshoard.computers.api.pocket.IPocketUpgrade;
import dragonshoard.computers.core.apis.ILuaAPI;
import dragonshoard.computers.shared.pocket.core.PocketServerComputer;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;

public class PocketAPI implements ILuaAPI
{
    private final PocketServerComputer m_computer;

    public PocketAPI(PocketServerComputer computer)
    {
        m_computer = computer;
    }

    @Override
    public String[] getNames()
    {
        return new String[] {
            "pocket"
        };
    }

    @Override
    public void startup()
    {
    }

    @Override
    public void advance(double dt)
    {
    }

    @Override
    public void shutdown()
    {
    }

    @Nonnull
    @Override
    public String[] getMethodNames()
    {
        return new String[] {
            "equipBack",
            "unequipBack"
        };
    }

    @Override
    public Object[] callMethod(
        @Nonnull ILuaContext context,
        int method,
        @Nonnull Object[] arguments
    ) throws LuaException, InterruptedException
    {
        switch (method)
        {
            case 0:
                // equipBack
                return context.executeMainThreadTask(() ->
                {
                    Entity entity = m_computer.getEntity();

                    if (!(entity instanceof Player player))
                    {
                        throw new LuaException("Cannot find player");
                    }

                    Inventory inventory = player.getInventory();

                    IPocketUpgrade previousUpgrade = m_computer.getUpgrade();

                    // Search the main inventory, starting at the selected slot.
                    IPocketUpgrade newUpgrade = findUpgrade(
                        inventory.items,
                        inventory.selected,
                        previousUpgrade
                    );

                    // Search the offhand inventory if necessary.
                    if (newUpgrade == null)
                    {
                        newUpgrade = findUpgrade(
                            inventory.offhand,
                            0,
                            previousUpgrade
                        );
                    }

                    if (newUpgrade == null)
                    {
                        throw new LuaException("Cannot find a valid upgrade");
                    }

                    // Remove the previous upgrade and return its crafting item.
                    if (previousUpgrade != null)
                    {
                        ItemStack stack = previousUpgrade.getCraftingItem().copy();

                        if (!stack.isEmpty())
                        {
                            inventory.add(stack);

                            if (!stack.isEmpty())
                            {
                                player.drop(stack, false);
                            }
                        }
                    }

                    // Equip the new upgrade.
                    m_computer.setUpgrade(newUpgrade);

                    return null;
                });

            case 1:
                // unequipBack
                return context.executeMainThreadTask(() ->
                {
                    Entity entity = m_computer.getEntity();

                    if (!(entity instanceof Player player))
                    {
                        throw new LuaException("Cannot find player");
                    }

                    Inventory inventory = player.getInventory();

                    IPocketUpgrade previousUpgrade = m_computer.getUpgrade();

                    if (previousUpgrade == null)
                    {
                        throw new LuaException("Nothing to unequip");
                    }

                    m_computer.setUpgrade(null);

                    ItemStack stack = previousUpgrade.getCraftingItem().copy();

                    if (!stack.isEmpty())
                    {
                        inventory.add(stack);

                        if (!stack.isEmpty())
                        {
                            player.drop(stack, false);
                        }
                    }

                    return null;
                });

            default:
                return null;
        }
    }

    private static IPocketUpgrade findUpgrade(
        NonNullList<ItemStack> inventory,
        int start,
        IPocketUpgrade previous
    )
    {
        for (int i = 0; i < inventory.size(); i++)
        {
            int slot = (i + start) % inventory.size();
            ItemStack stack = inventory.get(slot);

            if (!stack.isEmpty())
            {
                IPocketUpgrade newUpgrade = DragonsComputers.getPocketUpgrade(stack);

                if (newUpgrade != null && newUpgrade != previous)
                {
                    ItemStack remaining = stack.copy();
                    remaining.shrink(1);

                    inventory.set(
                        slot,
                        remaining.isEmpty() ? ItemStack.EMPTY : remaining
                    );

                    return newUpgrade;
                }
            }
        }

        return null;
    }
}
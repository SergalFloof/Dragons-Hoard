package dragonshoard.computers.shared.pocket.core;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.api.pocket.IPocketAccess;
import dragonshoard.computers.api.pocket.IPocketUpgrade;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.ServerComputer;
import dragonshoard.computers.shared.registry.ItemRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Map;

public class PocketServerComputer extends ServerComputer implements IPocketAccess
{
    private IPocketUpgrade m_upgrade;
    private Entity m_entity;
    private ItemStack m_stack;

    public PocketServerComputer(
        Level world,
        int computerID,
        String label,
        int instanceID,
        ComputerFamily family
    )
    {
        super(
            world,
            computerID,
            label,
            instanceID,
            family,
            DragonsComputers.terminalWidth_pocketComputer,
            DragonsComputers.terminalHeight_pocketComputer
        );

        m_upgrade = null;
        m_entity = null;
        m_stack = ItemStack.EMPTY;
    }

    @Nullable
    @Override
    public Entity getEntity()
    {
        return m_entity;
    }

    @Override
    public int getColour()
    {
        return ItemRegistration.POCKET_COMPUTER.get().getColour(m_stack);
    }

    @Override
    public void setColour(int colour)
    {
    	ItemRegistration.POCKET_COMPUTER.get().setColourDirect(m_stack, colour);
        updateUpgradeNBTData();
    }

    @Override
    public int getLight()
    {
        CompoundTag tag = getUserData();

        if (tag.contains("modemLight", CompoundTag.TAG_ANY_NUMERIC))
        {
            return tag.getInt("modemLight");
        }

        return -1;
    }

    @Override
    public void setLight(int colour)
    {
        CompoundTag tag = getUserData();

        if (colour >= 0 && colour <= 0xFFFFFF)
        {
            if (!tag.contains("modemLight", CompoundTag.TAG_ANY_NUMERIC)
                || tag.getInt("modemLight") != colour)
            {
                tag.putInt("modemLight", colour);
                updateUserData();
            }
        }
        else if (tag.contains("modemLight"))
        {
            tag.remove("modemLight");
            updateUserData();
        }
    }

    @Nonnull
    @Override
    public CompoundTag getUpgradeNBTData()
    {
        return ItemRegistration.POCKET_COMPUTER.get().getUpgradeInfo(m_stack);
    }

    @Override
    public void updateUpgradeNBTData()
    {
        if (m_entity instanceof Player player)
        {
            player.getInventory().setChanged();
        }
    }

    @Override
    public void invalidatePeripheral()
    {
        IPeripheral peripheral =
            m_upgrade == null ? null : m_upgrade.createPeripheral(this);

        setPeripheral(2, peripheral);
    }

    @Nonnull
    @Override
    public Map<ResourceLocation, IPeripheral> getUpgrades()
    {
        if (m_upgrade == null)
        {
            return Collections.emptyMap();
        }

        return Collections.singletonMap(
            m_upgrade.getUpgradeID(),
            getPeripheral(2)
        );
    }

    public IPocketUpgrade getUpgrade()
    {
        return m_upgrade;
    }

    /**
     * Set the upgrade for this pocket computer, also updating the item stack.
     *
     * Note this method is not thread safe. It must be called from the server thread.
     *
     * @param upgrade The new upgrade to set it to, may be null.
     */
    public void setUpgrade(IPocketUpgrade upgrade)
    {
        if (m_upgrade == upgrade)
        {
            return;
        }

        synchronized (this)
        {
        	ItemRegistration.POCKET_COMPUTER.get().setUpgrade(m_stack, upgrade);

            if (m_entity instanceof Player player)
            {
                player.getInventory().setChanged();
            }

            m_upgrade = upgrade;
            invalidatePeripheral();
        }
    }

    public synchronized void updateValues(
        Entity entity,
        @Nonnull ItemStack stack,
        IPocketUpgrade upgrade
    )
    {
        if (entity != null)
        {
            Level level = entity.level();

            setWorld(level);
            setPosition(entity.blockPosition());
        }

        m_entity = entity;
        m_stack = stack;

        if (m_upgrade != upgrade)
        {
            m_upgrade = upgrade;
            invalidatePeripheral();
        }
    }
}
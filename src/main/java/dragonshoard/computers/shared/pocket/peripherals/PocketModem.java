package dragonshoard.computers.shared.pocket.peripherals;

import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.api.pocket.IPocketAccess;
import dragonshoard.computers.api.pocket.IPocketUpgrade;
import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.peripheral.common.PeripheralItemFactory;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PocketModem implements IPocketUpgrade
{
    private final boolean m_advanced;

    public PocketModem(boolean advanced)
    {
        this.m_advanced = advanced;
    }

    @Nonnull
    @Override
    public ResourceLocation getUpgradeID()
    {
        return m_advanced
        	? new ResourceLocation("dragons_computers", "advanced_modem")
            : new ResourceLocation("dragons_computers", "wireless_modem");
    }

    @Nonnull
    @Override
    public String getUnlocalisedAdjective()
    {
        return m_advanced
            ? "upgrade.dragons_computers.advanced_modem.adjective"
            : "upgrade.dragons_computers.wireless_modem.adjective";
    }

    @Nonnull
    @Override
    public ItemStack getCraftingItem()
    {
        return PeripheralItemFactory.create(
            m_advanced ? PeripheralType.AdvancedModem : PeripheralType.WirelessModem,
            null,
            1
        );
    }

    @Nullable
    @Override
    public IPeripheral createPeripheral(@Nonnull IPocketAccess access)
    {
        return new PocketModemPeripheral(m_advanced);
    }

    @Override
    public void update(
        @Nonnull IPocketAccess access,
        @Nullable IPeripheral peripheral
    )
    {
        if (peripheral instanceof PocketModemPeripheral modem)
        {
            Entity entity = access.getEntity();

            if (entity instanceof LivingEntity livingEntity)
            {
                modem.setLocation(
                    entity.level(),
                    livingEntity.getX(),
                    livingEntity.getY() + livingEntity.getEyeHeight(),
                    livingEntity.getZ()
                );
            }
            else if (entity != null)
            {
                modem.setLocation(
                    entity.level(),
                    entity.getX(),
                    entity.getY(),
                    entity.getZ()
                );
            }

            access.setLight(modem.isActive() ? 0xBA0000 : -1);
        }
    }
}
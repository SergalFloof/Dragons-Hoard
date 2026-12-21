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

public class PocketSpeaker implements IPocketUpgrade
{
    public PocketSpeaker()
    {
    }

    @Nonnull
    @Override
    public ResourceLocation getUpgradeID()
    {
        return new ResourceLocation("dragons_computers", "speaker");
    }

    @Nonnull
    @Override
    public String getUnlocalisedAdjective()
    {
        return "upgrade.dragons_computers.speaker.adjective";
    }

    @Nonnull
    @Override
    public ItemStack getCraftingItem()
    {
        return PeripheralItemFactory.create(PeripheralType.Speaker, null, 1);
    }

    @Nullable
    @Override
    public IPeripheral createPeripheral(@Nonnull IPocketAccess access)
    {
        return new PocketSpeakerPeripheral();
    }

    @Override
    public void update(
        @Nonnull IPocketAccess access,
        @Nullable IPeripheral peripheral
    )
    {
        if (peripheral instanceof PocketSpeakerPeripheral speaker)
        {
            Entity entity = access.getEntity();

            if (entity instanceof LivingEntity livingEntity)
            {
                speaker.setLocation(
                    entity.level(),
                    livingEntity.getX(),
                    livingEntity.getY() + livingEntity.getEyeHeight(),
                    livingEntity.getZ()
                );
            }
            else if (entity != null)
            {
                speaker.setLocation(
                    entity.level(),
                    entity.getX(),
                    entity.getY(),
                    entity.getZ()
                );
            }

            speaker.update();
        }
    }
}
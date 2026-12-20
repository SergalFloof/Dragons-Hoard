package dan200.computercraft.shared.pocket.peripherals;

import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.pocket.IPocketAccess;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.shared.peripheral.PeripheralType;
import dan200.computercraft.shared.peripheral.common.PeripheralItemFactory;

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
        return new ResourceLocation("computercraft", "speaker");
    }

    @Nonnull
    @Override
    public String getUnlocalisedAdjective()
    {
        return "upgrade.computercraft:speaker.adjective";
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
package dan200.computercraft.shared.util;

import dan200.computercraft.shared.registry.ItemRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class CreativeTabTreasure
{
    private CreativeTabTreasure()
    {
    }

    public static CreativeModeTab create()
    {
        return CreativeModeTab.builder()
            .title(Component.literal("Treasure Disks"))
            .icon(() -> new ItemStack(ItemRegistration.TREASURE_DISK.get()))
            .displayItems((parameters, output) ->
            {
                output.accept(ItemRegistration.TREASURE_DISK.get());
            })
            .build();
    }
}
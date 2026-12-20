package dan200.computercraft.client.gui;

import dan200.computercraft.ComputerCraft;
import dan200.computercraft.shared.media.inventory.ContainerHeldItem;
import dan200.computercraft.shared.registry.ItemRegistration;
import net.minecraft.world.entity.player.Inventory;

public class GuiPocketComputer extends GuiComputer<ContainerHeldItem>
{
    public GuiPocketComputer(
        ContainerHeldItem container,
        Inventory playerInventory
    )
    {
        super(
            container,
            playerInventory,
            ItemRegistration.POCKET_COMPUTER.get().getFamily(container.getStack()),
            ItemRegistration.POCKET_COMPUTER.get().createClientComputer(container.getStack()),
            ComputerCraft.terminalWidth_pocketComputer,
            ComputerCraft.terminalHeight_pocketComputer
        );
    }
}
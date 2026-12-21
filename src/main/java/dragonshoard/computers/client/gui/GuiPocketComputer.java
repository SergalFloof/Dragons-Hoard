package dragonshoard.computers.client.gui;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.media.inventory.ContainerHeldItem;
import dragonshoard.computers.shared.registry.ItemRegistration;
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
            DragonsComputers.terminalWidth_pocketComputer,
            DragonsComputers.terminalHeight_pocketComputer
        );
    }
}
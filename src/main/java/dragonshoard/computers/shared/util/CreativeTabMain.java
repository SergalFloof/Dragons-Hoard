package dragonshoard.computers.shared.util;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.media.items.ItemDiskLegacy;
import dragonshoard.computers.shared.media.items.ItemPrintout;
import dragonshoard.computers.shared.peripheral.PeripheralType;
import dragonshoard.computers.shared.registry.ItemRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class CreativeTabMain
{
	private CreativeTabMain()
	{
	}

	public static CreativeModeTab create()
	{
		return CreativeModeTab.builder()
				.title(Component.translatable("itemGroup.dragons_computers"))
				.icon(() -> new ItemStack(ItemRegistration.COMPUTER.get()))
				.displayItems((parameters, output) ->
				{
					// Computers
					output.accept(ItemRegistration.COMPUTER.get().create(
							-1, null, ComputerFamily.Normal
							));

					output.accept(ItemRegistration.COMPUTER.get().create(
							-1, null, ComputerFamily.Advanced
							));

					output.accept(ItemRegistration.COMMAND_COMPUTER.get());

					// Peripherals
					ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.DiskDrive, null, 1
							);

					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.DiskDrive, null, 1
							));
					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.Printer, null, 1
							));
					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.Monitor, null, 1
							));
					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.AdvancedMonitor, null, 1
							));
					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.Speaker, null, 1
							));
					// Immibis Peripherals
					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.RFIDReader, null, 1
							));

					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.RFIDWriter, null, 1
							));

					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.MagneticReader, null, 1
							));

					// output.accept(ItemRegistration.PERIPHERAL.get().create(
					//              PeripheralType.LANNIC, null, 1
					// ));

					// RFID and Magnetic Cards
					output.accept(ItemRegistration.RFID_CARD.get());
					output.accept(ItemRegistration.MAGNETIC_CARD.get());

					output.accept(ItemRegistration.PERIPHERAL.get().create(
							PeripheralType.WirelessModem, null, 1
							));

					// Networking cable and wired modem
					output.accept(ItemRegistration.CABLE.get());

					output.accept(ItemRegistration.CABLE.get().create(
							PeripheralType.WiredModem,
							null,
							1
							));

					output.accept(ItemRegistration.ADVANCED_MODEM.get());

					// LAN Wire variants
					// for (int type = 0; type < 16; type++)
					// {
					//                  output.accept(
					//                      ItemRegistration.LAN_WIRE.get().create(type, 1)
					//                  );
					// }

					// Media
					for (Colour colour : Colour.VALUES)
					{
						output.accept(ItemDiskLegacy.createFromIDAndColour(
								-1,
								null,
								colour.getHex()
						));
					}
					// Printed media
					output.accept(ItemPrintout.createSingleFromTitleAndText(
							null,
							null,
							null
							));

					output.accept(ItemPrintout.createMultipleFromTitleAndText(
							null,
							null,
							null
							));

					output.accept(ItemPrintout.createBookFromTitleAndText(
							null,
							null,
							null
							));
					output.accept(ItemRegistration.POCKET_COMPUTER.get().create(
							-1,
							null,
							-1,
							ComputerFamily.Normal,
							null
							));

					output.accept(ItemRegistration.POCKET_COMPUTER.get().create(
							-1,
							null,
							-1,
							ComputerFamily.Advanced,
							null
							));

					// Wireless portable computers
					var wirelessModem = DragonsComputers.getPocketUpgrade(
							"dragons_computers:wireless_modem"
					);

					output.accept(ItemRegistration.POCKET_COMPUTER.get().create(
							-1,
							null,
							-1,
							ComputerFamily.Normal,
							wirelessModem
							));

					output.accept(ItemRegistration.POCKET_COMPUTER.get().create(
							-1,
							null,
							-1,
							ComputerFamily.Advanced,
							wirelessModem
							));
				})
				.build();
	}
}
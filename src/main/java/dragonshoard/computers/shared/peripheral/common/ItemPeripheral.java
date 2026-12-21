package dragonshoard.computers.shared.peripheral.common;

import dragonshoard.computers.shared.peripheral.PeripheralType;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nonnull;

public class ItemPeripheral extends ItemPeripheralBase
{
	public ItemPeripheral(Block block, Properties properties)
	{
		super(block, properties);
	}

	@Nonnull
	public ItemStack create(PeripheralType type, String label, int quantity)
	{
		int damage;

		switch (type)
		{
		case DiskDrive:
			damage = 0;
			break;

		case WirelessModem:
			damage = 1;
			break;

		case Monitor:
			damage = 2;
			break;

		case Printer:
			damage = 3;
			break;

		case AdvancedMonitor:
			damage = 4;
			break;

		case Speaker:
			damage = 5;
			break;

		case RFIDReader:
			damage = 6;
			break;

		case RFIDWriter:
			damage = 7;
			break;

		case MagneticReader:
			damage = 8;
			break;

			// case LANNIC:
			//  	damage = 9;
			//   	break;

			default:
				return ItemStack.EMPTY;
		}

		ItemStack stack = new ItemStack(this, quantity);
		stack.setDamageValue(damage);
		stack.getOrCreateTag().putInt("CustomModelData", damage);

		if (label != null)
		{
			stack.setHoverName(Component.literal(label));
		}
		else
		{
			String nameKey;

			switch (type)
			{
			case DiskDrive:
				nameKey = "block.dragons_computers.disk_drive";
				break;

			case WirelessModem:
				nameKey = "block.dragons_computers.wireless_modem";
				break;

			case Monitor:
				nameKey = "block.dragons_computers.monitor";
				break;

			case Printer:
				nameKey = "block.dragons_computers.printer";
				break;

			case AdvancedMonitor:
				nameKey = "block.dragons_computers.advanced_monitor";
				break;

			case Speaker:
				nameKey = "block.dragons_computers.speaker";
				break;

			case RFIDReader:
				nameKey = "block.dragons_computers.rfid_reader";
				break;

			case RFIDWriter:
				nameKey = "block.dragons_computers.rfid_writer";
				break;

			case MagneticReader:
				nameKey = "block.dragons_computers.magnetic_reader";
				break;

				// case LANNIC:
				//      nameKey = "block.dragons_computers.lan_nic";
				//      break;

			default:
				nameKey = "block.dragons_computers.peripheral";
				break;
			}

			stack.setHoverName(Component.translatable(nameKey));
		}

		return stack;
	}

	@Override
	public PeripheralType getPeripheralType(int damage)
	{
		switch (damage)
		{
		case 1:
			return PeripheralType.WirelessModem;

		case 2:
			return PeripheralType.Monitor;

		case 3:
			return PeripheralType.Printer;

		case 4:
			return PeripheralType.AdvancedMonitor;

		case 5:
			return PeripheralType.Speaker;

		case 6:
			return PeripheralType.RFIDReader;

		case 7:
			return PeripheralType.RFIDWriter;

		case 8:
			return PeripheralType.MagneticReader;

		// case 9:
		//     return PeripheralType.LANNIC;

			case 0:
			default:
				return PeripheralType.DiskDrive;
		}
	}
}
package dragonshoard.binnie.core.network.packet;

import dragonshoard.binnie.core.network.BinnieCorePacketID;
import net.minecraft.nbt.CompoundTag;

public class MessageCraftGUI extends MessageNBT {
	public MessageCraftGUI(final MessageBinnie message) {
		super(message);
	}

	public MessageCraftGUI(final CompoundTag action) {
		super(BinnieCorePacketID.CRAFT_GUI_ACTION.ordinal(), action);
	}
}

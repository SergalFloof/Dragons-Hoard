package dragonshoard.arboretum.core.gui.minecraft;

import dragonshoard.arboretum.core.machines.transfer.TransferRequest;

public interface IWindowAffectsShiftClick {
	void alterRequest(final TransferRequest request);
}

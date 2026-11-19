package dragonshoard.forestry.core.circuits;


import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.api.circuits.ICircuitSocketType;
import dragonshoard.forestry.core.utils.Translator;

public class CircuitLayout implements ICircuitLayout {
	private final String uid;
	private final ICircuitSocketType socketType;

	public CircuitLayout(String uid, ICircuitSocketType socketType) {
		this.uid = uid;
		this.socketType = socketType;
	}

	@Override
	public String getUID() {
		return "dragonshoard.forestry." + this.uid;
	}

	@Override
	public String getName() {
		return Translator.translateToLocal("for.circuit.layout." + this.uid);
	}

	@Override
	public String getUsage() {
		return Translator.translateToLocal("for.circuit.layout." + this.uid + ".usage");
	}

	@Override
	public ICircuitSocketType getSocketType() {
		return socketType;
	}
}

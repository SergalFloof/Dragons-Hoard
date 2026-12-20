package dragonshoard.arboretum.core.circuits;


import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.circuits.ICircuitSocketType;
import dragonshoard.core.util.Translator;

public class CircuitLayout implements ICircuitLayout {
	private final String uid;
	private final ICircuitSocketType socketType;

	public CircuitLayout(String uid, ICircuitSocketType socketType) {
		this.uid = uid;
		this.socketType = socketType;
	}

	@Override
	public String getUID() {
		return "dragonshoard.arboretum." + this.uid;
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

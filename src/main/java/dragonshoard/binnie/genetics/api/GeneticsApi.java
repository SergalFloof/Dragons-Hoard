package dragonshoard.binnie.genetics.api;

import dragonshoard.binnie.genetics.api.acclimatiser.IAcclimatiserManager;
import dragonshoard.binnie.genetics.api.analyst.IAnalystManager;

import javax.annotation.Nullable;

public class GeneticsApi {
	@Nullable
	public static IAcclimatiserManager acclimatiserManager;

	@Nullable
	public static IAnalystManager analystManager;
}

package dragonshoard.forestry.api.genetics;



import javax.annotation.Nullable;

import dragonshoard.forestry.api.genetics.acclimatiser.IAcclimatiserManager;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;

public class GeneticsApi {
	@Nullable
	public static IAcclimatiserManager acclimatiserManager;

	@Nullable
	public static IAnalystManager analystManager;
}

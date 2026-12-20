package dragonshoard.arboretum.api.genetics;



import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.acclimatiser.IAcclimatiserManager;
import dragonshoard.arboretum.api.genetics.analyst.IAnalystManager;

public class GeneticsApi {
	@Nullable
	public static IAcclimatiserManager acclimatiserManager;

	@Nullable
	public static IAnalystManager analystManager;
}

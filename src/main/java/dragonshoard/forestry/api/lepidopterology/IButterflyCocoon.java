package dragonshoard.forestry.api.lepidopterology;

import dragonshoard.forestry.api.genetics.IHousing;

public interface IButterflyCocoon extends IHousing {

	IButterfly getCaterpillar();

	void setCaterpillar(IButterfly butterfly);

	boolean isSolid();

}

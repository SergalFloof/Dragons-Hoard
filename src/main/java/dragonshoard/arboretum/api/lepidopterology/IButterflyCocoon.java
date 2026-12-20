package dragonshoard.arboretum.api.lepidopterology;

import dragonshoard.arboretum.api.genetics.IHousing;

public interface IButterflyCocoon extends IHousing {

	IButterfly getCaterpillar();

	void setCaterpillar(IButterfly butterfly);

	boolean isSolid();

}

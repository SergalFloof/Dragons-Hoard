package dragonshoard.forestry.genetics.gui;

import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.api.genetics.analyst.IAnalystIcons;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.core.render.ForestrySprite;


public final class Icons implements IAnalystIcons {
	private final ForestrySprite iconNight = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.night");
	private final ForestrySprite iconDaytime = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.day");
	private final ForestrySprite iconAllDay = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.allday");
	private final ForestrySprite iconRain = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.rain");
	private final ForestrySprite iconNoRain = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.norain");
	private final ForestrySprite iconSky = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.sky");
	private final ForestrySprite iconNoSky = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.nosky");
	private final ForestrySprite iconFire = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.fire");
	private final ForestrySprite iconNoFire = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.nofire");
	private final ForestrySprite iconAdd = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.add");
	private final ForestrySprite iconArrow = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.arrow");
	private final ForestrySprite iconAdd0 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.add.0");
	private final ForestrySprite iconArrow0 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.arrow.0");
	private final ForestrySprite iconAdd1 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.add.1");
	private final ForestrySprite iconArrow1 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.arrow.1");

	@Override
	public ForestrySprite getIconNight() {
		return iconNight;
	}

	@Override
	public ForestrySprite getIconDaytime() {
		return iconDaytime;
	}

	@Override
	public ForestrySprite getIconAllDay() {
		return iconAllDay;
	}

	@Override
	public ForestrySprite getIconRain() {
		return iconRain;
	}

	@Override
	public ForestrySprite getIconNoRain() {
		return iconNoRain;
	}

	@Override
	public ForestrySprite getIconSky() {
		return iconSky;
	}

	@Override
	public ForestrySprite getIconNoSky() {
		return iconNoSky;
	}

	@Override
	public ForestrySprite getIconFire() {
		return iconFire;
	}

	@Override
	public ForestrySprite getIconNoFire() {
		return iconNoFire;
	}

	@Override
	public ForestrySprite getIconAdd() {
		return iconAdd;
	}

	@Override
	public ForestrySprite getIconArrow() {
		return iconArrow;
	}

	@Override
	public ForestrySprite getIconAdd0() {
		return iconAdd0;
	}

	@Override
	public ForestrySprite getIconArrow0() {
		return iconArrow0;
	}

	@Override
	public ForestrySprite getIconAdd1() {
		return iconAdd1;
	}

	@Override
	public ForestrySprite getIconArrow1() {
		return iconArrow1;
	}
}

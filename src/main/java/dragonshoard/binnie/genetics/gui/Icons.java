package dragonshoard.binnie.genetics.gui;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.binnie.core.BinnieCore;
import dragonshoard.forestry.core.render.ForestrySprite;
import dragonshoard.binnie.genetics.api.analyst.IAnalystIcons;

public final class Icons implements IAnalystIcons {
	private final BinnieSprite iconNight = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.night");
	private final BinnieSprite iconDaytime = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.day");
	private final BinnieSprite iconAllDay = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.allday");
	private final BinnieSprite iconRain = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.rain");
	private final BinnieSprite iconNoRain = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.norain");
	private final BinnieSprite iconSky = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.sky");
	private final BinnieSprite iconNoSky = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.nosky");
	private final BinnieSprite iconFire = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.fire");
	private final BinnieSprite iconNoFire = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.nofire");
	private final BinnieSprite iconAdd = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.add");
	private final BinnieSprite iconArrow = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.arrow");
	private final BinnieSprite iconAdd0 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.add.0");
	private final BinnieSprite iconArrow0 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.arrow.0");
	private final BinnieSprite iconAdd1 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.add.1");
	private final BinnieSprite iconArrow1 = ForestryResourceManager.getInstance().getItemSprite(BinnieCore.getInstance(), "gui/analyst.arrow.1");

	@Override
	public BinnieSprite getIconNight() {
		return iconNight;
	}

	@Override
	public BinnieSprite getIconDaytime() {
		return iconDaytime;
	}

	@Override
	public BinnieSprite getIconAllDay() {
		return iconAllDay;
	}

	@Override
	public BinnieSprite getIconRain() {
		return iconRain;
	}

	@Override
	public BinnieSprite getIconNoRain() {
		return iconNoRain;
	}

	@Override
	public BinnieSprite getIconSky() {
		return iconSky;
	}

	@Override
	public BinnieSprite getIconNoSky() {
		return iconNoSky;
	}

	@Override
	public BinnieSprite getIconFire() {
		return iconFire;
	}

	@Override
	public BinnieSprite getIconNoFire() {
		return iconNoFire;
	}

	@Override
	public BinnieSprite getIconAdd() {
		return iconAdd;
	}

	@Override
	public BinnieSprite getIconArrow() {
		return iconArrow;
	}

	@Override
	public BinnieSprite getIconAdd0() {
		return iconAdd0;
	}

	@Override
	public BinnieSprite getIconArrow0() {
		return iconArrow0;
	}

	@Override
	public BinnieSprite getIconAdd1() {
		return iconAdd1;
	}

	@Override
	public BinnieSprite getIconArrow1() {
		return iconArrow1;
	}
}

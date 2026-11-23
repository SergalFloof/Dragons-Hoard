
package dragonshoard.forestry.genetics.gui;

import dragonshoard.forestry.api.genetics.analyst.IAnalystIcons;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.render.ForestryResourceManager;
import dragonshoard.forestry.core.render.ForestrySprite;

public final class Icons implements IAnalystIcons {

    private final ForestrySprite iconNight = getSprite("gui/analyst.night");
    private final ForestrySprite iconDaytime = getSprite("gui/analyst.day");
    private final ForestrySprite iconAllDay = getSprite("gui/analyst.allday");
    private final ForestrySprite iconRain = getSprite("gui/analyst.rain");
    private final ForestrySprite iconNoRain = getSprite("gui/analyst.norain");
    private final ForestrySprite iconSky = getSprite("gui/analyst.sky");
    private final ForestrySprite iconNoSky = getSprite("gui/analyst.nosky");
    private final ForestrySprite iconFire = getSprite("gui/analyst.fire");
    private final ForestrySprite iconNoFire = getSprite("gui/analyst.nofire");
    private final ForestrySprite iconAdd = getSprite("gui/analyst.add");
    private final ForestrySprite iconArrow = getSprite("gui/analyst.arrow");
    private final ForestrySprite iconAdd0 = getSprite("gui/analyst.add.0");
    private final ForestrySprite iconArrow0 = getSprite("gui/analyst.arrow.0");
    private final ForestrySprite iconAdd1 = getSprite("gui/analyst.add.1");
    private final ForestrySprite iconArrow1 = getSprite("gui/analyst.arrow.1");

    private static ForestrySprite getSprite(String path) {
        return ForestryResourceManager.getInstance()
                .getItemSprite(Constants.CORE_MOD_ID, path);
    }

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

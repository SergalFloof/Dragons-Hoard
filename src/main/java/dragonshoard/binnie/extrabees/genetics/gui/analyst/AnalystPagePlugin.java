package dragonshoard.binnie.extrabees.genetics.gui.analyst;

import dragonshoard.binnie.core.api.gui.IArea;
import dragonshoard.binnie.core.api.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.ControlText;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.geometry.Area;
import dragonshoard.forestry.core.gui.geometry.TextJustification;
import dragonshoard.forestry.core.gui.minecraft.control.ControlIconDisplay;
import dragonshoard.forestry.genetics.api.analyst.AnalystConstants;
import dragonshoard.forestry.genetics.api.analyst.IAnalystIcons;
import dragonshoard.forestry.genetics.api.analyst.IAnalystManager;
import dragonshoard.forestry.genetics.api.analyst.IAnalystPagePlugin;
import dragonshoard.forestry.genetics.api.analyst.IBehaviourPlugin;
import dragonshoard.forestry.genetics.api.analyst.IBiologyPlugin;
import dragonshoard.forestry.genetics.api.analyst.IClimatePlugin;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.core.util.TimeUtil;
import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.apiculture.IAlleleBeeEffect;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IAlleleTolerance;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.apiculture.ModuleApiculture;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public class AnalystPagePlugin implements IAnalystPagePlugin<IBee> {
	@Override
	public boolean handles(IIndividual individual) {
		return individual instanceof IBee;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addAnalystPages(IBee individual, IWidget parent, IArea pageSize, List<ITitledWidget> analystPages, IAnalystManager analystManager) {
		analystPages.add(analystManager.createClimatePage(parent, pageSize, individual, new ClimatePlugin()));
		analystPages.add(new AnalystPageBeeProducts(parent, pageSize, individual, analystManager));
		analystPages.add(analystManager.createBiologyPage(parent, pageSize, individual, new BiologyPlugin()));
		analystPages.add(analystManager.createBehaviorPage(parent, pageSize, individual, new BehaviorPlugin()));
	}

	private static class BiologyPlugin implements IBiologyPlugin<IBee> {
		@Override
		@SideOnly(Side.CLIENT)
		public int addBiologyPages(IBee bee, IWidget parent, int y, IAnalystManager analystManager) {
			IAnalystIcons icons = analystManager.getIcons();
			if (bee.getGenome().getNeverSleeps()) {
				new ControlIconDisplay(parent, (parent.getWidth() - 64) / 2, y, icons.getIconAllDay())
					.addTooltip(Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".allDay"));
			} else if (bee.getGenome().getPrimary().isNocturnal()) {
				new ControlIconDisplay(parent, (parent.getWidth() - 64) / 2, y, icons.getIconNight())
					.addTooltip(Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".night"));
			} else {
				new ControlIconDisplay(parent, (parent.getWidth() - 64) / 2, y, icons.getIconDaytime())
					.addTooltip(Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".day"));
			}

			if (!bee.getGenome().getToleratesRain()) {
				new ControlIconDisplay(parent, (parent.getWidth() - 64) / 2 + 24, y, icons.getIconNoRain())
					.addTooltip(Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".notRain"));
			} else {
				new ControlIconDisplay(parent, (parent.getWidth() - 64) / 2 + 24, y, icons.getIconRain())
					.addTooltip(Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".rain"));
			}

			if (bee.getGenome().getCaveDwelling()) {
				new ControlIconDisplay(parent, (parent.getWidth() - 64) / 2 + 48, y, icons.getIconNoSky())
					.addTooltip(Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".underground"));
			} else {
				new ControlIconDisplay(parent, (parent.getWidth() - 64) / 2 + 48, y, icons.getIconSky())
					.addTooltip(Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".notUnderground"));
			}
			y += 30;

			int fertility = bee.getGenome().getFertility();
			if (fertility > 1) {
				new ControlTextCentered(parent, y, TextFormatting.BOLD + Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".fertility.drones", fertility))
					.setColor(parent.getColor());
			} else {
				new ControlTextCentered(parent, y, TextFormatting.BOLD + Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".fertility.drone"))
					.setColor(parent.getColor());
			}

			y += 22;
			new ControlTextCentered(parent, y, Translator.translateToLocal(AnalystConstants.BIOLOGY_KEY + ".averageLifespan"))
				.setColor(parent.getColor());

			y += 12;
			int lifespan = bee.getGenome().getLifespan() * ModuleApiculture.ticksPerBeeWorkCycle;
			new ControlTextCentered(parent, y, TextFormatting.BOLD + TimeUtil.getMCDayString(lifespan * (bee.getGenome().getNeverSleeps() ? 1.0f : 2.0f)))
				.setColor(parent.getColor());
			y += 22;
			return y;
		}
	}

	private static class BehaviorPlugin implements IBehaviourPlugin<IBee> {
		@Override
		@SideOnly(Side.CLIENT)
		public int addBehaviourPages(IBee bee, IWidget parent, int y) {
			y += 8;
			int fertility = bee.getGenome().getFlowering();
			new ControlTextCentered(parent, y, Translator.translateToLocal(AnalystConstants.BEHAVIOUR_KEY + ".pollinatesNearby") + '\n' + bee.getGenome().getFlowerProvider().getDescription())
				.setColor(parent.getColor());
			y += 20;

			new ControlTextCentered(parent, y, Translator.translateToLocal(AnalystConstants.BEHAVIOUR_KEY + ".everyTime", TimeUtil.getTimeString(ModuleApiculture.ticksPerBeeWorkCycle * 100 / fertility)))
				.setColor(parent.getColor());
			y += 22;

			IAlleleBeeEffect effect = bee.getGenome().getEffect();
			Vec3i t = bee.getGenome().getTerritory();
			if (!effect.getUID().contains("None")) {
				String effectDesc = Translator.translateToLocalOrBlank("binniecore.allele." + effect.getUID() + ".desc");
				String loc = effectDesc.isEmpty()
					? Translator.translateToLocal(AnalystConstants.BEHAVIOUR_KEY + ".effect", effect.getAlleleName())
					: effectDesc;

				new ControlText(parent, new Area(4, y, parent.getWidth() - 8, 0), loc, TextJustification.TOP_CENTER)
					.setColor(parent.getColor());
				y += (int) (CraftGUI.RENDER.textHeight(loc, parent.getWidth() - 8) + 1.0f);

				new ControlTextCentered(parent, y, Translator.translateToLocal(AnalystConstants.BEHAVIOUR_KEY + ".withinBlocks", (int) (t.getX() / 2.0f)))
					.setColor(parent.getColor());
				y += 22;
			}

			new ControlTextCentered(parent, y, Translator.translateToLocal(AnalystConstants.BEHAVIOUR_KEY + ".territory", t.getX(), t.getY(), t.getZ()))
				.setColor(parent.getColor());
			y += 22;
			return y;
		}
	}

	private static class ClimatePlugin implements IClimatePlugin<IBee> {

		@Override
		public EnumTolerance getTemperatureTolerance(IBee bee) {
			IBeeGenome genome = bee.getGenome();
			IAlleleTolerance tolerance = (IAlleleTolerance) genome.getActiveAllele(EnumBeeChromosome.TEMPERATURE_TOLERANCE);
			return tolerance.getValue();
		}

		@Override
		public EnumTolerance getHumidityTolerance(IBee bee) {
			IBeeGenome genome = bee.getGenome();
			IAlleleTolerance tolerance = (IAlleleTolerance) genome.getActiveAllele(EnumBeeChromosome.HUMIDITY_TOLERANCE);
			return tolerance.getValue();
		}

		@Override
		public boolean showHumiditySection() {
			return true;
		}
	}
}

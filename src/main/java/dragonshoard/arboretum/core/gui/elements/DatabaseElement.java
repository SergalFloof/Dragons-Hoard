
package dragonshoard.arboretum.core.gui.elements;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.util.function.BiFunction;
import java.util.function.Function;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.genetics.DatabaseMode;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleInteger;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.gui.GuiElementAlignment;
import dragonshoard.arboretum.api.gui.IDatabaseElement;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IElementLayout;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.style.ITextStyle;
import dragonshoard.arboretum.core.gui.elements.layouts.PaneLayout;
import dragonshoard.arboretum.core.gui.elements.layouts.VerticalLayout;
import dragonshoard.core.util.Translator;

@OnlyIn(Dist.CLIENT)
public class DatabaseElement extends VerticalLayout implements IDatabaseElement {
	private DatabaseMode mode = DatabaseMode.ACTIVE;

	@Nullable
	private IIndividual individual;

	private int secondColumn;
	private int thirdColumn;

	public DatabaseElement(int width) {
		super(0, 0, width);
		this.secondColumn = width / 2;
	}

	@Override
	public void init(
			DatabaseMode mode,
			IIndividual individual,
			int secondColumn,
			int thirdColumn) {
		this.mode = mode;
		this.individual = individual;
		this.secondColumn = secondColumn;
		this.thirdColumn = thirdColumn;
	}

	@Nullable
	public IIndividual getIndividual() {
		return individual;
	}

	public IGenome getGenome() {
		Preconditions.checkNotNull(
				individual,
				"Database Element has not been initialised.");
		return individual.getGenome();
	}

	@Override
	public void addFertilityLine(
			String chromosomeName,
			IChromosomeType chromosome,
			int texOffset) {
		IGenome genome = getGenome();
		IAllele activeAllele = genome.getActiveAllele(chromosome);
		IAllele inactiveAllele = genome.getInactiveAllele(chromosome);

		if (mode == DatabaseMode.BOTH) {
			if (!(activeAllele instanceof IAlleleInteger)
					|| !(inactiveAllele instanceof IAlleleInteger)) {
				return;
			}

			addLine(
					chromosomeName,
					GuiElementFactory.INSTANCE.createFertilityInfo(
							(IAlleleInteger) activeAllele, texOffset),
					GuiElementFactory.INSTANCE.createFertilityInfo(
							(IAlleleInteger) inactiveAllele, texOffset));
		} else {
			boolean active = mode == DatabaseMode.ACTIVE;
			IAllele allele = active ? activeAllele : inactiveAllele;

			if (!(allele instanceof IAlleleInteger)) {
				return;
			}

			addLine(
					chromosomeName,
					GuiElementFactory.INSTANCE.createFertilityInfo(
							(IAlleleInteger) allele, texOffset));
		}
	}

	@Override
	public void addToleranceLine(IChromosomeType chromosome) {
		IAllele allele = getGenome().getActiveAllele(chromosome);

		if (!(allele instanceof IAlleleTolerance)) {
			return;
		}

		addLine(
				"  " + Translator.translateToLocal("for.gui.tolerance"),
				GuiElementFactory.INSTANCE.createToleranceInfo(
						(IAlleleTolerance) allele));
	}

	@Override
	public void addMutation(
			int x,
			int y,
			int width,
			int height,
			IMutation mutation,
			IAllele species,
			IBreedingTracker breedingTracker) {
		IGuiElement element = GuiElementFactory.INSTANCE.createMutation(
				x, y, width, height, mutation, species, breedingTracker);

		if (element != null) {
			add(element);
		}
	}

	@Override
	public void addMutationResultant(
			int x,
			int y,
			int width,
			int height,
			IMutation mutation,
			IBreedingTracker breedingTracker) {
		IGuiElement element = GuiElementFactory.INSTANCE.createMutationResultant(
				x, y, width, height, mutation, breedingTracker);

		if (element != null) {
			add(element);
		}
	}

	@Override
	public void addLine(
			String firstText,
			String secondText,
			boolean dominant) {
		addLine(
				firstText,
				secondText,
				GuiElementFactory.GUI_STYLE,
				GuiElementFactory.INSTANCE.getStateStyle(dominant));
	}

	@Override
	public void addLine(
			String leftText,
			Function<Boolean, String> toText,
			boolean dominant) {
		if (mode == DatabaseMode.BOTH) {
			addLine(
					leftText,
					toText.apply(true),
					toText.apply(false),
					dominant,
					dominant);
		} else {
			addLine(leftText, toText.apply(mode == DatabaseMode.ACTIVE), dominant);
		}
	}

	@Override
	public void addLine(
			String leftText,
			Function<Boolean, String> toText,
			IChromosomeType chromosome) {
		IGenome genome = getGenome();
		IAllele activeAllele = genome.getActiveAllele(chromosome);
		IAllele inactiveAllele = genome.getInactiveAllele(chromosome);

		if (mode == DatabaseMode.BOTH) {
			addLine(
					leftText,
					toText.apply(true),
					toText.apply(false),
					activeAllele.isDominant(),
					inactiveAllele.isDominant());
		} else {
			boolean active = mode == DatabaseMode.ACTIVE;
			IAllele allele = active ? activeAllele : inactiveAllele;
			addLine(leftText, toText.apply(active), allele.isDominant());
		}
	}

	public void addLine(
			String firstText,
			String secondText,
			String thirdText,
			boolean secondDominant,
			boolean thirdDominant) {
		// TODO: Implement the three-column database row.
	}

	@Override
	public final void addLine(
			String chromosomeName,
			IChromosomeType chromosome) {
		addLine(
				chromosomeName,
				(allele, active) -> allele.getAlleleName(),
				chromosome);
	}

	@Override
	public void addLine(
			String firstText,
			String secondText,
			ITextStyle firstStyle,
			ITextStyle secondStyle) {
		IElementLayout first = addSplitText(
				width, firstText, GuiElementAlignment.TOP_LEFT, firstStyle);
		IElementLayout second = addSplitText(
				width, secondText, GuiElementAlignment.TOP_LEFT, secondStyle);

		addLine(first, second);
	}

	private IElementLayout addSplitText(
			int width,
			String text,
			GuiElementAlignment alignment,
			ITextStyle style) {
		Font font = Minecraft.getInstance().font;
		IElementLayout vertical = new VerticalLayout(width);


		for (FormattedText splitText : font.getSplitter().splitLines(
				text, 70, net.minecraft.network.chat.Style.EMPTY)) {
			vertical.label(splitText.getString(), alignment, style);
		}


		return vertical;
	}

	private void addLine(String chromosomeName, IGuiElement right) {
		int center = width / 2;
		IGuiElement first = addSplitText(
				center,
				chromosomeName,
				GuiElementAlignment.TOP_LEFT,
				GuiElementFactory.GUI_STYLE);

		addLine(first, right);
	}

	private void addLine(
			String chromosomeName,
			IGuiElement second,
			IGuiElement third) {
		int center = width / 2;
		IGuiElement first = addSplitText(
				center,
				chromosomeName,
				GuiElementAlignment.TOP_LEFT,
				GuiElementFactory.GUI_STYLE);

		addLine(first, second, third);
	}

	private void addLine(
			IGuiElement first,
			IGuiElement second,
			IGuiElement third) {
		IElementGroup panel = new PaneLayout(width, 0);

		first.setAlign(GuiElementAlignment.MIDDLE_LEFT);
		second.setAlign(GuiElementAlignment.MIDDLE_LEFT);
		third.setAlign(GuiElementAlignment.MIDDLE_LEFT);

		panel.add(first);
		panel.add(second);
		panel.add(third);

		second.setXPosition(secondColumn);
		third.setXPosition(thirdColumn);

		add(panel);
	}

	private void addLine(IGuiElement first, IGuiElement second) {
		IElementGroup panel = new PaneLayout(width, 0);

		first.setAlign(GuiElementAlignment.MIDDLE_LEFT);
		second.setAlign(GuiElementAlignment.MIDDLE_LEFT);

		panel.add(first);
		panel.add(second);

		second.setXPosition(secondColumn);

		add(panel);
	}

	@Override
	public <A extends IAllele> void addLine(
			String chromosomeName,
			BiFunction<A, Boolean, String> toText,
			IChromosomeType chromosome) {
		addAlleleRow(chromosomeName, toText, chromosome, null);
	}

	@Override
	public <A extends IAllele> void addLine(
			String chromosomeName,
			BiFunction<A, Boolean, String> toText,
			IChromosomeType chromosome,
			boolean dominant) {
		addAlleleRow(chromosomeName, toText, chromosome, dominant);
	}

	@SuppressWarnings("unchecked")
	private <A extends IAllele> void addAlleleRow(
			String chromosomeName,
			BiFunction<A, Boolean, String> toText,
			IChromosomeType chromosome,
			@Nullable Boolean dominant) {
		IGenome genome = getGenome();
		A activeAllele = (A) genome.getActiveAllele(chromosome);
		A inactiveAllele = (A) genome.getInactiveAllele(chromosome);

		if (mode == DatabaseMode.BOTH) {
			addLine(
					chromosomeName,
					toText.apply(activeAllele, true),
					toText.apply(inactiveAllele, false),
					dominant != null ? dominant : activeAllele.isDominant(),
							dominant != null ? dominant : inactiveAllele.isDominant());
		} else {
			boolean active = mode == DatabaseMode.ACTIVE;
			A allele = active ? activeAllele : inactiveAllele;

			addLine(
					chromosomeName,
					toText.apply(allele, active),
					dominant != null ? dominant : allele.isDominant());
		}
	}

	@Override
	public void addSpeciesLine(
			String firstText,
			@Nullable String secondText,
			IChromosomeType chromosome) {
		// The original implementation was commented out.
	}
}

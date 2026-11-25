package dragonshoard.forestry.core.genetics;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;

public class ForestryAllele {
	public enum Lifespan {
		Shortest,
		Shorter,
		Short,
		Shortened,
		Normal,
		Elongated,
		Long,
		Longer,
		Longest;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.lifespan" + this.toString());
		}
	}

	public enum Speed {
		Slowest,
		Slower,
		Slow,
		Normal,
		Fast,
		Faster,
		Fastest;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.speed" + this.toString());
		}
	}

	public enum Fertility {
		Low,
		Normal,
		High,
		Maximum;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.fertility" + this.toString());
		}
	}

	public enum Flowering {
		Slowest,
		Slower,
		Slow,
		Average,
		Fast,
		Faster,
		Fastest,
		Maximum;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.flowering" + this.toString());
		}
	}

	public enum Territory {
		Average,
		Large,
		Larger,
		Largest;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.territory" + this.toString());
		}
	}

	public enum Sappiness {
		Lowest,
		Lower,
		Low,
		Average,
		High,
		Higher,
		Highest;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.sappiness" + this.toString());
		}
	}

	public enum TreeHeight {
		Smallest,
		Smaller,
		Small,
		Average,
		Large,
		Larger,
		Largest,
		Gigantic;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.height" + this.toString());
		}
	}

	public enum Size {
		Smallest,
		Smaller,
		Small,
		Average,
		Large,
		Larger,
		Largest;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.size" + this.toString());
		}
	}

	public enum Saplings {
		Lowest,
		Lower,
		Low,
		Average,
		High,
		Higher,
		Highest;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.saplings" + name());
		}
	}

	public enum Yield {
		Lowest,
		Lower,
		Low,
		Average,
		High,
		Higher,
		Highest;

		public IAllele getAllele() {
		    return AlleleManager.alleleRegistry.getAllele(
		            "dragonshoard.forestry.yield"
		                    + name().toLowerCase(java.util.Locale.ROOT)
		    );
		}
	}

	public enum Maturation {
		Slowest,
		Slower,
		Slow,
		Average,
		Fast,
		Faster,
		Fastest;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.maturation" + this.toString());
		}
	}

	public enum Bool {
		True,
		False;

		public static IAllele get(final boolean bool) {
			return (bool ? Bool.True : Bool.False).getAllele();
		}

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.bool" + this.toString());
		}
	}

	public enum Growth {
		Tropical;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.growth" + this.toString());
		}
	}

	public enum Int {
		Int1,
		Int2,
		Int3,
		Int4,
		Int5,
		Int6,
		Int7,
		Int8,
		Int9,
		Int10;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.i" + (this.ordinal() + 1) + 'd');
		}
	}

	public enum BeeSpecies {
		Modest,
		Noble,
		Forest,
		Rural,
		Marshy,
		Sinister,
		Tropical,
		Wintry,
		Merry,
		Austere,
		Imperial,
		Ended,
		Meadows,
		Common,
		Frugal,
		Unweary,
		Diligent,
		Majestic,
		Cultivated,
		Industrious,
		Valiant,
		Secluded,
		Hermitic,
		Spectral,
		Exotic,
		Fiendish,
		Monastic,
		Steadfast,
		Miry,
		Farmerly,
		Boggy,
		Demonic;

		public IAlleleBeeSpecies getAllele() {
			return (IAlleleBeeSpecies) AlleleManager.alleleRegistry.getAllele("dragonshoard.forestry.species" + this.toString());
		}

		public IAllele[] getTemplate() {
			return BeeManager.beeRoot.getTemplate(this.getAllele().getUID());
		}
	}
}

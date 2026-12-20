package dragonshoard.arboretum.core.genetics;

import java.util.Locale;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.alleles.AlleleHelper;
import dragonshoard.arboretum.core.genetics.alleles.EnumAllele;

public class ForestryAllele {
	
	private static IAllele requireAllele(String uid) {
	    IAllele allele = AlleleManager.alleleRegistry.getAllele(uid);

	    if (allele == null) {
	        throw new IllegalStateException(
	                "Missing Arboretum allele registration: " + uid
	        );
	    }

	    return allele;
	}
	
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
		    EnumAllele.Lifespan value =
		            EnumAllele.Lifespan.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Speed value =
		            EnumAllele.Speed.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
		}
	}

	public enum Fertility {
		Low,
		Normal,
		High,
		Maximum;

		public IAllele getAllele() {
		    EnumAllele.Fertility value =
		            EnumAllele.Fertility.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Flowering value =
		            EnumAllele.Flowering.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
		}
	}

	public enum Territory {
		Average,
		Large,
		Larger,
		Largest;

		public IAllele getAllele() {
		    EnumAllele.Territory value =
		            EnumAllele.Territory.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Sappiness value =
		            EnumAllele.Sappiness.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Height value =
		            EnumAllele.Height.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Size value =
		            EnumAllele.Size.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Saplings value =
		            EnumAllele.Saplings.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Yield value =
		            EnumAllele.Yield.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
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
		    EnumAllele.Maturation value =
		            EnumAllele.Maturation.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
		}
	}

	public enum Bool {
		True,
		False;

		public static IAllele get(final boolean bool) {
			return (bool ? Bool.True : Bool.False).getAllele();
		}

		public IAllele getAllele() {
		    EnumAllele.Fireproof value =
		            EnumAllele.Fireproof.valueOf(name().toUpperCase(Locale.ROOT));

		    return requireAllele(AlleleHelper.getUid(value));
		}
	}

	public enum Growth {
		Tropical;

		public IAllele getAllele() {
			return AlleleManager.alleleRegistry.getAllele(Constants.ARBORETUM_LANG_PREFIX + ".growth" + this.toString());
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
		    return requireAllele(
		            Constants.MOD_ID + ".i" + (ordinal() + 1) + "d"
		    );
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
			return (IAlleleBeeSpecies) AlleleManager.alleleRegistry.getAllele(Constants.ARBORETUM_LANG_PREFIX + ".species" + this.toString());
		}

		public IAllele[] getTemplate() {
			return BeeManager.beeRoot.getTemplate(this.getAllele().getUID());
		}
	}
}

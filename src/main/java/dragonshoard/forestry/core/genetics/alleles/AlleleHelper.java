package dragonshoard.forestry.core.genetics.alleles;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import net.minecraft.core.Vec3i;

import dragonshoard.forestry.api.apiculture.EnumBeeChromosome;
import dragonshoard.forestry.api.arboriculture.EnumTreeChromosome;
import dragonshoard.forestry.api.core.EnumHumidity;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.EnumTolerance;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleBoolean;
import dragonshoard.forestry.api.genetics.IAlleleInteger;
import dragonshoard.forestry.api.genetics.IAlleleTolerance;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.apiculture.flowers.FlowerProvider;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;

public class AlleleHelper implements IAlleleHelper {

	private static final String modId = Constants.MOD_ID;
	@Nullable
	private static AlleleHelper instance;

	private final Map<Class, Map<?, ? extends IAllele>> alleleMaps = new HashMap<>();

	public static AlleleHelper getInstance() {
		if (instance == null) {
			instance = new AlleleHelper();
			instance.init();
		}
		return instance;
	}

	private void init() {
		if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
			createAlleles(EnumAllele.Fertility.class, EnumBeeChromosome.FERTILITY);
			createAlleles(EnumAllele.Flowering.class, EnumBeeChromosome.FLOWERING);
			createAlleles(EnumAllele.Territory.class, EnumBeeChromosome.TERRITORY);
		}

		if (ModuleHelper.anyEnabled(ForestryModuleUids.APICULTURE, ForestryModuleUids.LEPIDOPTEROLOGY)) {
			createAlleles(EnumAllele.Speed.class,
				EnumBeeChromosome.SPEED,
				EnumButterflyChromosome.SPEED
			);
			createAlleles(EnumAllele.Lifespan.class,
				EnumBeeChromosome.LIFESPAN,
				EnumButterflyChromosome.LIFESPAN
			);
			createAlleles(EnumAllele.Tolerance.class,
				EnumBeeChromosome.TEMPERATURE_TOLERANCE,
				EnumBeeChromosome.HUMIDITY_TOLERANCE,
				EnumButterflyChromosome.TEMPERATURE_TOLERANCE,
				EnumButterflyChromosome.HUMIDITY_TOLERANCE
			);
			createAlleles(EnumAllele.Flowers.class,
				EnumBeeChromosome.FLOWER_PROVIDER,
				EnumButterflyChromosome.FLOWER_PROVIDER
			);
		}

		if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
			createAlleles(EnumAllele.Height.class, EnumTreeChromosome.HEIGHT);
			createAlleles(EnumAllele.Saplings.class, EnumTreeChromosome.FERTILITY);
			createAlleles(EnumAllele.Yield.class, EnumTreeChromosome.YIELD);
			createAlleles(EnumAllele.Fireproof.class, EnumTreeChromosome.FIREPROOF);
			createAlleles(EnumAllele.Maturation.class, EnumTreeChromosome.MATURATION);
			createAlleles(EnumAllele.Sappiness.class, EnumTreeChromosome.SAPPINESS);
		}
//stupid AI
		if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
			createAlleles(EnumAllele.Size.class, EnumButterflyChromosome.SIZE);
		}

		Map<Integer, IAlleleInteger> integers = new HashMap<>();
		for (int i = 1; i <= 10; i++) {
			IAlleleInteger alleleInteger = new AlleleInteger(modId, "i", i + "d", i, true);
			AlleleManager.alleleRegistry.registerAllele(alleleInteger,
				EnumTreeChromosome.GIRTH,
				EnumButterflyChromosome.METABOLISM,
				EnumButterflyChromosome.FERTILITY
			);
			integers.put(i, alleleInteger);
		}
		alleleMaps.put(Integer.class, integers);

		Map<Boolean, IAlleleBoolean> booleans = new HashMap<>();
		booleans.put(true, new AlleleBoolean(modId, "bool", true, false));
		booleans.put(false, new AlleleBoolean(modId, "bool", false, false));
		for (IAlleleBoolean alleleBoolean : booleans.values()) {
			AlleleManager.alleleRegistry.registerAllele(alleleBoolean,
				EnumBeeChromosome.NEVER_SLEEPS,
				EnumBeeChromosome.TOLERATES_RAIN,
				EnumBeeChromosome.CAVE_DWELLING,
				EnumButterflyChromosome.NOCTURNAL,
				EnumButterflyChromosome.TOLERANT_FLYER,
				EnumButterflyChromosome.FIRE_RESIST
			);
		}
		alleleMaps.put(Boolean.class, booleans);
	}

	private IAllele get(Object value) {
		Class<?> valueClass = value.getClass();
		Map<?, ? extends IAllele> map = alleleMaps.get(valueClass);
		if (map == null) {
			throw new IllegalArgumentException("There is no IAllele type for: " + valueClass + ' ' + value);
		}
		IAllele allele = map.get(value);
		if (allele == null) {
			throw new IllegalArgumentException("There is no IAllele for: " + valueClass + ' ' + value);
		}

		return allele;
	}

	@Override
	public <T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, IAllele allele) {
		if (!chromosomeType.getAlleleClass().isInstance(allele)) {
			throw new IllegalArgumentException("Allele is the wrong type. Expected: " + chromosomeType + " Got: " + allele);
		}

		Collection<IChromosomeType> validTypes = AlleleManager.alleleRegistry.getChromosomeTypes(allele);
		if (validTypes.size() > 0 && !validTypes.contains(chromosomeType)) {
			throw new IllegalArgumentException("Allele can't applied to this Chromosome type. Expected: " + validTypes + " Got: " + chromosomeType);
		}

		alleles[chromosomeType.ordinal()] = allele;
	}

	@Override
	public <T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, IAlleleValue value) {
		set(alleles, chromosomeType, get(value));
	}

	@Override
	public <T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, boolean value) {
		set(alleles, chromosomeType, get(value));
	}

	@Override
	public <T extends Enum<T> & IChromosomeType> void set(IAllele[] alleles, T chromosomeType, int value) {
		set(alleles, chromosomeType, get(value));
	}

	private <K extends Enum<K> & IAlleleValue<V>, V> void createAlleles(Class<K> enumClass, IChromosomeType... types) {
		String category = enumClass.getSimpleName().toLowerCase(Locale.ENGLISH);
		EnumMap<K, IAllele> map = new EnumMap<>(enumClass);
		for (K enumValue : enumClass.getEnumConstants()) {
			IAllele allele = createAllele(category, enumValue, types);
			map.put(enumValue, allele);
		}
		alleleMaps.put(enumClass, map);
	}

	private static <K extends IAlleleValue<V>, V> IAllele createAllele(String category, K enumValue, IChromosomeType... types) {
		V value = enumValue.getValue();
		boolean isDominant = enumValue.isDominant();
		String name = enumValue.toString().toLowerCase(Locale.ENGLISH);

		Class<?> valueClass = value.getClass();
		if (Float.class.isAssignableFrom(valueClass)) {
			return AlleleManager.alleleFactory.createFloat(modId, category, name, (Float) value, isDominant, types);
		} else if (Integer.class.isAssignableFrom(valueClass)) {
			return AlleleManager.alleleFactory.createInteger(modId, category, name, (Integer) value, isDominant, types);
		} else if (Vec3i.class.isAssignableFrom(valueClass)) {
			Vec3i area = (Vec3i) value;
			return AlleleManager.alleleFactory.createArea(modId, category, name, area, isDominant, types);
		} else if (Boolean.class.isAssignableFrom(valueClass)) {
			return AlleleManager.alleleFactory.createBoolean(modId, category, (Boolean) value, isDominant, types);
		} else if (EnumTolerance.class.isAssignableFrom(valueClass)) {
			IAlleleTolerance alleleTolerance = new AlleleTolerance(modId, category, name, (EnumTolerance) value, isDominant);
			AlleleManager.alleleRegistry.registerAllele(alleleTolerance, types);
			return alleleTolerance;
		} else if (FlowerProvider.class.isAssignableFrom(valueClass)) {
			return AlleleManager.alleleFactory.createFlowers(modId, category, name, (FlowerProvider) value, isDominant, types);
		}
		throw new RuntimeException("could not create allele for category: " + category + " and value " + valueClass);
	}
	

    // Binnie genetics allele lookup helpers

    private static final Pattern UID_SEPARATOR = Pattern.compile("_");

    public static IAllele getAllele(EnumTemperature temperature) {
        return getAllele(getUid(temperature));
    }

    public static IAllele getAllele(EnumHumidity humidity) {
        return getAllele(getUid(humidity));
    }

    public static IAllele getAllele(EnumTolerance tolerance) {
        return getAllele(getUid(tolerance));
    }

    public static IAllele getAllele(EnumAllele.Fertility value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Territory value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Lifespan value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Sappiness value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Speed value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Flowering value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Height value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Maturation value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Yield value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(EnumAllele.Saplings value) {
        return getAllele(getUid(value));
    }

    public static IAllele getAllele(int number) {
    	return getAllele(Constants.MOD_ID + ".i" + number + 'd');
    }

    public static IAllele getAllele(boolean value) {
        return getAllele(value
                ? Constants.MOD_ID + ".boolTrue"
                : Constants.MOD_ID + ".boolFalse");
    }

    public static IAllele getAllele(String uid) {
        return AlleleManager.alleleRegistry.getAllele(uid);
    }

    // Display helpers

    public static String toDisplay(EnumTemperature temperature) {
        return AlleleManager.climateHelper.toDisplay(temperature);
    }

    public static String toDisplay(EnumHumidity humidity) {
        return AlleleManager.climateHelper.toDisplay(humidity);
    }

    public static String toDisplay(EnumTolerance tolerance) {
        return toAlleleDisplay("tolerance", tolerance.name());
    }

    public static String toDisplay(EnumAllele.Flowering flowering) {
        if (flowering == EnumAllele.Flowering.AVERAGE) {
            return toAlleleDisplay("flowering", "normal");
        }
        return toAlleleDisplay(null, flowering.name());
    }

    public static String toDisplay(EnumAllele.Speed speed) {
        return toAlleleDisplay(null, speed.name());
    }

    public static String toDisplay(EnumAllele.Lifespan lifespan) {
        return toAlleleDisplay("lifespan", lifespan.name());
    }

    // Allele UID helpers

    public static String getUid(EnumAllele.Fertility value) {
        return getUid("fertility", value.name());
    }

    public static String getUid(EnumAllele.Lifespan value) {
        return getUid("lifespan", value.name());
    }

    public static String getUid(EnumAllele.Sappiness value) {
        return getUid("sappiness", value.name());
    }

    private static String getUid(EnumTemperature value) {
        return getUid("temperature", value.name());
    }

    private static String getUid(EnumHumidity value) {
        return getUid("humidity", value.name());
    }

    public static String getUid(EnumAllele.Saplings value) {
        if (value == EnumAllele.Saplings.AVERAGE) {
            return getUid("saplings", "Default", false);
        }
        if (value == EnumAllele.Saplings.HIGH) {
            return getUid("saplings", "Double", false);
        }
        if (value == EnumAllele.Saplings.HIGHER) {
            return getUid("saplings", "Triple", false);
        }
        return getUid("saplings", value.name());
    }

    public static String getUid(EnumAllele.Height value) {
        if (value == EnumAllele.Height.AVERAGE) {
            return getUid("height", "Max10", false);
        }
        return getUid("height", value.name());
    }

    public static String getUid(EnumAllele.Maturation value) {
        return getUid("maturation", value.name());
    }

    public static String getUid(EnumAllele.Territory value) {
        return getUid("territory", value.name());
    }

    public static String getUid(EnumAllele.Yield value) {
        if (value == EnumAllele.Yield.AVERAGE) {
            return getUid("yield", "Default", false);
        }
        return getUid("yield", value.name());
    }

    public static String getUid(EnumAllele.Fireproof value) {
        return getUid("bool", value.name());
    }

    public static String getUid(EnumAllele.Flowering value) {
        return getUid("flowering", value.name());
    }

    public static String getUid(EnumTolerance value) {
        return getUid("tolerance", value.name());
    }

    public static String getUid(EnumAllele.Speed value) {
        return getUid("speed", value.name());
    }

    protected static String getUid(String key, String valueName) {
        return getUid(key, valueName, true);
    }

    private static String getUid(
            String key,
            String valueName,
            boolean capitalize) {

        if (capitalize) {
            String lower = valueName.toLowerCase(Locale.ENGLISH);
            StringBuilder result = new StringBuilder(lower.length());
            boolean capitalizeNext = true;

            for (int i = 0; i < lower.length(); i++) {
                char character = lower.charAt(i);

                if (character == '_') {
                    capitalizeNext = true;
                    continue;
                }

                result.append(capitalizeNext
                        ? Character.toUpperCase(character)
                        : character);

                capitalizeNext = false;
            }

            valueName = result.toString();
        }

        valueName = UID_SEPARATOR.matcher(valueName).replaceAll("");
        return Constants.MOD_ID + "." + key + valueName;
    }

    private static String toAlleleDisplay(String key, String valueName) {
        return toAlleleDisplayInternal(key, valueName);
    }

    private static String toAlleleDisplay(String valueName) {
        return toAlleleDisplayInternal(null, valueName);
    }

    private static String toAlleleDisplayInternal(
            String key,
            String valueName) {

        String name = valueName.toLowerCase(Locale.ENGLISH)
                .replace("_", "");

        String translationKey = key == null
                ? "dragonshoard.forestry.allele." + name
                : "dragonshoard.forestry.allele." + key + '.' + name;

        return Translator.translateToLocal(translationKey);
    }

}

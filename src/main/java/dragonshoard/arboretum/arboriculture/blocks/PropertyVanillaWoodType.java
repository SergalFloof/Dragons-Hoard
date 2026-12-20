package dragonshoard.arboretum.arboriculture.blocks;

import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;

import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;

import java.util.Collection;

public class PropertyVanillaWoodType extends PropertyWoodType<EnumVanillaWoodType> {

	public static PropertyVanillaWoodType[] create(String name, int variantsPerBlock) {
		final int variantCount = (int) Math.ceil((float) EnumVanillaWoodType.VALUES.length / variantsPerBlock);
		PropertyVanillaWoodType[] variants = new PropertyVanillaWoodType[variantCount];
		for (int variantNumber = 0; variantNumber < variantCount; variantNumber++) {
			WoodTypePredicate filter = new WoodTypePredicate(variantNumber, variantsPerBlock);
			Collection<EnumVanillaWoodType> allowedValues = Collections2.filter(Lists.newArrayList(EnumVanillaWoodType.class.getEnumConstants()), filter);
			variants[variantNumber] = new PropertyVanillaWoodType(name, EnumVanillaWoodType.class, allowedValues);
		}
		return variants;
	}

	protected PropertyVanillaWoodType(String name, Class<EnumVanillaWoodType> valueClass, Collection<EnumVanillaWoodType> allowedValues) {
		super(name, valueClass, allowedValues);
	}
}

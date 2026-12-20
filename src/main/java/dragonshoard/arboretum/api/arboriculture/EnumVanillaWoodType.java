package dragonshoard.arboretum.api.arboriculture;

import java.util.Locale;
import java.util.Random;

import net.minecraft.world.level.block.state.properties.WoodType;

public enum EnumVanillaWoodType implements IWoodType {
	OAK(WoodType.OAK),
	SPRUCE(WoodType.SPRUCE),
	BIRCH(WoodType.BIRCH),
	JUNGLE(WoodType.JUNGLE),
	ACACIA(WoodType.ACACIA),
	DARK_OAK(WoodType.DARK_OAK);

	public static final EnumVanillaWoodType[] VALUES = values();

	public static EnumVanillaWoodType getRandom(Random random) {
		return VALUES[random.nextInt(VALUES.length)];
	}

	private final WoodType vanillaType;

	EnumVanillaWoodType(WoodType vanillaType) {
		this.vanillaType = vanillaType;
	}

	public WoodType getVanillaType() {
		return vanillaType;
	}

	@Override
	public String toString() {
		return super.toString().toLowerCase(Locale.ENGLISH);
	}

	public String getName() {
		return toString();
	}

	@Override
	public int getMetadata() {
		return ordinal();
	}

	public static EnumVanillaWoodType byMetadata(int meta) {
		if (meta < 0 || meta >= VALUES.length) {
			meta = 0;
		}
		return VALUES[meta];
	}

	@Override
	public float getHardness() {
		return 2.0F;
	}

	@Override
	public String getPlankTexture() {
		return "minecraft:block/" + getName() + "_planks";
	}

	@Override
	public String getDoorLowerTexture() {
		return "minecraft:block/oak_door";
	}

	@Override
	public String getDoorUpperTexture() {
		return "minecraft:block/" + getName() + "_door";
	}

	@Override
	public String getBarkTexture() {
		return "minecraft:block/" + getName() + "_log";
	}

	@Override
	public String getHeartTexture() {
		return "minecraft:block/" + getName() + "_log";
	}

	@Override
	public String getSerializedName() {
		return getName();
	}
}
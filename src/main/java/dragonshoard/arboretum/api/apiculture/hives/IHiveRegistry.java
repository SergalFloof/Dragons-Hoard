
package dragonshoard.arboretum.api.apiculture.hives;

import java.util.List;
import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import dragonshoard.arboretum.api.apiculture.IHiveDrop;
import dragonshoard.forestry.core.config.Constants;

public interface IHiveRegistry {

    /* Hive Names */
	enum HiveType implements StringRepresentable {
	    FOREST(Constants.MOD_ID + ":forest", "dragonshoard.forestry.speciesForest"),
	    MEADOWS(Constants.MOD_ID + ":meadows", "dragonshoard.forestry.speciesMeadows"),
	    DESERT(Constants.MOD_ID + ":desert", "dragonshoard.forestry.speciesModest"),
	    JUNGLE(Constants.MOD_ID + ":jungle", "dragonshoard.forestry.speciesTropical"),
	    END(Constants.MOD_ID + ":end", "dragonshoard.forestry.speciesEnded"),
	    SNOW(Constants.MOD_ID + ":snow", "dragonshoard.forestry.speciesWintry"),
	    SWAMP(Constants.MOD_ID + ":swamp", "dragonshoard.forestry.speciesMarshy"),
	    SWARM(Constants.MOD_ID + ":swarm", "dragonshoard.forestry.speciesForest"),

	    WATER(Constants.MOD_ID + ":water", "dragonshoard.forestry.speciesWater"),
	    ROCK(Constants.MOD_ID + ":rock", "dragonshoard.forestry.speciesRock"),
	    NETHER(Constants.MOD_ID + ":nether", "dragonshoard.forestry.speciesBasalt"),
	    MARBLE(Constants.MOD_ID + ":marble", "dragonshoard.forestry.speciesMarble");

        public static final HiveType[] VALUES = values();

        private final String hiveUid;
        private final String speciesUid;

        HiveType(String hiveUid, String speciesUid) {
            this.hiveUid = hiveUid;
            this.speciesUid = speciesUid;
        }

        public String getHiveUid() {
            return hiveUid;
        }

        public String getSpeciesUid() {
            return speciesUid;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ENGLISH);
        }

        /**
         * Legacy metadata accessor retained for compatibility.
         */
        public int getMeta() {
            return ordinal();
        }
    }

    /**
     * Adds a new hive to be generated in the world.
     */
    void registerHive(String hiveName, IHiveDescription hiveDescription);

    /**
     * Adds drops to a registered hive.
     */
    void addDrops(String hiveName, IHiveDrop... drops);

    void addDrops(String hiveName, List<IHiveDrop> drops);
}

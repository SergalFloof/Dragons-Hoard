
package dragonshoard.arboretum.api.apiculture.hives;

import java.util.List;
import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import dragonshoard.arboretum.api.apiculture.IHiveDrop;
import dragonshoard.arboretum.core.config.Constants;


public interface IHiveRegistry {

    /* Hive Names */
	enum HiveType implements StringRepresentable {
	    FOREST(Constants.MOD_ID + ":forest", "dragonshoard.arboretum.speciesForest"),
	    MEADOWS(Constants.MOD_ID + ":meadows", "dragonshoard.arboretum.speciesMeadows"),
	    DESERT(Constants.MOD_ID + ":desert", "dragonshoard.arboretum.speciesModest"),
	    JUNGLE(Constants.MOD_ID + ":jungle", "dragonshoard.arboretum.speciesTropical"),
	    END(Constants.MOD_ID + ":end", "dragonshoard.arboretum.speciesEnded"),
	    SNOW(Constants.MOD_ID + ":snow", "dragonshoard.arboretum.speciesWintry"),
	    SWAMP(Constants.MOD_ID + ":swamp", "dragonshoard.arboretum.speciesMarshy"),
	    SWARM(Constants.MOD_ID + ":swarm", "dragonshoard.arboretum.speciesForest"),

	    WATER(Constants.MOD_ID + ":water", "dragonshoard.arboretum.speciesWater"),
	    ROCK(Constants.MOD_ID + ":rock", "dragonshoard.arboretum.speciesRock"),
	    NETHER(Constants.MOD_ID + ":nether", "dragonshoard.arboretum.speciesBasalt"),
	    MARBLE(Constants.MOD_ID + ":marble", "dragonshoard.arboretum.speciesMarble");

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

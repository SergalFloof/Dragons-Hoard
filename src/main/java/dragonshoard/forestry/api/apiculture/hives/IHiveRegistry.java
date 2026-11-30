
package dragonshoard.forestry.api.apiculture.hives;

import java.util.List;
import java.util.Locale;

import net.minecraft.util.StringRepresentable;

import dragonshoard.forestry.api.apiculture.IHiveDrop;

public interface IHiveRegistry {

    /* Forestry Hive Names */
    enum HiveType implements StringRepresentable {
    	FOREST("forestry:forest", "dragonshoard.forestry.speciesForest"),
    	MEADOWS("forestry:meadows", "dragonshoard.forestry.speciesMeadows"),
    	DESERT("forestry:desert", "dragonshoard.forestry.speciesModest"),
    	JUNGLE("forestry:jungle", "dragonshoard.forestry.speciesTropical"),
    	END("forestry:end", "dragonshoard.forestry.speciesEnded"),
    	SNOW("forestry:snow", "dragonshoard.forestry.speciesWintry"),
    	SWAMP("forestry:swamp", "dragonshoard.forestry.speciesMarshy"),
    	SWARM("forestry:swarm", "dragonshoard.forestry.speciesForest"),

    	WATER("forestry:water", "dragonshoard.forestry.speciesWater"),
    	ROCK("forestry:rock", "dragonshoard.forestry.speciesRock"),
    	NETHER("forestry:nether", "dragonshoard.forestry.speciesBasalt"),
    	MARBLE("forestry:marble", "dragonshoard.forestry.speciesMarble");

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


package dragonshoard.arboretum.apiculture.items;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;

public enum EnumIndustrialFrame implements IBeeModifier {

    EMPTY("Empty", 5, 0),

    LIGHT("Glowstone Lighting", 2, 4) {
        @Override
        protected void init() {
            lighted = true;
        }
    },

    RAIN("Rain Shielding", 2, 4) {
        @Override
        protected void init() {
            rain = true;
        }
    },

    SUNLIGHT("Sunlight Simulator", 4, 8) {
        @Override
        protected void init() {
            lighted = true;
            sunlight = true;
        }
    },

    SOUL("Low Grade Mutagen", 5, 15) {
        @Override
        protected void init() {
            mutationMod = 1.3F;
        }
    },

    URANIUM("High Grade Mutagen", 10, 50) {
        @Override
        protected void init() {
            mutationMod = 2.0F;
        }
    },

    CAGE("Meshed Restrainer", 3, 12) {
        @Override
        protected void init() {
            territoryMod = 0.4F;
        }
    },

    FREEDOM("Territory Extension", 3, 16) {
        @Override
        protected void init() {
            territoryMod = 1.4F;
        }
    },

    HONEY("Honey Amplifier", 4, 12) {
        @Override
        protected void init() {
            productionMod = 1.4F;
        }
    },

    JELLY("Gelatin Amplifier", 8, 36) {
        @Override
        protected void init() {
            productionMod = 1.8F;
        }
    },

    LEAF("Pollinator MK I", 3, 15) {
        @Override
        protected void init() {
            floweringMod = 1.4F;
        }
    },

    POLLEN("Pollinator MK II", 7, 25) {
        @Override
        protected void init() {
            floweringMod = 2.0F;
        }
    },

    CLAY("Lifespan Extensor", 2, 10) {
        @Override
        protected void init() {
            lifespanMod = 1.4F;
        }
    },

    EMERALD("Eon Simulator", 7, 20) {
        @Override
        protected void init() {
            lifespanMod = 2.0F;
        }
    },

    NETHER_STAR("Immortality Gate", 12, 50) {
        @Override
        protected void init() {
            lifespanMod = 20.0F;
        }
    },

    POISON("Mortality Inhibitor", 8, 18) {
        @Override
        protected void init() {
            lifespanMod = 0.5F;
        }
    };

    private final String name;
    private final int wearModifier;
    private final int powerUsage;

    protected float territoryMod = 1.0F;
    protected float mutationMod = 1.0F;
    protected float lifespanMod = 1.0F;
    protected float productionMod = 1.0F;
    protected float floweringMod = 1.0F;

    protected boolean lighted;
    protected boolean sunlight;
    protected boolean rain;

    EnumIndustrialFrame(String name, int wear, int power) {
        this.name = name;
        this.wearModifier = wear;
        this.powerUsage = power;
        init();
    }

    protected void init() {
    }

    public String getName() {
        return name;
    }

    public int getWearModifier() {
        return wearModifier;
    }

    public int getPowerUsage() {
        return powerUsage;
    }

    @Override
    public float getTerritoryModifier(
            IBeeGenome genome,
            float currentModifier
    ) {
        return territoryMod;
    }

    @Override
    public float getMutationModifier(
            IBeeGenome genome,
            IBeeGenome mate,
            float currentModifier
    ) {
        return mutationMod;
    }

    @Override
    public float getLifespanModifier(
            IBeeGenome genome,
            @Nullable IBeeGenome mate,
            float currentModifier
    ) {
        return lifespanMod;
    }

    @Override
    public float getProductionModifier(
            IBeeGenome genome,
            float currentModifier
    ) {
        return productionMod;
    }

    @Override
    public float getFloweringModifier(
            IBeeGenome genome,
            float currentModifier
    ) {
        return floweringMod;
    }

    @Override
    public float getGeneticDecay(
            IBeeGenome genome,
            float currentModifier
    ) {
        return 1.0F;
    }

    @Override
    public boolean isSealed() {
        return rain;
    }

    @Override
    public boolean isSelfLighted() {
        return lighted;
    }

    @Override
    public boolean isSunlightSimulated() {
        return sunlight;
    }

    @Override
    public boolean isHellish() {
        return false;
    }
}

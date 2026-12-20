
package dragonshoard.arboretum.apiculture.items;

import java.util.List;
import java.util.Locale;

import dragonshoard.arboretum.core.items.IItemMiscProvider;
import dragonshoard.arboretum.core.utils.OreDictUtil;
import dragonshoard.arboretum.registration.ItemRegistration;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum BeeMiscItems implements IItemMiscProvider { 

    SCENTED_GEAR("Scented Gear", "scented_gear"),

    DIAMOND_SHARD("Diamond Fragment", "diamond_shard") {
        @Override
        protected void init() {
            setGem("Diamond");
        }
    },

    EMERALD_SHARD("Emerald Fragment", "emerald_shard") {
        @Override
        protected void init() {
            setGem("Emerald");
        }
    },

    RUBY_SHARD("Ruby Fragment", "ruby_shard") {
        @Override
        protected void init() {
            setGem("Ruby");
        }
    },

    SAPPHIRE_SHARD("Sapphire Fragment", "sapphire_shard") {
        @Override
        protected void init() {
            setGem("Sapphire");
        }
    },

    LAPIS_SHARD("Lapis Fragment", "lapis_shard"),

    IRON_DUST("Iron Grains", "iron_dust") {
        @Override
        protected void init() {
            setMetal("Iron");
        }
    },

    GOLD_DUST("Gold Grains", "gold_dust") {
        @Override
        protected void init() {
            setMetal("Gold");
        }
    },

    SILVER_DUST("Silver Grains", "silver_dust") {
        @Override
        protected void init() {
            setMetal("Silver");
        }
    },

    PLATINUM_DUST("Platinum Grains", "platinum_dust") {
        @Override
        protected void init() {
            setMetal("Platinum");
        }
    },

    COPPER_DUST("Copper Grains", "copper_dust") {
        @Override
        protected void init() {
            setMetal("Copper");
        }
    },

    TIN_DUST("Tin Grains", "tin_dust") {
        @Override
        protected void init() {
            setMetal("Tin");
        }
    },

    NICKEL_DUST("Nickel Grains", "nickel_dust") {
        @Override
        protected void init() {
            setMetal("Nickel");
        }
    },

    LEAD_DUST("Lead Grains", "lead_dust") {
        @Override
        protected void init() {
            setMetal("Lead");
        }
    },

    ZINC_DUST("Zinc Grains", "zinc_dust") {
        @Override
        protected void init() {
            setMetal("Zinc");
        }
    },

    TITANIUM_DUST("Titanium Grains", "titanium_dust") {
        @Override
        protected void init() {
            setMetal("Titanium");
        }
    },

    TUNGSTEN_DUST("Tungsten Grains", "tungsten_dust") {
        @Override
        protected void init() {
            setMetal("Tungsten");
        }
    },

    COAL_DUST("Coal Grains", "coal_dust") {
        @Override
        protected void init() {
            setMetal("Coal");
        }
    },

    RED_DYE("Red Dye", "dye_red"),
    YELLOW_DYE("Yellow Dye", "dye_yellow"),
    BLUE_DYE("Blue Dye", "dye_blue"),
    GREEN_DYE("Green Dye", "dye_green"),
    WHITE_DYE("White Dye", "dye_white"),
    BLACK_DYE("Black Dye", "dye_black"),
    BROWN_DYE("Brown Dye", "dye_brown"),

    CLAY_DUST("Clay Dust", "clay_dust");

    public final String name;
    private final String modelPath;

    public String metalString;
    public String gemString;

    BeeMiscItems(String name, String modelPath) {
        this.name = name;
        this.modelPath = modelPath;
        this.metalString = null;
        this.gemString = null;

        init();
    }

    protected void setGem(String gem) {
        this.gemString = gem;
    }

    protected void setMetal(String metal) {
        this.metalString = metal;
    }

    protected void init() {
    }

    @Override
    public boolean isActive() {
        if (metalString != null) {
            String metal = metalString.toLowerCase(Locale.ROOT);

            boolean hasIngots = !OreDictUtil.getOres(
                    "forge:ingots/" + metal
            ).isEmpty();

            boolean hasDust = !OreDictUtil.getOres(
                    "forge:dusts/" + metal
            ).isEmpty();

            return hasIngots || hasDust || this == COAL_DUST;
        }

        return gemString == null
                || !OreDictUtil.getOres(
                        "forge:gems/" + gemString.toLowerCase(Locale.ROOT)
                ).isEmpty();
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addInformation(List<String> tooltip) {
    }

    @Override
    public String getDisplayName(ItemStack stack) {
        return name;
    }

    @Override
    public String getModelPath() {
        return modelPath;
    }

    @Override
    public ItemStack get(int amount) {
        return ItemRegistration.BEE_MISC.get().getStack(this, amount);
    }
}

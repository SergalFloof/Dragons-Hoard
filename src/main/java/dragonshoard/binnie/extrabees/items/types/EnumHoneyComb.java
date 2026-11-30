
package dragonshoard.binnie.extrabees.items.types;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.binnie.extratrees.items.Food;
import dragonshoard.forestry.api.recipes.RecipeManagers;
import dragonshoard.forestry.core.items.ItemFruit.EnumFruit;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.registration.ItemRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;

public enum EnumHoneyComb implements IEBEnumItem {

    BARREN(7564356, 12762791) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 1.00f);
            addProduct(honeyDrop, 0.50f);
        }
    },

    ROTTEN(4084257, 11652233) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.20f);
            addProduct(honeyDrop, 0.20f);
            addProduct(new ItemStack(Items.ROTTEN_FLESH), 0.80f);
        }
    },

    BONE(12895407, 14606017) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.20f);
            addProduct(honeyDrop, 0.20f);
            addProduct(new ItemStack(Items.BONE_MEAL), 0.80f);
        }
    },

    COAL(10392696, 3682590) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.80f);
            addProduct(honeyDrop, 0.75f);
            tryAddProduct(ExtraBeeItems.COAL_DUST, 1.00f);
        }
    },

    WATER(2568911, 7973065) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(EnumPropolis.WATER, 1.00f);
            addProduct(honeyDrop, 0.90f);
        }
    },

    MILK(14145991, 16777215) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(EnumHoneyDrop.MILK, 1.00f);
            addProduct(honeyDrop, 0.90f);
        }
    },

    FRUIT(8202548, 14372706) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(EnumHoneyDrop.APPLE, 1.00f);
            addProduct(honeyDrop, 0.90f);
        }
    },

    SEED(3428147, 7457902) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(EnumHoneyDrop.SEED, 1.00f);
            addProduct(honeyDrop, 0.90f);
        }
    },

    ALCOHOL(4293921, 14604622) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(EnumHoneyDrop.ALCOHOL, 1.00f);
            addProduct(honeyDrop, 0.90f);
        }
    },

    STONE(9211025, 13027020) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.50f);
            addProduct(honeyDrop, 0.25f);
        }
    },

    REDSTONE(16422550, 15077392) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.80f);
            addProduct(new ItemStack(Items.REDSTONE), 1.00f);
            addProduct(honeyDrop, 0.50f);
        }
    },
    
    RESIN(16762703, 13208064) {
    	@Override
    	protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
    	    addProduct(beeswax, 1.00f);

    	    Item amber = ForgeRegistries.ITEMS.getValue(
    	            new ResourceLocation("fossils_origins", "amber")
    	    );

    	    tryAddProduct(amber, 1.00f);
    	}
    },

    IRON(3552564, 11038808) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.IRON_DUST, 1.00f);
        }
    },

    GOLD(3552564, 15125515) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.GOLD_DUST, 1.00f);
        }
    },

    COPPER(3552564, 13722376) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.COPPER_DUST, 1.00f);
        }
    },

    TIN(3552564, 12431805) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.TIN_DUST, 1.00f);
        }
    },

    SILVER(3552564, 14408667) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.SILVER_DUST, 1.00f);
        }
    },

    BRONZE(0x8C552D, 0xCD7F32) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);

            Item bronzeDust = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("mekanism", "dust_bronze")
            );

            if (bronzeDust == null || bronzeDust == Items.AIR) {
                bronzeDust = ForgeRegistries.ITEMS.getValue(
                        new ResourceLocation("thermal", "bronze_dust")
                );
            }

            tryAddProduct(bronzeDust, 1.00f);
        }
    },

    CLAY(7034426, 11583702) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.25f);
            addProduct(honeyDrop, 0.80f);
            addProduct(new ItemStack(Items.CLAY_BALL), 0.80f);
        }
    },

    OLD(4535060, 11769444) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 1.00f);
            addProduct(honeyDrop, 0.90f);
        }
    },

    FUNGAL(7234891, 2856003) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.90f);
            addProduct(new ItemStack(Blocks.BROWN_MUSHROOM_BLOCK), 1.00f);
            addProduct(new ItemStack(Blocks.RED_MUSHROOM_BLOCK), 0.75f);
        }
    },

    CREOSOTE(10256652, 12429911) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(EnumPropolis.CREOSOTE, 0.70f);
            addProduct(honeyDrop, 0.50f);
        }
    },

    LATEX(5854529, 11051653) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(honeyDrop, 0.50f);
            addProduct(beeswax, 0.85f);

            Item darkLatex = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("changed", "dark_latex_goo")
            );
            Item whiteLatex = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("changed", "white_latex_goo")
            );

            tryAddProduct(darkLatex, 0.50f);
            tryAddProduct(whiteLatex, 0.50f);
        }
    },

    ACIDIC(3441987, 1374014) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.80f);
            tryAddProduct(EnumHoneyDrop.ACID, 0.50f);
            tryAddProduct("dustSulfur", 0.75f);
        }
    },

    VENOMOUS(8198269, 16724991) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.80f);
            tryAddProduct(EnumHoneyDrop.POISON, 0.80f);
        }
    },

    SLIME(3884860, 8442245) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 1.00f);
            addProduct(honeyDrop, 0.75f);
            addProduct(new ItemStack(Items.SLIME_BALL), 0.75f);
        }
    },

    BLAZE(16738816, 16763904) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(beeswax, 0.75f);
            addProduct(new ItemStack(Items.BLAZE_POWDER), 1.00f);
        }
    },
    
    COFFEE(5519389, 11763531) {
		@Override
		protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
			addProduct(beeswax, 0.90f);
			addProduct(honeyDrop, 0.75f);
			addProduct(Food.COFFEE.get(1), 0.75f);
		}
	},



    GLACIAL(5146503, 13366002) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(EnumHoneyDrop.ICE, 0.80f);
            addProduct(honeyDrop, 0.75f);
        }
    },

    MINT,
    
    CITRUS(0xE8A317, 0xF5E65C) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            tryAddProduct(Food.ORANGE.get(1), 1.00f);
            tryAddProduct(EnumFruit.LEMON.getStack(), 1.00f);
            tryAddProduct(Food.LIME.get(1), 0.50f);
        }
    },

    SHADOW(0, 3545141) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(honeyDrop, 0.50f);
            tryAddProduct("dustObsidian", 0.75f);
        }
    },

    LEAD(3552564, 10125468) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.LEAD_DUST, 1.00f);
        }
    },

    BRASS(0xB5A642, 0xD5B56A) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);

            Item brassDust = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("thermal_processing", "brass_dust")
            );

            if (brassDust == null || brassDust == Items.AIR) {
                tryAddProduct("dustBrass", 1.00f);
            } else {
                tryAddProduct(brassDust, 1.00f);
            }
        }
    },
    
    ELECTRUM(0xC5A45B, 0xF0D878) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);

            Item electrumDust = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("thermal", "electrum_dust")
            );

            if (electrumDust == null || electrumDust == Items.AIR) {
                tryAddProduct("dustElectrum", 1.00f);
            } else {
                tryAddProduct(electrumDust, 1.00f);
            }
        }
    },

    ZINC(3552564, 15592447) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.ZINC_DUST, 1.00f);
        }
    },

    TITANIUM(3552564, 11578083) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.TITANIUM_DUST, 1.00f);
        }
    },

    TUNGSTEN(3552564, 1249812) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.TUNGSTEN_DUST, 1.00f);
        }
    },

    STEEL(0x686868, 0xA9A9A9) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);

            Item steelDust = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("mekanism", "dust_steel")
            );

            if (steelDust == null || steelDust == Items.AIR) {
                tryAddProduct("dustSteel", 1.00f);
            } else {
                tryAddProduct(steelDust, 1.00f);
            }
        }
    },
    
    IRIDIUM,

    PLATINUM(3552564, 10125468) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.PLATINUM_DUST, 1.00f);
        }
    },

    LAPIS(3552564, 4009179) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            addProduct(new ItemStack(Items.LAPIS_LAZULI), 1.00f);
        }
    },

    /* Gems */

    EMERALD(3552564, 1900291) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.EMERALD_SHARD, 1.00f);
        }
    },

    RUBY(3552564, 14024704) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.RUBY_SHARD, 1.00f);
        }
    },

    SAPPHIRE(3552564, 673791) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.SAPPHIRE_SHARD, 1.00f);
        }
    },

    OLIVINE,

    DIAMOND(3552564, 8371706) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.DIAMOND_SHARD, 1.00f);
        }
    },

    /* Dyes */

    RED(13388876, 16711680) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    YELLOW(15066419, 16768256) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    BLUE(10072818, 8959) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    GREEN(6717235, 39168) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    BLACK(1644825, 5723991) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    WHITE(14079702, 16777215) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    BROWN(8349260, 6042895) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    ORANGE(15905331, 16751872) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    CYAN(5020082, 65509) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    PURPLE(11691749, 11403519) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    GRAY(5000268, 12237498) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    LIGHTBLUE(10072818, 40447) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    PINK(15905484, 16744671) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    LIMEGREEN(8375321, 65288) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    MAGENTA(15040472, 16711884) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    LIGHTGRAY(10066329, 13224393) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addDyeSubtypes(beeswax, honeyDrop);
        }
    },

    NICKEL(3552564, 16768764) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);
            tryAddProduct(ExtraBeeItems.NICKEL_DUST, 1.00f);
        }
    },

    INVAR(0x77766E, 0xB0AA9A) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            copyProducts(STONE);

            Item invarDust = ForgeRegistries.ITEMS.getValue(
                    new ResourceLocation("thermal", "invar_dust")
            );

            if (invarDust == null || invarDust == Items.AIR) {
                tryAddProduct("dustInvar", 1.00f);
            } else {
                tryAddProduct(invarDust, 1.00f);
            }
        }
    },

    GLOWSTONE(10919006, 14730249) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(honeyDrop, 0.25f);
            addProduct(new ItemStack(Items.GLOWSTONE_DUST), 1.00f);
        }
    },

    SALTPETER(10919006, 14730249) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(honeyDrop, 0.25f);
            tryAddProduct("dustSaltpeter", 1.00f);
        }
    },

    PULP(0x9C744B, 0xD9C39A) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(new ItemStack(ItemRegistration.WOOD_PULP.get()), 1.00f);
        }
    },
    
    MULCH(0x66513A, 0xA18A62) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(new ItemStack(ItemRegistration.MULCH.get()), 1.00f);
        }
    },

    COMPOST(4338440, 7036475) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(honeyDrop, 0.25f);
            ItemStack compost = new ItemStack(ItemRegistration.COMPOST.get());
            tryAddProduct(compost, 1.00f);
        }
    },

    SAWDUST(12561009, 15913854) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            SAWDUST.addProduct(honeyDrop, 0.25f);
            SAWDUST.tryAddProduct("dustSawdust", 1.00f);

            if (!isActive()) {
                tryAddProduct("sawdust", 1.00f);
            }
        }
    },

    CERTUS(13029631, 3755363) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(honeyDrop, 0.25f);
            addProduct(new ItemStack(Items.QUARTZ), 0.25f);
            tryAddProduct("dustCertusQuartz", 0.20f);
        }
    },

    ENDERPEARL(3446662, 206368) {
        @Override
        protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
            addProduct(honeyDrop, 0.25f);
            tryAddProduct("dustEnderPearl", 0.25f);
        }
    };

    private final int primaryColor;
    private final int secondaryColor;
    private final Map<ItemStack, Float> products;
    private boolean active;

    EnumHoneyComb() {
        this(16777215, 16777215);
        this.active = false;
    }

    EnumHoneyComb(int secondaryColor, int primaryColor) {
        this.products = new LinkedHashMap<>();
        this.active = true;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    public static EnumHoneyComb get(ItemStack itemStack) {
        int damage = itemStack.getDamageValue();

        if (damage >= 0 && damage < values().length) {
            return values()[damage];
        }

        return values()[0];
    }

    public int getSpriteColour(int renderPass) {
        if (renderPass == 0) {
            return primaryColor;
        }

        if (renderPass == 1) {
            return secondaryColor;
        }

        return 0xFFFFFF;
    }

    protected void addSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
    }

    protected void addDyeSubtypes(ItemStack beeswax, ItemStack honeyDrop) {
        addProduct(honeyDrop, 0.80f);
        addProduct(beeswax, 0.80f);

        int index = ordinal() - RED.ordinal();
        EnumHoneyDrop drop = EnumHoneyDrop.values()[EnumHoneyDrop.RED.ordinal() + index];

        int[] dyeMetas = {
                1, 11, 4, 2, 0, 15, 3, 14,
                6, 5, 8, 12, 9, 10, 13, 7
        };

        int meta = dyeMetas[index];

        ItemStack dye = new ItemStack(
                DyeItem.byColor(DyeColor.byId(meta))
        );

        switch (meta) {
            case 0 -> dye = ExtraBeeItems.BLACK_DYE.get(1);
            case 1 -> dye = ExtraBeeItems.RED_DYE.get(1);
            case 2 -> dye = ExtraBeeItems.GREEN_DYE.get(1);
            case 3 -> dye = ExtraBeeItems.BROWN_DYE.get(1);
            case 4 -> dye = ExtraBeeItems.BLUE_DYE.get(1);
            case 11 -> dye = ExtraBeeItems.YELLOW_DYE.get(1);
            case 15 -> dye = ExtraBeeItems.WHITE_DYE.get(1);
        }

        addProduct(drop.get(1), 1.00f);
        drop.addRemnant(dye);
    }

    public static void addSubtypes() {
    	ItemStack beeswax = new ItemStack(ItemRegistration.BEESWAX.get());
    	ItemStack honeyDrop = new ItemStack(ItemRegistration.HONEY_DROP.get());

        for (EnumHoneyComb comb : values()) {
            comb.addSubtypes(beeswax, honeyDrop);
        }
    }

    public void addRecipe() {
        if (isActive()) {
            RecipeManagers.centrifugeManager.addRecipe(
                    20,
                    this.get(1),
                    this.products
            );
        }
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    @Override
    public ItemStack get(int amount) {
        ItemStack stack = new ItemStack(ModuleCore.comb, amount);
        stack.setDamageValue(this.ordinal());
        return stack;
    }

    @Override
    public String getName(ItemStack itemStack) {
        return Translator.translateToLocal(
                "extrabees.item.comb." + this.name().toLowerCase()
        );
    }

    public boolean addProduct(@Nullable Item item, Float chance) {
        if (item == null || item == Items.AIR) {
            return false;
        }

        return addProduct(new ItemStack(item), chance);
    }

    public boolean addProduct(ItemStack item, Float chance) {
        if (item.isEmpty()) {
            return false;
        }

        this.products.put(item.copy(), chance);
        return true;
    }

    public void tryAddProduct(ItemStack item, Float chance) {
        this.active = addProduct(item, chance);
    }

    public void tryAddProduct(@Nullable Item item, Float chance) {
        this.active = addProduct(item, chance);
    }

    public void tryAddProduct(String oreName, Float chance) {
        var tagId = ItemStackUtil.getLegacyOreTag(oreName);

        if (tagId == null) {
            this.active = false;
            return;
        }

        var ores = OreDictUtil.getOres(tagId.toString());

        if (!ores.isEmpty()) {
            tryAddProduct(ores.get(0), chance);
        } else {
            this.active = false;
        }
    }

    public void tryAddProduct(IEBEnumItem type, Float chance) {
        this.tryAddProduct(type.get(1), chance);
        this.active = this.active && type.isActive();
    }

    public void copyProducts(EnumHoneyComb comb) {
        this.products.putAll(comb.products);
    }
}


package dragonshoard.binnie.extrabees.items.types;

import java.util.List;
import java.util.Locale;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.core.utils.RecipeUtil;
import dragonshoard.binnie.extrabees.items.ItemHiveFrame;
import dragonshoard.binnie.extrabees.utils.BeeModifierLogic;
import dragonshoard.binnie.extrabees.utils.EnumBeeBooleanModifier;
import dragonshoard.binnie.extrabees.utils.EnumBeeModifier;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.apiculture.IHiveFrame;
import dragonshoard.forestry.registration.ItemRegistration;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;


public enum EnumHiveFrame implements IHiveFrame, IBeeModifier {

    COCOA {
        @Override
        protected void init(RecipeUtil recipeUtil, ItemStack impregnatedFrame) {
            logic.setModifier(EnumBeeModifier.LIFESPAN, 0.75f, 0.25f);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 1.5f, 5.0f);

            recipeUtil.addRecipe(
                    "cocoa_frame",
                    new ItemStack(COCOA.item),
                    " c ",
                    "cFc",
                    " c ",
                    'F', impregnatedFrame,
                    'c', new ItemStack(Items.COCOA_BEANS)
            );
        }
    },

    CAGE {
        @Override
        protected void init(RecipeUtil recipeUtil, ItemStack impregnatedFrame) {
            logic.setModifier(EnumBeeModifier.TERRITORY, 0.5f, 0.1f);
            logic.setModifier(EnumBeeModifier.LIFESPAN, 0.75f, 0.5f);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 0.75f, 0.5f);

            recipeUtil.addShapelessRecipe(
                    "cage_frame",
                    new ItemStack(CAGE.item),
                    impregnatedFrame,
                    new ItemStack(Blocks.IRON_BARS)
            );
        }
    },

    SOUL(80) {
        @Override
        protected void init(RecipeUtil recipeUtil, ItemStack impregnatedFrame) {
            logic.setModifier(EnumBeeModifier.MUTATION, 1.5f, 5.0f);
            logic.setModifier(EnumBeeModifier.LIFESPAN, 0.75f, 0.5f);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 0.25f, 0.1f);

            recipeUtil.addShapelessRecipe(
                    "soul_frame",
                    new ItemStack(SOUL.item),
                    impregnatedFrame,
                    new ItemStack(Blocks.SOUL_SAND)
            );
        }
    },

    CLAY {
        @Override
        protected void init(RecipeUtil recipeUtil, ItemStack impregnatedFrame) {
            logic.setModifier(EnumBeeModifier.LIFESPAN, 1.5f, 5.0f);
            logic.setModifier(EnumBeeModifier.MUTATION, 0.5f, 0.2f);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 0.75f, 0.2f);

            recipeUtil.addRecipe(
                    "clay_frame",
                    new ItemStack(CLAY.item),
                    " c ",
                    "cFc",
                    " c ",
                    'F', impregnatedFrame,
                    'c', new ItemStack(Items.CLAY_BALL)
            );
        }
    },

    DEBUG {
        @Override
        protected void init(RecipeUtil recipeUtil, ItemStack impregnatedFrame) {
            logic.setModifier(
                    EnumBeeModifier.LIFESPAN,
                    1.0E-4f,
                    1.0E-4f
            );
        }
    };

    private final Item item;
    private final int maxDamage;
    protected final BeeModifierLogic logic;

    EnumHiveFrame() {
        this(240);
    }

    EnumHiveFrame(int maxDamage) {
        this.maxDamage = maxDamage;
        this.logic = new BeeModifierLogic();
        this.item = new ItemHiveFrame(this);
    }

    protected void init(RecipeUtil recipeUtil, ItemStack impregnatedFrame) {
    }

    public static void init() {
        RecipeUtil recipeUtil = new RecipeUtil(Constants.EXTRA_BEES_MOD_ID);

        ItemStack impregnatedFrame = new ItemStack(
                ItemRegistration.FRAME_IMPREGNATED.get()
        );

        for (EnumHiveFrame frame : values()) {
            frame.init(recipeUtil, impregnatedFrame);
        }
    }

    public int getMaxDamage() {
        return maxDamage;
    }

    @Override
    public ItemStack frameUsed(
            final IBeeHousing house,
            final ItemStack frame,
            final IBee queen,
            final int wear
    ) {
        frame.setDamageValue(frame.getDamageValue() + wear);

        if (frame.getDamageValue() >= frame.getMaxDamage()) {
            return ItemStack.EMPTY;
        }

        return frame;
    }

    @Override
    public float getTerritoryModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.TERRITORY,
                currentModifier
        );
    }

    @Override
    public float getMutationModifier(
            final IBeeGenome genome,
            final IBeeGenome mate,
            final float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.MUTATION,
                currentModifier
        );
    }

    @Override
    public float getLifespanModifier(
            final IBeeGenome genome,
            @Nullable final IBeeGenome mate,
            final float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.LIFESPAN,
                currentModifier
        );
    }

    @Override
    public float getProductionModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.PRODUCTION,
                currentModifier
        );
    }

    @Override
    public float getFloweringModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.FLOWERING,
                currentModifier
        );
    }

    @Override
    public float getGeneticDecay(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.GENETIC_DECAY,
                currentModifier
        );
    }

    @Override
    public boolean isSealed() {
        return logic.getModifier(EnumBeeBooleanModifier.SEALED);
    }

    @Override
    public boolean isSelfLighted() {
        return logic.getModifier(EnumBeeBooleanModifier.SELF_LIGHTED);
    }

    @Override
    public boolean isSunlightSimulated() {
        return logic.getModifier(
                EnumBeeBooleanModifier.SUNLIGHT_STIMULATED
        );
    }

    @Override
    public boolean isHellish() {
        return logic.getModifier(EnumBeeBooleanModifier.HELLISH);
    }

    public String getName() {
        return Translator.translateToLocal(
                "extrabees.item.frame."
                        + name().toLowerCase(Locale.ROOT)
                        + ".name"
        );
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return this;
    }

    public Item getItem() {
        return item;
    }

    @OnlyIn(Dist.CLIENT)
    public void addInformation(ItemStack stack, List<Component> tooltip) {
        this.logic.addInformation(stack, tooltip);
    }
}

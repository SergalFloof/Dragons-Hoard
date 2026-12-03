
package dragonshoard.forestry.arboriculture;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.arboriculture.IFruitProvider;
import dragonshoard.forestry.api.arboriculture.ITreeGenome;
import dragonshoard.forestry.api.genetics.IFruitFamily;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

public class FruitProviderNone implements IFruitProvider {

    private static class OverlayType {
        public final String ident;
        public final ResourceLocation sprite;

        public OverlayType(String ident) {
            this.ident = ident;
            this.sprite = new ResourceLocation(
                    Constants.ASSETS,
                    "block/leaves/fruits." + ident
            );
        }
    }

    private static final Map<String, OverlayType> overlayTypes = new HashMap<>();

    static {
        overlayTypes.put("berries", new OverlayType("berries"));
        overlayTypes.put("pomes", new OverlayType("pomes"));
        overlayTypes.put("nuts", new OverlayType("nuts"));
        overlayTypes.put("citrus", new OverlayType("citrus"));
        overlayTypes.put("plums", new OverlayType("plums"));
    }

    private final String unlocalizedDescription;
    private IFruitFamily family;

    protected int ripeningPeriod = 10;

    @Nullable
    private OverlayType overlay;

    public FruitProviderNone(String unlocalizedDescription, IFruitFamily family) {
        this.unlocalizedDescription = unlocalizedDescription;
        this.family = family;
    }

    public IFruitProvider setOverlay(String ident) {
        overlay = overlayTypes.get(ident);
        return this;
    }
    
    public FruitProviderNone setFamily(IFruitFamily family) {
        this.family = family;
        return this;
    }

    @Override
    public IFruitFamily getFamily() {
        return family;
    }

    @Override
    public NonNullList<ItemStack> getFruits(
            ITreeGenome genome,
            Level level,
            BlockPos pos,
            int ripeningTime) {
        return NonNullList.create();
    }

    @Override
    public boolean requiresFruitBlocks() {
        return false;
    }

    @Override
    public boolean trySpawnFruitBlock(
            ITreeGenome genome,
            Level level,
            Random random,
            BlockPos pos) {
        return false;
    }

    @Override
    public int getColour(
            ITreeGenome genome,
            BlockGetter level,
            BlockPos pos,
            int ripeningTime) {
        return 0xffffff;
    }

    @Override
    public int getDecorativeColor() {
        return 0xffffff;
    }

    @Override
    public boolean isFruitLeaf(
            ITreeGenome genome,
            Level level,
            BlockPos pos) {
        return false;
    }

    @Override
    public int getRipeningPeriod() {
        return ripeningPeriod;
    }

    @Override
    public Map<ItemStack, Float> getProducts() {
        return Collections.emptyMap();
    }

    @Override
    public Map<ItemStack, Float> getSpecialty() {
        return Collections.emptyMap();
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocal(unlocalizedDescription);
    }

    @Nullable
    @Override
    public ResourceLocation getSprite(
            ITreeGenome genome,
            BlockGetter level,
            BlockPos pos,
            int ripeningTime) {
        return overlay != null ? overlay.sprite : null;
    }

    @Nullable
    @Override
    public ResourceLocation getDecorativeSprite() {
        return overlay != null ? overlay.sprite : null;
    }

    @Override
    public void registerSprites() {
        // Sprites are registered through the block texture atlas resources.
    }

    @Nullable
    @Override
    public String getModelName() {
        return null;
    }

    @Override
    public String getModID() {
        return Constants.MOD_ID;
    }
}

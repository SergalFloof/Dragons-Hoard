package dragonshoard.forestry.core.fluids;

import java.awt.Color;
import java.util.function.Predicate;
import java.util.Locale;

import javax.annotation.Nullable;

import net.minecraft.world.level.material.FlowingFluid;
import net.minecraftforge.registries.RegistryObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.EnumContainerType;
import dragonshoard.forestry.core.utils.Translator;

public class FluidType {

    private ResourceLocation textureFlowing;
    private ResourceLocation textureStill;

    private int color;
    private int containerColor;
    private int transparency;

    private String unlocalizedName;
    private final String identifier;

    private Predicate<EnumContainerType> showHandler = container -> true;
    private Predicate<EnumContainerType> placeHandler = container -> true;

    private boolean flammable;
    private int flammability;

    @Nullable
    private RegistryObject<FlowingFluid> registeredFluid;

    public FluidType(String identifier, String unlocalizedName, int color) {
    	this.identifier = new ResourceLocation(
    	        Constants.MOD_ID,
    	        identifier.toLowerCase(Locale.ROOT)
    	).toString();
        this.unlocalizedName = unlocalizedName.toLowerCase();
        this.color = color;
        this.containerColor = color;

        ResourceLocation texture =
                new ResourceLocation(Constants.ASSETS, "blocks/liquids/blank");

        this.textureFlowing = texture;
        this.textureStill = texture;
    }

    public FluidType setFlammable(boolean flammable) {
        this.flammable = flammable;
        return this;
    }

    public FluidType setFlammability(int flammability) {
        this.flammability = flammability;
        return this;
    }

    public boolean isFlammable() {
        return flammable;
    }

    public int getFlammability() {
        return flammability;
    }

    public Color getParticleColor() {
        return new Color(color, true);
    }

    public int getColor() {
        return color;
    }

    public FluidType setColor(int color) {
        this.color = color;
        return this;
    }

    public int getContainerColor() {
        return containerColor;
    }

    public FluidType setContainerColor(int color) {
        this.containerColor = color;
        return this;
    }

    public int getTransparency() {
        return (int) (Math.min(1.0, transparency + 0.3) * 255);
    }

    public FluidType setTransparency(double transparency) {
        this.transparency = (int) (transparency * 255);
        return this;
    }

    public FluidType setTransparency(int transparency) {
        this.transparency = transparency;
        return this;
    }

    public ResourceLocation getFlowing() {
        return textureFlowing;
    }

    public ResourceLocation getStill() {
        return textureStill;
    }

    public FluidType setTextures(ResourceLocation still, ResourceLocation flowing) {
        this.textureStill = still;
        this.textureFlowing = flowing;
        return this;
    }

    public FluidType setTextureStill(ResourceLocation still) {
        this.textureStill = still;
        return this;
    }

    public FluidType setTextureFlowing(ResourceLocation flowing) {
        this.textureFlowing = flowing;
        return this;
    }

    public String getDisplayName() {
        return Translator.translateToLocal(unlocalizedName);
    }

    public String getTranslationKey() {
        return unlocalizedName;
    }

    public FluidType setTranslationKey(String translationKey) {
        this.unlocalizedName = translationKey;
        return this;
    }

    public String getIdentifier() {
        return identifier;
    }

    public FluidStack get(int amount) {
        net.minecraft.world.level.material.Fluid fluid = getFluid();

        if (fluid == null) {
            return FluidStack.EMPTY;
        }

        return new FluidStack(fluid, amount);
    }

    public FluidStack get() {
        return get(IFluidDefinition.BUCKET_VOLUME);
    }

    @Nullable
    public FlowingFluid getFluid() {
        return registeredFluid == null ? null : registeredFluid.get();
    }

    public void setRegisteredFluid(
            RegistryObject<FlowingFluid> fluid) {
        this.registeredFluid = fluid;
    }

    public FluidType setPlaceHandler(
            Predicate<EnumContainerType> handler) {
        this.placeHandler = handler;
        return this;
    }

    public FluidType setShowHandler(
            Predicate<EnumContainerType> handler) {
        this.showHandler = handler;
        return this;
    }

    public boolean canPlaceIn(EnumContainerType container) {
        return placeHandler.test(container);
    }

    public boolean showInCreative(EnumContainerType container) {
        return showHandler.test(container);
    }

    public FluidType getDefinition() {
        return this;
    }

    @Override
    public String toString() {
        return identifier;
    }
}
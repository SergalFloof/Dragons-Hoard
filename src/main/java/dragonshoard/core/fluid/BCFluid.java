
package dragonshoard.core.fluid;

import java.util.function.Consumer;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;

public class BCFluid extends FluidType {

    private int colour = -1;
    private int light = -1;
    private int dark = -1;

    private boolean flammable;
    private int lightOpacity;
    private MapColor mapColour = MapColor.NONE;

    private int heat;
    private boolean heatable;

    private final String fluidName;
    private String blockName;

    private final ResourceLocation stillTexture;
    private final ResourceLocation flowingTexture;

    public BCFluid(
            String fluidName,
            ResourceLocation still,
            ResourceLocation flowing
    ) {
        super(FluidType.Properties.create());

        this.fluidName = fluidName;
        this.blockName = fluidName;
        this.stillTexture = still;
        this.flowingTexture = flowing;
    }

    @Override
    public void initializeClient(
            Consumer<IClientFluidTypeExtensions> consumer
    ) {
        consumer.accept(new IClientFluidTypeExtensions() {

            @Override
            public ResourceLocation getStillTexture() {
                return stillTexture;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return flowingTexture;
            }

            @Override
            public int getTintColor() {
                if (colour >= 0) {
                    return colour | 0xFF000000;
                }

                return 0xFFFFFFFF;
            }
        });
    }

    public String getFluidName() {
        return fluidName;
    }

    public ResourceLocation getStillTexture() {
        return stillTexture;
    }

    public ResourceLocation getFlowingTexture() {
        return flowingTexture;
    }

    public String getBareLocalizedName(FluidStack stack) {
        return super.getDescription(stack).getString();
    }

    @Override
    public Component getDescription(FluidStack stack) {
        Component name = super.getDescription(stack);

        if (heat <= 0 && !isHeatable()) {
            return name;
        }

        return Component.translatable(
                "buildcraft.fluid.heat_" + heat,
                name
        );
    }

    public void setMapColour(MapColor mapColour) {
        this.mapColour = mapColour;
    }

    public final MapColor getMapColour() {
        return mapColour;
    }

    public void setFlammable(boolean flammable) {
        this.flammable = flammable;
    }

    public final boolean isFlammable() {
        return flammable;
    }

    public void setLightOpacity(int lightOpacity) {
        this.lightOpacity = lightOpacity;
    }

    public final int getLightOpacity() {
        return lightOpacity;
    }

    public void setBlockName(String blockName) {
        this.blockName = blockName;
    }

    public String getBlockName() {
        return blockName;
    }

    public int getColor() {
        return colour;
    }

    public int getLightColour() {
        return light;
    }

    public int getDarkColour() {
        return dark;
    }

    public BCFluid setColour(int colour) {
        this.colour = colour;
        return this;
    }

    public BCFluid setColour(int light, int dark) {
        this.light = light;
        this.dark = dark;
        this.colour = -1;
        return this;
    }

    public BCFluid setHeat(int heat) {
        this.heat = heat;
        return this;
    }

    public int getHeatValue() {
        return heat;
    }

    public BCFluid setHeatable(boolean value) {
        this.heatable = value;
        return this;
    }

    public boolean isHeatable() {
        return heatable;
    }
}

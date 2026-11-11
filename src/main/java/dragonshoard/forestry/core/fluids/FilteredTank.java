package dragonshoard.forestry.core.fluids;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Rarity;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.core.gui.tooltips.ToolTip;
import dragonshoard.forestry.core.utils.Translator;

public class FilteredTank extends StandardTank {

    private final Set<String> filters = new HashSet<>();

    public FilteredTank(int capacity) {
        super(capacity);
    }

    public FilteredTank(int capacity, boolean canFill, boolean canDrain) {
        super(capacity, canFill, canDrain);
    }

    public FilteredTank setFilters(net.minecraft.world.level.material.Fluid... filters) {
        return setFilters(Arrays.asList(filters));
    }

    public FilteredTank setFilters(Collection<net.minecraft.world.level.material.Fluid> filters) {
        this.filters.clear();

        for (net.minecraft.world.level.material.Fluid fluid : filters) {
            var key = ForgeRegistries.FLUIDS.getKey(fluid);
            if (key != null) {
                this.filters.add(key.toString());
            }
        }

        return this;
    }

    @Override
    public boolean canFillFluidType(FluidStack fluid) {
        return canFill() && fluidMatchesFilter(fluid);
    }

    @Override
    public boolean canDrainFluidType(FluidStack fluid) {
        return canDrain() && fluidMatchesFilter(fluid);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!canFillFluidType(resource)) {
            return 0;
        }

        return super.fill(resource, action);
    }

    /**
     * Fills the tank from the machine's own processing logic while preserving
     * the fluid filter. This bypasses the external capability fill setting.
     */
    public int fillInternal(FluidStack resource, FluidAction action) {
        if (!fluidMatchesFilter(resource)) {
            return 0;
        }

        return super.fill(resource, action);
    }

    private boolean fluidMatchesFilter(FluidStack resource) {
        if (resource == null || resource.isEmpty()) {
            return false;
        }

        var key = ForgeRegistries.FLUIDS.getKey(resource.getFluid());
        return key != null && filters.contains(key.toString());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void refreshTooltip() {
        if (hasFluid()) {
            super.refreshTooltip();
            return;
        }

        ToolTip toolTip = getToolTip();
        toolTip.clear();

        if (Screen.hasShiftDown() || filters.size() < 5) {
            for (String filterName : filters) {
                var location = net.minecraft.resources.ResourceLocation.tryParse(filterName);
                if (location == null) {
                    continue;
                }

                var fluid = ForgeRegistries.FLUIDS.getValue(location);
                if (fluid == null) {
                    continue;
                }

                FluidStack filterFluidStack = new FluidStack(fluid, 1);
                Component displayName = fluid.getFluidType().getDescription();

                toolTip.add(displayName.getString(), ChatFormatting.WHITE);
            }
        } else {
            toolTip.add(
                    ChatFormatting.ITALIC
                            + "<"
                            + Translator.translateToLocal("for.gui.tooltip.tmi")
                            + ">"
            );
        }

        String liquidAmount = Translator.translateToLocalFormatted(
                "for.gui.tooltip.liquid.amount",
                getFluidAmount(),
                getCapacity()
        );

        toolTip.add(liquidAmount);
    }
}
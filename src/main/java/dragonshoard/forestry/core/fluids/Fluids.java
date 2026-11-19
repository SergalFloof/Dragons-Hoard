
package dragonshoard.forestry.core.fluids;

import java.awt.Color;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import dragonshoard.forestry.registration.FluidRegistration;
import dragonshoard.forestry.registration.FluidRegistration.FluidEntry;
import dragonshoard.forestry.core.items.DrinkProperties;

public enum Fluids {

    BIO_ETHANOL(new Color(255, 111, 0), 790, 1000) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }
    },

    BIOMASS(new Color(100, 132, 41), 400, 6560) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }
    },

    GLASS(new Color(164, 164, 164), 2400, 10000, 1200) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }
    },

    FOR_HONEY(new Color(255, 196, 35), 1420, 75600) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }

        @Override
        public DrinkProperties getDrinkProperties() {
            return new DrinkProperties(2, 0.2F, 64);
        }
    },

    ICE(new Color(175, 242, 255), 520, 1000, 265) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }
    },

    JUICE(new Color(168, 201, 114)) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }

        @Override
        public DrinkProperties getDrinkProperties() {
            return new DrinkProperties(2, 0.2F, 32);
        }
    },

    MILK(new Color(255, 255, 255), 1030, 3000) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }

        @Override
        public List<ItemStack> getOtherContainers() {
            return Collections.singletonList(new ItemStack(Items.MILK_BUCKET));
        }
    },

    SEED_OIL(new Color(255, 255, 168), 885, 5000) {
        @Override
        public Block makeBlock() {
        	return getRegisteredBlock(this);
        }
    },

    SHORT_MEAD(new Color(239, 154, 56), 1000, 1200) {
        @Override
        public Block makeBlock() {
        	return Fluids.getRegisteredBlock(Fluids.valueOf(name()));
        }

        @Override
        public DrinkProperties getDrinkProperties() {
            return new DrinkProperties(1, 0.2F, 32);
        }
    };

    private static final Map<String, Fluids> TAG_TO_FLUID = new HashMap<>();

    static {
        for (Fluids fluid : values()) {
            TAG_TO_FLUID.put(fluid.getTag(), fluid);
        }
    }

    private final Color particleColor;
    private final int density;
    private final int viscosity;
    private final int temperature;

    Fluids(Color particleColor) {
        this(particleColor, 1000, 1000, 295);
    }

    Fluids(Color particleColor, int density, int viscosity) {
        this(particleColor, density, viscosity, 295);
    }

    Fluids(Color particleColor, int density, int viscosity, int temperature) {
        this.particleColor = particleColor;
        this.density = density;
        this.viscosity = viscosity;
        this.temperature = temperature;
    }

    public final String getTag() {
        return name().toLowerCase(Locale.ENGLISH).replace('_', '.');
    }

    public final int getDensity() {
        return density;
    }

    public final int getViscosity() {
        return viscosity;
    }

    public final int getTemperature() {
        return temperature;
    }

    public final Color getParticleColor() {
        return particleColor;
    }

    /**
     * Gets the registered source fluid.
     *
     * FluidRegistration must be registered on the mod event bus before this
     * method is called during normal gameplay.
     */
    @Nullable
    public final Fluid getFluid() {
        FluidEntry entry = entry();
        if (entry == null) {
            return null;
        }
        return entry.source.get();
    }

    /**
     * Creates a stack of this fluid in millibuckets.
     */
    @Nullable
    public final FluidStack getFluid(int mb) {
        Fluid fluid = getFluid();
        if (fluid == null || mb <= 0) {
            return null;
        }
        return new FluidStack(fluid, mb);
    }

    public final boolean is(Fluid fluid) {
        return getFluid() == fluid;
    }

    public final boolean is(FluidStack fluidStack) {
        return fluidStack != null && getFluid() == fluidStack.getFluid();
    }

    public static boolean areEqual(
        @Nullable Fluid fluid,
        @Nullable FluidStack fluidStack
    ) {
        return fluid != null
            && fluidStack != null
            && fluid == fluidStack.getFluid();
    }

    @Nullable
    public static Fluids getFluidDefinition(@Nullable FluidStack fluidStack) {
        if (fluidStack == null) {
            return null;
        }

        ResourceLocation key =
            ForgeRegistries.FLUIDS.getKey(fluidStack.getFluid());

        if (key == null || !key.getNamespace().equals(FluidRegistration.MOD_ID)) {
            return null;
        }

        return TAG_TO_FLUID.get(key.getPath());
    }

    /**
     * Gets the still texture for this fluid.
     */
    public final ResourceLocation getStillTexture() {
        return new ResourceLocation(
            FluidRegistration.MOD_ID,
            "block/liquid/" + getTag() + "_still"
        );
    }

    /**
     * Gets the flowing texture for this fluid.
     */
    public final ResourceLocation getFlowTexture() {
        // The port currently includes still sprites only, so reuse them
        // instead of requesting a missing flowing texture.
        return getStillTexture();
    }

    /**
     * Kept as a compatibility helper. Whether the flowing texture actually
     * exists depends on the resources supplied by the mod.
     */
    public boolean flowTextureExists() {
        return false;
    }

    public ResourceLocation[] getResources() {
        return new ResourceLocation[] {
            getStillTexture(),
            getFlowTexture()
        };
    }

    /**
     * Additional containers supported by this fluid.
     */
    public List<ItemStack> getOtherContainers() {
        return Collections.emptyList();
    }

    /**
     * Gets this fluid's registered block, where one is defined.
     */
    @Nullable
    public Block makeBlock() {
        return null;
    }

    /**
     * Drink properties for fluids that can be consumed by Forestry items.
     */
    @Nullable
    public DrinkProperties getDrinkProperties() {
        return null;
    }

    @Nullable
    private FluidEntry entry() {
        return FluidRegistration.get(getTag());
    }
    
    @Nullable
    private static Block getRegisteredBlock(Fluids fluid) {
        FluidEntry entry = FluidRegistration.get(fluid.getTag());
        return entry == null ? null : entry.block.get();
    }
}

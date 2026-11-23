package dragonshoard.binnie.extrabees.utils;

import java.util.Locale;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBeeRoot;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.Item;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

public class Utils {

    public static IBeeRoot getBeeRoot() {
        return BeeManager.beeRoot;
    }

    public static IAlleleBeeSpecies getSpecies(BeeDefinition species) {
        return species.getGenome().getPrimary();
    }

    @Nullable
    public static Item getBotaniaItem(String name) {
        return getModItem("botania", name);
    }

    @Nullable
    public static Block getBotaniaBlock(String name) {
        ResourceLocation key = new ResourceLocation("botania", name);
        return ForgeRegistries.BLOCKS.getValue(key);
    }

    @Nullable
    private static Item getModItem(String mod, String name) {
        ResourceLocation key = new ResourceLocation(mod, name);
        return ForgeRegistries.ITEMS.getValue(key);
    }

    @Nullable
    public static <T> T getCapability(
            Level level,
            BlockPos pos,
            Capability<T> capability,
            @Nullable Direction facing
    ) {
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity == null) {
            return null;
        }

        return blockEntity.getCapability(capability, facing).orElse(null);
    }

    @Nullable
    public static FluidStack getFluidFromName(String name, int amount) {
        ResourceLocation key = ResourceLocation.tryParse(
                name.toLowerCase(Locale.ROOT)
        );

        if (key == null) {
            return null;
        }

        var fluid = ForgeRegistries.FLUIDS.getValue(key);

        return fluid == null ? null : new FluidStack(fluid, amount);
    }
}
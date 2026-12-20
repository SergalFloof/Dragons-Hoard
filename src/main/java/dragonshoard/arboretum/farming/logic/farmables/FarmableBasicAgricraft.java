
package dragonshoard.arboretum.farming.logic.farmables;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.farming.ICrop;
import dragonshoard.arboretum.api.farming.IFarmable;
import dragonshoard.arboretum.api.farming.IFarmableInfo;
import dragonshoard.arboretum.farming.logic.crops.CropBasicAgriCraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class FarmableBasicAgricraft implements IFarmable {

    private final Block cropBlock;

    @Nullable
    private final Method matureMethod;

    private final Item seedItem;

    public FarmableBasicAgricraft(Block cropBlock, Item seedItem) {
        this.cropBlock = cropBlock;
        this.seedItem = seedItem;

        this.matureMethod = findMatureMethod(cropBlock.getClass());
    }

    @Nullable
    private static Method findMatureMethod(Class<?> cropClass) {
        Class<?> currentClass = cropClass;

        while (currentClass != null) {
            try {
                Method method = currentClass.getDeclaredMethod(
                        "isMature",
                        Level.class,
                        BlockPos.class
                );

                method.setAccessible(true);
                return method;

            } catch (NoSuchMethodException ignored) {
                currentClass = currentClass.getSuperclass();
            } catch (SecurityException ignored) {
                return null;
            }
        }

        return null;
    }

    @Override
    public boolean plantSaplingAt(
            Player player,
            ItemStack germling,
            Level level,
            BlockPos pos) {
        return false;
    }

    @Override
    public boolean isSaplingAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {
        return blockState.is(cropBlock);
    }

    @Override
    public boolean isGermling(ItemStack itemstack) {
        return itemstack.is(seedItem);
    }

    @Nullable
    @Override
    public ICrop getCropAt(
            Level level,
            BlockPos pos,
            BlockState blockState) {

        if (!isMature(level, pos)) {
            return null;
        }

        return new CropBasicAgriCraft(level, blockState, pos);
    }

    @Override
    public void addInformation(IFarmableInfo info) {
        info.addGermlings(seedItem.getDefaultInstance());
    }

    private boolean isMature(Level level, BlockPos pos) {
        if (matureMethod == null) {
            return false;
        }

        try {
            return Boolean.TRUE.equals(
                    matureMethod.invoke(cropBlock, level, pos)
            );
        } catch (InvocationTargetException | IllegalAccessException
                | IllegalArgumentException e) {
            return false;
        }
    }
}

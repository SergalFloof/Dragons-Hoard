
package dragonshoard.arboretum.farming.logic.crops;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.network.packets.PacketFXSignal;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class CropBasicAgriCraft extends Crop {

    @Nullable
    private static Method growthStageMethod;

    @Nullable
    private static Method dropsMethod;

    private static boolean searchedMethod = false;

    private final BlockState blockState;

    public CropBasicAgriCraft(
            Level level,
            BlockState blockState,
            BlockPos position) {
        super(level, position);
        this.blockState = blockState;
    }

    private void replant(Level level, BlockPos pos, BlockEntity blockEntity) {
        findMethods();

        if (growthStageMethod != null) {
            try {
                growthStageMethod.invoke(blockEntity, 0);

                PacketFXSignal packet = new PacketFXSignal(
                        PacketFXSignal.VisualFXType.BLOCK_BREAK,
                        PacketFXSignal.SoundFXType.BLOCK_BREAK,
                        pos,
                        blockState
                );

                NetworkUtil.sendNetworkPacket(packet, pos, level);

            } catch (InvocationTargetException | IllegalAccessException ignored) {
                // AgriCraft's implementation could not be invoked.
            }
        }
    }

    private static void findMethods() {
        if (searchedMethod) {
            return;
        }

        Method growthStage = null;
        Method drops = null;

        try {
            Class<?> tileClass = Class.forName(
                    "com.infinityraider.agricraft.tiles.TileEntityCrop"
            );

            growthStage = findMethod(
                    tileClass,
                    "setGrowthStage",
                    int.class
            );

            drops = findMethod(
                    tileClass,
                    "getDrops",
                    Consumer.class,
                    boolean.class,
                    boolean.class,
                    boolean.class
            );

        } catch (ClassNotFoundException | LinkageError ignored) {
            // AgriCraft is not installed or could not be loaded.
        }

        growthStageMethod = growthStage;
        dropsMethod = drops;
        searchedMethod = true;
    }

    @Nullable
    private static Method findMethod(
            Class<?> targetClass,
            String methodName,
            Class<?>... parameterTypes) {

        Class<?> currentClass = targetClass;

        while (currentClass != null) {
            try {
                Method method = currentClass.getDeclaredMethod(
                        methodName,
                        parameterTypes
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

    private void addDrops(
            Level level,
            BlockPos pos,
            BlockEntity blockEntity,
            Consumer<ItemStack> addToList) {

        findMethods();

        if (dropsMethod != null) {
            try {
                dropsMethod.invoke(
                        blockEntity,
                        addToList,
                        false,
                        false,
                        true
                );

            } catch (InvocationTargetException | IllegalAccessException ignored) {
                // AgriCraft's drop method could not be invoked.
            }
        }
    }

    @Override
    protected boolean isCrop(Level level, BlockPos pos) {
        return level.getBlockState(pos).equals(blockState);
    }

    @Override
    protected NonNullList<ItemStack> harvestBlock(Level level, BlockPos pos) {
        NonNullList<ItemStack> harvest = NonNullList.create();

        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity == null) {
            return harvest;
        }

        addDrops(level, pos, blockEntity, harvest::add);
        replant(level, pos, blockEntity);

        return harvest;
    }

    @Override
    public String toString() {
        return String.format(
                "CropBasicAgriCraft [ position: [ %s ]; block: %s ]",
                position,
                blockState
        );
    }
}

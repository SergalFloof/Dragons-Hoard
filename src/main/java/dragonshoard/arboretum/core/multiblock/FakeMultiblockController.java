package dragonshoard.arboretum.core.multiblock;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.core.errors.FakeErrorLogic;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.owner.FakeOwnerHandler;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public abstract class FakeMultiblockController
        implements IMultiblockControllerInternal {

    @Override
    public void attachBlock(IMultiblockComponent part) {
    }

    @Override
    public void detachBlock(
            IMultiblockComponent part,
            boolean chunkUnloading) {
    }

    @Override
    public void checkIfMachineIsWhole() {
    }

    @Override
    public void assimilate(IMultiblockControllerInternal other) {
    }

    @Override
    public void _onAssimilated(
            IMultiblockControllerInternal otherController) {
    }

    @Override
    public void onAssimilated(
            IMultiblockControllerInternal assimilator) {
    }

    @Override
    public void updateMultiblockEntity() {
    }

    @Override
    public BlockPos getReferenceCoord() {
        return BlockPos.ZERO;
    }

    @Override
    public void recalculateMinMaxCoords() {
    }

    @Override
    public void formatDescriptionPacket(CompoundTag data) {
    }

    @Override
    public void decodeDescriptionPacket(CompoundTag data) {
    }

    @Override
    public Level getWorldObj() {
        return null;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public boolean shouldConsume(
            IMultiblockControllerInternal otherController) {
        return false;
    }

    @Override
    public String getPartsListString() {
        return "";
    }

    @Override
    public void auditParts() {
    }

    @Override
    public Set<IMultiblockComponent> checkForDisconnections() {
        return Collections.emptySet();
    }

    @Override
    public Set<IMultiblockComponent> detachAllBlocks() {
        return Collections.emptySet();
    }

    @Override
    public boolean isAssembled() {
        return false;
    }

    @Override
    public void reassemble() {
    }

    @Override
    public String getLastValidationError() {
        return null;
    }

    @Override
    public BlockPos getLastValidationErrorPosition() {
        return null;
    }

    @Override
    public Collection<IMultiblockComponent> getComponents() {
        return Collections.emptyList();
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        return nbt;
    }

    @Override
    public IOwnerHandler getOwnerHandler() {
        return FakeOwnerHandler.getInstance();
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.NORMAL;
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.NORMAL;
    }

    @Override
    public float getExactTemperature() {
        return 0.5f;
    }

    @Override
    public float getExactHumidity() {
        return 0.5f;
    }

    @Override
    public IErrorLogic getErrorLogic() {
        return FakeErrorLogic.instance;
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
    }

    @Override
    public void readGuiData(PacketBufferForestry data) {
    }
}


package dragonshoard.arboretum.apiculture;

import java.util.Collections;
import java.util.List;

import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public class FakeBeekeepingLogic implements IBeekeepingLogic {

    public static final FakeBeekeepingLogic instance =
            new FakeBeekeepingLogic();

    private FakeBeekeepingLogic() {
    }

    @Override
    public boolean canWork() {
        return false;
    }

    @Override
    public void doWork() {
    }

    @Override
    public void clearCachedValues() {
    }

    @Override
    public void syncToClient() {
    }

    @Override
    public void syncToClient(ServerPlayer player) {
    }

    @Override
    public int getBeeProgressPercent() {
        return 0;
    }

    @Override
    public boolean canDoBeeFX() {
        return false;
    }

    @Override
    public void doBeeFX() {
    }

    @Override
    public List<BlockPos> getFlowerPositions() {
        return Collections.emptyList();
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        return nbt;
    }
}


package dragonshoard.binnie.extrabees.machines;

import java.util.Collection;
import java.util.Collections;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.apiculture.DefaultBeeListener;
import dragonshoard.forestry.api.apiculture.DefaultBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.multiblock.IAlvearyComponent;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.api.multiblock.IMultiblockController;
import dragonshoard.forestry.api.multiblock.IMultiblockLogicAlveary;
import dragonshoard.forestry.api.multiblock.MultiblockManager;
import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.TileEntityMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileExtraBeeAlveary extends TileEntityMachine
        implements IAlvearyComponent.Active,
                   IAlvearyComponent.BeeModifier,
                   IAlvearyComponent.BeeListener {

    private static final IBeeModifier BLANK_MODIFIER =
            new DefaultBeeModifier();

    private static final IBeeListener BLANK_LISTENER =
            new DefaultBeeListener();

    private final IMultiblockLogicAlveary structureLogic;

    public TileExtraBeeAlveary(
            final BlockEntityType<?> type,
            final BlockPos pos,
            final BlockState state
    ) {
        super(type, pos, state);
        this.structureLogic =
                MultiblockManager.logicFactory.createAlvearyLogic();
    }

    @Override
    public BlockPos getCoordinates() {
        return this.getBlockPos();
    }

    @Nullable
    @Override
    public GameProfile getOwner() {
        IMachine machine = this.getMachine();
        return machine == null ? null : machine.getOwner();
    }

    public Collection<IMultiblockComponent> getAlvearyBlocks() {
        IMultiblockController controller =
                this.structureLogic.getController();

        if (controller == null) {
            return Collections.emptyList();
        }

        return controller.getComponents();
    }

    @Override
    public void onMachineAssembled(
            final IMultiblockController multiblockController,
            final BlockPos minCoord,
            final BlockPos maxCoord
    ) {
    }

    @Override
    public void onMachineBroken() {
    }

    @Override
    public IMultiblockLogicAlveary getMultiblockLogic() {
        return this.structureLogic;
    }

    @Override
    public void updateClient(final int tickCount) {
    }

    @Override
    public void updateServer(final int tickCount) {
    }

    @Override
    public void onLoad() {
        super.onLoad();

        Level level = this.getLevel();
        if (level != null) {
            this.structureLogic.validate(level, this);
        }
    }

    @Override
    public void setRemoved() {
        Level level = this.getLevel();

        if (level != null) {
            this.structureLogic.invalidate(level, this);
        }

        super.setRemoved();
    }

    @Override
    public void onChunkUnloaded() {
        Level level = this.getLevel();

        if (level != null) {
            this.structureLogic.onChunkUnload(level, this);
        }

        super.onChunkUnloaded();
    }

    @Override
    public IBeeModifier getBeeModifier() {
        IMachine machine = this.getMachine();

        if (machine == null) {
            return BLANK_MODIFIER;
        }

        IBeeModifier modifier =
                machine.getInterface(IBeeModifier.class);

        return modifier != null ? modifier : BLANK_MODIFIER;
    }

    @Override
    public IBeeListener getBeeListener() {
        IMachine machine = this.getMachine();

        if (machine == null) {
            return BLANK_LISTENER;
        }

        IBeeListener listener =
                machine.getInterface(IBeeListener.class);

        return listener != null ? listener : BLANK_LISTENER;
    }

    @Override
    protected void saveAdditional(final CompoundTag tag) {
        super.saveAdditional(tag);

        CompoundTag structureTag = new CompoundTag();
        this.structureLogic.writeToNBT(structureTag);
        tag.put("structureLogic", structureTag);
    }

    @Override
    public void load(final CompoundTag tag) {
        super.load(tag);

        if (tag.contains("structureLogic", CompoundTag.TAG_COMPOUND)) {
            this.structureLogic.readFromNBT(
                    tag.getCompound("structureLogic")
            );
        }
    }
}

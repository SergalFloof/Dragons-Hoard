package dragonshoard.forestry.core.machines;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.binnie.core.machines.Machine;
import dragonshoard.binnie.core.machines.MachineGroup;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

public abstract class MachinePackage {

    private final String uid;
    private boolean active;
    private int metadata;
    private MachineGroup group;

    protected MachinePackage(final String uid) {
        this.active = true;
        this.metadata = -1;
        this.uid = uid;
    }

    public String getUID() {
        return this.uid;
    }

    public abstract void createMachine(final Machine machine);

    public abstract BlockEntity createTileEntity();

    public final String getDisplayName() {
        return Translator.translateToLocal(
                this.group.getMod().getModId()
                        + '.'
                        + this.group.getShortUID()
                        + '.'
                        + this.getUID()
        );
    }

    public final Integer getMetadata() {
        return this.metadata;
    }

    public void assignMetadata(final int meta) {
        this.metadata = meta;
    }

    public MachineGroup getGroup() {
        return this.group;
    }

    public void setGroup(final MachineGroup group) {
        this.group = group;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(final boolean active) {
        this.active = active;
    }

    public final String getInformation() {
        return Translator.translateToLocal(
                this.group.getMod().getModId()
                        + '.'
                        + this.group.getShortUID()
                        + '.'
                        + this.getUID()
                        + ".info"
        );
    }

    protected ResourceLocation getSlotRL(final String slotName) {
        return new ResourceLocation(
                Constants.CORE_MOD_ID,
                "gui.slots." + slotName
        );
    }
}
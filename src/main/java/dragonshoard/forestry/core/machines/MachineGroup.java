package dragonshoard.forestry.core.machines;

import dragonshoard.forestry.core.modules.ForestryManagerBase;
import dragonshoard.forestry.registration.MachineRegistration;
import dragonshoard.forestry.core.AbstractMod;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class MachineGroup {

    private final AbstractMod mod;
    private final String uid;

    private final Map<String, MachinePackage> packages;
    private final Map<Integer, MachinePackage> packagesID;

    private final BlockMachine block;

    public MachineGroup(
            final AbstractMod mod,
            final String uid,
            final String blockName,
            final IMachineType[] types
    ) {
        this.packages = new LinkedHashMap<>();
        this.packagesID = new LinkedHashMap<>();

        this.mod = mod;
        this.uid = uid;

        createPackages(types);

        ForestryManagerBase.getManager(ManagerMachine.class)
        .registerMachineGroup(this);

        this.block = new BlockMachine(this, blockName);

        if (MachineRegistration.supports(mod.getModId())) {
            MachineRegistration.registerMachine(
                    mod.getModId(),
                    blockName,
                    this.block
            );
        } else {
            mod.getProxy().registerBlock(this.block);
            mod.getProxy().registerItem(new ItemMachine(this.block));
        }
    }

    private void createPackages(final IMachineType[] types) {
        for (int i = 0; i < types.length; i++) {
            IMachineType type = types[i];
            MachinePackage pack = type.getSupplier().get();

            if (pack != null) {
                pack.assignMetadata(i);
                pack.setActive(true);
                this.addPackage(pack);
            }
        }
    }

    private void addPackage(final MachinePackage pack) {
        this.packages.put(pack.getUID(), pack);
        this.packagesID.put(pack.getMetadata(), pack);
        pack.setGroup(this);
    }

    public Collection<MachinePackage> getPackages() {
        return this.packages.values();
    }

    public BlockMachine getBlock() {
        return this.block;
    }

    @Nullable
    public MachinePackage getPackage(final int metadata) {
        return this.packagesID.get(metadata);
    }

    public MachinePackage getPackage(final String name) {
        return this.packages.get(name);
    }

    public String getUID() {
        return this.mod.getModId() + '.' + this.uid;
    }

    public String getShortUID() {
        return this.uid;
    }

    public AbstractMod getMod() {
        return this.mod;
    }

}
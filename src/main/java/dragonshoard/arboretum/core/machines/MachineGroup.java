package dragonshoard.arboretum.core.machines;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.modules.ForestryManagerBase;
import dragonshoard.arboretum.core.proxy.IProxyCore;
import dragonshoard.arboretum.registration.MachineRegistration;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class MachineGroup {

    private final String modId;
    private final String uid;

    private final Map<String, MachinePackage> packages;
    private final Map<Integer, MachinePackage> packagesID;

    private final BlockMachine block;

    public MachineGroup(
            String modId,
            IProxyCore proxy,
            String uid,
            String blockName,
            IMachineType[] types
    ) {
        this.packages = new LinkedHashMap<>();
        this.packagesID = new LinkedHashMap<>();

        this.modId = modId;
        this.uid = uid;

        createPackages(types);

        ForestryManagerBase.getManager(ManagerMachine.class)
                .registerMachineGroup(this);

        this.block = new BlockMachine(this, blockName);

        if (MachineRegistration.supports(modId)) {
            MachineRegistration.registerMachine(
                    modId,
                    blockName,
                    this.block
            );
        } else if (proxy != null) {
            proxy.registerBlock(this.block);
            proxy.registerItem(new ItemMachine(this.block));
        } else {
            throw new IllegalArgumentException(
                    "No machine registration available for mod ID: " + modId
            );
        }
    }

    public MachineGroup(
            String modId,
            String uid,
            String blockName,
            IMachineType[] types
    ) {
        this(modId, null, uid, blockName, types);
    }

    private void createPackages(IMachineType[] types) {
        for (int i = 0; i < types.length; i++) {
            IMachineType type = types[i];
            MachinePackage pack = type.getSupplier().get();

            if (pack != null) {
                pack.assignMetadata(i);
                pack.setActive(true);
                addPackage(pack);
            }
        }
    }

    private void addPackage(MachinePackage pack) {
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
    public MachinePackage getPackage(int metadata) {
        return this.packagesID.get(metadata);
    }

    public MachinePackage getPackage(String name) {
        return this.packages.get(name);
    }

    public String getUID() {
        return this.modId + '.' + this.uid;
    }

    public String getShortUID() {
        return this.uid;
    }

    public String getModId() {
        return this.modId;
    }
}
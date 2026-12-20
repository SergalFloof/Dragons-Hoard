package dragonshoard.arboretum.core.machines.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

import dragonshoard.arboretum.core.machines.IMachine;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.network.INetwork;

class ComponentCompartmentInventory extends ComponentInventorySlots implements INetwork.GuiNBT {

    private final int tabCount;
    private final int slotsPerPage;
    private final Map<Integer, CompartmentTab> tabs;

    public ComponentCompartmentInventory(IMachine machine, int tabCount, int pageSize) {
        super(machine);

        this.tabs = new HashMap<>();
        this.tabCount = tabCount;
        this.slotsPerPage = pageSize;

        for (int i = 0; i < this.tabCount * this.slotsPerPage; ++i) {
            this.addSlot(i, "compartment");
        }
    }

    public int getPageSize() {
        return this.slotsPerPage;
    }

    public int getTabCount() {
        return this.tabCount;
    }

    public int[] getSlotsForTab(int currentTab) {
        int[] slots = new int[this.slotsPerPage];

        for (int i = 0; i < this.slotsPerPage; ++i) {
            slots[i] = i + currentTab * this.slotsPerPage;
        }

        return slots;
    }

    public CompartmentTab getTab(int index) {
        return this.tabs.computeIfAbsent(index, CompartmentTab::new);
    }


@Override
public void sendGuiNBTToClient(Map<String, CompoundTag> data) {
    data.put("comp-tabs", writeTabs());
}

@Override
public void receiveGuiNBTOnClient(
        Player player,
        String name,
        CompoundTag nbt
) {
    if (name.equals("comp-tabs")) {
        readTabs(nbt);
    }
}

@Override
public void receiveGuiNBTOnServer(
        Player player,
        String name,
        CompoundTag nbt
) {
    if (name.equals("comp-change-tab")) {
        CompartmentTab tab = new CompartmentTab(nbt);
        setTab(tab);
        this.getMachine().getTileEntity().setChanged();
    }
}

@Override
public void readFromNBT(CompoundTag compound) {
    super.readFromNBT(compound);

    CompoundTag tabData = new CompoundTag();
    tabData.put("tabs", compound.getList("tabs", CompoundTag.TAG_COMPOUND));

    readTabs(tabData);
}

@Override
public CompoundTag writeToNBT(CompoundTag compound) {
    CompoundTag nbt = super.writeToNBT(compound);
    nbt.put("tabs", writeTabs().getList("tabs", CompoundTag.TAG_COMPOUND));
    return nbt;
}


public CompoundTag writeTabs() {
    ListTag list = new ListTag();

    for (int i = 0; i < this.tabCount; i++) {
        CompoundTag tabTag = new CompoundTag();
        this.getTab(i).writeToNBT(tabTag);
        list.add(tabTag);
    }

    CompoundTag tag = new CompoundTag();
    tag.put("tabs", list);

    return tag;
}

public void readTabs(CompoundTag tag) {
    this.tabs.clear();

    ListTag list = tag.getList("tabs", CompoundTag.TAG_COMPOUND);

    for (int i = 0; i < list.size(); i++) {
        CompartmentTab tab = new CompartmentTab(list.getCompound(i));

        if (tab.getId() >= 0 && tab.getId() < this.tabCount) {
            this.tabs.put(tab.getId(), tab);
        }
    }
}

public void setTab(CompartmentTab tab) {
    if (tab.getId() >= 0 && tab.getId() < this.tabCount) {
        this.tabs.put(tab.getId(), tab);
    }
}

}
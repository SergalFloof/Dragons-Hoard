package dragonshoard.forestry.core.machines.storage;

import dragonshoard.forestry.core.machines.IMachine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.network.INetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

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
        ListTag list = new ListTag();

        for (int i = 0; i < this.tabCount; ++i) {
            CompoundTag tabTag = new CompoundTag();
            this.getTab(i).writeToNBT(tabTag);
            list.add(tabTag);
        }

        CompoundTag tag = new CompoundTag();
        tag.put("tabs", list);

        data.put("comp-tabs", tag);
    }

    @Override
    public void receiveGuiNBTOnClient(Player player, String name, CompoundTag nbt) {
        if (name.equals("comp-tabs")) {
            ListTag tags = nbt.getList("tabs", CompoundTag.TAG_COMPOUND);

            for (int i = 0; i < tags.size(); ++i) {
                CompartmentTab tab = new CompartmentTab(tags.getCompound(i));
                this.tabs.put(tab.getId(), tab);
            }
        }
    }

    @Override
    public void receiveGuiNBTOnServer(Player player, String name, CompoundTag nbt) {
        if (name.equals("comp-change-tab")) {
            CompartmentTab tab = new CompartmentTab(nbt);
            this.tabs.put(tab.getId(), tab);
            this.getMachine().getTileEntity().setChanged();
        }
    }

    @Override
    public void readFromNBT(CompoundTag compound) {
        super.readFromNBT(compound);

        ListTag tags = compound.getList("tabs", CompoundTag.TAG_COMPOUND);

        for (int i = 0; i < tags.size(); ++i) {
            CompartmentTab tab = new CompartmentTab(tags.getCompound(i));
            this.tabs.put(tab.getId(), tab);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag compound) {
        CompoundTag nbt = super.writeToNBT(compound);
        ListTag list = new ListTag();

        for (int i = 0; i < this.tabCount; ++i) {
            CompoundTag tabTag = new CompoundTag();
            this.getTab(i).writeToNBT(tabTag);
            list.add(tabTag);
        }

        nbt.put("tabs", list);
        return nbt;
    }
}
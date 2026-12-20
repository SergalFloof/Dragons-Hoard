package dragonshoard.arboretum.core.machines.inventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachineComponent;
import dragonshoard.arboretum.core.machines.network.INetwork;

public class ComponentChargedSlots extends MachineComponent
        implements INetwork.GuiNBT, IChargedSlots {

    private final Map<Integer, Float> charges;

    public ComponentChargedSlots(Machine machine) {
        super(machine);
        this.charges = new HashMap<>();
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
        super.readFromNBT(nbt);

        this.charges.clear();

        ListTag list = nbt.getList("charges", CompoundTag.TAG_COMPOUND);

        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);

            int slot = tag.getByte("i");
            float charge = tag.getByte("v") / 100.0f;

            this.charges.put(slot, charge);
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        nbt = super.writeToNBT(nbt);

        ListTag chargeList = new ListTag();

        for (Map.Entry<Integer, Float> entry : this.charges.entrySet()) {
            CompoundTag chargeTag = new CompoundTag();

            chargeTag.putByte("i", entry.getKey().byteValue());
            chargeTag.putByte("v", (byte) (entry.getValue() * 100.0f));

            chargeList.add(chargeTag);
        }

        nbt.put("charges", chargeList);

        return nbt;
    }

    public void addCharge(int slot) {
        this.charges.put(slot, 0.0f);
    }

    @Override
    public void receiveGuiNBTOnServer(
            Player player,
            String name,
            CompoundTag nbt
    ) {
    }

    @Override
    public void receiveGuiNBTOnClient(
            Player player,
            String name,
            CompoundTag nbt
    ) {
        if (name.equals("slot-charges")) {
            for (int slot : this.charges.keySet()) {
                this.charges.put(
                        slot,
                        nbt.getShort(String.valueOf(slot)) / 100.0f
                );
            }
        }
    }

    @Override
    public void sendGuiNBTToClient(Map<String, CompoundTag> data) {
        CompoundTag tag = new CompoundTag();

        for (int slot : this.charges.keySet()) {
            tag.putShort(
                    String.valueOf(slot),
                    (short) (this.charges.get(slot) * 100.0f)
            );
        }

        data.put("slot-charges", tag);
    }

    @Override
    public float getCharge(int index) {
        return this.charges.getOrDefault(index, 0.0f);
    }

    @Override
    public void setCharge(int index, float value) {
        value = Math.max(0.0f, Math.min(1.0f, value));

        if (this.charges.containsKey(index)) {
            this.charges.put(index, value);
        }
    }

    @Override
    public void onUpdate() {
        for (int slot : this.charges.keySet()) {
            if (this.getCharge(slot) <= 0.0f
                    && !this.getUtil().decreaseStack(slot, 1).isEmpty()) {
                this.setCharge(slot, 1.0f);
            }
        }
    }

    @Override
    public void alterCharge(int index, float value) {
        this.setCharge(index, this.getCharge(index) + value);
    }
}
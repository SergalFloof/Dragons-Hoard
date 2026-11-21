package dragonshoard.binnie.core.machines;

import com.google.common.base.Preconditions;
import com.mojang.authlib.GameProfile;

import dragonshoard.binnie.core.machines.component.IInteraction;
import dragonshoard.binnie.core.machines.component.IRender;
import dragonshoard.binnie.core.machines.network.INetwork;
import dragonshoard.binnie.core.network.BinnieCorePacketID;
import dragonshoard.binnie.core.network.INetworkedEntity;
import dragonshoard.binnie.core.network.packet.MessageBase;
import dragonshoard.binnie.core.network.packet.MessageSyncTile;
import dragonshoard.binnie.core.network.packet.PacketPayload;

import dragonshoard.forestry.api.core.INbtReadable;
import dragonshoard.forestry.api.core.INbtWritable;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.MachineUtil;
import dragonshoard.forestry.core.machines.TileEntityMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Machine implements INetworkedEntity,
        INbtReadable,
        INbtWritable,
        INetwork.TilePacketSync,
        IMachine,
        INetwork.GuiNBT {

    private final MachinePackage machinePackage;
    private final Map<Class<?>, List<MachineComponent>> componentInterfaceMap;
    private final Map<Class<?>, MachineComponent> componentMap;
    private final BlockEntity tile;

    private boolean queuedInventoryUpdate;

    @Nullable
    private GameProfile owner;

    public Machine(final MachinePackage pack, final BlockEntity tile) {
        this.componentInterfaceMap = new LinkedHashMap<>();
        this.componentMap = new LinkedHashMap<>();
        this.queuedInventoryUpdate = false;
        this.owner = null;
        this.tile = tile;

        pack.createMachine(this);
        this.machinePackage = pack;
    }

    @Nullable
    public static IMachine getMachine(@Nullable final Object inventory) {
        if (inventory instanceof IMachine machine) {
            return machine;
        }

        if (inventory instanceof TileEntityMachine tileEntityMachine) {
            return tileEntityMachine.getMachine();
        }

        if (inventory instanceof MachineComponent component) {
            return component.getMachine();
        }

        return null;
    }

    @Nullable
    public static <T> T getInterface(
            final Class<T> interfac,
            @Nullable final Object inventory
    ) {
        final IMachine machine = getMachine(inventory);

        if (machine != null) {
            return machine.getInterface(interfac);
        }

        if (interfac.isInstance(inventory)) {
            return interfac.cast(inventory);
        }

        return null;
    }

    @Override
    public void addComponent(final MachineComponent component) {
        Preconditions.checkNotNull(
                component,
                "Can't have a null machine component!"
        );

        component.setMachine(this);
        this.componentMap.put(component.getClass(), component);

        for (final Class<?> inter : component.getComponentInterfaces()) {
            this.componentInterfaceMap
                    .computeIfAbsent(inter, key -> new ArrayList<>())
                    .add(component);
        }
    }

    public Collection<MachineComponent> getComponents() {
        return this.componentMap.values();
    }

    public <T extends MachineComponent> T getComponent(
            final Class<T> componentClass
    ) {
        if (this.hasComponent(componentClass)) {
            return componentClass.cast(this.componentMap.get(componentClass));
        }

        throw new IllegalArgumentException(
                "No component found for " + componentClass
        );
    }

    @Override
    @Nullable
    public <T> T getInterface(final Class<T> interfaceClass) {
        if (this.hasInterface(interfaceClass)) {
            return this.getInterfaces(interfaceClass)
                    .iterator()
                    .next();
        }

        if (interfaceClass.isInstance(this.getPackage())) {
            return interfaceClass.cast(this.getPackage());
        }

        for (final MachineComponent component : this.getComponents()) {
            if (interfaceClass.isInstance(component)) {
                return interfaceClass.cast(component);
            }
        }

        return null;
    }

    @Override
    public <T> Collection<T> getInterfaces(final Class<T> interfaceClass) {
        final List<T> interfaces = new ArrayList<>();

        if (!this.hasInterface(interfaceClass)) {
            return interfaces;
        }

        for (final MachineComponent component :
                this.componentInterfaceMap.get(interfaceClass)) {
            interfaces.add(interfaceClass.cast(component));
        }

        return interfaces;
    }

    public boolean hasInterface(final Class<?> interfaceClass) {
        return this.componentInterfaceMap.containsKey(interfaceClass);
    }

    public boolean hasComponent(final Class<?> componentClass) {
        return this.componentMap.containsKey(componentClass);
    }

    @Override
    public BlockEntity getTileEntity() {
        return this.tile;
    }

    @Override
    public void writeToPacket(final PacketPayload payload) {
        for (final MachineComponent component : this.getComponents()) {
            if (component instanceof INetworkedEntity networkedEntity) {
                networkedEntity.writeToPacket(payload);
            }
        }
    }

    @Override
    public void readFromPacket(final PacketPayload payload) {
        for (final MachineComponent component : this.getComponents()) {
            if (component instanceof INetworkedEntity networkedEntity) {
                networkedEntity.readFromPacket(payload);
            }
        }
    }

    public void onRightClick(
            Level level,
            BlockPos pos,
            BlockState state,
            Player player,
            InteractionHand hand,
            Direction facing,
            float hitX,
            float hitY,
            float hitZ
    ) {
        Collection<IInteraction.RightClick> interfaces =
                this.getInterfaces(IInteraction.RightClick.class);

        for (final IInteraction.RightClick component : interfaces) {
            component.onRightClick(
                    level,
                    pos,
                    state,
                    player,
                    hand,
                    facing,
                    hitX,
                    hitY,
                    hitZ
            );
        }
    }

    @Override
    public void markDirty() {
        this.queuedInventoryUpdate = true;
    }

    public void onUpdate() {
        Level level = this.getWorld();

        if (!level.isClientSide) {
            for (final MachineComponent component : this.getComponents()) {
                component.onUpdate();
            }
        } else {
            updateClient();
        }

        if (this.queuedInventoryUpdate) {
            for (final MachineComponent component : this.getComponents()) {
                component.onInventoryUpdate();
            }

            this.tile.setChanged();
            this.queuedInventoryUpdate = false;
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void updateClient() {
        Level level = this.getWorld();
        BlockPos pos = this.tile.getBlockPos();
        RandomSource random = level.random;

        for (IRender.DisplayTick renders :
                this.getInterfaces(IRender.DisplayTick.class)) {
            renders.onDisplayTick(level, pos, random);
        }
    }

    @Override
    public void readFromNBT(final CompoundTag nbt) {
        for (final MachineComponent component : this.getComponents()) {
            component.readFromNBT(nbt);
        }

        this.owner = nbt.contains("owner", CompoundTag.TAG_COMPOUND)
                ? NbtUtils.readGameProfile(nbt.getCompound("owner"))
                : null;

        this.markDirty();
    }

    @Override
    public CompoundTag writeToNBT(final CompoundTag nbt) {
        for (final MachineComponent component : this.getComponents()) {
            component.writeToNBT(nbt);
        }

        if (this.owner != null) {
            CompoundTag ownerTag = new CompoundTag();
            NbtUtils.writeGameProfile(ownerTag, this.owner);
            nbt.put("owner", ownerTag);
        }

        return nbt;
    }

    @Override
    public MachinePackage getPackage() {
        return this.machinePackage;
    }

    @Override
    public MachineUtil getMachineUtil() {
        return new MachineUtil(this);
    }

    @Override
    public Level getWorld() {
        return Preconditions.checkNotNull(
                this.tile.getLevel(),
                "Machine block entity is not attached to a level"
        );
    }

    public void onBlockDestroy() {
        for (final MachineComponent component : this.getComponents()) {
            component.onDestruction();
        }
    }

    @Override
    @Nullable
    public GameProfile getOwner() {
        return this.owner;
    }

    @Override
    public void setOwner(final GameProfile owner) {
        this.owner = owner;
    }

    @Nullable
    public MessageBase getRefreshPacket() {
        CompoundTag nbt = new CompoundTag();
        this.syncToNBT(nbt);

        if (nbt.isEmpty()) {
            return null;
        }

        return new MessageSyncTile(
                BinnieCorePacketID.TILE_DESCRIPTION_SYNC.ordinal(),
                this.getTileEntity(),
                nbt
        );
    }

    @Override
    public void syncToNBT(final CompoundTag nbt) {
        for (final INetwork.TilePacketSync component :
                this.getInterfaces(INetwork.TilePacketSync.class)) {
            component.syncToNBT(nbt);
        }
    }

    @Override
    public void syncFromNBT(final CompoundTag nbt) {
        for (final INetwork.TilePacketSync component :
                this.getInterfaces(INetwork.TilePacketSync.class)) {
            component.syncFromNBT(nbt);
        }
    }

    @Override
    public void receiveGuiNBTOnServer(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        for (final INetwork.ReceiveGuiNBT receive :
                this.getInterfaces(INetwork.ReceiveGuiNBT.class)) {
            receive.receiveGuiNBTOnServer(player, name, nbt);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void receiveGuiNBTOnClient(
            final Player player,
            final String name,
            final CompoundTag nbt
    ) {
        for (final INetwork.ReceiveGuiNBT receive :
                this.getInterfaces(INetwork.ReceiveGuiNBT.class)) {
            receive.receiveGuiNBTOnClient(player, name, nbt);
        }
    }

    @Override
    public void sendGuiNBTToClient(
            final Map<String, CompoundTag> data
    ) {
        for (final INetwork.SendGuiNBT send :
                this.getInterfaces(INetwork.SendGuiNBT.class)) {
            send.sendGuiNBTToClient(data);
        }
    }
}
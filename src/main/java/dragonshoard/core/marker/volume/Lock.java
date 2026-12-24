
package dragonshoard.core.marker.volume;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import dragonshoard.core.client.BuildCraftLaserManager;
import dragonshoard.core.client.render.laser.LaserData_BC8;
import dragonshoard.core.network.PacketBufferBC;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class Lock {

    public Cause cause;
    public List<Target> targets = new ArrayList<>();

    public Lock() {
    }

    public Lock(Cause cause, Target... targets) {
        this.cause = cause;
        this.targets.addAll(Arrays.asList(targets));
    }

    public CompoundTag writeToNBT() {
        CompoundTag nbt = new CompoundTag();

        CompoundTag causeTag = new CompoundTag();
        Cause.EnumCause causeType =
                Cause.EnumCause.getForClass(cause.getClass());

        causeTag.putString("type", causeType.name());
        causeTag.put("data", cause.writeToNBT(new CompoundTag()));

        nbt.put("cause", causeTag);

        ListTag targetList = new ListTag();

        for (Target target : targets) {
            CompoundTag targetTag = new CompoundTag();

            Target.EnumTarget targetType =
                    Target.EnumTarget.getForClass(target.getClass());

            targetTag.putString("type", targetType.name());
            targetTag.put("data", target.writeToNBT(new CompoundTag()));

            targetList.add(targetTag);
        }

        nbt.put("targets", targetList);

        return nbt;
    }

    public void readFromNBT(CompoundTag nbt) {
        CompoundTag causeTag = nbt.getCompound("cause");

        Cause.EnumCause causeType =
                Cause.EnumCause.valueOf(causeTag.getString("type"));

        cause = causeType.supplier.get();
        cause.readFromNBT(causeTag.getCompound("data"));

        targets.clear();

        ListTag targetList = nbt.getList(
                "targets",
                CompoundTag.TAG_COMPOUND
        );

        for (int i = 0; i < targetList.size(); i++) {
            CompoundTag targetTag = targetList.getCompound(i);

            Target.EnumTarget targetType =
                    Target.EnumTarget.valueOf(
                            targetTag.getString("type")
                    );

            Target target = targetType.supplier.get();
            target.readFromNBT(targetTag.getCompound("data"));

            targets.add(target);
        }
    }

    public void toBytes(FriendlyByteBuf buf) {
        PacketBufferBC packet = new PacketBufferBC(buf);

        packet.writeEnumValue(
                Cause.EnumCause.getForClass(cause.getClass())
        );

        cause.toBytes(buf);

        buf.writeInt(targets.size());

        for (Target target : targets) {
            packet.writeEnumValue(
                    Target.EnumTarget.getForClass(target.getClass())
            );

            target.toBytes(buf);
        }
    }

    public void fromBytes(FriendlyByteBuf buf) {
        PacketBufferBC packet = new PacketBufferBC(buf);

        Cause.EnumCause causeType =
                packet.readEnumValue(Cause.EnumCause.class);

        cause = causeType.supplier.get();
        cause.fromBytes(buf);

        targets.clear();

        int targetCount = buf.readInt();

        if (targetCount < 0 || targetCount > 1024) {
            throw new IllegalArgumentException(
                    "Invalid lock target count: " + targetCount
            );
        }

        IntStream.range(0, targetCount).forEach(i -> {
            Target.EnumTarget targetType =
                    packet.readEnumValue(Target.EnumTarget.class);

            Target target = targetType.supplier.get();
            target.fromBytes(buf);

            targets.add(target);
        });
    }

    public static abstract class Cause {

        public abstract CompoundTag writeToNBT(CompoundTag nbt);

        public abstract void readFromNBT(CompoundTag nbt);

        public abstract void toBytes(FriendlyByteBuf buf);

        public abstract void fromBytes(FriendlyByteBuf buf);

        public abstract boolean stillWorks(Level level);

        public static class CauseBlock extends Cause {

            public BlockPos pos;
            public Block block;

            public CauseBlock() {
            }

            public CauseBlock(BlockPos pos, Block block) {
                this.pos = pos;
                this.block = block;
            }

            @Override
            public CompoundTag writeToNBT(CompoundTag nbt) {
                nbt.put("pos", NbtUtils.writeBlockPos(pos));

                ResourceLocation blockId =
                        BuiltInRegistries.BLOCK.getKey(block);

                nbt.putString("block", blockId.toString());

                return nbt;
            }

            @Override
            public void readFromNBT(CompoundTag nbt) {
                pos = NbtUtils.readBlockPos(nbt.getCompound("pos"));

                ResourceLocation blockId =
                        ResourceLocation.tryParse(nbt.getString("block"));

                block = blockId == null
                        ? Blocks.AIR
                        : BuiltInRegistries.BLOCK.getOptional(blockId)
                                .orElse(Blocks.AIR);
            }

            @Override
            public void toBytes(FriendlyByteBuf buf) {
                buf.writeBlockPos(pos);

                buf.writeUtf(
                        BuiltInRegistries.BLOCK.getKey(block).toString()
                );
            }

            @Override
            public void fromBytes(FriendlyByteBuf buf) {
                pos = buf.readBlockPos();

                ResourceLocation blockId =
                        ResourceLocation.tryParse(buf.readUtf(1024));

                block = blockId == null
                        ? Blocks.AIR
                        : BuiltInRegistries.BLOCK.getOptional(blockId)
                                .orElse(Blocks.AIR);
            }

            @Override
            public boolean stillWorks(Level level) {
                return level.getBlockState(pos).getBlock() == block;
            }
        }

        enum EnumCause {

            BLOCK(CauseBlock::new);

            public final Supplier<? extends Cause> supplier;

            EnumCause(Supplier<? extends Cause> supplier) {
                this.supplier = supplier;
            }

            public static EnumCause getForClass(
                    Class<? extends Cause> clazz
            ) {
                return Arrays.stream(values())
                        .filter(entry ->
                                entry.supplier.get().getClass() == clazz
                        )
                        .findFirst()
                        .orElse(null);
            }
        }
    }

    public static abstract class Target {

        public abstract CompoundTag writeToNBT(CompoundTag nbt);

        public abstract void readFromNBT(CompoundTag nbt);

        public abstract void toBytes(FriendlyByteBuf buf);

        public abstract void fromBytes(FriendlyByteBuf buf);

        public static class TargetRemove extends Target {

            @Override
            public CompoundTag writeToNBT(CompoundTag nbt) {
                return nbt;
            }

            @Override
            public void readFromNBT(CompoundTag nbt) {
            }

            @Override
            public void toBytes(FriendlyByteBuf buf) {
            }

            @Override
            public void fromBytes(FriendlyByteBuf buf) {
            }
        }

        public static class TargetResize extends Target {

            @Override
            public CompoundTag writeToNBT(CompoundTag nbt) {
                return nbt;
            }

            @Override
            public void readFromNBT(CompoundTag nbt) {
            }

            @Override
            public void toBytes(FriendlyByteBuf buf) {
            }

            @Override
            public void fromBytes(FriendlyByteBuf buf) {
            }
        }

        public static class TargetAddon extends Target {

            public EnumAddonSlot slot;

            public TargetAddon() {
            }

            public TargetAddon(EnumAddonSlot slot) {
                this.slot = slot;
            }

            @Override
            public CompoundTag writeToNBT(CompoundTag nbt) {
                nbt.putString("slot", slot.name());
                return nbt;
            }

            @Override
            public void readFromNBT(CompoundTag nbt) {
                slot = EnumAddonSlot.valueOf(nbt.getString("slot"));
            }

            @Override
            public void toBytes(FriendlyByteBuf buf) {
                new PacketBufferBC(buf).writeEnumValue(slot);
            }

            @Override
            public void fromBytes(FriendlyByteBuf buf) {
                slot = new PacketBufferBC(buf)
                        .readEnumValue(EnumAddonSlot.class);
            }
        }

        public static class TargetUsedByMachine extends Target {

            public EnumType type;

            public TargetUsedByMachine() {
            }

            public TargetUsedByMachine(EnumType type) {
                this.type = type;
            }

            @Override
            public CompoundTag writeToNBT(CompoundTag nbt) {
                nbt.putString("type", type.name());
                return nbt;
            }

            @Override
            public void readFromNBT(CompoundTag nbt) {
                type = EnumType.valueOf(nbt.getString("type"));
            }

            @Override
            public void toBytes(FriendlyByteBuf buf) {
                new PacketBufferBC(buf).writeEnumValue(type);
            }

            @Override
            public void fromBytes(FriendlyByteBuf buf) {
                type = new PacketBufferBC(buf)
                        .readEnumValue(EnumType.class);
            }

            public enum EnumType {

                STRIPES_WRITE {
                    @OnlyIn(Dist.CLIENT)
                    @Override
                    public LaserData_BC8.LaserType getLaserType() {
                        return BuildCraftLaserManager.STRIPES_WRITE;
                    }
                },

                STRIPES_READ {
                    @OnlyIn(Dist.CLIENT)
                    @Override
                    public LaserData_BC8.LaserType getLaserType() {
                        return BuildCraftLaserManager.STRIPES_READ;
                    }
                };

                @OnlyIn(Dist.CLIENT)
                public abstract LaserData_BC8.LaserType getLaserType();
            }
        }

        enum EnumTarget {

            REMOVE(TargetRemove::new),
            RESIZE(TargetResize::new),
            ADDON(TargetAddon::new),
            USED_BY_MACHINE(TargetUsedByMachine::new);

            public final Supplier<? extends Target> supplier;

            EnumTarget(Supplier<? extends Target> supplier) {
                this.supplier = supplier;
            }

            public static EnumTarget getForClass(
                    Class<? extends Target> clazz
            ) {
                return Arrays.stream(values())
                        .filter(entry ->
                                entry.supplier.get().getClass() == clazz
                        )
                        .findFirst()
                        .orElse(null);
            }
        }
    }
}

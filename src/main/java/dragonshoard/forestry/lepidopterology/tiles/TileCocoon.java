
package dragonshoard.forestry.lepidopterology.tiles;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.api.lepidopterology.IButterflyCocoon;
import dragonshoard.forestry.api.lepidopterology.IButterflyGenome;
import dragonshoard.forestry.core.network.IStreamable;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.packets.PacketTileStream;
import dragonshoard.forestry.core.owner.IOwnedTile;
import dragonshoard.forestry.core.owner.IOwnerHandler;
import dragonshoard.forestry.core.owner.OwnerHandler;
import dragonshoard.forestry.core.utils.ItemStackUtil;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.utils.NBTUtilForestry;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.lepidopterology.genetics.Butterfly;
import dragonshoard.forestry.lepidopterology.genetics.ButterflyDefinition;
import dragonshoard.forestry.registration.BlockEntityRegistration;

public class TileCocoon extends BlockEntity
        implements IStreamable, IOwnedTile, IButterflyCocoon {

    private final OwnerHandler ownerHandler = new OwnerHandler();

    private int age;
    private int maturationTime;

    private IButterfly caterpillar =
            ButterflyDefinition.CabbageWhite.getIndividual();

    private boolean isSolid;

    public TileCocoon(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    public TileCocoon(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            boolean isSolid
    ) {
        this(type, pos, state);

        this.isSolid = isSolid;

        if (isSolid) {
            this.age = 2;
        }
    }

    // Saving and loading

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        CompoundTag caterpillarTag = new CompoundTag();
        caterpillar.writeToNBT(caterpillarTag);

        tag.put("Caterpillar", caterpillarTag);

        ownerHandler.writeToNBT(tag);

        tag.putInt("Age", age);
        tag.putInt("CATMAT", maturationTime);
        tag.putBoolean("isSolid", isSolid);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        if (tag.contains("Caterpillar", CompoundTag.TAG_COMPOUND)) {
            caterpillar = new Butterfly(tag.getCompound("Caterpillar"));
        }

        ownerHandler.readFromNBT(tag);

        age = tag.getInt("Age");
        maturationTime = tag.getInt("CATMAT");
        isSolid = tag.getBoolean("isSolid");
    }

    // Network synchronization

    @Override
    public void writeData(PacketBufferForestry data) {
        superWriteData(data);

        data.writeUtf(caterpillar.getIdent());
        data.writeInt(age);
    }

    private void superWriteData(PacketBufferForestry data) {
        // Reserved for synchronization inherited from future tile extensions.
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readData(PacketBufferForestry data) throws IOException {
        String speciesUID = data.readString();

        IButterfly butterfly = getButterfly(speciesUID);

        setCaterpillar(butterfly);
        age = data.readInt();
    }

    private static IButterfly getButterfly(String speciesUID) {
        IAllele[] butterflyTemplate =
                ButterflyManager.butterflyRoot.getTemplate(speciesUID);

        Preconditions.checkNotNull(
                butterflyTemplate,
                "Could not find butterfly template for species: %s",
                speciesUID
        );

        return ButterflyManager.butterflyRoot.templateAsIndividual(
                butterflyTemplate
        );
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public void onDataPacket(
            Connection connection,
            ClientboundBlockEntityDataPacket packet
    ) {
        CompoundTag tag = packet.getTag();

        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        int oldAge = age;

        load(tag);

        if (oldAge != age && level != null) {
            level.sendBlockUpdated(
                    worldPosition,
                    getBlockState(),
                    getBlockState(),
                    3
            );
        }
    }

    // Ownership

    @Override
    public IOwnerHandler getOwnerHandler() {
        return ownerHandler;
    }

    // Cocoon growth

    public void onBlockTick() {
        if (level == null || level.isClientSide) {
            return;
        }

        maturationTime++;

        IButterflyGenome genome = caterpillar.getGenome();

        int matureTime = Math.round(
                (float) genome.getLifespan()
                        / (genome.getFertility() * 2)
        );

        if (maturationTime < matureTime) {
            return;
        }

        if (age < 2) {
            age++;
            maturationTime = 0;

            setChanged();

            level.sendBlockUpdated(
                    worldPosition,
                    getBlockState(),
                    getBlockState(),
                    3
            );
        } else if (caterpillar.canTakeFlight(
                level,
                worldPosition.getX(),
                worldPosition.getY(),
                worldPosition.getZ()
        )) {
            for (ItemStack drop : caterpillar.getCocoonDrop(this)) {
                if (!drop.isEmpty()) {
                    ItemStackUtil.dropItemStackAsEntity(
                            drop,
                            level,
                            worldPosition
                    );
                }
            }

            IButterfly hatchedButterfly = caterpillar;

            level.setBlock(
                    worldPosition,
                    Blocks.AIR.defaultBlockState(),
                    3
            );

            attemptButterflySpawn(
                    level,
                    hatchedButterfly,
                    worldPosition
            );
        }
    }

    private static void attemptButterflySpawn(
            Level level,
            IButterfly butterfly,
            BlockPos pos
    ) {
    	ButterflyManager.butterflyRoot.spawnButterflyInWorld(
    	        level,
    	        butterfly.copy(),
    	        pos.getX(),
    	        pos.getY() + 0.1F,
    	        pos.getZ()
    	);

        Log.trace(
                "A caterpillar '{}' hatched at {}/{}/{}.",
                butterfly.getDisplayName(),
                pos.getX(),
                pos.getY(),
                pos.getZ()
        );
    }

    // Butterfly data

    @Override
    public BlockPos getCoordinates() {
        return worldPosition;
    }

    @Override
    public IButterfly getCaterpillar() {
        return caterpillar;
    }

    @Override
    public void setCaterpillar(IButterfly butterfly) {
        caterpillar = butterfly;

        setChanged();
        sendNetworkUpdate();
    }

    private void sendNetworkUpdate() {
        if (level != null && !level.isClientSide) {
            NetworkUtil.sendNetworkPacket(
                    new PacketTileStream(this),
                    worldPosition,
                    level
            );
        }
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
        setChanged();
    }

    public int getMaturationTime() {
        return maturationTime;
    }

    public void setMaturationTime(int maturationTime) {
        this.maturationTime = maturationTime;
        setChanged();
    }

    public NonNullList<ItemStack> getCocoonDrops() {
        return caterpillar.getCocoonDrop(this);
    }

    @Override
    public boolean isSolid() {
        return isSolid;
    }
}

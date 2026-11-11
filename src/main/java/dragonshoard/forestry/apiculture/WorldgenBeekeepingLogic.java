
package dragonshoard.forestry.apiculture;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeekeepingLogic;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.apiculture.network.packets.PacketBeeLogicActive;
import dragonshoard.forestry.apiculture.tiles.TileHive;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.core.utils.TickHelper;

public class WorldgenBeekeepingLogic implements IBeekeepingLogic {

    private final TileHive housing;

    private IBee queen;
    private final IEffectData[] effectData = new IEffectData[2];

    private final HasFlowersCache hasFlowersCache = new HasFlowersCache(2);
    private final TickHelper tickHelper = new TickHelper();

    // Client state
    private boolean active;

    public WorldgenBeekeepingLogic(TileHive housing) {
        this.housing = housing;
    }

    // Saving and loading

    @Override
    public void readFromNBT(CompoundTag tag) {
        setActive(tag.getBoolean("Active"));
        hasFlowersCache.readFromNBT(tag);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putBoolean("Active", active);
        hasFlowersCache.writeToNBT(tag);

        return tag;
    }

    @Override
    public void writeData(FriendlyByteBuf data) {
        data.writeBoolean(active);

        if (active) {
            hasFlowersCache.writeData(data);
        }
    }

    @Override
    public void readData(FriendlyByteBuf data) {
        boolean newActive = data.readBoolean();
        setActive(newActive);

        if (newActive) {
            hasFlowersCache.readData(data);
        }
    }

    // Activatable

    private void setActive(boolean active) {
        if (this.active == active) {
            return;
        }

        this.active = active;
        syncToClient();
    }

    // Updating

    @Override
    public boolean canWork() {
        tickHelper.onTick();

        if (tickHelper.updateOnInterval(200)) {
            if (queen == null) {
                queen = housing.getContainedBee();
            }

            if (queen == null) {
                setActive(false);
                return false;
            }

            hasFlowersCache.update(queen, housing);

            Level level = housing.getLevel();

            if (level == null) {
                setActive(false);
                return false;
            }

            boolean canWork =
                    (level.isDay() || queen.getGenome().getNeverSleeps())
                    && (!housing.isRaining()
                    || queen.getGenome().getToleratesRain());

            boolean flowerCacheNeedsSync = hasFlowersCache.needsSync();

            if (active != canWork) {
                setActive(canWork);
            } else if (flowerCacheNeedsSync) {
                syncToClient();
            }
        }

        return active;
    }

    @Override
    public void doWork() {
        // World-generated hives do not perform normal production work.
    }

    @Override
    public void clearCachedValues() {
        queen = null;
    }

    // Client synchronization

    @Override
    public void syncToClient() {
        Level level = housing.getLevel();

        if (level != null && !level.isClientSide) {
            NetworkUtil.sendNetworkPacket(
                    new PacketBeeLogicActive(housing),
                    housing.getCoordinates(),
                    level
            );
        }
    }

    @Override
    public void syncToClient(ServerPlayer player) {
        Level level = housing.getLevel();

        if (level != null && !level.isClientSide) {
            NetworkUtil.sendToPlayer(
                    new PacketBeeLogicActive(housing),
                    player
            );
        }
    }

    @Override
    public int getBeeProgressPercent() {
        return 0;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean canDoBeeFX() {
        return !Minecraft.getInstance().isPaused() && active;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void doBeeFX() {
        IBee containedQueen = housing.getContainedBee();

        if (containedQueen != null) {
            containedQueen.doFX(effectData, housing);
        }
    }

    @Override
    public List<BlockPos> getFlowerPositions() {
        return hasFlowersCache.getFlowerCoords();
    }
}

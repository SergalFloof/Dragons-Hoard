
package dragonshoard.forestry.energy.tiles;

import java.io.IOException;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.minecraftforge.common.util.FakePlayer;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.tiles.TemperatureState;
import dragonshoard.forestry.core.tiles.TileEngine;
import dragonshoard.forestry.core.utils.DamageSourceForestry;

public class TileEngineClockwork extends TileEngine {

    private static final float WIND_EXHAUSTION = 0.05F;
    private static final float WIND_TENSION_BASE = 0.5F;
    private static final int WIND_DELAY = 10;

    private static final int ENGINE_CLOCKWORK_HEAT_MAX = 300000;
    private static final int ENGINE_CLOCKWORK_ENERGY_PER_CYCLE = 2;
    private static final float ENGINE_CLOCKWORK_WIND_MAX = 8.0F;

    private static final ResourceKey<DamageType> DAMAGE_TYPE =
            ResourceKey.create(
                    Registries.DAMAGE_TYPE,
                    new ResourceLocation("forestry", "engine.clockwork")
            );

    private float tension = 0.0F;
    private short delay = 0;

    public TileEngineClockwork(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(
                type,
                pos,
                state,
                "",
                ENGINE_CLOCKWORK_HEAT_MAX,
                10000
        );
    }

    @Override
    public void openGui(Player player, ItemStack heldItem) {
        if (!(player instanceof ServerPlayer) || player instanceof FakePlayer) {
            return;
        }

        if (tension <= 0) {
            tension = WIND_TENSION_BASE;
        } else if (tension < ENGINE_CLOCKWORK_WIND_MAX + WIND_TENSION_BASE) {
            tension +=
                    (ENGINE_CLOCKWORK_WIND_MAX + WIND_TENSION_BASE - tension)
                    / (ENGINE_CLOCKWORK_WIND_MAX + WIND_TENSION_BASE)
                    * WIND_TENSION_BASE;
        } else {
            return;
        }

        player.causeFoodExhaustion(WIND_EXHAUSTION);

        if (tension > ENGINE_CLOCKWORK_WIND_MAX + 0.1F * WIND_TENSION_BASE) {
            DamageSourceForestry damageSource = new DamageSourceForestry(
                    player.level()
                            .registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(DAMAGE_TYPE)
            );

            player.hurt(damageSource, 6.0F);
        }

        tension = Math.min(
                tension,
                ENGINE_CLOCKWORK_WIND_MAX + WIND_TENSION_BASE
        );

        delay = WIND_DELAY;
        setNeedsNetworkUpdate();
    }

    // Saving and loading

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        tension = tag.getFloat("Wound");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putFloat("Wound", tension);
    }

    // Network

    @Override
    public void writeData(PacketBufferForestry data) {
        super.writeData(data);

        data.writeFloat(tension);
        data.writeShort(delay);
    }

    @Override
    public void readData(PacketBufferForestry data) {
        super.readData(data);

        tension = data.readFloat();
        delay = data.readShort();
    }

    @Override
    public boolean isRedstoneActivated() {
        return true;
    }

    @Override
    protected int dissipateHeat() {
        return 0;
    }

    @Override
    protected int generateHeat() {
        return 0;
    }

    @Override
    protected boolean mayBurn() {
        return true;
    }

    @Override
    protected void burn() {
        heat = (int) (tension * 10000);

        if (delay > 0) {
            delay--;
            return;
        }

        if (!isBurning()) {
            return;
        }

        if (tension > 0.01F) {
            tension *= 0.9995F;
        } else {
            tension = 0;
        }

        energyManager.generateEnergy(
                ENGINE_CLOCKWORK_ENERGY_PER_CYCLE * (int) tension
        );

        Level level = getLevel();

        if (level != null) {
            level.updateNeighbourForOutputSignal(
                    getBlockPos(),
                    getBlockState().getBlock()
            );
        }
    }

    @Override
    protected boolean isBurning() {
        return tension > 0;
    }

    @Override
    public TemperatureState getTemperatureState() {
        TemperatureState state = TemperatureState.getState(
                heat / 10000,
                ENGINE_CLOCKWORK_WIND_MAX
        );

        if (state == TemperatureState.MELTING) {
            state = TemperatureState.OVERHEATING;
        }

        return state;
    }

    @Override
    protected float getPistonSpeed() {
        if (delay > 0) {
            return 0;
        }

        float fromClockwork =
                tension / ENGINE_CLOCKWORK_WIND_MAX
                * Constants.ENGINE_PISTON_SPEED_MAX;

        return Math.round(fromClockwork * 100.0F) / 100.0F;
    }

    @Nullable
    @Override
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        return null;
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return null;
    }
}

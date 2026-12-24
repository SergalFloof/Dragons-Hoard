package dragonshoard.api.pipes.core;

import java.util.IdentityHashMap;
import java.util.Map;

import javax.annotation.Nonnull;

import dragonshoard.api.mj.MjAPI;
import dragonshoard.api.pipes.IInjectable;
import dragonshoard.api.pipes.IStripesRegistry;
import dragonshoard.api.pipes.pluggable.IPluggableRegistry;
import dragonshoard.api.pipes.pluggable.PipePluggable;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

public final class PipeApi {

    public static IPipeRegistry pipeRegistry;
    public static IPluggableRegistry pluggableRegistry;
    public static IStripesRegistry stripeRegistry;
    public static IPipeExtensionManager extensionManager;

    public static PipeFlowType flowStructure;
    public static PipeFlowType flowItems;
    public static PipeFlowType flowFluids;
    public static PipeFlowType flowPower;
    public static PipeFlowType flowRf;

    public static FluidTransferInfo fluidInfoDefault =
            new FluidTransferInfo(20, 10);

    public static PowerTransferInfo powerInfoDefault =
            PowerTransferInfo.createFromResistance(
                    8L * MjAPI.MJ,
                    MjAPI.MJ / 32L,
                    false
            );

    public static RedstoneFluxTransferInfo rfInfoDefault =
            new RedstoneFluxTransferInfo(80, false);

    public static final Map<PipeDefinition, FluidTransferInfo> fluidTransferData =
            new IdentityHashMap<>();

    public static final Map<PipeDefinition, PowerTransferInfo> powerTransferData =
            new IdentityHashMap<>();

    public static final Map<PipeDefinition, RedstoneFluxTransferInfo> rfTransferData =
            new IdentityHashMap<>();

    @Nonnull
    public static final Capability<IPipe> CAP_PIPE =
            CapabilityManager.get(new CapabilityToken<>() {});

    @Nonnull
    public static final Capability<PipePluggable> CAP_PLUG =
            CapabilityManager.get(new CapabilityToken<>() {});

    @Nonnull
    public static final Capability<IPipeHolder> CAP_PIPE_HOLDER =
            CapabilityManager.get(new CapabilityToken<>() {});

    @Nonnull
    public static final Capability<IInjectable> CAP_INJECTABLE =
            CapabilityManager.get(new CapabilityToken<>() {});

    private PipeApi() {
    }

    public static FluidTransferInfo getFluidTransferInfo(PipeDefinition definition) {
        FluidTransferInfo info = fluidTransferData.get(definition);
        return info == null ? fluidInfoDefault : info;
    }

    public static PowerTransferInfo getPowerTransferInfo(PipeDefinition definition) {
        PowerTransferInfo info = powerTransferData.get(definition);
        return info == null ? powerInfoDefault : info;
    }

    public static RedstoneFluxTransferInfo getRfTransferInfo(PipeDefinition definition) {
        RedstoneFluxTransferInfo info = rfTransferData.get(definition);
        return info == null ? rfInfoDefault : info;
    }

    public static class FluidTransferInfo {

        public final int transferPerTick;
        public final double transferDelayMultiplier;

        public FluidTransferInfo(int transferPerTick, int transferDelay) {
            this.transferPerTick = transferPerTick;
            this.transferDelayMultiplier = Math.max(1, transferDelay);
        }
    }

    public static class PowerTransferInfo {

        public final long transferPerTick;
        public final long lossPerTick;
        public final long resistancePerTick;
        public final boolean isReceiver;

        public static PowerTransferInfo createFromLoss(
                long transferPerTick,
                long lossPerTick,
                boolean isReceiver
        ) {
            return new PowerTransferInfo(
                    transferPerTick,
                    lossPerTick,
                    lossPerTick * MjAPI.MJ / transferPerTick,
                    isReceiver
            );
        }

        public static PowerTransferInfo createFromResistance(
                long transferPerTick,
                long resistancePerTick,
                boolean isReceiver
        ) {
            return new PowerTransferInfo(
                    transferPerTick,
                    resistancePerTick,
                    resistancePerTick * transferPerTick / MjAPI.MJ,
                    isReceiver
            );
        }

        public PowerTransferInfo(
                long transferPerTick,
                long lossPerTick,
                long resistancePerTick,
                boolean isReceiver
        ) {
            this.transferPerTick = Math.max(10L, transferPerTick);
            this.lossPerTick = lossPerTick;
            this.resistancePerTick = resistancePerTick;
            this.isReceiver = isReceiver;
        }
    }

    public static class RedstoneFluxTransferInfo {

        public final int transferPerTick;
        public final boolean isReceiver;

        public RedstoneFluxTransferInfo(
                int transferPerTick,
                boolean isReceiver
        ) {
            this.transferPerTick = transferPerTick;
            this.isReceiver = isReceiver;
        }
    }
}
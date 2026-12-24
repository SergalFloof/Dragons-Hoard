package dragonshoard.api.pipes.core;

import dragonshoard.api.mj.MjAPI;

import net.minecraft.core.Direction;

public abstract class PipeEventPower extends PipeEvent {

    public final IFlowPower flow;

    protected PipeEventPower(IPipeHolder holder, IFlowPower flow) {
        super(holder);
        this.flow = flow;
    }

    protected PipeEventPower(
            boolean canBeCancelled,
            IPipeHolder holder,
            IFlowPower flow
    ) {
        super(canBeCancelled, holder);
        this.flow = flow;
    }

    public static class Configure extends PipeEventPower {

        private long maxPower = 10L * MjAPI.MJ;
        private long powerResistance = -1L;
        private long powerLoss = -1L;

        private boolean receiver = false;
        private boolean disabled = false;

        public Configure(IPipeHolder holder, IFlowPower flow) {
            super(holder, flow);
        }

        public long getMaxPower() {
            return maxPower;
        }

        public void setMaxPower(long maxPower) {
            this.maxPower = maxPower;
        }

        public long getPowerLoss() {
            return powerLoss;
        }

        public void setPowerLoss(long powerLoss) {
            this.powerLoss = powerLoss;
        }

        public long getPowerResistance() {
            return powerResistance;
        }

        public void setPowerResistance(long powerResistance) {
            this.powerResistance = powerResistance;
        }

        public boolean isReceiver() {
            return receiver;
        }

        public void setReceiver(boolean receiver) {
            this.receiver = receiver;
        }

        public void disableTransfer() {
            disabled = true;
        }

        public boolean isTransferDisabled() {
            return disabled;
        }
    }

    public static class PrimaryDirection extends PipeEventPower {

        private Direction facing;

        public PrimaryDirection(
                IPipeHolder holder,
                IFlowPower flow,
                Direction facing
        ) {
            super(holder, flow);
            this.facing = facing;
        }

        public Direction getFacing() {
            return facing;
        }

        public void setFacing(Direction facing) {
            this.facing = facing;
        }
    }
}
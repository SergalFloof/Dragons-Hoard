package dragonshoard.api.pipes.core;

import dragonshoard.api.pipes.IStripesActivator;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IPipeExtensionManager {

    boolean requestPipeExtension(
            Level level,
            BlockPos blockPos,
            Direction direction,
            IStripesActivator activator,
            ItemStack itemStack
    );

    void registerRetractionPipe(PipeDefinition pipeDefinition);
}
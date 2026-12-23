package dragonshoard.api.pipes.core;

import java.util.function.Consumer;
import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;


public interface IPipeRegistry {
  PipeDefinition getDefinition(ResourceLocation paramResourceLocation);
  
  void registerPipe(PipeDefinition paramPipeDefinition);
  
  void setItemForPipe(PipeDefinition paramPipeDefinition, @Nullable IItemPipe paramIItemPipe);
  
  IItemPipe getItemForPipe(PipeDefinition paramPipeDefinition);
  
  IItemPipe createItemForPipe(PipeDefinition paramPipeDefinition);
  
  IItemPipe createUnnamedItemForPipe(PipeDefinition paramPipeDefinition, Consumer<Item> paramConsumer);
  
  Iterable<PipeDefinition> getAllRegisteredPipes();
}

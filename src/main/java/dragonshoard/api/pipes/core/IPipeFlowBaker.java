package dragonshoard.api.pipes.core;

import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;

public interface IPipeFlowBaker<F extends PipeFlow> {
  List<BakedQuad> bake(F paramF);
}

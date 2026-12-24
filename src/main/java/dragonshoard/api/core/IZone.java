package dragonshoard.api.core;

import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;


public interface IZone {
  double distanceTo(BlockPos paramBlockPos);
  
  double distanceToSquared(BlockPos paramBlockPos);
  
  boolean contains(Vec3 paramVec3d);
  
  BlockPos getRandomBlockPos(Random paramRandom);
}

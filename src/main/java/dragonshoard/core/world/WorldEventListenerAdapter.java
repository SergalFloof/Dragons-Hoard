package dragonshoard.core.world;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldEventListener;
import net.minecraft.world.World;

public class WorldEventListenerAdapter implements IWorldEventListener {
  public void func_184376_a(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull IBlockState oldState, @Nonnull IBlockState newState, int flags) {}
  
  public void func_174959_b(@Nonnull BlockPos pos) {}
  
  public void func_147585_a(int x1, int y1, int z1, int x2, int y2, int z2) {}
  
  public void func_184375_a(@Nullable EntityPlayer player, @Nonnull SoundEvent sound, @Nonnull SoundCategory category, double x, double y, double z, float volume, float pitch) {}
  
  public void func_184377_a(@Nonnull SoundEvent sound, @Nonnull BlockPos pos) {}
  
  public void func_180442_a(int particleID, boolean ignoreRange, double xCoord, double yCoord, double zCoord, double xSpeed, double ySpeed, double zSpeed, @Nonnull int... parameters) {}
  
  public void func_190570_a(int id, boolean ignoreRange, boolean minParticles, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, @Nonnull int... parameters) {}
  
  public void func_72703_a(@Nonnull Entity entity) {}
  
  public void func_72709_b(@Nonnull Entity entity) {}
  
  public void func_180440_a(int soundID, @Nonnull BlockPos pos, int data) {}
  
  public void func_180439_a(@Nullable EntityPlayer player, int type, @Nonnull BlockPos blockPos, int data) {}
  
  public void func_180441_b(int breakerId, @Nonnull BlockPos pos, int progress) {}
}


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\world\WorldEventListenerAdapter.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
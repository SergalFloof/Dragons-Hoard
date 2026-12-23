package buildcraft.lib.fluid;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class BCFluidBlock
  extends BlockFluidClassic
{
  private boolean sticky = false;

  public BCFluidBlock(Fluid fluid, Material material) {
    super(fluid, material);
    Boolean displaceWater = Boolean.valueOf((fluid.getDensity() > 1000));
    this.displacements.put(Blocks.field_150355_j, displaceWater);
    this.displacements.put(Blocks.field_150358_i, displaceWater);

    Boolean displaceLava = Boolean.valueOf((fluid.getDensity() > 9000));
    this.displacements.put(Blocks.field_150353_l, displaceLava);
    this.displacements.put(Blocks.field_150356_k, displaceLava);

    this.renderLayer = BlockRenderLayer.SOLID;
  }

  public Boolean isEntityInsideMaterial(IBlockAccess world, BlockPos pos, IBlockState state, Entity entity, double yToTest, Material material, boolean testingHead) {
    if (material == Material.field_151586_h) {
      return Boolean.valueOf(true);
    }
    return null;
  }

  public int getFlammability(IBlockAccess world, BlockPos pos, EnumFacing face) {
    return this.field_149764_J.func_76217_h() ? 200 : 0;
  }

  public int getFireSpreadSpeed(IBlockAccess world, BlockPos pos, EnumFacing face) {
    return this.field_149764_J.func_76217_h() ? 200 : 0;
  }

  public void func_180634_a(World worldIn, BlockPos pos, IBlockState state, Entity entityIn) {
    if (this.sticky) {
      entityIn.func_70110_aj();
    }
  }

  public void setSticky(boolean sticky) {
    this.sticky = sticky;
  }
}

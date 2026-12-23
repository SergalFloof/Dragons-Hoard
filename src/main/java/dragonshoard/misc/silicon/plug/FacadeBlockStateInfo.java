/*    */ package dragonshoard.misc.silicon.plug;
/*    */ 
/*    */ import buildcraft.api.facades.IFacadeState;
/*    */ import buildcraft.lib.world.SingleBlockAccess;
/*    */ import com.google.common.collect.ImmutableSet;
/*    */ import java.util.Objects;
/*    */ import net.minecraft.block.properties.IProperty;
/*    */ import net.minecraft.block.state.BlockFaceShape;
/*    */ import net.minecraft.block.state.IBlockState;
/*    */ import net.minecraft.item.EnumDyeColor;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ import net.minecraft.util.math.BlockPos;
/*    */ import net.minecraft.world.IBlockAccess;
/*    */ 
/*    */ 
/*    */ 
/*    */ public class FacadeBlockStateInfo
/*    */   implements IFacadeState
/*    */ {
/*    */   public final IBlockState state;
/*    */   public final ItemStack requiredStack;
/*    */   public final ImmutableSet<IProperty<?>> varyingProperties;
/*    */   public final boolean isTransparent;
/*    */   public final boolean isVisible;
/* 26 */   public final boolean[] isSideSolid = new boolean[6];
/* 27 */   public final BlockFaceShape[] blockFaceShape = new BlockFaceShape[6];
/*    */ 
/*    */   
/*    */   public FacadeBlockStateInfo(IBlockState state, ItemStack requiredStack, ImmutableSet<IProperty<?>> varyingProperties) {
/* 31 */     this.state = Objects.<IBlockState>requireNonNull(state, "state must not be null!");
/* 32 */     Objects.requireNonNull(state.func_177230_c(), "state.getBlock must not be null!");
/* 33 */     Objects.requireNonNull(state.func_177230_c().getRegistryName(), "state.getBlock.getRegistryName() must not be null!");
/*    */     
/* 35 */     this.requiredStack = requiredStack;
/* 36 */     this.varyingProperties = varyingProperties;
/* 37 */     this.isTransparent = !state.func_185914_p();
/* 38 */     this.isVisible = !requiredStack.func_190926_b();
/* 39 */     SingleBlockAccess singleBlockAccess = new SingleBlockAccess(state);
/* 40 */     for (EnumFacing side : EnumFacing.field_82609_l) {
/* 41 */       this.isSideSolid[side.ordinal()] = state.isSideSolid((IBlockAccess)singleBlockAccess, BlockPos.field_177992_a, side);
/* 42 */       this.blockFaceShape[side.ordinal()] = state.func_193401_d((IBlockAccess)singleBlockAccess, BlockPos.field_177992_a, side);
/*    */     } 
/*    */   }
/*    */ 
/*    */ 
/*    */   
/*    */   public FacadePhasedState createPhased(EnumDyeColor activeColour) {
/* 49 */     return new FacadePhasedState(this, activeColour);
/*    */   }
/*    */ 
/*    */   
/*    */   public String toString() {
/* 54 */     return "StateInfo [id=" + System.identityHashCode(this) + ", block = " + this.state.func_177230_c() + ", state =  " + this.state
/* 55 */       .toString() + "]";
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public IBlockState getBlockState() {
/* 62 */     return this.state;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean isTransparent() {
/* 67 */     return this.isTransparent;
/*    */   }
/*    */ 
/*    */   
/*    */   public ItemStack getRequiredStack() {
/* 72 */     return this.requiredStack;
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\plug\FacadeBlockStateInfo.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
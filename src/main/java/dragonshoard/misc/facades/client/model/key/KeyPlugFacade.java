/*    */ package dragonshoard.misc.facades.client.model.key;
/*    */ 
/*    */ import buildcraft.api.transport.pluggable.PluggableModelKey;
/*    */ import java.util.Objects;
/*    */ import net.minecraft.block.state.IBlockState;
/*    */ import net.minecraft.util.BlockRenderLayer;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class KeyPlugFacade
/*    */   extends PluggableModelKey
/*    */ {
/*    */   public final IBlockState state;
/*    */   public final boolean isHollow;
/*    */   private final int hash;
/*    */   
/*    */   public KeyPlugFacade(BlockRenderLayer layer, EnumFacing side, IBlockState state, boolean isHollow) {
/* 23 */     super(layer, side);
/* 24 */     this.state = state;
/* 25 */     this.isHollow = isHollow;
/* 26 */     this.hash = Objects.hash(new Object[] { layer, side, state, Boolean.valueOf(isHollow) });
/*    */   }
/*    */ 
/*    */   
/*    */   public int hashCode() {
/* 31 */     return this.hash;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean equals(Object obj) {
/* 36 */     if (obj == this) return true; 
/* 37 */     if (obj == null) return false; 
/* 38 */     if (obj.getClass() != getClass()) return false; 
/* 39 */     KeyPlugFacade other = (KeyPlugFacade)obj;
/* 40 */     return (other.isHollow == this.isHollow && other.layer == this.layer && other.state == this.state && other.side == this.side);
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\client\model\key\KeyPlugFacade.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
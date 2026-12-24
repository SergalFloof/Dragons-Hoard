/*    */ package buildcraft.lib.gui.slot;
/*    */ 
/*    */ import buildcraft.lib.tile.item.IItemHandlerAdv;
/*    */ import javax.annotation.Nonnull;
/*    */ import net.minecraft.entity.player.EntityPlayer;
/*    */ import net.minecraft.item.ItemStack;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class SlotPhantom
/*    */   extends SlotBase
/*    */   implements IPhantomSlot
/*    */ {
/*    */   private final boolean canAdjustCount;
/*    */   
/*    */   public SlotPhantom(IItemHandlerAdv itemHandler, int slotIndex, int posX, int posY, boolean adjustableCount) {
/* 20 */     super(itemHandler, slotIndex, posX, posY);
/* 21 */     this.canAdjustCount = adjustableCount;
/*    */   }
/*    */   
/*    */   public SlotPhantom(IItemHandlerAdv itemHandler, int slotIndex, int posX, int posY) {
/* 25 */     this(itemHandler, slotIndex, posX, posY, true);
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean canAdjustCount() {
/* 30 */     return this.canAdjustCount;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean func_82869_a(EntityPlayer par1EntityPlayer) {
/* 35 */     return false;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean func_75214_a(@Nonnull ItemStack stack) {
/* 40 */     return false;
/*    */   }
/*    */ 
/*    */   
/*    */   public int func_75219_a() {
/* 45 */     return 1;
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\gui\slot\SlotPhantom.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
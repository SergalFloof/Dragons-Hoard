/*    */ package buildcraft.lib.gui.slot;
/*    */ 
/*    */ import buildcraft.lib.tile.item.IItemHandlerAdv;
/*    */ import buildcraft.lib.tile.item.ItemHandlerSimple;
/*    */ import javax.annotation.Nonnull;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraftforge.items.IItemHandler;
/*    */ import net.minecraftforge.items.SlotItemHandler;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class SlotBase
/*    */   extends SlotItemHandler
/*    */ {
/*    */   public final int handlerIndex;
/*    */   public final IItemHandlerAdv itemHandler;
/*    */   
/*    */   public SlotBase(IItemHandlerAdv itemHandler, int slotIndex, int posX, int posY) {
/* 23 */     super((IItemHandler)itemHandler, slotIndex, posX, posY);
/* 24 */     this.handlerIndex = slotIndex;
/* 25 */     this.itemHandler = itemHandler;
/*    */   }
/*    */   
/*    */   public boolean canShift() {
/* 29 */     return true;
/*    */   }
/*    */ 
/*    */   
/*    */   public boolean func_75214_a(@Nonnull ItemStack stack) {
/* 34 */     return this.itemHandler.canSet(this.handlerIndex, stack);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public ItemStack insert(ItemStack stack, boolean simulate) {
/* 41 */     return getItemHandler().insertItem(this.handlerIndex, stack, simulate);
/*    */   }
/*    */ 
/*    */   
/*    */   public void func_75218_e() {
/* 46 */     super.func_75218_e();
/* 47 */     if (this.itemHandler instanceof ItemHandlerSimple)
/* 48 */       ((ItemHandlerSimple)this.itemHandler).setStackInSlot(this.handlerIndex, func_75211_c()); 
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\lib\gui\slot\SlotBase.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
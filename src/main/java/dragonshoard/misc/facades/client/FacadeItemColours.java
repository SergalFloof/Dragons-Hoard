/*    */ package dragonshoard.misc.facades.client;
/*    */ 
/*    */ import buildcraft.silicon.item.ItemPluggableFacade;
/*    */ import buildcraft.silicon.plug.FacadeInstance;
/*    */ import buildcraft.silicon.plug.FacadePhasedState;
/*    */ import net.minecraft.client.Minecraft;
/*    */ import net.minecraft.client.renderer.color.IItemColor;
/*    */ import net.minecraft.item.ItemStack;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ 
/*    */ public enum FacadeItemColours
/*    */   implements IItemColor {
/* 13 */   INSTANCE;
/*    */ 
/*    */   
/*    */   public int func_186726_a(ItemStack stack, int tintIndex) {
/* 17 */     FacadeInstance states = ItemPluggableFacade.getStates(stack);
/* 18 */     FacadePhasedState state = states.getCurrentStateForStack();
/* 19 */     int colour = -1;
/* 20 */     ResourceLocation id = state.stateInfo.state.func_177230_c().getRegistryName();
/* 21 */     if (id != null && "wildnature".equals(id.func_110624_b()))
/*    */     {
/*    */ 
/*    */       
/* 25 */       return -1;
/*    */     }
/*    */     try {
/* 28 */       colour = Minecraft.func_71410_x().func_184125_al().func_189991_a(state.stateInfo.state, null, null);
/* 29 */     } catch (NullPointerException nullPointerException) {}
/*    */ 
/*    */     
/* 32 */     return colour;
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\client\FacadeItemColours.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
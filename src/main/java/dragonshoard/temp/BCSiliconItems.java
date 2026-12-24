/*    */ package buildcraft.silicon;
/*    */ 
/*    */ import dragonshoard.api.facades.FacadeAPI;
/*    */ import dragonshoard.api.facades.IFacadeItem;
/*    */ import dragonshoard.api.transport.pluggable.PluggableDefinition;
/*    */ import buildcraft.lib.item.ItemPluggableSimple;
/*    */ import buildcraft.lib.registry.RegistrationHelper;
/*    */ import buildcraft.silicon.item.ItemGateCopier;
/*    */ import buildcraft.silicon.item.ItemPluggableFacade;
/*    */ import buildcraft.silicon.item.ItemPluggableGate;
/*    */ import buildcraft.silicon.item.ItemPluggableLens;
/*    */ import buildcraft.silicon.item.ItemRedstoneChipset;
/*    */ import net.minecraft.item.Item;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class BCSiliconItems
/*    */ {
/* 22 */   private static final RegistrationHelper HELPER = new RegistrationHelper();
/*    */   
/*    */   public static ItemRedstoneChipset redstoneChipset;
/*    */   
/*    */   public static ItemGateCopier gateCopier;
/*    */   public static ItemPluggableGate plugGate;
/*    */   public static ItemPluggableLens plugLens;
/*    */   public static ItemPluggableSimple plugPulsar;
/*    */   public static ItemPluggableSimple plugLightSensor;
/*    */   public static ItemPluggableSimple plugTimer;
/*    */   public static ItemPluggableFacade plugFacade;
/*    */   
/*    */   public static void preInit() {
/* 35 */     redstoneChipset = (ItemRedstoneChipset)HELPER.addItem((Item)new ItemRedstoneChipset("item.redstone_chipset"));
/* 36 */     gateCopier = (ItemGateCopier)HELPER.addItem((Item)new ItemGateCopier("item.gate_copier"));
/*    */     
/* 38 */     plugGate = (ItemPluggableGate)HELPER.addItem((Item)new ItemPluggableGate("item.plug.gate"));
/* 39 */     plugLens = (ItemPluggableLens)HELPER.addItem((Item)new ItemPluggableLens("item.plug.lens"));
/* 40 */     plugPulsar = (ItemPluggableSimple)HELPER.addItem((Item)new ItemPluggableSimple("item.plug.pulsar", BCSiliconPlugs.pulsar, buildcraft.silicon.plug.PluggablePulsar::new, ItemPluggableSimple.PIPE_BEHAVIOUR_ACCEPTS_RS_POWER));
/*    */     
/* 42 */     plugLightSensor = (ItemPluggableSimple)HELPER.addItem((Item)new ItemPluggableSimple("item.plug.light_sensor", BCSiliconPlugs.lightSensor));
/* 43 */     plugTimer = (ItemPluggableSimple)HELPER.addItem((Item)new ItemPluggableSimple("item.plug.timer", BCSiliconPlugs.timer));
/* 44 */     plugFacade = (ItemPluggableFacade)HELPER.addItem((Item)new ItemPluggableFacade("item.plug.facade"));
/* 45 */     FacadeAPI.facadeItem = (IFacadeItem)plugFacade;
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\BCSiliconItems.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
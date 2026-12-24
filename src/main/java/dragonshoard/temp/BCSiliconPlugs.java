/*    */ package buildcraft.silicon;
/*    */ 
/*    */ import dragonshoard.api.BCModules;
/*    */ import dragonshoard.api.transport.pipe.PipeApi;
/*    */ import dragonshoard.api.transport.pluggable.PluggableDefinition;
/*    */ import net.minecraft.util.ResourceLocation;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ public class BCSiliconPlugs
/*    */ {
/*    */   public static PluggableDefinition gate;
/*    */   public static PluggableDefinition lens;
/*    */   public static PluggableDefinition pulsar;
/*    */   public static PluggableDefinition lightSensor;
/*    */   public static PluggableDefinition timer;
/*    */   public static PluggableDefinition facade;
/*    */   
/*    */   public static void preInit() {
/* 29 */     gate = register("gate", buildcraft.silicon.plug.PluggableGate::new, buildcraft.silicon.plug.PluggableGate::new);
/* 30 */     lens = register("lens", buildcraft.silicon.plug.PluggableLens::new, buildcraft.silicon.plug.PluggableLens::new);
/* 31 */     pulsar = register("pulsar", buildcraft.silicon.plug.PluggablePulsar::new, buildcraft.silicon.plug.PluggablePulsar::new);
/* 32 */     lightSensor = register("daylight_sensor", buildcraft.silicon.plug.PluggableLightSensor::new);
/* 33 */     timer = register("timer", buildcraft.silicon.plug.PluggableTimer::new);
/* 34 */     facade = register("facade", buildcraft.silicon.plug.PluggableFacade::new, buildcraft.silicon.plug.PluggableFacade::new);
/*    */   }
/*    */   
/*    */   private static PluggableDefinition register(String name, PluggableDefinition.IPluggableCreator creator) {
/* 38 */     return register(new PluggableDefinition(idFor(name), creator));
/*    */   }
/*    */   
/*    */   private static PluggableDefinition register(String name, PluggableDefinition.IPluggableNbtReader reader, PluggableDefinition.IPluggableNetLoader loader) {
/* 42 */     return register(new PluggableDefinition(idFor(name), reader, loader));
/*    */   }
/*    */ 
/*    */   
/*    */   private static PluggableDefinition register(PluggableDefinition def) {
/* 47 */     PipeApi.pluggableRegistry.register(def);
/*    */ 
/*    */ 
/*    */     
/* 51 */     String modId = BCModules.TRANSPORT.getModId();
/* 52 */     PipeApi.pluggableRegistry.register(new ResourceLocation(modId, def.identifier.func_110623_a()), def);
/* 53 */     return def;
/*    */   }
/*    */   
/*    */   private static ResourceLocation idFor(String name) {
/* 57 */     return new ResourceLocation("buildcraftsilicon", name);
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\BCSiliconPlugs.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
/*    */ package dragonshoard.misc.facades.client.model.plug;
/*    */ 
/*    */ import buildcraft.api.transport.pluggable.IPluggableStaticBaker;
/*    */ import buildcraft.api.transport.pluggable.PluggableModelKey;
/*    */ import buildcraft.lib.client.model.MutableQuad;
/*    */ import buildcraft.silicon.BCSiliconModels;
/*    */ import buildcraft.silicon.client.model.key.KeyPlugLens;
/*    */ import java.util.ArrayList;
/*    */ import java.util.HashMap;
/*    */ import java.util.List;
/*    */ import java.util.Map;
/*    */ import net.minecraft.client.renderer.block.model.BakedQuad;
/*    */ import net.minecraft.item.EnumDyeColor;
/*    */ import net.minecraft.util.BlockRenderLayer;
/*    */ import net.minecraft.util.EnumFacing;
/*    */ 
/*    */ 
/*    */ public enum PlugBakerLens
/*    */   implements IPluggableStaticBaker<KeyPlugLens>
/*    */ {
/*    */   private static final IQuadGetter filterTranslucent;
/*    */   private static final IQuadGetter filterCutout;
/*    */   private static final IQuadGetter lensTranslucent;
/*    */   private static final IQuadGetter lensCutout;
/*    */   private static final Map<KeyPlugLens, List<BakedQuad>> cached;
/* 26 */   INSTANCE;
/*    */   static {
/* 28 */     cached = new HashMap<>();
/*    */     
/* 30 */     lensCutout = BCSiliconModels::getLensCutoutQuads;
/* 31 */     lensTranslucent = BCSiliconModels::getLensTranslucentQuads;
/* 32 */     filterCutout = BCSiliconModels::getFilterCutoutQuads;
/* 33 */     filterTranslucent = BCSiliconModels::getFilterTranslucentQuads;
/*    */   }
/*    */   public static void onModelBake() {
/* 36 */     cached.clear();
/*    */   }
/*    */   
/*    */   private static IQuadGetter getGetter(KeyPlugLens key) {
/* 40 */     switch (key.layer) {
/*    */       case CUTOUT:
/* 42 */         return key.isFilter ? filterCutout : lensCutout;
/*    */       
/*    */       case TRANSLUCENT:
/* 45 */         return key.isFilter ? filterTranslucent : lensTranslucent;
/*    */     } 
/*    */     
/* 48 */     throw new IllegalArgumentException("Unknown layer " + key.layer);
/*    */   }
/*    */ 
/*    */ 
/*    */ 
/*    */   
/*    */   public List<BakedQuad> bake(KeyPlugLens key) {
/* 55 */     if (!cached.containsKey(key)) {
/* 56 */       MutableQuad[] quads = getGetter(key).get(key.side, key.colour);
/* 57 */       MutableQuad c = new MutableQuad();
/* 58 */       List<BakedQuad> list = new ArrayList<>(quads.length);
/* 59 */       for (MutableQuad q : quads) {
/* 60 */         c.copyFrom(q);
/* 61 */         c.multShade();
/* 62 */         list.add(c.toBakedBlock());
/*    */       } 
/* 64 */       cached.put(key, list);
/*    */     } 
/* 66 */     return cached.get(key);
/*    */   }
/*    */   
/*    */   static interface IQuadGetter {
/*    */     MutableQuad[] get(EnumFacing param1EnumFacing, EnumDyeColor param1EnumDyeColor);
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\client\model\plug\PlugBakerLens.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
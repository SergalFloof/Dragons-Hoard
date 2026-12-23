/*     */ package dragonshoard.misc.facades.client.model.plug;
/*     */ 
/*     */ import buildcraft.api.BCModules;
/*     */ import buildcraft.lib.client.model.ModelItemSimple;
/*     */ import buildcraft.lib.client.model.MutableQuad;
/*     */ import buildcraft.silicon.client.model.key.KeyPlugFacade;
/*     */ import buildcraft.silicon.item.ItemPluggableFacade;
/*     */ import buildcraft.silicon.plug.FacadeInstance;
/*     */ import buildcraft.silicon.plug.FacadePhasedState;
/*     */ import buildcraft.transport.BCTransportModels;
/*     */ import com.google.common.cache.CacheBuilder;
/*     */ import com.google.common.cache.CacheLoader;
/*     */ import com.google.common.cache.LoadingCache;
/*     */ import com.google.common.collect.ImmutableList;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import java.util.concurrent.TimeUnit;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.renderer.block.model.BakedQuad;
/*     */ import net.minecraft.client.renderer.block.model.IBakedModel;
/*     */ import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
/*     */ import net.minecraft.client.renderer.block.model.ItemOverrideList;
/*     */ import net.minecraft.client.renderer.texture.TextureAtlasSprite;
/*     */ import net.minecraft.entity.EntityLivingBase;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.util.BlockRenderLayer;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.world.World;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public enum ModelFacadeItem
/*     */   implements IBakedModel
/*     */ {
/*  42 */   INSTANCE;
/*     */   private static final LoadingCache<KeyPlugFacade, IBakedModel> cache;
/*     */   
/*     */   static {
/*  46 */     cache = CacheBuilder.newBuilder().expireAfterAccess(1L, TimeUnit.MINUTES).build(CacheLoader.from(key -> new ModelItemSimple(bakeForKey(key), ModelItemSimple.TRANSFORM_PLUG_AS_BLOCK, false)));
/*     */   }
/*     */   public static void onModelBake() {
/*  49 */     cache.invalidateAll();
/*     */   }
/*     */   
/*     */   private static List<BakedQuad> bakeForKey(KeyPlugFacade key) {
/*  53 */     List<BakedQuad> quads = new ArrayList<>();
/*  54 */     for (MutableQuad quad : PlugBakerFacade.INSTANCE.bakeForKey(key)) {
/*  55 */       quads.add(quad.toBakedItem());
/*     */     }
/*     */     
/*  58 */     if (BCModules.TRANSPORT.isLoaded() && key.state.func_185913_b() && !key.isHollow) {
/*  59 */       for (MutableQuad quad : BCTransportModels.BLOCKER.getCutoutQuads()) {
/*  60 */         quads.add(quad.toBakedItem());
/*     */       }
/*     */     }
/*  63 */     return quads;
/*     */   }
/*     */ 
/*     */   
/*     */   public List<BakedQuad> func_188616_a(IBlockState state, EnumFacing side, long rand) {
/*  68 */     return (List<BakedQuad>)ImmutableList.of();
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean func_177555_b() {
/*  73 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean func_177556_c() {
/*  78 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean func_188618_c() {
/*  83 */     return false;
/*     */   }
/*     */ 
/*     */   
/*     */   public TextureAtlasSprite func_177554_e() {
/*  88 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public ItemCameraTransforms func_177552_f() {
/*  93 */     return ModelItemSimple.TRANSFORM_PLUG_AS_BLOCK;
/*     */   }
/*     */ 
/*     */   
/*     */   public ItemOverrideList func_188617_f() {
/*  98 */     return FacadeOverride.FACADE_OVERRIDE;
/*     */   }
/*     */   
/*     */   public static class FacadeOverride extends ItemOverrideList {
/* 102 */     public static final FacadeOverride FACADE_OVERRIDE = new FacadeOverride();
/*     */     
/*     */     private FacadeOverride() {
/* 105 */       super((List)ImmutableList.of());
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*     */     public IBakedModel handleItemState(IBakedModel originalModel, ItemStack stack, World world, EntityLivingBase entity) {
/* 111 */       FacadeInstance inst = ItemPluggableFacade.getStates(stack);
/* 112 */       FacadePhasedState state = inst.getCurrentStateForStack();
/* 113 */       return (IBakedModel)ModelFacadeItem.cache.getUnchecked(new KeyPlugFacade(BlockRenderLayer.TRANSLUCENT, EnumFacing.WEST, state.stateInfo.state, inst.isHollow));
/*     */     }
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\client\model\plug\ModelFacadeItem.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
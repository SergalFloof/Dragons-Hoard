/*     */ package buildcraft.silicon.recipe;
/*     */ 
/*     */ import buildcraft.api.facades.FacadeAPI;
/*     */ import buildcraft.lib.misc.StackUtil;
/*     */ import buildcraft.lib.recipe.ChangingItemStack;
/*     */ import buildcraft.lib.recipe.IRecipeViewable;
/*     */ import buildcraft.silicon.BCSiliconItems;
/*     */ import buildcraft.silicon.item.ItemPluggableFacade;
/*     */ import buildcraft.silicon.plug.FacadeBlockStateInfo;
/*     */ import buildcraft.silicon.plug.FacadeInstance;
/*     */ import buildcraft.silicon.plug.FacadeStateManager;
/*     */ import net.minecraft.inventory.InventoryCrafting;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.item.crafting.IRecipe;
/*     */ import net.minecraft.util.NonNullList;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.common.ForgeHooks;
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
/*     */ public enum FacadeSwapRecipe
/*     */   implements IRecipe, IRecipeViewable.IViewableGrid
/*     */ {
/*  32 */   INSTANCE;
/*     */   private static ChangingItemStack OUTPUTS;
/*     */   
/*     */   static {
/*  36 */     INPUTS = new ChangingItemStack[] { null };
/*     */   }
/*     */   private static final ChangingItemStack[] INPUTS; private static final int TIME_GAP = 500;
/*     */   public static void genRecipes() {
/*  40 */     if (FacadeAPI.facadeItem == null) {
/*  41 */       throw new IllegalStateException("Don't call FacadeSwapRecipe if the facade item doesn't exist!");
/*     */     }
/*  43 */     NonNullList<ItemStack> list1 = NonNullList.func_191196_a();
/*  44 */     NonNullList<ItemStack> list2 = NonNullList.func_191196_a();
/*  45 */     for (FacadeBlockStateInfo info : FacadeStateManager.validFacadeStates.values()) {
/*  46 */       if (info.isVisible) {
/*  47 */         ItemStack stack = createFacade(info, false);
/*  48 */         ItemStack stackHollow = createFacade(info, true);
/*  49 */         list1.add(stack);
/*  50 */         list1.add(stackHollow);
/*  51 */         list2.add(stackHollow);
/*  52 */         list2.add(stack);
/*     */       } 
/*     */     } 
/*  55 */     if (!list1.isEmpty()) {
/*  56 */       INPUTS[0] = new ChangingItemStack(list1);
/*  57 */       INPUTS[0].setTimeGap(500);
/*     */       
/*  59 */       OUTPUTS = new ChangingItemStack(list2);
/*  60 */       OUTPUTS.setTimeGap(500);
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean func_77569_a(InventoryCrafting inv, World world) {
/*  66 */     return !func_77572_b(inv).func_190926_b();
/*     */   }
/*     */ 
/*     */   
/*     */   public ItemStack func_77572_b(InventoryCrafting inv) {
/*  71 */     ItemStack stackIn = StackUtil.EMPTY;
/*  72 */     for (int s = 0; s < inv.func_70302_i_(); s++) {
/*  73 */       ItemStack stack = inv.func_70301_a(s);
/*  74 */       if (!stack.func_190926_b()) {
/*  75 */         if (stackIn.func_190926_b()) {
/*  76 */           stackIn = stack;
/*     */         } else {
/*  78 */           return StackUtil.EMPTY;
/*     */         } 
/*     */       }
/*     */     } 
/*  82 */     if (stackIn.func_77973_b() != BCSiliconItems.plugFacade) {
/*  83 */       return StackUtil.EMPTY;
/*     */     }
/*  85 */     FacadeInstance states = ItemPluggableFacade.getStates(stackIn);
/*  86 */     states = states.withSwappedIsHollow();
/*  87 */     return BCSiliconItems.plugFacade.createItemStack(states);
/*     */   }
/*     */ 
/*     */   
/*     */   public ItemStack func_77571_b() {
/*  92 */     return StackUtil.EMPTY;
/*     */   }
/*     */ 
/*     */   
/*     */   public NonNullList<ItemStack> func_179532_b(InventoryCrafting inv) {
/*  97 */     return ForgeHooks.defaultRecipeGetRemainingItems(inv);
/*     */   }
/*     */ 
/*     */   
/*     */   public ChangingItemStack[] getRecipeInputs() {
/* 102 */     if (INPUTS[0] == null) {
/* 103 */       genRecipes();
/*     */     }
/* 105 */     return INPUTS;
/*     */   }
/*     */ 
/*     */   
/*     */   public ChangingItemStack getRecipeOutputs() {
/* 110 */     if (OUTPUTS == null) {
/* 111 */       genRecipes();
/*     */     }
/* 113 */     return OUTPUTS;
/*     */   }
/*     */   
/*     */   private static ItemStack createFacade(FacadeBlockStateInfo info, boolean isHollow) {
/* 117 */     FacadeInstance state = FacadeInstance.createSingle(info, isHollow);
/* 118 */     return BCSiliconItems.plugFacade.createItemStack(state);
/*     */   }
/*     */ 
/*     */   
/*     */   public int getRecipeWidth() {
/* 123 */     return 1;
/*     */   }
/*     */ 
/*     */   
/*     */   public int getRecipeHeight() {
/* 128 */     return 1;
/*     */   }
/*     */ 
/*     */   
/*     */   public IRecipe setRegistryName(ResourceLocation name) {
/* 133 */     return this;
/*     */   }
/*     */ 
/*     */   
/*     */   public ResourceLocation getRegistryName() {
/* 138 */     return new ResourceLocation("buildcrafttransport", "facade_swap");
/*     */   }
/*     */ 
/*     */   
/*     */   public Class<IRecipe> getRegistryType() {
/* 143 */     return IRecipe.class;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean func_194133_a(int width, int height) {
/* 148 */     return (width >= 1 && height >= 1);
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\recipe\FacadeSwapRecipe.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
/*     */ package dragonshoard.misc.facades.recipe;
/*     */ 
/*     */ import dragonshoard.api.BCItems;
/*     */ import dragonshoard.api.mj.MjAPI;
/*     */ import dragonshoard.api.recipes.AssemblyRecipe;
/*     */ import dragonshoard.api.recipes.IngredientStack;
/*     */ import buildcraft.lib.misc.ItemStackKey;
/*     */ import buildcraft.lib.misc.StackUtil;
/*     */ import buildcraft.lib.recipe.ChangingItemStack;
/*     */ import buildcraft.lib.recipe.ChangingObject;
/*     */ import buildcraft.lib.recipe.IRecipeViewable;
/*     */ import buildcraft.silicon.BCSiliconItems;
/*     */ import buildcraft.silicon.item.ItemPluggableFacade;
/*     */ import buildcraft.silicon.plug.FacadeBlockStateInfo;
/*     */ import buildcraft.silicon.plug.FacadeInstance;
/*     */ import buildcraft.silicon.plug.FacadePhasedState;
/*     */ import buildcraft.silicon.plug.FacadeStateManager;
/*     */ import com.google.common.collect.ImmutableSet;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Collection;
/*     */ import java.util.Collections;
/*     */ import java.util.List;
/*     */ import java.util.Set;
/*     */ import javax.annotation.Nonnull;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.item.crafting.Ingredient;
/*     */ import net.minecraft.util.NonNullList;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class FacadeAssemblyRecipes
/*     */   extends AssemblyRecipe
/*     */   implements IRecipeViewable.IRecipePowered
/*     */ {
/*  43 */   public static final FacadeAssemblyRecipes INSTANCE = new FacadeAssemblyRecipes();
/*     */   
/*     */   static {
/*  46 */     INSTANCE.setRegistryName(new ResourceLocation("buildcrafttransport:facadeRecipes"));
/*     */   }
/*     */   
/*     */   private static final int TIME_GAP = 500;
/*  50 */   private static final long MJ_COST = 64L * MjAPI.MJ;
/*  51 */   private static final ChangingObject<Long> MJ_COSTS = new ChangingObject((Object[])new Long[] { Long.valueOf(MJ_COST) });
/*     */   
/*     */   public static ItemStack createFacadeStack(FacadeBlockStateInfo info, boolean isHollow) {
/*  54 */     ItemStack stack = BCSiliconItems.plugFacade.createItemStack(FacadeInstance.createSingle(info, isHollow));
/*  55 */     stack.func_190920_e(6);
/*  56 */     return stack;
/*     */   }
/*     */ 
/*     */   
/*     */   public ChangingItemStack[] getRecipeInputs() {
/*  61 */     ChangingItemStack[] inputs = new ChangingItemStack[2];
/*  62 */     inputs[0] = new ChangingItemStack(baseRequirementStack());
/*  63 */     NonNullList<ItemStack> list = NonNullList.func_191196_a();
/*  64 */     for (FacadeBlockStateInfo info : FacadeStateManager.validFacadeStates.values()) {
/*  65 */       if (info.isVisible) {
/*  66 */         list.add(info.requiredStack);
/*  67 */         list.add(info.requiredStack);
/*     */       } 
/*     */     } 
/*  70 */     inputs[1] = new ChangingItemStack(list);
/*  71 */     inputs[1].setTimeGap(500);
/*  72 */     return inputs;
/*     */   }
/*     */ 
/*     */   
/*     */   public ChangingItemStack getRecipeOutputs() {
/*  77 */     NonNullList<ItemStack> list = NonNullList.func_191196_a();
/*  78 */     for (FacadeBlockStateInfo info : FacadeStateManager.validFacadeStates.values()) {
/*  79 */       if (info.isVisible) {
/*  80 */         list.add(createFacadeStack(info, false));
/*  81 */         list.add(createFacadeStack(info, true));
/*     */       } 
/*     */     } 
/*  84 */     ChangingItemStack changing = new ChangingItemStack(list);
/*  85 */     changing.setTimeGap(500);
/*  86 */     return changing;
/*     */   }
/*     */ 
/*     */   
/*     */   public ChangingObject<Long> getMjCost() {
/*  91 */     return MJ_COSTS;
/*     */   }
/*     */ 
/*     */   
/*     */   public Set<ItemStack> getOutputs(NonNullList<ItemStack> inputs) {
/*  96 */     if (!StackUtil.contains(baseRequirementStack(), (Collection)inputs)) {
/*  97 */       return Collections.emptySet();
/*     */     }
/*     */     
/* 100 */     ArrayList<ItemStack> stacks = new ArrayList<>();
/* 101 */     for (ItemStack stack : inputs) {
/* 102 */       stack = stack.func_77946_l();
/* 103 */       stack.func_190920_e(1);
/* 104 */       List<FacadeBlockStateInfo> infos = (List<FacadeBlockStateInfo>)FacadeStateManager.stackFacades.get(new ItemStackKey(stack));
/* 105 */       if (infos == null || infos.isEmpty()) {
/*     */         continue;
/*     */       }
/* 108 */       for (FacadeBlockStateInfo info : infos) {
/* 109 */         stacks.add(createFacadeStack(info, false));
/* 110 */         stacks.add(createFacadeStack(info, true));
/*     */       } 
/*     */     } 
/* 113 */     return (Set<ItemStack>)ImmutableSet.copyOf(stacks);
/*     */   }
/*     */   
/*     */   private static ItemStack baseRequirementStack() {
/* 117 */     if (BCItems.Transport.PIPE_STRUCTURE == null) {
/* 118 */       return new ItemStack(Blocks.field_150463_bK);
/*     */     }
/* 120 */     return new ItemStack(BCItems.Transport.PIPE_STRUCTURE, 3);
/*     */   }
/*     */ 
/*     */   
/*     */   public Set<ItemStack> getOutputPreviews() {
/* 125 */     return Collections.emptySet();
/*     */   }
/*     */ 
/*     */   
/*     */   public Set<IngredientStack> getInputsFor(@Nonnull ItemStack output) {
/* 130 */     FacadePhasedState state = ItemPluggableFacade.getStates(output).getCurrentStateForStack();
/* 131 */     ItemStack stateRequirement = state.stateInfo.requiredStack;
/* 132 */     IngredientStack ingredientType = new IngredientStack(Ingredient.func_193369_a(new ItemStack[] { stateRequirement }));
/* 133 */     IngredientStack ingredientBase = new IngredientStack(Ingredient.func_193369_a(new ItemStack[] { baseRequirementStack() }, ), 3);
/*     */     
/* 135 */     return (Set<IngredientStack>)ImmutableSet.of(ingredientType, ingredientBase);
/*     */   }
/*     */ 
/*     */   
/*     */   public long getRequiredMicroJoulesFor(@Nonnull ItemStack output) {
/* 140 */     return MJ_COST;
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\recipe\FacadeAssemblyRecipes.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
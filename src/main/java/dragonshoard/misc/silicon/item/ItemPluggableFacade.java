/*     */ package buildcraft.silicon.item;
/*     */ 
/*     */ import buildcraft.api.facades.FacadeType;
/*     */ import buildcraft.api.facades.IFacade;
/*     */ import buildcraft.api.facades.IFacadeItem;
/*     */ import buildcraft.api.transport.IItemPluggable;
/*     */ import buildcraft.api.transport.pipe.IPipeHolder;
/*     */ import buildcraft.api.transport.pluggable.PipePluggable;
/*     */ import buildcraft.lib.item.ItemBC_Neptune;
/*     */ import buildcraft.lib.misc.BlockUtil;
/*     */ import buildcraft.lib.misc.LocaleUtil;
/*     */ import buildcraft.lib.misc.NBTUtilBC;
/*     */ import buildcraft.lib.misc.SoundUtil;
/*     */ import buildcraft.lib.misc.StackUtil;
/*     */ import buildcraft.silicon.BCSiliconPlugs;
/*     */ import buildcraft.silicon.plug.FacadeBlockStateInfo;
/*     */ import buildcraft.silicon.plug.FacadeInstance;
/*     */ import buildcraft.silicon.plug.FacadePhasedState;
/*     */ import buildcraft.silicon.plug.FacadeStateManager;
/*     */ import buildcraft.silicon.plug.PluggableFacade;
/*     */ import java.util.Collection;
/*     */ import java.util.List;
/*     */ import javax.annotation.Nonnull;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.util.ITooltipFlag;
/*     */ import net.minecraft.creativetab.CreativeTabs;
/*     */ import net.minecraft.entity.player.EntityPlayer;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.item.EnumDyeColor;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.nbt.NBTTagList;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.EnumHand;
/*     */ import net.minecraft.util.NonNullList;
/*     */ import net.minecraft.util.text.TextFormatting;
/*     */ import net.minecraft.world.World;
/*     */ import net.minecraftforge.fml.common.registry.ForgeRegistries;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ import net.minecraftforge.registries.IForgeRegistryEntry;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ItemPluggableFacade
/*     */   extends ItemBC_Neptune
/*     */   implements IItemPluggable, IFacadeItem
/*     */ {
/*     */   public ItemPluggableFacade(String id) {
/*  56 */     super(id);
/*  57 */     func_77656_e(0);
/*  58 */     func_77627_a(true);
/*     */   }
/*     */   
/*     */   @Nonnull
/*     */   public ItemStack createItemStack(FacadeInstance state) {
/*  63 */     ItemStack item = new ItemStack((Item)this);
/*  64 */     NBTTagCompound nbt = NBTUtilBC.getItemData(item);
/*  65 */     nbt.func_74782_a("facade", (NBTBase)state.writeToNbt());
/*  66 */     return item;
/*     */   }
/*     */   
/*     */   public static FacadeInstance getStates(@Nonnull ItemStack item) {
/*  70 */     NBTTagCompound nbt = NBTUtilBC.getItemData(item);
/*     */     
/*  72 */     String strPreview = nbt.func_74779_i("preview");
/*  73 */     if ("basic".equalsIgnoreCase(strPreview)) {
/*  74 */       return FacadeInstance.createSingle(FacadeStateManager.previewState, false);
/*     */     }
/*     */     
/*  77 */     if (!nbt.func_74764_b("facade") && nbt.func_74764_b("states")) {
/*  78 */       NBTTagList states = nbt.func_150295_c("states", 10);
/*  79 */       if (states.func_74745_c() > 0) {
/*     */         
/*  81 */         boolean isHollow = states.func_150305_b(0).func_74767_n("isHollow");
/*  82 */         NBTTagCompound tagFacade = new NBTTagCompound();
/*  83 */         tagFacade.func_74757_a("isHollow", isHollow);
/*  84 */         tagFacade.func_74782_a("states", (NBTBase)states);
/*  85 */         nbt.func_74782_a("facade", (NBTBase)tagFacade);
/*     */       } 
/*     */     } 
/*     */     
/*  89 */     return FacadeInstance.readFromNbt(nbt.func_74775_l("facade"));
/*     */   }
/*     */ 
/*     */   
/*     */   @Nonnull
/*     */   public ItemStack getFacadeForBlock(IBlockState state) {
/*  95 */     FacadeBlockStateInfo info = (FacadeBlockStateInfo)FacadeStateManager.validFacadeStates.get(state);
/*  96 */     if (info == null) {
/*  97 */       return StackUtil.EMPTY;
/*     */     }
/*  99 */     return createItemStack(FacadeInstance.createSingle(info, false));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public PipePluggable onPlace(@Nonnull ItemStack stack, IPipeHolder holder, EnumFacing side, EntityPlayer player, EnumHand hand) {
/* 106 */     FacadeInstance fullState = getStates(stack);
/* 107 */     SoundUtil.playBlockPlace(holder.getPipeWorld(), holder.getPipePos(), (fullState.phasedStates[0]).stateInfo.state);
/* 108 */     return (PipePluggable)new PluggableFacade(BCSiliconPlugs.facade, holder, side, fullState);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public void addSubItems(CreativeTabs tab, NonNullList<ItemStack> subItems) {
/* 115 */     FacadeBlockStateInfo stone = FacadeStateManager.getInfoForBlock(Blocks.field_150348_b);
/* 116 */     if (stone != null) {
/*     */ 
/*     */ 
/*     */       
/* 120 */       FacadePhasedState[] states = { FacadeStateManager.getInfoForBlock(Blocks.field_150348_b).createPhased(null), FacadeStateManager.getInfoForBlock(Blocks.field_150344_f).createPhased(EnumDyeColor.RED), FacadeStateManager.getInfoForBlock(Blocks.field_150364_r).createPhased(EnumDyeColor.CYAN) };
/*     */       
/* 122 */       FacadeInstance inst = new FacadeInstance(states, false);
/* 123 */       subItems.add(createItemStack(inst));
/*     */       
/* 125 */       for (FacadeBlockStateInfo info : FacadeStateManager.validFacadeStates.values()) {
/* 126 */         if (!ForgeRegistries.BLOCKS.containsValue((IForgeRegistryEntry)info.state.func_177230_c())) {
/*     */           continue;
/*     */         }
/*     */ 
/*     */         
/* 131 */         if (info.isVisible) {
/* 132 */           subItems.add(createItemStack(FacadeInstance.createSingle(info, false)));
/* 133 */           subItems.add(createItemStack(FacadeInstance.createSingle(info, true)));
/*     */         } 
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   public String func_77653_i(ItemStack stack) {
/* 141 */     FacadeInstance fullState = getStates(stack);
/* 142 */     if (fullState.type == FacadeType.Basic) {
/* 143 */       String displayName = getFacadeStateDisplayName(fullState.phasedStates[0]);
/* 144 */       return super.func_77653_i(stack) + ": " + displayName;
/*     */     } 
/* 146 */     return LocaleUtil.localize("item.FacadePhased.name");
/*     */   }
/*     */ 
/*     */   
/*     */   public static String getFacadeStateDisplayName(FacadePhasedState state) {
/* 151 */     ItemStack assumedStack = state.stateInfo.requiredStack;
/* 152 */     return assumedStack.func_82833_r();
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public void func_77624_a(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
/* 158 */     FacadeInstance states = getStates(stack);
/* 159 */     if (states.type == FacadeType.Phased) {
/* 160 */       String stateString = LocaleUtil.localize("item.FacadePhased.state");
/* 161 */       FacadePhasedState defaultState = null;
/* 162 */       for (FacadePhasedState state : states.phasedStates) {
/* 163 */         if (state.activeColour == null) {
/* 164 */           defaultState = state;
/*     */         } else {
/*     */           
/* 167 */           tooltip.add(String.format(stateString, new Object[] { LocaleUtil.localizeColour(state.activeColour), 
/* 168 */                   getFacadeStateDisplayName(state) }));
/*     */         } 
/* 170 */       }  if (defaultState != null)
/* 171 */         tooltip.add(1, String.format(LocaleUtil.localize("item.FacadePhased.state_default"), new Object[] {
/* 172 */                 getFacadeStateDisplayName(defaultState)
/*     */               })); 
/*     */     } else {
/* 175 */       if (flag.func_194127_a()) {
/* 176 */         tooltip.add((states.phasedStates[0]).stateInfo.state.func_177230_c().getRegistryName().toString());
/*     */       }
/* 178 */       String propertiesStart = TextFormatting.GRAY + "" + TextFormatting.ITALIC;
/* 179 */       FacadeBlockStateInfo info = (states.phasedStates[0]).stateInfo;
/* 180 */       BlockUtil.getPropertiesStringMap(info.state, (Collection)info.varyingProperties)
/* 181 */         .forEach((name, value) -> tooltip.add(propertiesStart + name + " = " + value));
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public ItemStack createFacadeStack(IFacade facade) {
/* 189 */     return createItemStack((FacadeInstance)facade);
/*     */   }
/*     */ 
/*     */   
/*     */   public IFacade getFacade(ItemStack facade) {
/* 194 */     return (IFacade)getStates(facade);
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\item\ItemPluggableFacade.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
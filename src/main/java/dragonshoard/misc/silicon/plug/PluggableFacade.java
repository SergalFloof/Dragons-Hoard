/*     */ package buildcraft.silicon.plug;
/*     */ 
/*     */ import buildcraft.api.BCModules;
/*     */ import buildcraft.api.facades.FacadeType;
/*     */ import buildcraft.api.facades.IFacade;
/*     */ import buildcraft.api.facades.IFacadePhasedState;
/*     */ import buildcraft.api.transport.pipe.IPipeHolder;
/*     */ import buildcraft.api.transport.pluggable.PipePluggable;
/*     */ import buildcraft.api.transport.pluggable.PluggableDefinition;
/*     */ import buildcraft.api.transport.pluggable.PluggableModelKey;
/*     */ import buildcraft.lib.misc.MathUtil;
/*     */ import buildcraft.lib.net.PacketBufferBC;
/*     */ import buildcraft.silicon.BCSiliconItems;
/*     */ import buildcraft.silicon.client.model.key.KeyPlugFacade;
/*     */ import buildcraft.transport.client.model.key.KeyPlugBlocker;
/*     */ import io.netty.buffer.ByteBuf;
/*     */ import javax.annotation.Nullable;
/*     */ import net.minecraft.block.state.BlockFaceShape;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.client.Minecraft;
/*     */ import net.minecraft.client.renderer.color.BlockColors;
/*     */ import net.minecraft.entity.Entity;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.nbt.NBTTagList;
/*     */ import net.minecraft.network.PacketBuffer;
/*     */ import net.minecraft.util.BlockRenderLayer;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ import net.minecraft.util.math.AxisAlignedBB;
/*     */ import net.minecraft.world.Explosion;
/*     */ import net.minecraft.world.IBlockAccess;
/*     */ import net.minecraftforge.fml.relauncher.Side;
/*     */ import net.minecraftforge.fml.relauncher.SideOnly;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class PluggableFacade
/*     */   extends PipePluggable
/*     */   implements IFacade
/*     */ {
/*  47 */   private static final AxisAlignedBB[] BOXES = new AxisAlignedBB[6];
/*     */   
/*     */   static {
/*  50 */     double ll = 0.0D;
/*  51 */     double lu = 0.125D;
/*  52 */     double ul = 0.875D;
/*  53 */     double uu = 1.0D;
/*     */     
/*  55 */     double min = 0.0D;
/*  56 */     double max = 1.0D;
/*     */     
/*  58 */     BOXES[EnumFacing.DOWN.func_176745_a()] = new AxisAlignedBB(min, ll, min, max, lu, max);
/*  59 */     BOXES[EnumFacing.UP.func_176745_a()] = new AxisAlignedBB(min, ul, min, max, uu, max);
/*  60 */     BOXES[EnumFacing.NORTH.func_176745_a()] = new AxisAlignedBB(min, min, ll, max, max, lu);
/*  61 */     BOXES[EnumFacing.SOUTH.func_176745_a()] = new AxisAlignedBB(min, min, ul, max, max, uu);
/*  62 */     BOXES[EnumFacing.WEST.func_176745_a()] = new AxisAlignedBB(ll, min, min, lu, max, max);
/*  63 */     BOXES[EnumFacing.EAST.func_176745_a()] = new AxisAlignedBB(ul, min, min, uu, max, max);
/*     */   }
/*     */   
/*     */   public static final int SIZE = 2;
/*     */   public final FacadeInstance states;
/*     */   public final boolean isSideSolid;
/*     */   public final BlockFaceShape blockFaceShape;
/*     */   public int activeState;
/*     */   
/*     */   public PluggableFacade(PluggableDefinition definition, IPipeHolder holder, EnumFacing side, FacadeInstance states) {
/*  73 */     super(definition, holder, side);
/*  74 */     this.states = states;
/*  75 */     this.isSideSolid = states.areAllStatesSolid(side);
/*  76 */     this.blockFaceShape = states.getBlockFaceShape(side);
/*     */   }
/*     */   
/*     */   public PluggableFacade(PluggableDefinition def, IPipeHolder holder, EnumFacing side, NBTTagCompound nbt) {
/*  80 */     super(def, holder, side);
/*  81 */     if (nbt.func_74764_b("states") && !nbt.func_74764_b("facade")) {
/*  82 */       NBTTagList tagStates = nbt.func_150295_c("states", 10);
/*  83 */       if (tagStates.func_74745_c() > 0) {
/*  84 */         boolean isHollow = tagStates.func_150305_b(0).func_74767_n("isHollow");
/*  85 */         NBTTagCompound tagFacade = new NBTTagCompound();
/*  86 */         tagFacade.func_74782_a("states", (NBTBase)tagStates);
/*  87 */         tagFacade.func_74757_a("isHollow", isHollow);
/*  88 */         nbt.func_74782_a("facade", (NBTBase)tagFacade);
/*     */       } 
/*     */     } 
/*  91 */     this.states = FacadeInstance.readFromNbt(nbt.func_74775_l("facade"));
/*  92 */     this.activeState = MathUtil.clamp(nbt.func_74762_e("activeState"), 0, this.states.phasedStates.length - 1);
/*  93 */     this.isSideSolid = this.states.areAllStatesSolid(side);
/*  94 */     this.blockFaceShape = this.states.getBlockFaceShape(side);
/*     */   }
/*     */ 
/*     */   
/*     */   public NBTTagCompound writeToNbt() {
/*  99 */     NBTTagCompound nbt = super.writeToNbt();
/* 100 */     nbt.func_74782_a("facade", (NBTBase)this.states.writeToNbt());
/* 101 */     nbt.func_74768_a("activeState", this.activeState);
/* 102 */     return nbt;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public PluggableFacade(PluggableDefinition def, IPipeHolder holder, EnumFacing side, PacketBuffer buffer) {
/* 108 */     super(def, holder, side);
/* 109 */     PacketBufferBC buf = PacketBufferBC.asPacketBufferBc((ByteBuf)buffer);
/* 110 */     this.states = FacadeInstance.readFromBuffer(buf);
/* 111 */     this.isSideSolid = buf.readBoolean();
/* 112 */     this.blockFaceShape = (BlockFaceShape)buf.func_179257_a(BlockFaceShape.class);
/*     */   }
/*     */ 
/*     */   
/*     */   public void writeCreationPayload(PacketBuffer buffer) {
/* 117 */     PacketBufferBC buf = PacketBufferBC.asPacketBufferBc((ByteBuf)buffer);
/* 118 */     this.states.writeToBuffer(buf);
/* 119 */     buf.writeBoolean(this.isSideSolid);
/* 120 */     buf.writeEnumValue((Enum)this.blockFaceShape);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public AxisAlignedBB getBoundingBox() {
/* 127 */     return BOXES[this.side.func_176745_a()];
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isBlocking() {
/* 132 */     return !isHollow();
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean canBeConnected() {
/* 137 */     return !isHollow();
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isSideSolid() {
/* 142 */     return this.isSideSolid;
/*     */   }
/*     */ 
/*     */   
/*     */   public float getExplosionResistance(@Nullable Entity exploder, Explosion explosion) {
/* 147 */     return (this.states.phasedStates[this.activeState]).stateInfo.state.func_177230_c().func_149638_a(exploder);
/*     */   }
/*     */ 
/*     */   
/*     */   public BlockFaceShape getBlockFaceShape() {
/* 152 */     return this.blockFaceShape;
/*     */   }
/*     */ 
/*     */   
/*     */   public ItemStack getPickStack() {
/* 157 */     return BCSiliconItems.plugFacade.createItemStack(this.states);
/*     */   }
/*     */ 
/*     */   
/*     */   public PluggableModelKey getModelRenderKey(BlockRenderLayer layer) {
/* 162 */     if (this.states.type == FacadeType.Basic) {
/* 163 */       FacadePhasedState facadeState = this.states.phasedStates[this.activeState];
/* 164 */       IBlockState blockState = facadeState.stateInfo.state;
/* 165 */       BlockRenderLayer targetLayer = blockState.func_177230_c().func_180664_k();
/* 166 */       if (targetLayer == BlockRenderLayer.TRANSLUCENT) {
/* 167 */         if (layer != targetLayer) {
/* 168 */           return null;
/*     */         }
/* 170 */       } else if (layer == BlockRenderLayer.TRANSLUCENT) {
/* 171 */         return null;
/*     */       } 
/* 173 */       return (PluggableModelKey)new KeyPlugFacade(layer, this.side, blockState, isHollow());
/* 174 */     }  if (layer == BlockRenderLayer.CUTOUT && BCModules.TRANSPORT.isLoaded()) {
/* 175 */       return KeyPlugBlocker.create(this.side);
/*     */     }
/* 177 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   @SideOnly(Side.CLIENT)
/*     */   public int getBlockColor(int tintIndex) {
/* 183 */     FacadePhasedState state = this.states.phasedStates[this.activeState];
/* 184 */     BlockColors colours = Minecraft.func_71410_x().func_184125_al();
/* 185 */     return colours.func_186724_a(state.stateInfo.state, (IBlockAccess)this.holder.getPipeWorld(), this.holder.getPipePos(), tintIndex);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public FacadeType getType() {
/* 192 */     return this.states.getType();
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isHollow() {
/* 197 */     return this.states.isHollow();
/*     */   }
/*     */ 
/*     */   
/*     */   public IFacadePhasedState[] getPhasedStates() {
/* 202 */     return this.states.getPhasedStates();
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\plug\PluggableFacade.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
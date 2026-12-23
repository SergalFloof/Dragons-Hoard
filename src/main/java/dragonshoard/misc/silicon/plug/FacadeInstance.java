/*     */ package buildcraft.silicon.plug;
/*     */ 
/*     */ import buildcraft.api.facades.FacadeType;
/*     */ import buildcraft.api.facades.IFacade;
/*     */ import buildcraft.api.facades.IFacadePhasedState;
/*     */ import buildcraft.lib.net.PacketBufferBC;
/*     */ import java.util.Arrays;
/*     */ import javax.annotation.Nullable;
/*     */ import net.minecraft.block.state.BlockFaceShape;
/*     */ import net.minecraft.item.EnumDyeColor;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.nbt.NBTTagList;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class FacadeInstance
/*     */   implements IFacade
/*     */ {
/*     */   public final FacadePhasedState[] phasedStates;
/*     */   public final FacadeType type;
/*     */   public final boolean isHollow;
/*     */   
/*     */   public FacadeInstance(FacadePhasedState[] phasedStates, boolean isHollow) {
/*  27 */     if (phasedStates == null) throw new NullPointerException("phasedStates"); 
/*  28 */     if (phasedStates.length == 0) throw new IllegalArgumentException("phasedStates.length was 0");
/*     */     
/*  30 */     if (phasedStates.length > 17) throw new IllegalArgumentException("phasedStates.length was > 17"); 
/*  31 */     this.phasedStates = phasedStates;
/*  32 */     if (phasedStates.length == 1) {
/*  33 */       this.type = FacadeType.Basic;
/*     */     } else {
/*  35 */       this.type = FacadeType.Phased;
/*     */     } 
/*  37 */     this.isHollow = isHollow;
/*     */   }
/*     */   
/*     */   public static FacadeInstance createSingle(FacadeBlockStateInfo info, boolean isHollow) {
/*  41 */     return new FacadeInstance(new FacadePhasedState[] { new FacadePhasedState(info, null) }isHollow);
/*     */   }
/*     */   
/*     */   public static FacadeInstance readFromNbt(NBTTagCompound nbt) {
/*  45 */     NBTTagList list = nbt.func_150295_c("states", 10);
/*  46 */     if (list.func_82582_d()) {
/*  47 */       return createSingle(FacadeStateManager.defaultState, false);
/*     */     }
/*  49 */     FacadePhasedState[] states = new FacadePhasedState[list.func_74745_c()];
/*  50 */     for (int i = 0; i < list.func_74745_c(); i++) {
/*  51 */       states[i] = FacadePhasedState.readFromNbt(list.func_150305_b(i));
/*     */     }
/*  53 */     boolean hollow = nbt.func_74767_n("isHollow");
/*  54 */     return new FacadeInstance(states, hollow);
/*     */   }
/*     */   
/*     */   public NBTTagCompound writeToNbt() {
/*  58 */     NBTTagCompound nbt = new NBTTagCompound();
/*  59 */     NBTTagList list = new NBTTagList();
/*  60 */     for (FacadePhasedState state : this.phasedStates) {
/*  61 */       list.func_74742_a((NBTBase)state.writeToNbt());
/*     */     }
/*  63 */     nbt.func_74782_a("states", (NBTBase)list);
/*  64 */     nbt.func_74757_a("isHollow", this.isHollow);
/*  65 */     return nbt;
/*     */   }
/*     */   
/*     */   public static FacadeInstance readFromBuffer(PacketBufferBC buf) {
/*  69 */     boolean isHollow = buf.readBoolean();
/*  70 */     int count = buf.readFixedBits(5);
/*  71 */     FacadePhasedState[] states = new FacadePhasedState[count];
/*  72 */     for (int i = 0; i < count; i++) {
/*  73 */       states[i] = FacadePhasedState.readFromBuffer(buf);
/*     */     }
/*  75 */     return new FacadeInstance(states, isHollow);
/*     */   }
/*     */   
/*     */   public void writeToBuffer(PacketBufferBC buf) {
/*  79 */     buf.writeBoolean(this.isHollow);
/*  80 */     buf.writeFixedBits(this.phasedStates.length, 5);
/*  81 */     for (FacadePhasedState phasedState : this.phasedStates) {
/*  82 */       phasedState.writeToBuffer(buf);
/*     */     }
/*     */   }
/*     */   
/*     */   public boolean canAddColour(EnumDyeColor colour) {
/*  87 */     for (FacadePhasedState state : this.phasedStates) {
/*  88 */       if (state.activeColour == colour) {
/*  89 */         return false;
/*     */       }
/*     */     } 
/*  92 */     return true;
/*     */   }
/*     */   
/*     */   @Nullable
/*     */   public FacadeInstance withState(FacadePhasedState state) {
/*  97 */     if (canAddColour(state.activeColour)) {
/*  98 */       FacadePhasedState[] newStates = Arrays.<FacadePhasedState>copyOf(this.phasedStates, this.phasedStates.length + 1);
/*  99 */       newStates[newStates.length - 1] = state;
/* 100 */       return new FacadeInstance(newStates, this.isHollow);
/*     */     } 
/* 102 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public FacadePhasedState getCurrentStateForStack() {
/* 107 */     int count = this.phasedStates.length;
/* 108 */     if (count == 1) {
/* 109 */       return this.phasedStates[0];
/*     */     }
/* 111 */     int now = (int)(System.currentTimeMillis() % 100000L);
/* 112 */     return this.phasedStates[now / 500 % count];
/*     */   }
/*     */ 
/*     */   
/*     */   public FacadeInstance withSwappedIsHollow() {
/* 117 */     return new FacadeInstance(this.phasedStates, !this.isHollow);
/*     */   }
/*     */   
/*     */   public boolean areAllStatesSolid(EnumFacing side) {
/* 121 */     for (FacadePhasedState state : this.phasedStates) {
/* 122 */       if (!state.isSideSolid(side)) {
/* 123 */         return false;
/*     */       }
/*     */     } 
/* 126 */     return true;
/*     */   }
/*     */   public BlockFaceShape getBlockFaceShape(EnumFacing side) {
/*     */     BlockFaceShape shape;
/* 130 */     if (isHollow()) {
/* 131 */       return BlockFaceShape.UNDEFINED;
/*     */     }
/* 133 */     switch (this.type) {
/*     */       case Basic:
/* 135 */         return this.phasedStates[0].getBlockFaceShape(side);
/*     */       case Phased:
/* 137 */         shape = null;
/* 138 */         for (FacadePhasedState state : this.phasedStates) {
/* 139 */           if (shape == null) {
/* 140 */             shape = state.getBlockFaceShape(side);
/* 141 */           } else if (shape != state.getBlockFaceShape(side)) {
/* 142 */             return BlockFaceShape.UNDEFINED;
/*     */           } 
/*     */         } 
/* 145 */         if (shape == null) {
/* 146 */           return BlockFaceShape.UNDEFINED;
/*     */         }
/* 148 */         return shape;
/*     */     } 
/*     */     
/* 151 */     throw new IllegalStateException("Unknown FacadeType " + this.type);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public FacadeType getType() {
/* 159 */     return this.type;
/*     */   }
/*     */ 
/*     */   
/*     */   public boolean isHollow() {
/* 164 */     return this.isHollow;
/*     */   }
/*     */ 
/*     */   
/*     */   public IFacadePhasedState[] getPhasedStates() {
/* 169 */     return (IFacadePhasedState[])this.phasedStates;
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\plug\FacadeInstance.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */
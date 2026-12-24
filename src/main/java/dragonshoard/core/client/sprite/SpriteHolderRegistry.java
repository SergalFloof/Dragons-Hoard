package dragonshoard.core.client.sprite;

import dragonshoard.api.core.BCDebugging;
import dragonshoard.api.core.BCLog;
import dragonshoard.api.core.render.ISprite;
import buildcraft.lib.client.resource.DataMetadataSection;
import buildcraft.lib.client.resource.MetadataLoader;
import buildcraft.lib.misc.SpriteUtil;
import com.google.gson.JsonObject;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.LoaderState;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class SpriteHolderRegistry
{
  public static final boolean DEBUG = BCDebugging.shouldDebugLog("lib.sprite.holder");

  private static final Map<ResourceLocation, SpriteHolder> HOLDER_MAP = new HashMap<>();

  public static SpriteHolder getHolder(ResourceLocation location) {
    if (!HOLDER_MAP.containsKey(location)) {
      HOLDER_MAP.put(location, new SpriteHolder(location));
      if (DEBUG) {
        BCLog.logger.info("[lib.sprite.holder] Created a new sprite holder for " + location);
      }
    } else if (DEBUG) {
      BCLog.logger.info("[lib.sprite.holder] Returned existing sprite holder for " + location);
    }
    return HOLDER_MAP.get(location);
  }

  public static SpriteHolder getHolder(String location) {
    return getHolder(new ResourceLocation(location));
  }

  public static void onTextureStitchPre(TextureMap map) {
    for (SpriteHolder holder : HOLDER_MAP.values()) {
      holder.onTextureStitchPre(map);
    }
  }

  public static void exportTextureMap() {
    if (!DEBUG) {
      return;
    }
    TextureMap map = Minecraft.func_71410_x().func_147117_R();
    GlStateManager.func_179144_i(map.func_110552_b());

    for (int l = 0; l < 4; l++) {
      int width = GL11.glGetTexLevelParameteri(3553, l, 4096);
      int height = GL11.glGetTexLevelParameteri(3553, l, 4097);

      GL11.glPixelStorei(3333, 1);
      GL11.glPixelStorei(3317, 1);

      int totalSize = width * height;
      IntBuffer intbuffer = BufferUtils.createIntBuffer(totalSize);
      int[] aint = new int[totalSize];
      GL11.glGetTexImage(3553, l, 32993, 33639, intbuffer);
      intbuffer.get(aint);
      BufferedImage bufferedimage = new BufferedImage(width, height, 2);
      bufferedimage.setRGB(0, 0, width, height, aint, 0, width);

      try {
        ImageIO.write(bufferedimage, "png", new File("bc_spritemap_" + l + ".png"));
      } catch (IOException io) {
        BCLog.logger.warn(io);
      }
    }
  }

  public static void onTextureStitchPost() {
    if (DEBUG && Loader.instance().isInState(LoaderState.AVAILABLE)) {
      BCLog.logger.info("[lib.sprite.holder] List of registered sprites:");
      List<ResourceLocation> locations = new ArrayList<>();
      locations.addAll(HOLDER_MAP.keySet());
      locations.sort(Comparator.comparing(ResourceLocation::toString));

      TextureAtlasSprite missing = Minecraft.func_71410_x().func_147117_R().func_174944_f();

      for (ResourceLocation r : locations) {
        SpriteHolder sprite = HOLDER_MAP.get(r);
        TextureAtlasSprite stitched = sprite.sprite;
        String status = "  ";
        if (stitched == null) {
          status = status + "(Sprite was registered too late)";
        } else if (missing.func_94209_e() == stitched.func_94209_e() && missing.func_94206_g() == stitched.func_94206_g()) {
          status = status + "(Sprite did not exist in a resource pack)";
        }

        BCLog.logger.info("  - " + r + status);
      }
      BCLog.logger.info("[lib.sprite.holder] Total of " + HOLDER_MAP.size() + " sprites");
    }
  }

  @SideOnly(Side.CLIENT)
  public static class SpriteHolder
    implements ISprite
  {
    public final ResourceLocation spriteLocation;
    private TextureAtlasSprite sprite;
    private DataMetadataSection extraData = null;
    private boolean hasCalled = false;

    private SpriteHolder(ResourceLocation spriteLocation) {
      this.spriteLocation = spriteLocation;
    }

    protected void onTextureStitchPre(TextureMap map) {
      this.extraData = null;
      TextureAtlasSprite varSprite = AtlasSpriteVariants.createForConfig(this.spriteLocation);
      if (map.setTextureEntry(varSprite)) {
        this.sprite = varSprite;
      } else {
        this.sprite = map.getTextureExtry(varSprite.func_94215_i());
      }
    }

    private TextureAtlasSprite getSpriteChecking() {
      if ((((this.sprite == null) ? 1 : 0) & (!this.hasCalled ? 1 : 0)) != 0) {
        this.hasCalled = true;
        String warnText = "[lib.sprite.holder] Tried to use the sprite " + this.spriteLocation + " before it was stitched!";
        if (SpriteHolderRegistry.DEBUG) {
          BCLog.logger.warn(warnText, new Throwable());
        } else {
          BCLog.logger.warn(warnText);
        }
      }
      return this.sprite;
    }

    public TextureAtlasSprite getSprite() {
      return getSpriteChecking();
    }

    public double getInterpU(double u) {
      TextureAtlasSprite s = getSpriteChecking();
      return (s == null) ? u : (s.func_94209_e() + u * (s.func_94212_f() - s.func_94209_e()));
    }

    public double getInterpV(double v) {
      TextureAtlasSprite s = getSpriteChecking();
      return (s == null) ? v : (s.func_94206_g() + v * (s.func_94210_h() - s.func_94206_g()));
    }

    public void bindTexture() {
      SpriteUtil.bindBlockTextureMap();
    }

    public DataMetadataSection getExtraData(boolean samePack) {
      if (this.extraData == null) {
        ResourceLocation actualLocation = SpriteUtil.transformLocation(this.spriteLocation);
        this.extraData = MetadataLoader.getData(actualLocation, samePack);
      }
      if (this.extraData == null) {
        this.extraData = new DataMetadataSection(new JsonObject());
      }
      return this.extraData;
    }
  }
}

package dragonshoard.arboretum.book.data.structure;

import com.google.gson.JsonObject;

import java.util.Map;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BlockData {
	public int[] pos;
	public int[] endPos;
	public String block;
	public byte meta;
	public JsonObject nbt;
	public Map<String, String> state;
}

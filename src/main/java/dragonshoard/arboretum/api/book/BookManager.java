package dragonshoard.arboretum.api.book;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BookManager {
	@OnlyIn(Dist.CLIENT)
	public static IBookLoader loader;
}

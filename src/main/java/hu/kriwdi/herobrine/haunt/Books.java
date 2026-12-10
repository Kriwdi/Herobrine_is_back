package hu.kriwdi.herobrine.haunt;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/**
 * Herobrine könyvei. A szöveg fordítható kulcsokból áll, így a játékos nyelvén jelenik meg.
 * Kulcsok: book.herobrine.<n>.<oldal>
 */
public final class Books {
	/** Könyvenként az oldalak száma. */
	private static final int[] PAGES = {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2};

	public static ItemStack create(ServerPlayer player, RandomSource random) {
		int book = random.nextInt(PAGES.length);
		String name = player == null ? "?" : player.getGameProfile().name();
		List<Filterable<Component>> pages = new ArrayList<>();
		for (int page = 1; page <= PAGES[book]; page++) {
			Component text = Component.translatable("book.herobrine." + book + "." + page, name)
					.withStyle(ChatFormatting.DARK_RED);
			pages.add(Filterable.passThrough(text));
		}
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough("§4???"), "Herobrine", 0, pages, true));
		return stack;
	}

	/** Lore könyv a templomból: Herobrine története. */
	public static final int LORE_PAGES = 7;

	public static ItemStack lore() {
		List<Filterable<Component>> pages = new ArrayList<>();
		for (int page = 1; page <= LORE_PAGES; page++) {
			pages.add(Filterable.passThrough(Component.translatable("lore.herobrine." + page)));
		}
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough("Herobrine"), "?", 0, pages, true));
		return stack;
	}

	/** Napló-változatok száma és oldalai (elhagyott tábor). */
	public static final int DIARIES = 3;
	public static final int DIARY_PAGES = 3;

	/** Az előző áldozat naplója: nyomok a többi helyhez. Kulcsok: diary.herobrine.<n>.<oldal> */
	public static ItemStack diary(int variant) {
		List<Filterable<Component>> pages = new ArrayList<>();
		for (int page = 1; page <= DIARY_PAGES; page++) {
			pages.add(Filterable.passThrough(Component.translatable("diary.herobrine." + variant + "." + page)));
		}
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough("..."), "?", 0, pages, true));
		return stack;
	}

	/** Általános könyv: a lapok kulcsai prefix.1 .. prefix.count. */
	public static ItemStack book(String title, String author, String prefix, int count) {
		List<Filterable<Component>> pages = new ArrayList<>();
		for (int page = 1; page <= count; page++) {
			pages.add(Filterable.passThrough(Component.translatable(prefix + "." + page)));
		}
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough(title), author, 0, pages, true));
		return stack;
	}

	private Books() {
	}
}

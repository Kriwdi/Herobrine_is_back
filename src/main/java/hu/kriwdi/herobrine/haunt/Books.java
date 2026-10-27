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
 * Herobrine könyvei: ijesztgetés és utalások a mod titkaira.
 */
public final class Books {

	private static final String[][] BOOKS = {
			{"Napló",
					"Már az első éjszakán láttalak, %s.",
					"Te nem láttál engem.\n\nEgyelőre."},
			{"Figyelmeztetés",
					"Ne nézz a fák felé, ha ködös az este.",
					"A levelek nem maguktól hullanak le."},
			{"Arany és tűz",
					"Nyolc arany. Egy darab a Netherből. Négy vörös fény.",
					"Aki meggyújtja, az hív engem.\n\nÉs én mindig eljövök."},
			{"A mélység",
					"Minél mélyebbre ásol, annál közelebb vagyok.",
					"A sötétben csak a szemem látod.\n\nDe én látlak téged."},
			{"Egy térkép",
					"A tűz birodalmában járj.",
					"Ott, ahol az én tornyaim állnak, talán megtalálod az utat hozzám.\n\nTalán."},
			{"Az egyetlen hely",
					"Van egy hely, ahová nem követlek.",
					"Ahol a sárkány alszik, ott csend van.\n\nDe nem maradhatsz ott örökké."},
			{"Számolás",
					"Egy nap.\nKét nap.\nHárom nap.",
					"Te is számolod?\n\nÉn igen."},
			{"Kérés",
					"Ne gyújts fáklyát.",
					"Úgyis megtalállak."},
			{"Nem vagy egyedül",
					"Hallottad a lépteket?",
					"Azok nem a te lépteid voltak, %s."}
	};

	public static ItemStack create(ServerPlayer player, RandomSource random) {
		String[] book = BOOKS[random.nextInt(BOOKS.length)];
		String name = player == null ? "vándor" : player.getGameProfile().getName();
		List<Filterable<Component>> pages = new ArrayList<>();
		for (int i = 1; i < book.length; i++) {
			String text = book[i].contains("%s") ? String.format(book[i], name) : book[i];
			pages.add(Filterable.passThrough(Component.literal(text).withStyle(ChatFormatting.DARK_RED)));
		}
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough(book[0]), "Herobrine", 0, pages, true));
		return stack;
	}

	private Books() {
	}
}

package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The Darkness legyőzése után: rövid átvezető jelenet, amelyből kiderül a három boss kapcsolata
 * (a Sötétség mint forrás, Null mint a repedés, Herobrine mint az első, aki leásott hozzá).
 */
public final class Epilogue {
	private static final int LINES = 8;
	private static final int PAGES = 4;

	private Epilogue() {
	}

	public static void play(ServerLevel level, Vec3 at) {
		List<ServerPlayer> watchers = new ArrayList<>(level.getPlayers(p -> p.position().distanceToSqr(at) < 96 * 96));
		if (watchers.isEmpty()) return;
		for (ServerPlayer p : watchers) {
			p.connection.send(new ClientboundSetTitlesAnimationPacket(20, 80, 20));
		}
		for (int line = 1; line <= LINES; line++) {
			final int l = line;
			Scheduler.later(100 + line * 110, () -> {
				for (ServerPlayer p : watchers) {
					if (p.isRemoved()) continue;
					p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
					p.connection.send(new ClientboundSetSubtitleTextPacket(
							Component.translatable("epilogue.herobrine." + l).withStyle(l % 2 == 0 ? ChatFormatting.GRAY : ChatFormatting.WHITE)));
					if (l == 3 || l == 5 || l == 7) {
						level.sendParticles(p, l == 3 ? ParticleTypes.SQUID_INK : l == 5 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.END_ROD,
								true, false, p.getX(), p.getY() + 1.5, p.getZ(), 40, 2, 1, 2, 0.02);
					}
					WorldUtil.playTo(p, ModSounds.WHISPER, 0.4F, 0.9F + l * 0.03F);
				}
			});
		}
		Scheduler.later(100 + (LINES + 1) * 110, () -> {
			for (ServerPlayer p : watchers) {
				if (p.isRemoved()) continue;
				p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
				ItemStack book = book();
				if (!p.getInventory().add(book)) Compat.drop(p, book);
				WorldUtil.playTo(p, ModSounds.CHIME, 1.0F, 0.7F);
				Achievements.award(p, "epilogue");
			}
		});
	}

	public static ItemStack book() {
		List<Filterable<Component>> pages = new ArrayList<>();
		for (int page = 1; page <= PAGES; page++) {
			pages.add(Filterable.passThrough(Component.translatable("epilogue.herobrine.book." + page)));
		}
		ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
		stack.set(DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(Filterable.passThrough("Epilogue"), "?", 0, pages, true));
		return stack;
	}
}

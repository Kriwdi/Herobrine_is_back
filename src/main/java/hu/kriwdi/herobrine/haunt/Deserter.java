package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.CultistEntity;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A kultusz dezertőre: Herobrine III-as barátjához (néhány naponta, éjjel) odaóvakodik egy kultista,
 * aki már nem szolgál. Nem támad; ha megszólítod, elmondja, mit tud, ad pár holmit, aztán eltűnik.
 */
public final class Deserter {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Deserter::reset);
	}

	public static final String TAG = "hb_deserter";
	private static final String GIVEN = "hb_deserter_given";
	private static final int LINES = 5;
	private static final Map<UUID, Long> NEXT_DAY = new HashMap<>();

	public static void tickServer(MinecraftServer server) {
		if (server.getTickCount() % 200 != 0) return;
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerHaunt haunt = data.player(player.getUUID());
			if (!haunt.appeased || Friendship.tier(haunt) < 3 || player.isSpectator()) continue;
			ServerLevel level = player.level();
			long time = Compat.dayTime(level);
			long day = time / 24000L;
			long tod = time % 24000L;
			if (tod < 13500L || tod > 22000L) continue;
			Long next = NEXT_DAY.get(player.getUUID());
			if (next == null) {
				NEXT_DAY.put(player.getUUID(), day + 1);
				continue;
			}
			if (day < next || level.getRandom().nextInt(6) != 0) continue;
			BlockPos pos = WorldUtil.findStandPos(level, player, 14, 22, false, false);
			if (pos == null) continue;
			CultistEntity cultist = ModEntities.CULTIST.create(level, EntitySpawnReason.EVENT);
			if (cultist == null) continue;
			cultist.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
			cultist.addTag(TAG);
			cultist.setCustomName(Component.translatable("entity.herobrine.deserter"));
			level.addFreshEntity(cultist);
			NEXT_DAY.put(player.getUUID(), day + 4 + level.getRandom().nextInt(3));
		}
	}

	/** A dezertőr viselkedése: odajön a legközelebbi baráthoz, megáll előtte; pár perc után elmegy. */
	public static void tick(CultistEntity cultist, ServerLevel level) {
		cultist.setTarget(null);
		if (cultist.tickCount > 20 * 180) {
			vanish(cultist, level);
			return;
		}
		if (cultist.tickCount % 20 != 0) return;
		ServerPlayer friend = null;
		double best = 48 * 48;
		for (ServerPlayer p : level.players()) {
			double d = p.distanceToSqr(cultist);
			if (d < best && Appeasement.isAppeased(p)) {
				best = d;
				friend = p;
			}
		}
		if (friend == null) return;
		cultist.getLookControl().setLookAt(friend);
		if (cultist.entityTags().contains(GIVEN)) {
			if (best < 16 * 16) cultist.getNavigation().moveTo(cultist.getX() + (cultist.getX() - friend.getX()), cultist.getY(),
					cultist.getZ() + (cultist.getZ() - friend.getZ()), 0.9);
			return;
		}
		if (best > 9) cultist.getNavigation().moveTo(friend, 0.7);
		else cultist.getNavigation().stop();
	}

	public static void talk(CultistEntity cultist, ServerPlayer player) {
		if (!Appeasement.isAppeased(player)) {
			Compat.actionBar(player, Component.translatable("deserter.herobrine.refuse").withStyle(ChatFormatting.GRAY));
			vanish(cultist, player.level());
			return;
		}
		if (cultist.entityTags().contains(GIVEN)) {
			Compat.actionBar(player, Component.translatable("deserter.herobrine.bye").withStyle(ChatFormatting.GRAY));
			return;
		}
		cultist.addTag(GIVEN);
		player.sendSystemMessage(Component.translatable("deserter.herobrine.line." + cultist.getRandom().nextInt(LINES))
				.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		give(player, new ItemStack(ModItems.LOST_PAGE));
		give(player, new ItemStack(ModItems.HOLY_WATER, 2));
		give(player, new ItemStack(ModItems.BLESSED_CANDLE, 3));
		if (cultist.getRandom().nextFloat() < 0.35F) give(player, new ItemStack(ModItems.FORGOTTEN_MAP));
		else give(player, new ItemStack(Items.ENDER_PEARL, 2));
		WorldUtil.playTo(player, ModSounds.CHIME, 0.5F, 0.8F);
		Achievements.award(player, "deserter");
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) Compat.drop(player, stack);
	}

	private static void vanish(CultistEntity cultist, ServerLevel level) {
		level.sendParticles(ParticleTypes.LARGE_SMOKE, cultist.getX(), cultist.getY() + 1, cultist.getZ(), 15, 0.3, 0.6, 0.3, 0.01);
		cultist.discard();
	}

	public static void reset() {
		NEXT_DAY.clear();
	}

	private Deserter() {
	}
}

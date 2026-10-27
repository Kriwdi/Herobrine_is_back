package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.CultistEntity;
import hu.kriwdi.herobrine.entity.HeroMob;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Herobrine kérései (csak barátságos állapotban). Egy barátságos látogatáskor kaphatsz egyet, két játéknap a határidő.
 * - Tisztogatás: ölj meg szörnyeket (az ő teremtményei nem számítanak).
 * - Elfajult hívek: ölj meg kultistákat — ilyenkor ez nem számít sértésnek.
 * - Áldozat: hozz el egy adott tárgyat az áldozógödörbe.
 * - Zarándoklat: menj el a templomába (a szent földre).
 * A teljesítés jutalma a barátság szintjétől függ, és mélyíti a barátságot.
 */
public final class Quests {
	public enum Type { SLAY, CULTISTS, BRING, TEMPLE }

	private static final Item[] BRING_ITEMS = {Items.DIAMOND, Items.ENDER_PEARL, Items.BLAZE_ROD, Items.SKELETON_SKULL,
			Items.GOLDEN_CARROT, Items.AMETHYST_SHARD, Items.GLOW_INK_SAC};
	private static final int[] BRING_COUNTS = {1, 2, 3, 1, 4, 8, 3};
	private static final long DURATION = 24000L * 2;

	public static Type active(PlayerHaunt haunt) {
		return haunt.quest <= 0 || haunt.quest > Type.values().length ? null : Type.values()[haunt.quest - 1];
	}

	/** Barátságos látogatáskor: ha nincs folyamatban kérés, esélyt kap egy újra. */
	public static void offer(ServerPlayer player, PlayerHaunt haunt, RandomSource random) {
		if (active(haunt) != null || random.nextFloat() > 0.45F) return;
		Type type = Type.values()[random.nextInt(Type.values().length)];
		haunt.quest = type.ordinal() + 1;
		haunt.questProgress = 0;
		haunt.questTarget = switch (type) {
			case SLAY -> 8 + random.nextInt(5);
			case CULTISTS -> 3 + random.nextInt(2);
			case BRING -> random.nextInt(BRING_ITEMS.length);
			case TEMPLE -> 1;
		};
		haunt.questUntil = player.level().getGameTime() + DURATION;
		player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("quest.herobrine_visszateres.new").withStyle(ChatFormatting.GOLD)));
		WorldUtil.playTo(player, ModSounds.CHIME, 0.8F, 0.7F);
		Scheduler.later(50, () -> describe(player, haunt));
	}

	/** A kérés szövege az action baron. */
	public static void describe(ServerPlayer player, PlayerHaunt haunt) {
		Component text = description(haunt);
		if (text != null) Compat.actionBar(player, text);
	}

	public static Component description(PlayerHaunt haunt) {
		Type type = active(haunt);
		if (type == null) return null;
		return switch (type) {
			case SLAY -> Component.translatable("quest.herobrine_visszateres.slay", haunt.questProgress, haunt.questTarget).withStyle(ChatFormatting.GOLD);
			case CULTISTS -> Component.translatable("quest.herobrine_visszateres.cultists", haunt.questProgress, haunt.questTarget).withStyle(ChatFormatting.GOLD);
			case BRING -> {
				int index = Math.floorMod(haunt.questTarget, BRING_ITEMS.length);
				yield Component.translatable("quest.herobrine_visszateres.bring", new ItemStack(BRING_ITEMS[index]).getHoverName(),
						haunt.questProgress, BRING_COUNTS[index]).withStyle(ChatFormatting.GOLD);
			}
			case TEMPLE -> Component.translatable("quest.herobrine_visszateres.temple").withStyle(ChatFormatting.GOLD);
		};
	}

	/** Másodpercenként (a barátság tickjéből): határidő és zarándoklat. */
	public static void tick(ServerLevel level, ServerPlayer player, PlayerHaunt haunt) {
		Type type = active(haunt);
		if (type == null) return;
		if (level.getGameTime() > haunt.questUntil) {
			haunt.quest = 0;
			haunt.bond = Math.max(0F, haunt.bond - 10F);
			Compat.actionBar(player, Component.translatable("quest.herobrine_visszateres.failed").withStyle(ChatFormatting.DARK_GRAY));
			HauntData.get(level.getServer()).setDirty();
			return;
		}
		if (type == Type.TEMPLE && Wards.isSacred(level, player.blockPosition())) {
			complete(level, player, haunt);
		}
	}

	public static void onKill(LivingEntity victim, ServerPlayer killer) {
		HauntData data = HauntData.get(killer.level().getServer());
		PlayerHaunt haunt = data.player(killer.getUUID());
		Type type = active(haunt);
		if (type == null || !haunt.appeased) return;
		boolean counts = type == Type.SLAY ? victim instanceof Enemy && !(victim instanceof HeroMob)
				: type == Type.CULTISTS && victim instanceof CultistEntity;
		if (!counts) return;
		haunt.questProgress++;
		data.setDirty();
		if (haunt.questProgress >= haunt.questTarget) {
			complete((ServerLevel) killer.level(), killer, haunt);
		} else {
			describe(killer, haunt);
		}
	}

	/** A kultista-kérés alatt a kultisták megölése nem sértés. */
	public static boolean excuses(ServerPlayer killer, LivingEntity victim) {
		PlayerHaunt haunt = HauntData.get(killer.level().getServer()).player(killer.getUUID());
		return active(haunt) == Type.CULTISTS && victim instanceof CultistEntity;
	}

	/** Az áldozógödörbe dobott tárgy teljesíti-e a kérést. */
	public static boolean onOffering(ServerLevel level, ItemStack stack, ServerPlayer player, PlayerHaunt haunt) {
		if (active(haunt) != Type.BRING || !haunt.appeased) return false;
		int index = Math.floorMod(haunt.questTarget, BRING_ITEMS.length);
		if (!stack.is(BRING_ITEMS[index])) return false;
		haunt.questProgress += stack.getCount();
		HauntData.get(level.getServer()).setDirty();
		if (haunt.questProgress >= BRING_COUNTS[index]) {
			complete(level, player, haunt);
		} else {
			describe(player, haunt);
		}
		return true;
	}

	private static void complete(ServerLevel level, ServerPlayer player, PlayerHaunt haunt) {
		haunt.quest = 0;
		haunt.questsDone++;
		haunt.bond = Math.min(Friendship.MAX_BOND, haunt.bond + 40F);
		HauntData.get(level.getServer()).setDirty();
		int tier = Friendship.tier(haunt);
		RandomSource random = player.getRandom();
		give(player, new ItemStack(Items.EMERALD, 3 + random.nextInt(4) + tier * 2));
		if (tier >= 2) give(player, new ItemStack(Items.DIAMOND, 1 + random.nextInt(tier)));
		if (tier >= 3) {
			give(player, random.nextFloat() < 0.25F ? new ItemStack(Items.ENCHANTED_GOLDEN_APPLE) : new ItemStack(Items.GOLDEN_APPLE, 2));
		} else if (random.nextFloat() < 0.4F) {
			give(player, new ItemStack(Items.EXPERIENCE_BOTTLE, 4 + random.nextInt(6)));
		}
		if (tier >= 2) Friendship.giveWolf(level, player, haunt);
		player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("quest.herobrine_visszateres.done").withStyle(ChatFormatting.GOLD)));
		player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("quest.herobrine_visszateres.done_sub").withStyle(ChatFormatting.GRAY)));
		WorldUtil.playTo(player, ModSounds.CHIME, 1.0F, 1.1F);
		Achievements.award(player, "quest");
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) Compat.drop(player, stack);
	}

	private Quests() {
	}
}

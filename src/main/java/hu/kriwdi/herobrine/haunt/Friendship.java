package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.entity.Gifts;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.HeroMob;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A kiengesztelt (barátságos) Herobrine: ritkán, de támogat. Nem mindig van ott, és nem túl erős.
 * - Őrangyal: néha villámmal sújtja le a rád támadó szörnyet.
 * - Kincsjelző: ritkán fénycsíkkal egy közeli kincs felé vezet.
 * - Ajándék: néha tesz valamit a közeli ládádba.
 * - Kísérő: sötét barlangban néha melléd szegődik, megvilágítja az utat és jelzi a veszélyt.
 * - Kereskedő: ha barátságosan megjelenik, aranyért cserél veled.
 * Ha megütöd: először csak figyelmeztet, másodszorra árulásnak veszi.
 */
public final class Friendship {
	private static final Map<UUID, Long> GUARD = new HashMap<>();
	private static final Map<UUID, Long> HINT = new HashMap<>();
	private static final Map<UUID, Long> CHEST_GIFT = new HashMap<>();
	private static final Map<UUID, Long> COMPANION = new HashMap<>();
	private static final Map<UUID, Long> COMPANION_UNTIL = new HashMap<>();
	private static final Map<UUID, Integer> TRADES = new HashMap<>();
	private static final Map<UUID, Long> FAVOR = new HashMap<>();
	/** A barátság felső határa; 100-anként egy szint (I, II, III). */
	public static final float MAX_BOND = 300F;

	/** Barátsági szint: 1-3 (0, ha nincs kiengesztelve). */
	public static int tier(PlayerHaunt haunt) {
		if (!haunt.appeased) return 0;
		return haunt.bond >= 200F ? 3 : haunt.bond >= 100F ? 2 : 1;
	}

	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 40 != 0) return;
		long now = server.getTickCount();
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.level().dimension() == Level.END) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (!haunt.appeased) {
				COMPANION_UNTIL.remove(player.getUUID());
				continue;
			}
			ServerLevel level = (ServerLevel) player.level();
			RandomSource random = player.getRandom();
			// A barátság lassan mélyül (kb. fél óra egy szint)
			haunt.bond = Math.min(MAX_BOND, haunt.bond + 0.1F);
			int tier = tier(haunt);
			guardian(level, player, random, now, tier);
			companionWarnings(level, player, now);
			if (random.nextInt(220 / tier) == 0 && cooled(HINT, player, now, 20L * 60 * 25)) treasureHint(level, player, random);
			if (random.nextInt(260 / tier) == 0 && cooled(CHEST_GIFT, player, now, 20L * 60 * 30)) chestGift(level, player, random);
			if (random.nextInt(160 / tier) == 0 && WorldUtil.isInCave(level, player) && cooled(COMPANION, player, now, 20L * 60 * 15)) {
				companion(level, player, now);
			}
			if (tier >= 3 && random.nextInt(300) == 0 && cooled(FAVOR, player, now, 20L * 60 * 12)) favor(level, player);
			Quests.tick(level, player, haunt);
		}
	}

	private static boolean cooled(Map<UUID, Long> map, ServerPlayer player, long now, long cooldown) {
		if (now - map.getOrDefault(player.getUUID(), -10_000_000L) < cooldown) return false;
		map.put(player.getUUID(), now);
		return true;
	}

	/** Őrangyal: villám a rád támadó szörnyre. */
	private static void guardian(ServerLevel level, ServerPlayer player, RandomSource random, long now, int tier) {
		List<Mob> attackers = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(10),
				mob -> mob instanceof Enemy && !(mob instanceof HeroMob) && mob.getTarget() == player && mob.isAlive());
		if (attackers.isEmpty() || random.nextFloat() > 0.25F + 0.1F * tier || !cooled(GUARD, player, now, 20L * (210 - 30 * tier))) return;
		Mob mob = attackers.get(random.nextInt(attackers.size()));
		LightningBolt bolt = Compat.lightning(level);
		if (bolt != null) {
			Compat.snap(bolt, mob.getX(), mob.getY(), mob.getZ(), 0F, 0F);
			bolt.setVisualOnly(true);
			level.addFreshEntity(bolt);
		}
		Compat.hurt(mob, level.damageSources().magic(), 40F);
		WorldUtil.playTo(player, ModSounds.CHIME, 0.7F, 1.2F);
		Compat.actionBar(player, Component.translatable("friend.herobrine_visszateres.guard").withStyle(ChatFormatting.GOLD));
	}

	/** Kincsjelző: fénycsík egy közeli értékes érc felé, mellé egy redstone fáklya. */
	private static void treasureHint(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos center = player.blockPosition();
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-16, -12, -16), center.offset(16, 8, 16))) {
			BlockState state = level.getBlockState(pos);
			if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE) || state.is(Blocks.EMERALD_ORE)
					|| state.is(Blocks.DEEPSLATE_EMERALD_ORE) || state.is(Blocks.ANCIENT_DEBRIS) || state.is(Blocks.GOLD_ORE)
					|| state.is(Blocks.DEEPSLATE_GOLD_ORE) || state.is(Blocks.NETHER_GOLD_ORE)) {
				double d = pos.distSqr(center);
				if (d < bestDist) {
					bestDist = d;
					best = pos.immutable();
				}
			}
		}
		if (best == null) return;
		final BlockPos target = best;
		for (int pulse = 0; pulse < 6; pulse++) {
			Scheduler.later(pulse * 30, () -> {
				if (player.isRemoved()) return;
				Vec3 from = player.getEyePosition().add(0, -0.4, 0);
				Vec3 to = Vec3.atCenterOf(target);
				int steps = (int) Math.max(4, from.distanceTo(to) / 0.7);
				for (int i = 0; i <= steps; i++) {
					Vec3 p = from.lerp(to, i / (double) steps);
					Compat.particlesTo(level, player, ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
				}
			});
		}
		for (BlockPos side : new BlockPos[]{target.above(), target.north(), target.south(), target.east(), target.west()}) {
			if (level.isEmptyBlock(side) && !Protection.isProtected(level, side) && Blocks.REDSTONE_TORCH.defaultBlockState().canSurvive(level, side)) {
				level.setBlock(side, Blocks.REDSTONE_TORCH.defaultBlockState(), 3);
				break;
			}
		}
		WorldUtil.playTo(player, ModSounds.WHISPER, 0.6F, 1.3F);
		Compat.actionBar(player, Component.translatable("friend.herobrine_visszateres.hint").withStyle(ChatFormatting.GOLD));
	}

	/** Ajándék a közeli ládába. */
	private static void chestGift(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos center = player.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-12, -4, -12), center.offset(12, 4, 12))) {
			BlockEntity be = level.getBlockEntity(pos);
			if (!(be instanceof ChestBlockEntity chest)) continue;
			Container container = chest;
			for (int slot = 0; slot < container.getContainerSize(); slot++) {
				if (container.getItem(slot).isEmpty()) {
					container.setItem(slot, Gifts.random(random));
					container.setChanged();
					WorldUtil.playTo(player, SoundEvents.CHEST_CLOSE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.6F, 0.8F);
					return;
				}
			}
		}
	}

	/** Kísérő a barlangban: éjjellátás, és a veszély jelzése. */
	private static void companion(ServerLevel level, ServerPlayer player, long now) {
		player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 90, 0, false, false));
		COMPANION_UNTIL.put(player.getUUID(), now + 20L * 90);
		BlockPos pos = WorldUtil.findStandPos(level, player, 6, 10, false, true);
		if (pos != null) {
			HauntDirector.spawnAt(level, player, pos, HerobrineEntity.Mode.FRIENDLY, Phase.WATCHING, 20 * 40);
		}
		Compat.actionBar(player, Component.translatable("friend.herobrine_visszateres.companion").withStyle(ChatFormatting.GOLD));
	}

	private static void companionWarnings(ServerLevel level, ServerPlayer player, long now) {
		Long until = COMPANION_UNTIL.get(player.getUUID());
		if (until == null) return;
		if (now > until) {
			COMPANION_UNTIL.remove(player.getUUID());
			return;
		}
		boolean creeper = false;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(16), m -> m instanceof Enemy && !(m instanceof HeroMob))) {
			mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false));
			if (mob instanceof Creeper && mob.distanceToSqr(player) < 10 * 10) creeper = true;
		}
		if (creeper) {
			WorldUtil.playTo(player, ModSounds.HEARTBEAT, 0.8F, 1.4F);
			Compat.actionBar(player, Component.translatable("friend.herobrine_visszateres.danger").withStyle(ChatFormatting.RED));
		}
	}

	/** Kereskedés: a barátságos Herobrine aranyért ad valamit (látogatásonként legfeljebb 3-szor). */
	public static boolean trade(HerobrineEntity herobrine, Player player, InteractionHand hand) {
		if (herobrine.mode() != HerobrineEntity.Mode.FRIENDLY || !(player instanceof ServerPlayer serverPlayer)) return false;
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.GOLD_INGOT) || stack.getCount() < 4) {
			Compat.actionBar(serverPlayer, Component.translatable("friend.herobrine_visszateres.trade_hint").withStyle(ChatFormatting.GRAY));
			return true;
		}
		int done = TRADES.getOrDefault(herobrine.getUUID(), 0);
		if (done >= 3) {
			Compat.actionBar(serverPlayer, Component.translatable("friend.herobrine_visszateres.trade_done").withStyle(ChatFormatting.GRAY));
			return true;
		}
		TRADES.put(herobrine.getUUID(), done + 1);
		stack.shrink(4);
		RandomSource random = herobrine.getRandom();
		HauntData tradeData = HauntData.get(serverPlayer.level().getServer());
		PlayerHaunt tradeHaunt = tradeData.player(serverPlayer.getUUID());
		tradeHaunt.bond = Math.min(MAX_BOND, tradeHaunt.bond + 4F);
		tradeData.setDirty();
		int tier = tier(tradeHaunt);
		ItemStack special = tier >= 3 && random.nextFloat() < 0.08F ? new ItemStack(Items.ENCHANTED_GOLDEN_APPLE)
				: tier >= 3 && random.nextFloat() < 0.12F ? new ItemStack(Items.NETHERITE_SCRAP)
				: tier >= 2 && random.nextFloat() < 0.25F ? new ItemStack(Items.DIAMOND, 2) : null;
		ItemStack reward = special != null ? special : switch (random.nextInt(10)) {
			case 0 -> new ItemStack(Items.DIAMOND);
			case 1, 2 -> new ItemStack(ModItems.HOLY_WATER, 2);
			case 3 -> new ItemStack(ModItems.WARD_TORCH, 4);
			case 4 -> new ItemStack(Items.ENDER_PEARL, 2);
			case 5 -> new ItemStack(Items.GOLDEN_APPLE);
			case 6 -> new ItemStack(Items.BLAZE_ROD, 3);
			case 7 -> new ItemStack(Items.EXPERIENCE_BOTTLE, 8);
			case 8 -> new ItemStack(Items.NETHER_WART, 6);
			default -> new ItemStack(Items.EMERALD, 3);
		};
		if (!player.getInventory().add(reward)) {
			Compat.drop(player, reward);
		}
		ServerLevel level = (ServerLevel) herobrine.level();
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, herobrine.getX(), herobrine.getY() + 1.2, herobrine.getZ(), 10, 0.4, 0.4, 0.4, 0.02);
		level.playSound(null, herobrine.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.8F, 0.5F);
		return true;
	}

	/** A kiengesztelt Herobrine-t megütötték: először figyelmeztet, másodszorra árulásnak veszi. */
	public static void onHit(ServerPlayer hitter) {
		HauntData data = HauntData.get(hitter.level().getServer());
		PlayerHaunt haunt = data.player(hitter.getUUID());
		if (!haunt.warned) {
			haunt.warned = true;
			data.setDirty();
			hitter.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
			hitter.connection.send(new ClientboundSetSubtitleTextPacket(
					Component.translatable("friend.herobrine_visszateres.warning").withStyle(ChatFormatting.RED)));
			WorldUtil.playTo(hitter, ModSounds.WHISPER, 1.0F, 0.6F);
			return;
		}
		Appeasement.offend(hitter, true);
	}

	/** Barátságos látogatáskor: kérés, és a második szinttől a hűséges farkas. */
	public static void onVisit(ServerLevel level, ServerPlayer player, PlayerHaunt haunt, RandomSource random) {
		Quests.offer(player, haunt, random);
		if (tier(haunt) >= 2 && random.nextFloat() < 0.5F) {
			Scheduler.later(60, () -> giveWolf(level, player, haunt));
		}
	}

	/** Herobrine kutyája: fehér szemű, de hűséges farkas, erősebb a szokásosnál. Játékosonként egy. */
	public static void giveWolf(ServerLevel level, ServerPlayer player, PlayerHaunt haunt) {
		if (!player.isAlive() || player.level() != level) return;
		if (!haunt.wolf.isEmpty()) {
			try {
				net.minecraft.world.entity.Entity existing = level.getEntity(UUID.fromString(haunt.wolf));
				if (existing != null && existing.isAlive()) return;
			} catch (IllegalArgumentException ignored) {
			}
			if (level.getGameTime() - haunt.wolfGiven < 24000L * 3) return; // elveszett farkas: három nap múlva újat ad
		}
		net.minecraft.world.entity.EntityType<?> type = Compat.vanillaEntity("wolf");
		net.minecraft.world.entity.Entity entity = Compat.create(type, level);
		if (!(entity instanceof net.minecraft.world.entity.TamableAnimal wolf)) return;
		net.minecraft.core.BlockPos pos = WorldUtil.findStandPos(level, player, 2, 4, false, WorldUtil.isInCave(level, player));
		if (pos == null) pos = player.blockPosition();
		Compat.snap(wolf, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot() + 180F, 0F);
		wolf.tame(player);
		wolf.setCustomName(Component.translatable("entity.herobrine_visszateres.hero_wolf"));
		wolf.setPersistenceRequired();
		wolf.addTag("hb_loyal");
		var health = wolf.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
		if (health != null) health.setBaseValue(40.0);
		var attack = wolf.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
		if (attack != null) attack.setBaseValue(7.0);
		wolf.setHealth(40F);
		wolf.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 60 * 60 * 24, 0, false, false));
		level.addFreshEntity(wolf);
		haunt.wolf = wolf.getUUID().toString();
		haunt.wolfGiven = level.getGameTime();
		HauntData.get(level.getServer()).setDirty();
		level.sendParticles(ParticleTypes.SOUL, wolf.getX(), wolf.getY() + 0.5, wolf.getZ(), 20, 0.4, 0.4, 0.4, 0.03);
		Compat.actionBar(player, Component.translatable("friend.herobrine_visszateres.wolf").withStyle(ChatFormatting.GOLD));
		Achievements.award(player, "hero_wolf");
	}

	/** Harmadik szint: Herobrine kegye — szerencse és gyógyulás egy rövid időre. */
	private static void favor(ServerLevel level, ServerPlayer player) {
		player.addEffect(new MobEffectInstance(MobEffects.LUCK, 20 * 60 * 3, 0));
		player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 10, 0));
		level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.2, player.getZ(), 16, 0.5, 0.6, 0.5, 0.02);
		WorldUtil.playTo(player, ModSounds.CHIME, 0.7F, 1.2F);
		Compat.actionBar(player, Component.translatable("friend.herobrine_visszateres.favor").withStyle(ChatFormatting.GOLD));
	}

	public static void reset() {
		FAVOR.clear();
		GUARD.clear();
		HINT.clear();
		CHEST_GIFT.clear();
		COMPANION.clear();
		COMPANION_UNTIL.clear();
		TRADES.clear();
	}

	private Friendship() {
	}
}

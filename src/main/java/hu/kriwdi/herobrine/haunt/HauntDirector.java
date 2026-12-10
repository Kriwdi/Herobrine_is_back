package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.item.PurityAmuletItem;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A "rendező": eldönti, kit kísért Herobrine, mikor jelenik meg és mit csinál.
 * Egyszerre csak egy Herobrine létezik, és egyszerre egy játékost vesz célba.
 */
public final class HauntDirector {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(HauntDirector::reset);
	}

	private static UUID activeId;
	private static ResourceKey<Level> activeLevel;

	/** Nyugalmi figyelés: mikor jöhet legközelebb (szerver-tick). */
	private static final java.util.Map<UUID, Long> CALM_WATCH = new java.util.HashMap<>();

	private static long calmGap(RandomSource random) {
		return 20L * 60 * 5 + random.nextInt(20 * 60 * 5);
	}

	public static void reset() {
		activeId = null;
		activeLevel = null;
		CALM_WATCH.clear();
		NullMeter.reset();
	}

	public static void tick(MinecraftServer server) {
		Scheduler.tick();
		Dreams.tick(server);
		hu.kriwdi.herobrine.corruption.Exorcism.tick(server);
		VoidFishing.tick(server);
		FogWalkers.tick(server);
		MirrorWorld.tick(server);
		if (server.getTickCount() % 20 != 0) {
			return;
		}
		Corruption.tick(server);
		Offerings.tick(server);
		Wells.tick(server);
		Forgiveness.tick(server);
		Relics.tick(server);
		Siege.tick(server);
		NullPresence.tick(server);
		NullMeter.tick(server);
		hu.kriwdi.herobrine.darkness.DarkStruggle.tick(server);
		hu.kriwdi.herobrine.darkness.SideQuests.tick(server);
		hu.kriwdi.herobrine.darkness.Enchants.tick(server);
		hu.kriwdi.herobrine.darkness.NightstonePowers.tick(server);
		NullFight.tick(server);
		hu.kriwdi.herobrine.item.WeaponLogic.tick(server);
		Rituals.tick(server);
		CursedPaintings.tick(server);
		CursedPaintings.tickApproach(server);
		SkyTricks.tick(server);
		Deserter.tickServer(server);
		Watchtowers.tick(server);
		Labyrinths.tick(server);
		CandleCircles.tick(server);
		CursedItems.tick(server);
		DismantledVillages.tick(server);
		hu.kriwdi.herobrine.entity.ShadowCrowEntity.tick(server);
		BloodMoon.tick(server);
		Omens.tick(server);
		Seasons.tick(server);
		Lurkers.tick(server);
		OldWorld.tick(server);
		Streamer.tick(server);
		Standing.tick(server);
		hu.kriwdi.herobrine.item.LanternOfTruthItem.tick(server);
		Moods.tick(server);
		if (HerobrineConfig.get().naturalHaunting) Reactions.tick(server);
		hu.kriwdi.herobrine.item.SoulLightLanternItem.tick(server);
		JournalBook.tick(server);
		WhiteForest.tick(server);
		hu.kriwdi.herobrine.world.Arena.tick(server);
		HauntData data = HauntData.get(server);
		HerobrineConfig config = HerobrineConfig.get();
		RandomSource random = server.overworld().getRandom();
		long now = server.getTickCount();

		processDays(server, data, config);
		continuousChange(server, data, config);
		syncHud(server, data);
		friendlyVisits(server, data, random, now);
		Social.tick(server, data, random);
		Memory.tick(server, data, now);
		ServerPlayer target = updateTarget(server, data, config, random, now);
		if (target == null) {
			return;
		}
		if (hu.kriwdi.herobrine.entity.HerobrineBossEntity.isFighting(server) || hu.kriwdi.herobrine.world.Arena.isCollapsing()) {
			return;
		}
		ServerLevel level = target.level();
		PlayerHaunt haunt = data.player(target.getUUID());
		boolean hunting = isHunting(server, haunt);
		Phase phase = hunting ? Phase.HUNT : haunt.phase();
		if (isSilent(data, haunt)) {
			return;
		}
		if (phase == Phase.NONE) {
			// Nyugalomban is figyel: 5–10 percenként, messziről (40–80 blokk), jól láthatóan, rövid ideig.
			// Elbújik, ha közel mész vagy sokáig nézed; a dühöt nem növeli.
			long next = CALM_WATCH.computeIfAbsent(target.getUUID(), id -> now + calmGap(random));
			if (config.naturalHaunting && now >= next && !isActive(server)
					&& !Wards.isWarded(level, target.blockPosition()) && !Wards.isSacred(level, target.blockPosition())) {
				boolean cave = WorldUtil.isInCave(level, target);
				net.minecraft.core.BlockPos pos = WorldUtil.findStandPos(level, target, cave ? 16 : 40, cave ? 30 : 80, true, cave);
				if (pos != null && spawnAt(level, target, pos, HerobrineEntity.Mode.STALK, Phase.WATCHING, 20 * (10 + random.nextInt(8)))) {
					haunt.lastAppearTick = now;
					CALM_WATCH.put(target.getUUID(), now + calmGap(random));
				} else {
					CALM_WATCH.put(target.getUUID(), now + 20 * 30);
				}
			}
			return;
		}
		// A Netherben, a saját birodalmában eggyel erősebb fázisként viselkedik.
		if (level.dimension() == Level.NETHER && phase != Phase.HUNT) {
			phase = Phase.values()[phase.ordinal() + 1];
		}
		if (phase == Phase.HUNT) {
			Achievements.award(target, "the_hunt");
		}

		float multiplier = level.dimension() == Level.NETHER ? config.netherMultiplier : 1.0F;
		if (haunt.angry) {
			multiplier *= 1.4F;
		}
		if (hunting) {
			multiplier *= 5.0F;
		}
		// Kifosztott láda után, és a hívei közelében gyakrabban jön.
		if (now - haunt.lootedTick < 20L * 60 * 10) {
			multiplier *= 3.0F;
		}
		if (!level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, target.getBoundingBox().inflate(40.0),
				mob -> mob instanceof hu.kriwdi.herobrine.entity.HeroMob).isEmpty()) {
			multiplier *= 1.5F;
		}
		if (hu.kriwdi.herobrine.item.Talismans.worn(target, ModItems.PURITY_AMULET)) {
			multiplier *= 0.45F; // talizmán-helyen erősebb
		} else if (!PurityAmuletItem.find(target, ModItems.PURITY_AMULET).isEmpty()) {
			multiplier *= 0.6F;
		}
		// Tudja, hol laksz; és a kiválasztottat keresi.
		multiplier *= Seasons.activity() * Standing.difficulty(haunt);
		multiplier *= Memory.multiplier(target, haunt) * Social.multiplier(target) * Relics.multiplier(target);
		// Őrző fáklya közelében nem jelenik meg, és nem okoz furcsaságot.
		boolean warded = Wards.isWarded(level, target.blockPosition());

		// Alvás megzavarása a 3. fázistól.
		if (phase.atLeast(Phase.HOSTILE) && target.isSleeping() && random.nextFloat() < 0.12F
				&& !Wards.isWarded(level, target.blockPosition())) {
			disturbSleep(level, target, phase);
			haunt.lastAppearTick = now;
			return;
		}

		// Megjelenés.
		if (!warded && !isActive(server) && now - haunt.lastAppearTick > (hunting ? appearCooldown(phase) / 4 : appearCooldown(phase))) {
			float chance = appearChance(phase) * multiplier * config.appearanceMultiplier * config.presetAppear();
			if (random.nextFloat() < chance) {
				if (appear(level, target, phase, random)) {
					Tension.recordAppearance(target);
					haunt.dayAppear++;
					haunt.lastAppearTick = now;
					haunt.appearances++;
					haunt.add(0.5F);
					data.setDirty();
				}
			}
		}

		// Furcsaságok.
		// Próbálkozások közti minimum (a Tension utána még csendet is tart): Watching 3, Mischief 2, Hostile 1,25 perc, Hunt 40 mp.
		long oddityGap = phase.atLeast(Phase.HUNT) ? 800 : phase.atLeast(Phase.HOSTILE) ? 1500 : phase.atLeast(Phase.MISCHIEF) ? 2400 : 3600;
		if (!warded && now - haunt.lastOddityTick > oddityGap) {
			float chance = oddityChance(phase) * multiplier * config.oddityMultiplier * config.presetAppear() * Moods.oddityMultiplier(haunt);
			if (random.nextFloat() < chance && Oddities.trigger(level, target, phase, random)) {
				haunt.lastOddityTick = now;
				data.setDirty();
			}
		}
	}

	/** Legyőzték, és még senki nem gyújtotta meg újra az oltárt: csend. */
	public static boolean isSilent(HauntData data, PlayerHaunt haunt) {
		return data.bossDefeated && !haunt.angry;
	}

	/** Elmenekült a boss elől: teljes erővel üldözi. */
	public static boolean isHunting(MinecraftServer server, PlayerHaunt haunt) {
		return haunt.huntUntil > server.overworld().getGameTime();
	}

	/** A képernyőn lévő kísértés-mérő frissítése. */
	private static void syncHud(MinecraftServer server, HauntData data) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerHaunt haunt = data.player(player.getUUID());
			int flags = (isSilent(data, haunt) ? 1 : 0) | (isHunting(server, haunt) ? 2 : 0) | (Social.isChosen(player) ? 4 : 0)
					| (Friendship.tier(haunt) << 3)
					| (BloodMoon.active() && player.level().dimension() == net.minecraft.world.level.Level.OVERWORLD ? 32 : 0)
					| Omens.flags(player)
					| (hu.kriwdi.herobrine.entity.dark.Guardians.silencing(player) ? 128 : 0)
					| hu.kriwdi.herobrine.entity.dark.Guardians.musicFlags(player)
					| (SkyTricks.wrongSun(player) ? 524288 : 0);
			float shown = haunt.level();
			int phaseIndex = haunt.phase().ordinal();
			if (player.level().dimension() == Level.END) {
				// Az Endben Null mérője látszik (8192); 16384 = alszik vagy száműzve
				shown = haunt.nullLevel;
				phaseIndex = NullMeter.tier(haunt.nullLevel);
				flags |= 8192 | (NullMeter.active(data) ? 0 : 16384);
				if (NullFight.active() && NullFight.participants().contains(player.getUUID())) flags |= 65536;
			} else if (hu.kriwdi.herobrine.darkness.Darkness.isIn(player.level())) {
				flags |= 32768; // a Sötétségben nincs mérő
				if (hu.kriwdi.herobrine.darkness.DarkStruggle.gazing(player)) flags |= 131072;
			}
			net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player,
					new hu.kriwdi.herobrine.network.HauntSyncPayload(shown, phaseIndex, haunt.angry, haunt.appeased, flags));
		}
	}

	/** Kiengesztelt játékosoknál néha barátságos látogatás, ajándékkal. */
	private static void friendlyVisits(MinecraftServer server, HauntData data, RandomSource random, long now) {
		if (isActive(server)) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.isCreative() || hu.kriwdi.herobrine.darkness.Darkness.clean(player.level())) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (!haunt.appeased || now - haunt.lastAppearTick < 20L * 60 * 8 || !Friendship.friendlyReady(server, haunt) || random.nextFloat() > 1F / 600F) continue;
			ServerLevel level = player.level();
			BlockPos pos = WorldUtil.findStandPos(level, player, 5, 9, true, false);
			if (pos != null && spawnAt(level, player, pos, HerobrineEntity.Mode.FRIENDLY, Phase.WATCHING, 20 * 30)) {
				haunt.lastAppearTick = now;
				Friendship.markFriendly(server, haunt);
				Friendship.onVisit(level, player, haunt, random);
				data.setDirty();
				return;
			}
		}
	}

	/** Naponta nő a kísértés-szint. */
	private static void processDays(MinecraftServer server, HauntData data, HerobrineConfig config) {
		long day = server.overworld().getOverworldClockTime() / 24000L;
		if (data.lastDayProcessed < 0) {
			data.lastDayProcessed = day;
			data.setDirty();
			return;
		}
		if (day <= data.lastDayProcessed) {
			if (day < data.lastDayProcessed) {
				data.lastDayProcessed = day; // /time set visszafelé
				data.setDirty();
			}
			return;
		}
		long passed = Math.min(3, day - data.lastDayProcessed);
		data.lastDayProcessed = day;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) {
				continue;
			}
			PlayerHaunt haunt = data.player(player.getUUID());
			for (int d = 0; d < passed; d++) Standing.onNewDay(haunt);
			if (haunt.appeased) {
				continue;
			}
			boolean started = haunt.level() > 0F || (config.naturalHaunting && day >= config.naturalStartDay);
			if (!started || data.bossDefeated && !haunt.angry) {
				continue;
			}
			RandomSource random = player.getRandom();
			for (int d = 0; d < passed; d++) {
				applyDailyMood(player, haunt, config, random);
			}
		}
		data.setDirty();
	}

	/**
	 * Napi karbantartás: a felajánlások "emléke" felére csökken, az amulett kopik.
	 * Ha a configban be van kapcsolva (fluctuation), véletlen csillapodás / felszökés is jöhet.
	 */
	private static void applyDailyMood(ServerPlayer player, PlayerHaunt haunt, HerobrineConfig config, RandomSource random) {
		haunt.offered *= 0.5F;
		ItemStack amulet = PurityAmuletItem.find(player, ModItems.PURITY_AMULET);
		boolean worn = hu.kriwdi.herobrine.item.Talismans.worn(player, ModItems.PURITY_AMULET);
		// Talizmán-helyen csak minden második nap kopik.
		if (!amulet.isEmpty() && (!worn || random.nextBoolean())) {
			amulet.hurtAndBreak(1, player.level(), player, item -> {});
		}
		if (!config.fluctuation) {
			return;
		}
		float roll = random.nextFloat();
		if (roll < (haunt.angry ? 0.12F : 0.25F)) {
			haunt.setLevel(Math.max(1F, haunt.level() - config.dailyGrowth * 1.5F));
		} else if (roll < 0.4F) {
			haunt.add(config.dailyGrowth * 2.5F);
		}
	}

	/** Másodpercenként: a düh kiszámítható, folyamatos változása. */
	private static final float TEMPLE_CALM_PER_SECOND = 0.1F;

	private static void continuousChange(MinecraftServer server, HauntData data, HerobrineConfig config) {
		long day = server.overworld().getOverworldClockTime() / 24000L;
		float perSecond = config.dailyGrowth * config.presetGrowth() / 1200F; // egy játéknap = 1200 másodperc
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator()) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			Phase before = haunt.phase();
			if (haunt.optOut) {
				// Kikapcsolta magán a kísértést: Herobrine nem foglalkozik vele.
				if (haunt.level() > 0F) haunt.setLevel(0F);
				continue;
			}
			ServerLevel level = player.level();
			if (haunt.rising && !isSilent(data, haunt)) {
				// A lemez miatt: fokozatosan 100-ig nő (kb. 3 perc alatt).
				haunt.add(0.55F);
				if (haunt.level() >= PlayerHaunt.MAX) haunt.rising = false;
			}
			if (isSilent(data, haunt)) {
				// Csend: a legyőzött Herobrine nem mozdul, amíg valaki újra meg nem gyújtja az oltárt.
				if (haunt.level() > 0F) haunt.setLevel(0F);
				continue;
			}
			if (Wards.isSacred(level, player.blockPosition())) {
				// Herobrine temploma: csillapodik
				if (haunt.level() > 0F) haunt.setLevel(haunt.level() - TEMPLE_CALM_PER_SECOND);
			} else if (hu.kriwdi.herobrine.darkness.Darkness.clean(level)) {
				// Az End tiszta zóna: lassan csillapodik
				if (haunt.level() > 0F) haunt.setLevel(Math.max(1F, haunt.level() - perSecond * 2F));
			} else if (!haunt.appeased) {
				boolean started = haunt.level() > 0F || (config.naturalHaunting && day >= config.naturalStartDay);
				if (started && !(data.bossDefeated && !haunt.angry)) {
					float rate = perSecond;
					if (haunt.angry) rate *= 1.5F;
					if (level.dimension() == Level.NETHER) rate *= 2.0F;
					if (hu.kriwdi.herobrine.item.Talismans.worn(player, ModItems.PURITY_AMULET)) rate *= 0.35F;
					else if (!PurityAmuletItem.find(player, ModItems.PURITY_AMULET).isEmpty()) rate *= 0.5F;
					haunt.add(rate);
				}
			}
			Phase after = haunt.phase();
			if (after.number > before.number) {
				WorldUtil.playTo(player, ModSounds.HEARTBEAT, 0.6F, 0.85F);
			} else if (after.number < before.number) {
				WorldUtil.playTo(player, ModSounds.CHIME, 0.35F, 1.2F);
			}
		}
		data.setDirty();
	}

	private static ServerPlayer updateTarget(MinecraftServer server, HauntData data, HerobrineConfig config,
											 RandomSource random, long now) {
		List<ServerPlayer> candidates = new ArrayList<>();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.isCreative() || !player.isAlive()) continue;
			if (hu.kriwdi.herobrine.darkness.Darkness.clean(player.level())) continue; // az End tiszta zóna
			if (data.player(player.getUUID()).phase() == Phase.NONE) continue;
			candidates.add(player);
		}
		if (candidates.isEmpty()) {
			return null;
		}
		// Aki elmenekült a boss elől, azt üldözi elsőként.
		for (ServerPlayer candidate : candidates) {
			if (isHunting(server, data.player(candidate.getUUID()))) {
				if (!candidate.getUUID().equals(data.currentTarget)) {
					data.currentTarget = candidate.getUUID();
					data.targetSince = now;
					data.setDirty();
				}
				return candidate;
			}
		}

		ServerPlayer chosenOne = Social.chosenTarget(server, candidates);
		if (chosenOne != null) {
			if (!chosenOne.getUUID().equals(data.currentTarget)) {
				data.currentTarget = chosenOne.getUUID();
				data.targetSince = now;
				data.setDirty();
			}
			return chosenOne;
		}

		ServerPlayer current = data.currentTarget == null ? null : server.getPlayerList().getPlayer(data.currentTarget);
		boolean valid = current != null && candidates.contains(current);
		boolean switchTime = now - data.targetSince > config.targetSwitchMinutes * 1200L;
		if (valid && !(switchTime && candidates.size() > 1 && random.nextFloat() < 0.25F)) {
			return current;
		}

		// Súlyozott választás: aki jobban kísértett, vagy oltárt gyújtott, nagyobb eséllyel.
		float total = 0F;
		float[] weights = new float[candidates.size()];
		for (int i = 0; i < candidates.size(); i++) {
			PlayerHaunt haunt = data.player(candidates.get(i).getUUID());
			weights[i] = (haunt.level() + 5F) * (haunt.angry ? 2F : 1F);
			total += weights[i];
		}
		float roll = random.nextFloat() * total;
		ServerPlayer chosen = candidates.get(candidates.size() - 1);
		for (int i = 0; i < candidates.size(); i++) {
			roll -= weights[i];
			if (roll <= 0F) {
				chosen = candidates.get(i);
				break;
			}
		}
		data.currentTarget = chosen.getUUID();
		data.targetSince = now;
		data.setDirty();
		return chosen;
	}

	/** Kényszerített célpont (pl. oltár után). */
	public static void forceTarget(MinecraftServer server, ServerPlayer player) {
		HauntData data = HauntData.get(server);
		data.currentTarget = player.getUUID();
		data.targetSince = server.getTickCount();
		data.setDirty();
	}

	private static float appearChance(Phase phase) {
		return switch (phase) {
			case WATCHING -> 1F / 480F;
			case MISCHIEF -> 1F / 520F;
			case HOSTILE -> 1F / 150F;
			case HUNT -> 1F / 60F;
			default -> 0F;
		};
	}

	private static long appearCooldown(Phase phase) {
		return switch (phase) {
			case WATCHING -> 20L * 60 * 6;
			case MISCHIEF -> 20L * 60 * 4;
			case HOSTILE -> 20L * 100;
			default -> 20L * 50;
		};
	}

	private static float oddityChance(Phase phase) {
		return switch (phase) {
			case WATCHING -> 1F / 420F;
			case MISCHIEF -> 1F / 200F;
			case HOSTILE -> 1F / 90F;
			case HUNT -> 1F / 45F;
			default -> 0F;
		};
	}

	/** Herobrine megjelenése a fázisnak megfelelő módon. */
	public static boolean appear(ServerLevel level, ServerPlayer target, Phase phase, RandomSource random) {
		if (hu.kriwdi.herobrine.darkness.Darkness.clean(level)) {
			return false;
		}
		HerobrineEntity.Mode mode = pickMode(phase, random);
		boolean cave = WorldUtil.isInCave(level, target);
		BlockPos pos;
		int life;
		switch (mode) {
			case ATTACK -> {
				pos = WorldUtil.findStandPos(level, target, 10, 18, false, cave);
				life = phase.atLeast(Phase.HUNT) ? 20 * 60 : 20 * 35;
			}
			case JUMPSCARE -> {
				pos = WorldUtil.inFront(level, target, 2.0);
				life = 40;
			}
			default -> {
				double min = phase == Phase.WATCHING ? 24 : 14;
				double max = phase == Phase.WATCHING ? 40 : 28;
				if (cave) {
					min *= 0.6;
					max *= 0.6;
				}
				pos = WorldUtil.findStandPos(level, target, min, max, true, cave);
				life = 20 * (30 + random.nextInt(60));
			}
		}
		if (pos == null) {
			return false;
		}
		if (level.dimension() == Level.NETHER) {
			life = life * 3 / 2; // a Netherben tovább marad
		}
		return spawnAt(level, target, pos, mode, phase, life);
	}

	public static boolean spawnAt(ServerLevel level, ServerPlayer target, BlockPos pos, HerobrineEntity.Mode mode,
								  Phase phase, int life) {
		removeActive(level.getServer());
		HerobrineEntity herobrine = ModEntities.HEROBRINE.create(level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
		if (herobrine == null) {
			return false;
		}
		herobrine.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
		herobrine.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.EVENT, null);
		herobrine.setup(target, mode, phase == Phase.NONE ? Phase.WATCHING : phase, life);
		// Többjátékos módban néha egy barátod bőrében jelenik meg (a neve is az övé).
		if (HerobrineConfig.get().disguise && mode != HerobrineEntity.Mode.JUMPSCARE && level.getServer().getPlayerList().getPlayerCount() > 1
				&& level.getRandom().nextFloat() < 0.3F) {
			java.util.List<ServerPlayer> others = new java.util.ArrayList<>(level.getServer().getPlayerList().getPlayers());
			others.remove(target);
			if (!others.isEmpty()) {
				ServerPlayer friend = others.get(level.getRandom().nextInt(others.size()));
				herobrine.setSkinOwner(friend.getUUID());
				herobrine.setCustomName(friend.getName().copy());
				herobrine.setCustomNameVisible(false);
				Achievements.award(target, "trust_no_one");
			}
		}
		if (!level.addFreshEntity(herobrine)) {
			return false;
		}
		activeId = herobrine.getUUID();
		activeLevel = level.dimension();
		if (mode != HerobrineEntity.Mode.JUMPSCARE && phase.atLeast(Phase.MISCHIEF)) {
			WorldUtil.playTo(target, ModSounds.DRONE, 0.6F, 0.8F + level.getRandom().nextFloat() * 0.2F);
		}
		// Támadáskor (3. fázistól) fehér szemű csatlósokat is hívhat.
		if (mode == HerobrineEntity.Mode.ATTACK && phase.atLeast(Phase.HOSTILE) && HerobrineConfig.get().corruption
				&& level.getRandom().nextFloat() < (phase.atLeast(Phase.HUNT) ? 0.55F : 0.35F)) {
			Corruption.summonMinions(level, target, phase.atLeast(Phase.HUNT) ? 3 : 2);
		}
		return true;
	}

	private static HerobrineEntity.Mode pickMode(Phase phase, RandomSource random) {
		boolean jumpscares = HerobrineConfig.get().jumpscares;
		float roll = random.nextFloat();
		// Streamer módban gyakoribbak az ijesztések (az ATTACK sáv egy része JUMPSCARE lesz).
		float scare = Streamer.on() ? 0.7F : 0.85F;
		return switch (phase) {
			case HOSTILE -> roll < 0.5F ? HerobrineEntity.Mode.STALK
					: roll < scare || !jumpscares ? HerobrineEntity.Mode.ATTACK : HerobrineEntity.Mode.JUMPSCARE;
			case HUNT -> roll < 0.15F ? HerobrineEntity.Mode.STALK
					: roll < scare || !jumpscares ? HerobrineEntity.Mode.ATTACK : HerobrineEntity.Mode.JUMPSCARE;
			default -> HerobrineEntity.Mode.STALK;
		};
	}

	private static void disturbSleep(ServerLevel level, ServerPlayer target, Phase phase) {
		target.stopSleepInBed(true, true);
		WorldUtil.playTo(target, ModSounds.STINGER, 0.8F, 0.8F);
		BlockPos pos = WorldUtil.findStandPos(level, target, 3, 6, false, true);
		if (pos != null) {
			spawnAt(level, target, pos, HerobrineEntity.Mode.STALK, phase, 60);
		}
	}

	public static boolean isActive(MinecraftServer server) {
		return getActive(server) != null;
	}

	public static Entity getActive(MinecraftServer server) {
		if (activeId == null || activeLevel == null) {
			return null;
		}
		ServerLevel level = server.getLevel(activeLevel);
		Entity entity = level == null ? null : level.getEntity(activeId);
		if (entity == null || entity.isRemoved()) {
			activeId = null;
			activeLevel = null;
			return null;
		}
		return entity;
	}

	public static void removeActive(MinecraftServer server) {
		Entity entity = getActive(server);
		if (entity instanceof HerobrineEntity herobrine) {
			herobrine.vanish();
		}
	}

	public static void onHerobrineGone(HerobrineEntity entity) {
		if (entity.getUUID().equals(activeId)) {
			activeId = null;
			activeLevel = null;
		}
	}

	private HauntDirector() {
	}
}

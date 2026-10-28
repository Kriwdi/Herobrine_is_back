package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.entity.PaleTraderEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Baljós események az overworldben (a Vérhold mellett):
 * Fehér köd: nappal sűrű fehér köd ereszkedik le; benne Herobrine alakja mozdulatlanul áll és figyel.
 * Néma éjszaka: minden elhallgat (se szörny, se hang), éjfélkor pedig szívdobbanás, és ott áll mögötted.
 * Napfogyatkozás: a nap elsötétül, a szolgái a fényes nappalban is előjönnek.
 * Sápadt kereskedő: ritkán, éjjel érkezik; jó dolgokat árul, de minden vásárlás haragot szít.
 */
public final class Omens {
	public enum Kind { NONE, WHITE_FOG, SILENT_NIGHT, ECLIPSE }

	private static Kind active = Kind.NONE;
	private static int remaining;
	private static long lastDay = -1;
	private static long savedTime = -1;
	private static final Set<UUID> WITNESSES = new HashSet<>();

	public static Kind active() {
		return active;
	}

	/** A HUD jelzőbitjei: 64 fehér köd, 128 néma éjszaka, 256 napfogyatkozás. */
	public static int flags(ServerPlayer player) {
		if (player.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) return 0;
		return switch (active) {
			case WHITE_FOG -> 64;
			case SILENT_NIGHT -> 128;
			case ECLIPSE -> 256;
			default -> 0;
		};
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		long time = Compat.dayTime(overworld);
		long day = time / 24000L, t = time % 24000L;
		HerobrineConfig config = HerobrineConfig.get();
		if (active == Kind.NONE && config.omens && day != lastDay && !BloodMoon.active() && anyWatched(server)) {
			// Naponta egyszer dobunk: reggel köd vagy napfogyatkozás, este néma éjszaka.
			if (t >= 1000 && t < 1400) {
				lastDay = day;
				float roll = overworld.getRandom().nextFloat();
				if (roll < 0.07F * config.presetAppear()) start(overworld, Kind.WHITE_FOG);
				else if (roll < 0.10F * config.presetAppear() && day > 6) start(overworld, Kind.ECLIPSE);
			} else if (t >= 13000 && t < 13400 && overworld.getRandom().nextFloat() < 0.06F * config.presetAppear()) {
				lastDay = day;
				start(overworld, Kind.SILENT_NIGHT);
			}
		}
		if (config.paleTrader && t >= 13500 && t < 22000 && server.getTickCount() % 600 == 0 && overworld.getRandom().nextInt(10) == 0) {
			PaleTraderEntity.trySpawn(overworld);
		}
		if (active == Kind.NONE) return;
		// A néma éjszaka csak arra az egy éjszakára szól: ha (alvással, paranccsal, bárhogy) eljön a reggel, azonnal vége.
		if (active == Kind.SILENT_NIGHT && (t < 12500 || t >= 23500 || day != lastDay)) {
			end(overworld);
			return;
		}
		remaining--;
		switch (active) {
			case WHITE_FOG -> fog(overworld);
			case SILENT_NIGHT -> silent(overworld, t);
			case ECLIPSE -> eclipse(overworld);
			default -> {
			}
		}
		if (remaining <= 0) end(overworld);
	}

	private static boolean anyWatched(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		for (ServerPlayer player : server.overworld().players()) {
			if (data.player(player.getUUID()).phase().atLeast(Phase.WATCHING)) return true;
		}
		return false;
	}

	public static void start(ServerLevel level, Kind kind) {
		if (active != Kind.NONE) end(level);
		active = kind;
		WITNESSES.clear();
		remaining = switch (kind) {
			case WHITE_FOG -> 300;
			case SILENT_NIGHT -> 420;
			case ECLIPSE -> 200;
			default -> 0;
		};
		if (kind == Kind.SILENT_NIGHT) {
			// Paranccsal nappal indítva előbb leszáll az éj; a néma éjszaka csak erre az egy éjszakára szól.
			long now = Compat.dayTime(level), tt = now % 24000L;
			if (tt < 12500 || tt >= 23000) setTime(level, 13000L);
			lastDay = Compat.dayTime(level) / 24000L;
		}
		if (kind == Kind.ECLIPSE) {
			savedTime = Compat.dayTime(level);
			setTime(level, savedTime - savedTime % 24000L + 18000L);
		}
		String key = kind.name().toLowerCase(java.util.Locale.ROOT);
		for (ServerPlayer player : level.players()) {
			player.connection.send(new ClientboundSetTitleTextPacket(Component.literal("")));
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("omen.herobrine." + key).withStyle(ChatFormatting.GRAY)));
			WorldUtil.playTo(player, kind == Kind.SILENT_NIGHT ? ModSounds.HEARTBEAT : ModSounds.DRONE, 0.8F, 0.6F);
		}
	}

	private static void end(ServerLevel level) {
		Kind kind = active;
		active = Kind.NONE;
		if (kind == Kind.ECLIPSE && savedTime >= 0) {
			setTime(level, savedTime + 200 * 20L);
			savedTime = -1;
		}
		String adv = switch (kind) {
			case WHITE_FOG -> "white_fog";
			case SILENT_NIGHT -> "silent_night";
			case ECLIPSE -> "eclipse";
			default -> null;
		};
		for (ServerPlayer player : level.players()) {
			if (adv != null && WITNESSES.contains(player.getUUID()) && player.isAlive()) Achievements.award(player, adv);
			Compat.actionBar(player, Component.translatable("omen.herobrine.end").withStyle(ChatFormatting.DARK_GRAY));
		}
		WITNESSES.clear();
	}

	private static void setTime(ServerLevel level, long time) {
		level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSuppressedOutput(), "time set " + Math.floorMod(time, 24000L));
	}

	/** Fehér köd: sűrű, gomolygó füst minden játékos körül; Herobrine a ködben áll. */
	private static void fog(ServerLevel level) {
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) continue;
			WITNESSES.add(player.getUUID());
			for (int i = 0; i < 26; i++) {
				double a = player.getRandom().nextDouble() * Math.PI * 2, r = 4 + player.getRandom().nextDouble() * 18;
				Compat.particlesTo(level, player, ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX() + Math.cos(a) * r,
						player.getY() + player.getRandom().nextDouble() * 3 - 0.5, player.getZ() + Math.sin(a) * r, 0, 0.0, 0.004, 0.0, 1.0);
			}
			if (remaining % 40 == 0 && HauntDirector.getActive(level.getServer()) == null && !Wards.isWarded(level, player.blockPosition())) {
				HauntDirector.appear(level, player, Phase.WATCHING, player.getRandom());
			}
		}
	}

	/** Néma éjszaka: nincsenek szörnyek; a végén szívdobbanás és Herobrine közvetlenül mögötted. */
	private static void silent(ServerLevel level, long t) {
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) continue;
			for (Monster monster : level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(96.0), m -> !(m instanceof HeroMob) && m.tickCount < 40)) {
				monster.discard();
			}
			WITNESSES.add(player.getUUID());
			if (remaining == 30) WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.6F);
			if (remaining == 20) WorldUtil.playTo(player, ModSounds.HEARTBEAT, 1.0F, 0.7F);
			if (remaining == 10 && !Wards.isWarded(level, player.blockPosition()) && HauntDirector.getActive(level.getServer()) == null) {
				HauntDirector.appear(level, player, Phase.MISCHIEF, player.getRandom());
			}
		}
	}

	private static final List<EntityType<? extends Mob>> SERVANTS = List.of(ModEntities.SHADE, ModEntities.STALKER, ModEntities.CULTIST);

	/** Napfogyatkozás: a nappal elsötétül, a szolgák előjönnek. */
	private static void eclipse(ServerLevel level) {
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) continue;
			WITNESSES.add(player.getUUID());
			if (remaining % 12 != 0 || player.isCreative() || Wards.isWarded(level, player.blockPosition())) continue;
			int near = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), m -> m instanceof HeroMob).size();
			if (near >= 6) continue;
			double a = player.getRandom().nextDouble() * Math.PI * 2, r = 16 + player.getRandom().nextDouble() * 10;
			int x = (int) (player.getX() + Math.cos(a) * r), z = (int) (player.getZ() + Math.sin(a) * r);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			BlockPos pos = new BlockPos(x, y, z);
			if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above())) continue;
			Mob mob = Compat.create(SERVANTS.get(player.getRandom().nextInt(SERVANTS.size())), level);
			if (mob == null) continue;
			Compat.snap(mob, x + 0.5, y, z + 0.5, player.getRandom().nextFloat() * 360F, 0F);
			Compat.finalizeSpawn(mob, level, false);
			mob.addEffect(new MobEffectInstance(Compat.SPEED, 20 * 200, 0));
			level.addFreshEntity(mob);
		}
	}

	public static void reset() {
		active = Kind.NONE;
		lastDay = -1;
		savedTime = -1;
		WITNESSES.clear();
	}

	private Omens() {
	}
}

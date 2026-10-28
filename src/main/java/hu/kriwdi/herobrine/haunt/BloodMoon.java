package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.config.HerobrineConfig;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Vérhold: telihold éjszakáján (kb. minden harmadikon) vörösre vált az ég. Herobrine szolgái a felszínen is
 * felbukkannak, erősebbek, és egész éjjel jönnek. Aki megéri a reggelt, achievementet kap.
 */
public final class BloodMoon {
	private static boolean active;
	private static long lastNight = -1;
	private static boolean forced;
	private static final Set<UUID> SURVIVORS = new HashSet<>();

	public static boolean active() {
		return active;
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		long time = Compat.dayTime(overworld);
		long day = time / 24000L, t = time % 24000L;
		if (!active && t >= 12900 && t < 13300 && lastNight != day) {
			lastNight = day;
			if (forced || HerobrineConfig.get().naturalHaunting && day % 8 == 0 && day > 0 && overworld.getRandom().nextInt(3) == 0) start(overworld);
		}
		if (active && (t < 12800 || t >= 23000)) {
			end(overworld, t >= 23000);
			return;
		}
		if (!active || server.getTickCount() % 160 != 0) return;
		for (ServerPlayer player : overworld.players()) {
			if (player.isSpectator() || player.isCreative()) continue;
			SURVIVORS.add(player.getUUID());
			int near = overworld.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(32.0), m -> m instanceof HeroMob).size();
			if (near >= 10 || Wards.isWarded(overworld, player.blockPosition())) continue;
			for (int i = 0; i < 1 + player.getRandom().nextInt(2); i++) spawnNear(overworld, player);
		}
	}

	private static final List<EntityType<? extends Mob>> TYPES = List.of(ModEntities.SHADE, ModEntities.STALKER, ModEntities.KNIGHT, ModEntities.CULTIST, ModEntities.SHADE);

	private static void spawnNear(ServerLevel level, ServerPlayer player) {
		double a = player.getRandom().nextDouble() * Math.PI * 2;
		double r = 16 + player.getRandom().nextDouble() * 12;
		int x = (int) (player.getX() + Math.cos(a) * r), z = (int) (player.getZ() + Math.sin(a) * r);
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
		BlockPos pos = new BlockPos(x, y, z);
		if (!level.isEmptyBlock(pos) || !level.isEmptyBlock(pos.above()) || !level.getFluidState(pos.below()).isEmpty()) return;
		Mob mob = Compat.create(TYPES.get(player.getRandom().nextInt(TYPES.size())), level);
		if (mob == null) return;
		Compat.snap(mob, x + 0.5, y, z + 0.5, player.getRandom().nextFloat() * 360F, 0F);
		Compat.finalizeSpawn(mob, level, false);
		mob.addEffect(new MobEffectInstance(Compat.STRENGTH, 20 * 600, 0));
		mob.addEffect(new MobEffectInstance(Compat.SPEED, 20 * 600, 0));
		mob.addTag("herobrine_blood_moon");
		level.addFreshEntity(mob);
	}

	public static void force(ServerLevel overworld) {
		start(overworld);
	}

	private static void start(ServerLevel level) {
		active = true;
		forced = false;
		SURVIVORS.clear();
		for (ServerPlayer player : level.players()) {
			player.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("bloodmoon.herobrine_visszateres.title").withStyle(ChatFormatting.DARK_RED)));
			player.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable("bloodmoon.herobrine_visszateres.subtitle").withStyle(ChatFormatting.RED)));
			WorldUtil.playTo(player, ModSounds.WHISPER, 1.0F, 0.5F);
		}
	}

	private static void end(ServerLevel level, boolean dawn) {
		active = false;
		for (ServerPlayer player : level.players()) {
			if (dawn && player.isAlive() && SURVIVORS.contains(player.getUUID())) {
				Achievements.award(player, "blood_moon");
				Compat.actionBar(player, Component.translatable("bloodmoon.herobrine_visszateres.end").withStyle(ChatFormatting.GOLD));
			}
		}
		SURVIVORS.clear();
	}

	public static void reset() {
		active = false;
		forced = false;
		lastNight = -1;
		SURVIVORS.clear();
	}

	private BloodMoon() {
	}
}

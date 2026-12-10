package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.corruption.Corruption;
import hu.kriwdi.herobrine.entity.HeroMob;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.entity.mob.BoneCollectorEntity;
import hu.kriwdi.herobrine.network.WatcherPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Új lények (B12): a Másolat, a Visszhang-denevér, a Csontgyűjtő, a Vízben Leső és az Utánzó láda.
 * Mind fázisfüggő, és mindnek saját, hosszú szünete van, hogy ne áradjanak túl.
 */
public final class Lurkers {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(Lurkers::reset);
	}

	public static final String TAG_COPY = "hb_copy";
	public static final String TAG_ECHO = "hb_echo_bat";
	private static final int ECHO_LINES = 4;

	private static final Map<UUID, Long> LAST_COPY = new HashMap<>();
	private static final Map<UUID, Long> LAST_ECHO = new HashMap<>();
	private static final Map<UUID, Long> LAST_WATCHER = new HashMap<>();
	/** Aktív visszhang-denevérek: denevér -> kit utánoz. */
	private static final Map<Bat, UUID> ECHOES = new HashMap<>();
	/** Aktív vízi lesők: játékos -> szempár helye és lejárata. */
	private static final Map<UUID, Watcher> WATCHERS = new HashMap<>();
	/** Utánzó láda "életereje" (ütések, amíg megszelídül). */
	private static final Map<Long, Integer> MIMIC_HP = new HashMap<>();

	private record Watcher(Vec3 pos, long until) {
	}

	private Lurkers() {
	}

	public static void reset() {
		LAST_COPY.clear();
		LAST_ECHO.clear();
		LAST_WATCHER.clear();
		ECHOES.clear();
		WATCHERS.clear();
		MIMIC_HP.clear();
	}

	/** Másodpercenként. */
	public static void tick(MinecraftServer server) {
		HauntData data = HauntData.get(server);
		long now = server.getTickCount();
		tickEchoes(server);
		tickWatchers(server, now);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.isSpectator() || player.isCreative()) continue;
			if (!(player.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) continue;
			PlayerHaunt haunt = data.player(player.getUUID());
			if (HauntDirector.isSilent(data, haunt) || haunt.optOut || Wards.isWarded(level, player.blockPosition())) continue;
			Phase phase = haunt.phase();
			RandomSource random = player.getRandom();
			boolean night = Compat.isDark(level);
			if (night && phase.atLeast(Phase.MISCHIEF) && ready(LAST_COPY, player, now, 20L * 60 * 12) && random.nextFloat() < 0.02F) {
				if (spawnCopy(level, player, haunt, random)) LAST_COPY.put(player.getUUID(), now);
			}
			if (phase.atLeast(Phase.MISCHIEF) && WorldUtil.isInCave(level, player) && ready(LAST_ECHO, player, now, 20L * 60 * 10)
					&& random.nextFloat() < 0.025F) {
				if (spawnEcho(level, player, random)) LAST_ECHO.put(player.getUUID(), now);
			}
			if (night && phase.atLeast(Phase.WATCHING) && !WATCHERS.containsKey(player.getUUID())
					&& ready(LAST_WATCHER, player, now, 20L * 60 * 8) && random.nextFloat() < 0.03F) {
				if (watcher(level, player, random)) LAST_WATCHER.put(player.getUUID(), now);
			}
		}
	}

	private static boolean ready(Map<UUID, Long> map, ServerPlayer player, long now, long gap) {
		Long last = map.get(player.getUUID());
		return last == null || now - last > gap;
	}

	// ---------------- A Másolat ----------------

	/** Gyilkosság után: a Másolat ezt a mobot fogja utánozni. */
	public static void onKill(LivingEntity victim, ServerPlayer killer) {
		if (!(victim instanceof Mob) || victim instanceof HeroMob || victim instanceof Player) return;
		if (victim instanceof WitherBoss || victim instanceof EnderDragon || victim.entityTags().contains(TAG_COPY)) return;
		Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType());
		if (!"minecraft".equals(id.getNamespace())) return;
		PlayerHaunt haunt = HauntData.get(killer.level().getServer()).player(killer.getUUID());
		haunt.lastKill = id.toString();
		HauntData.get(killer.level().getServer()).setDirty();
	}

	private static boolean spawnCopy(ServerLevel level, ServerPlayer player, PlayerHaunt haunt, RandomSource random) {
		if (haunt.lastKill.isEmpty()) return false;
		EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(haunt.lastKill));
		BlockPos pos = WorldUtil.findStandPos(level, player, 14, 22, true, true);
		if (pos == null) return false;
		Entity entity = type.create(level, EntitySpawnReason.EVENT);
		if (!(entity instanceof Mob mob)) {
			if (entity != null) entity.discard();
			return false;
		}
		Compat.snap(mob, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
		Compat.finalizeSpawn(mob, level, false);
		mob.addTag(TAG_COPY);
		mob.setSilent(true);
		// Rosszul sikerült másolat: rossz méret, rossz tempó, fehér szem.
		var scale = mob.getAttribute(Attributes.SCALE);
		if (scale != null) scale.setBaseValue(random.nextBoolean() ? 1.35 + random.nextDouble() * 0.3 : 0.55 + random.nextDouble() * 0.15);
		var speed = mob.getAttribute(Attributes.MOVEMENT_SPEED);
		if (speed != null) speed.setBaseValue(speed.getBaseValue() * 1.4);
		level.addFreshEntity(mob);
		Corruption.corrupt(level, mob);
		mob.setTarget(player);
		mob.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, player.getEyePosition());
		return true;
	}

	/** A Másolat halála: nem hagy maga után semmit, csak hamut. */
	public static void onCopyDeath(LivingEntity entity) {
		if (!(entity.level() instanceof ServerLevel level) || !entity.entityTags().contains(TAG_COPY)) return;
		level.sendParticles(ParticleTypes.ASH, entity.getX(), entity.getY() + 0.6, entity.getZ(), 30, 0.4, 0.5, 0.4, 0.02);
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, entity.getBoundingBox().inflate(1.5), i -> i.getAge() < 2)) {
			item.discard();
		}
	}

	// ---------------- Visszhang-denevér ----------------

	private static boolean spawnEcho(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos pos = null;
		for (int i = 0; i < 12 && pos == null; i++) {
			BlockPos p = player.blockPosition().offset(random.nextInt(13) - 6, random.nextInt(4) + 1, random.nextInt(13) - 6);
			if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir() && p.distSqr(player.blockPosition()) > 16) pos = p;
		}
		if (pos == null) return false;
		Bat bat = Compat.vanillaEntity("bat").create(level, EntitySpawnReason.EVENT) instanceof Bat b ? b : null;
		if (bat == null) return false;
		Compat.snap(bat, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
		bat.addTag(TAG_ECHO);
		bat.setSilent(true);
		level.addFreshEntity(bat);
		ECHOES.put(bat, player.getUUID());
		return true;
	}

	private static void tickEchoes(MinecraftServer server) {
		for (Iterator<Map.Entry<Bat, UUID>> it = ECHOES.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<Bat, UUID> e = it.next();
			Bat bat = e.getKey();
			ServerPlayer player = server.getPlayerList().getPlayer(e.getValue());
			if (!bat.isAlive() || player == null || player.level() != bat.level() || bat.tickCount > 20 * 45 || bat.distanceToSqr(player) > 40 * 40) {
				if (bat.isAlive()) bat.discard();
				it.remove();
				continue;
			}
			RandomSource random = bat.getRandom();
			if (bat.tickCount % 60 > 20 || random.nextInt(3) != 0) continue;
			ServerLevel level = (ServerLevel) bat.level();
			switch (random.nextInt(4)) {
				case 0 -> level.playSound(null, bat.blockPosition(), SoundEvents.PLAYER_HURT, SoundSource.PLAYERS, 0.9F, 0.9F + random.nextFloat() * 0.2F);
				case 1 -> level.playSound(null, bat.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.7F, 1.0F);
				case 2 -> level.playSound(null, bat.blockPosition(), SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F);
				default -> {
					WorldUtil.playTo(player, ModSounds.WHISPER, bat.getX(), bat.getY(), bat.getZ(), 0.8F, 1.15F);
					Compat.actionBar(player, Component.translatable("lurker.herobrine.echo." + random.nextInt(ECHO_LINES))
							.withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
				}
			}
		}
	}

	// ---------------- Csontgyűjtő ----------------

	/** Halál után: ha a holmid 2 percig a földön marad, eljön érte. */
	public static void onPlayerDeath(ServerPlayer player) {
		if (!(player.level() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
		PlayerHaunt haunt = HauntData.get(level.getServer()).player(player.getUUID());
		if (!haunt.phase().atLeast(Phase.MISCHIEF) || haunt.optOut) return;
		BlockPos at = player.blockPosition().immutable();
		UUID id = player.getUUID();
		Scheduler.later(20 * 120, () -> {
			if (level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(5.0), ItemEntity::isAlive).size() < 2) return;
			ServerPlayer owner = level.getServer().getPlayerList().getPlayer(id);
			if (owner != null && owner.level() == level && owner.blockPosition().distSqr(at) < 12 * 12) return;
			BoneCollectorEntity collector = ModEntities.BONE_COLLECTOR.create(level, EntitySpawnReason.EVENT);
			if (collector == null) return;
			BlockPos from = null;
			for (int i = 0; i < 16 && from == null; i++) {
				double a = level.getRandom().nextDouble() * Math.PI * 2;
				from = WorldUtil.findGround(level, at.getX() + (int) (Math.cos(a) * 18), at.getY() + 4, at.getZ() + (int) (Math.sin(a) * 18), 10);
			}
			if (from == null) from = at;
			Compat.snap(collector, from.getX() + 0.5, from.getY(), from.getZ() + 0.5, 0F, 0F);
			collector.collectAt(at);
			level.addFreshEntity(collector);
			if (owner != null) {
				Compat.actionBar(owner, Component.translatable("lurker.herobrine.bone_collector").withStyle(ChatFormatting.GRAY));
				WorldUtil.playTo(owner, ModSounds.SCRATCH, 0.7F, 0.6F);
			}
		});
	}

	public static void onCollectorDeath(LivingEntity entity, ServerPlayer killer) {
		if (entity instanceof BoneCollectorEntity collector && collector.carrying()) {
			Achievements.award(killer, "bone_collector");
		}
	}

	// ---------------- A Vízben Leső ----------------

	private static boolean watcher(ServerLevel level, ServerPlayer player, RandomSource random) {
		if (!ServerPlayNetworking.canSend(player, WatcherPayload.TYPE)) return false;
		for (int i = 0; i < 24; i++) {
			double a = random.nextDouble() * Math.PI * 2, r = 10 + random.nextDouble() * 12;
			int x = (int) Math.floor(player.getX() + Math.cos(a) * r), z = (int) Math.floor(player.getZ() + Math.sin(a) * r);
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z)).below();
			if (!level.getBlockState(top).is(Blocks.WATER) || !level.getBlockState(top.below()).is(Blocks.WATER)) continue;
			if (Math.abs(top.getY() - player.getY()) > 10) continue;
			Vec3 pos = new Vec3(x + 0.5, top.getY() + 0.75, z + 0.5);
			WATCHERS.put(player.getUUID(), new Watcher(pos, level.getServer().getTickCount() + 20L * 25));
			ServerPlayNetworking.send(player, new WatcherPayload(pos.x, pos.y, pos.z, 20 * 25));
			return true;
		}
		return false;
	}

	private static void tickWatchers(MinecraftServer server, long now) {
		for (Iterator<Map.Entry<UUID, Watcher>> it = WATCHERS.entrySet().iterator(); it.hasNext(); ) {
			Map.Entry<UUID, Watcher> e = it.next();
			ServerPlayer player = server.getPlayerList().getPlayer(e.getKey());
			Watcher w = e.getValue();
			if (player == null || now > w.until) {
				it.remove();
				continue;
			}
			double d = player.position().distanceToSqr(w.pos);
			if (player.isInWater() && d < 4 * 4) {
				// Megfog: lehúz, aztán elenged.
				player.setDeltaMovement(player.getDeltaMovement().add(0, -0.6, 0));
				player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));
				player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
				WorldUtil.playTo(player, ModSounds.BREATH, 1.0F, 0.6F);
				Achievements.award(player, "watcher");
			}
			if (d < 7 * 7 || (player.isInWater() && d < 4 * 4)) {
				ServerPlayNetworking.send(player, new WatcherPayload(w.pos.x, w.pos.y, w.pos.z, 0));
				it.remove();
			}
		}
	}

	// ---------------- Utánzó láda ----------------

	/** Az ő ládái közül néhány nem láda. A hely alapján dől el, így az Igazság Lámpása előre is megmutatja. */
	public static boolean isMimic(ServerLevel level, BlockPos pos, BlockEntity be) {
		if (!(be instanceof ChestBlockEntity chest) || chest.getLootTable() == null) return false;
		if (!"herobrine".equals(chest.getLootTable().identifier().getNamespace())) return false;
		if (HauntData.get(level.getServer()).tamedMimics.contains(pos.asLong())) return false;
		long h = pos.asLong() * 0x9E3779B97F4A7C15L ^ level.getSeed();
		return Math.floorMod(h >>> 17, 9) == 0;
	}

	public static InteractionResult onUseBlock(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
		if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer sp) || player.isSpectator()) return InteractionResult.PASS;
		BlockPos pos = hit.getBlockPos();
		if (!isMimic(level, pos, level.getBlockEntity(pos))) return InteractionResult.PASS;
		// Harap.
		level.playSound(null, pos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 1.2F, 0.5F);
		level.playSound(null, pos, SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 1.0F, 0.8F);
		level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, sp.getX(), sp.getY() + 1, sp.getZ(), 4, 0.3, 0.3, 0.3, 0.1);
		Compat.hurt(sp, level.damageSources().magic(), 4.0F);
		Vec3 push = sp.position().subtract(Vec3.atCenterOf(pos)).multiply(1, 0, 1).normalize().scale(0.8);
		sp.setDeltaMovement(push.x, 0.35, push.z);
		sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
		Compat.actionBar(sp, Component.translatable("lurker.herobrine.mimic").withStyle(ChatFormatting.DARK_RED));
		return InteractionResult.FAIL;
	}

	/** Ütés (bal klikk): három találat után megszelídül, és bónuszt köp ki. */
	public static InteractionResult onAttackBlock(Player player, Level world, InteractionHand hand, BlockPos pos, net.minecraft.core.Direction direction) {
		if (!(world instanceof ServerLevel level) || !(player instanceof ServerPlayer sp) || player.isSpectator()) return InteractionResult.PASS;
		if (!isMimic(level, pos, level.getBlockEntity(pos))) return InteractionResult.PASS;
		if (sp.getAttackStrengthScale(0.5F) < 0.9F) return InteractionResult.FAIL;
		sp.resetAttackStrengthTicker();
		int hp = MIMIC_HP.getOrDefault(pos.asLong(), 3) - 1;
		level.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 0.6F + hp * 0.15F);
		level.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.2);
		if (hp > 0) {
			MIMIC_HP.put(pos.asLong(), hp);
			return InteractionResult.FAIL;
		}
		MIMIC_HP.remove(pos.asLong());
		HauntData data = HauntData.get(level.getServer());
		data.tamedMimics.add(pos.asLong());
		data.setDirty();
		level.playSound(null, pos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1.0F, 0.5F);
		level.sendParticles(ParticleTypes.SOUL, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 16, 0.3, 0.3, 0.3, 0.03);
		Entity at = sp;
		ItemStack bonus = switch (sp.getRandom().nextInt(4)) {
			case 0 -> new ItemStack(Items.GOLD_INGOT, 3 + sp.getRandom().nextInt(4));
			case 1 -> new ItemStack(Items.EMERALD, 2 + sp.getRandom().nextInt(3));
			case 2 -> new ItemStack(hu.kriwdi.herobrine.ModItems.LOST_PAGE);
			default -> new ItemStack(Items.DIAMOND);
		};
		net.minecraft.world.entity.item.ItemEntity drop = new net.minecraft.world.entity.item.ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, bonus);
		level.addFreshEntity(drop);
		Achievements.award(sp, "mimic");
		return InteractionResult.FAIL;
	}

	/** Az Igazság Lámpásának: a közeli utánzó ládák listája. */
	public static List<BlockPos> mimicsNear(ServerLevel level, BlockPos center, int radius) {
		List<BlockPos> out = new ArrayList<>();
		for (int cx = (center.getX() - radius) >> 4; cx <= (center.getX() + radius) >> 4; cx++) {
			for (int cz = (center.getZ() - radius) >> 4; cz <= (center.getZ() + radius) >> 4; cz++) {
				if (!level.hasChunk(cx, cz)) continue;
				for (Map.Entry<BlockPos, BlockEntity> e : level.getChunk(cx, cz).getBlockEntities().entrySet()) {
					if (e.getKey().distSqr(center) <= radius * radius && isMimic(level, e.getKey(), e.getValue())) out.add(e.getKey());
				}
			}
		}
		return out;
	}
}

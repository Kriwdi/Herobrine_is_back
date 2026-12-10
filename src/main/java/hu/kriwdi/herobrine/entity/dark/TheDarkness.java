package hu.kriwdi.herobrine.entity.dark;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.darkness.DarkBlocks;
import hu.kriwdi.herobrine.darkness.Darkness;
import hu.kriwdi.herobrine.darkness.PylonBlock;
import hu.kriwdi.herobrine.entity.ModEntities;
import hu.kriwdi.herobrine.haunt.Achievements;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A Sötétség: a végső ellenfél a citadella tróntermében. Három fázis:
 * 1. Láthatatlan nyomás: kioltja a fényeket, a sötétben állókat sebzi. A négy kristályoszlopot fénykristállyal kell újragyújtani.
 * 2. Óriás árnyék: testet ölt; csápokkal csap le, szemével éget, árnyakat hív, és időnként kiolt egy oszlopot.
 * 3. Teljes sötétség: az oszlopok szétporladnak; csak a saját, kézben tartott fényed mutatja meg, és csak akkor sebezhető.
 */
public class TheDarkness extends DarkMonster {
	public static final int PYLON_DIST = 8;
	private final ServerBossEvent bar;
	private BlockPos home;
	private final List<BlockPos> pylons = new ArrayList<>();
	private int phase = 1;
	private int idle;
	private int slamTimer, beamCooldown, summonCooldown = 200, snuffCooldown = 500, pressureCooldown = 100;
	private BlockPos slamAt;
	private long spawnTick = -1;
	private boolean despairUsed;
	private int graspCooldown = 240, tendrilCooldown = 180, waveCooldown = 300, wallCooldown = 400, handCooldown = 120, shadowCooldown = 600;
	private BlockPos tendrilAt;
	private int tendrilTimer;
	private double waveRadius = -1;
	private int ringRadius = 0;
	private final List<BlockPos> walls = new ArrayList<>();
	private final BlockPos[] wisps = new BlockPos[2];

	public TheDarkness(EntityType<? extends Monster> type, Level level) {
		super(type, level);
		this.xpReward = 500;
		this.bar = Compat.bossEvent(Component.translatable("entity.herobrine.the_darkness"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_20);
		this.setPersistenceRequired();
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 1100.0).add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.ATTACK_DAMAGE, 14.0).add(Attributes.ARMOR, 14.0).add(Attributes.FOLLOW_RANGE, 64.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
	}

	@Override
	protected void registerGoals() {
		// A mozgását maga irányítja.
	}

	@Override
	protected boolean hunts() {
		return false;
	}

	public int phase() {
		return phase;
	}

	@Override
	public boolean hurtServer(ServerLevel hurtLevel, DamageSource source, float amount) {
		amount = hu.kriwdi.herobrine.haunt.Coop.lightBearer(hurtLevel, this, source, amount);
		amount = hu.kriwdi.herobrine.haunt.Coop.flank(hurtLevel, this, source, amount);
		return super.hurtServer(hurtLevel, source, amount);
	}

	/** Sebezhető-e most (az ALLOW_DAMAGE eseményből). */
	public boolean vulnerable(DamageSource source) {
		if (source.getEntity() instanceof Player p && p.isCreative()) return true;
		if (phase == 1) return false;
		if (phase >= 3) return !this.isInvisible();
		return true;
	}

	// ---------------- Az aréna ----------------

	private void setupArena(ServerLevel level) {
		if (home == null) home = this.blockPosition().below(6);
		pylons.clear();
		for (BlockPos p : BlockPos.betweenClosed(home.offset(-14, -3, -14), home.offset(14, 6, 14))) {
			if (level.getBlockState(p).is(DarkBlocks.DARK_PYLON)) pylons.add(p.immutable());
		}
		if (pylons.isEmpty()) {
			for (int[] q : new int[][]{{-PYLON_DIST, -PYLON_DIST}, {PYLON_DIST, -PYLON_DIST}, {-PYLON_DIST, PYLON_DIST}, {PYLON_DIST, PYLON_DIST}}) {
				BlockPos base = home.offset(q[0], 0, q[1]);
				level.setBlock(base, DarkBlocks.CHISELED_GLOOMSTONE.defaultBlockState(), Block.UPDATE_ALL);
				level.setBlock(base.above(), DarkBlocks.POLISHED_GLOOMSTONE.defaultBlockState(), Block.UPDATE_ALL);
				BlockPos top = base.above(2);
				level.setBlock(top, DarkBlocks.DARK_PYLON.defaultBlockState(), Block.UPDATE_ALL);
				pylons.add(top);
			}
		}
		// Fázis a világ állapotából (újratöltés után is)
		if (this.getHealth() < this.getMaxHealth() * 0.3F) phase = 3;
		else phase = litCount(level) >= pylons.size() ? 2 : 1;
		this.setInvisible(phase != 2);
	}

	private int litCount(ServerLevel level) {
		int lit = 0;
		for (BlockPos p : pylons) {
			BlockState s = level.getBlockState(p);
			if (s.is(DarkBlocks.DARK_PYLON) && s.getValue(PylonBlock.LIT)) lit++;
		}
		return lit;
	}

	private void setLit(ServerLevel level, BlockPos pos, boolean lit) {
		BlockState s = level.getBlockState(pos);
		if (s.is(DarkBlocks.DARK_PYLON)) level.setBlock(pos, s.setValue(PylonBlock.LIT, lit), Block.UPDATE_ALL);
	}

	/** Egy játékos fénykristállyal újragyújtott egy oszlopot. */
	public static boolean onPylonUse(ServerLevel level, BlockPos pos, ServerPlayer player, ItemStack stack) {
		BlockState s = level.getBlockState(pos);
		if (s.getValue(PylonBlock.LIT)) return false;
		TheDarkness boss = nearest(level, pos);
		if (boss != null && boss.phase == 3) {
			Compat.actionBar(player, Component.translatable("darkness_boss.herobrine.pylon_dead").withStyle(ChatFormatting.DARK_GRAY));
			return false;
		}
		if (!stack.is(DarkBlocks.LIGHT_CRYSTAL)) {
			Compat.actionBar(player, Component.translatable("darkness_boss.herobrine.pylon_needs").withStyle(ChatFormatting.GRAY));
			return false;
		}
		if (!player.isCreative()) stack.shrink(1);
		level.setBlock(pos, s.setValue(PylonBlock.LIT, true), Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5F, 1.4F);
		level.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 30, 0.3, 0.6, 0.3, 0.05);
		if (boss != null) boss.pylonLit(level, player);
		return true;
	}

	private static TheDarkness nearest(ServerLevel level, BlockPos pos) {
		List<TheDarkness> list = level.getEntitiesOfClass(TheDarkness.class, new net.minecraft.world.phys.AABB(pos).inflate(40));
		return list.isEmpty() ? null : list.get(0);
	}

	private void pylonLit(ServerLevel level, ServerPlayer player) {
		int lit = litCount(level);
		if (phase == 1 && lit >= pylons.size()) {
			phase = 2;
			this.setInvisible(false);
			level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 3.0F, 0.5F);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 4, this.getZ(), 200, 2.5, 4, 2.5, 0.05);
			for (ServerPlayer p : nearby(level, 48)) {
				title(p, "darkness_boss.herobrine.phase2", "darkness_boss.herobrine.phase2.sub");
				Achievements.award(p, "let_there_be_light");
			}
		} else if (phase == 1) {
			for (ServerPlayer p : nearby(level, 48)) {
				Compat.actionBar(p, Component.translatable("darkness_boss.herobrine.pylons", lit, pylons.size()).withStyle(ChatFormatting.AQUA));
			}
		}
	}

	private List<ServerPlayer> nearby(ServerLevel level, double r) {
		List<ServerPlayer> out = new ArrayList<>();
		for (ServerPlayer p : level.players()) {
			if (!p.isSpectator() && p.distanceToSqr(this.getX(), this.getY(), this.getZ()) < r * r) out.add(p);
		}
		return out;
	}

	private static void title(ServerPlayer p, String title, String sub) {
		p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable(title).withStyle(ChatFormatting.DARK_PURPLE)));
		p.connection.send(new ClientboundSetSubtitleTextPacket(Component.translatable(sub).withStyle(ChatFormatting.GRAY)));
	}

	/** Tart-e a játékos fényt a kezében (fáklya, lámpás, lélekfény-lámpás...). */
	public static boolean holdsLight(Player p) {
		for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) {
			if (s.is(Darkness.HANDHELD_LIGHTS) || s.getItem() instanceof hu.kriwdi.herobrine.item.SoulLightLanternItem) return true;
			if (s.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock().defaultBlockState().getLightEmission() >= 10) return true;
		}
		return false;
	}

	// ---------------- Tick ----------------

	@Override
	public void tick() {
		this.noPhysics = true;
		super.tick();
		this.setNoGravity(true);
		this.resetFallDistance();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (home == null || this.tickCount % 200 == 0 && pylons.isEmpty()) setupArena(level);
		if (spawnTick < 0) spawnTick = level.getGameTime();
		List<ServerPlayer> near = nearby(level, 48);
		// Boss-sáv
		if (this.tickCount % 10 == 0) {
			Set<ServerPlayer> set = new HashSet<>(near);
			for (ServerPlayer p : List.copyOf(bar.getPlayers())) if (!set.contains(p)) bar.removePlayer(p);
			for (ServerPlayer p : near) bar.addPlayer(p);
			bar.setColor(phase == 1 ? BossEvent.BossBarColor.BLUE : phase == 2 ? BossEvent.BossBarColor.PURPLE : phase == 3 ? BossEvent.BossBarColor.WHITE : BossEvent.BossBarColor.RED);
		}
		if (phase >= 2) tickArena(level, near);
		bar.setProgress(phase == 1 ? Math.max(0.02F, 1F - litCount(level) / (float) Math.max(1, pylons.size())) : this.getHealth() / this.getMaxHealth());
		// Üres aréna: visszaáll
		if (near.isEmpty()) {
			if (++idle > 20 * 60) reset(level);
			drift(level, null);
			return;
		}
		idle = 0;
		ServerPlayer target = closest(near);
		this.setTarget(target);
		if (cooldowns()) return;
		switch (phase) {
			case 1 -> phaseOne(level, near);
			case 2 -> phaseTwo(level, near, target);
			case 3 -> phaseThree(level, near, target);
			default -> phaseFour(level, near, target);
		}
		drift(level, target);
	}

	private boolean cooldowns() {
		if (slamTimer > 0) slamTimer--;
		if (beamCooldown > 0) beamCooldown--;
		if (summonCooldown > 0) summonCooldown--;
		if (snuffCooldown > 0) snuffCooldown--;
		if (pressureCooldown > 0) pressureCooldown--;
		if (phase == 1) {
			if (graspCooldown > 0) graspCooldown--;
			if (tendrilCooldown > 0) tendrilCooldown--;
		}
		return false;
	}

	private ServerPlayer closest(List<ServerPlayer> list) {
		ServerPlayer best = null;
		double d = Double.MAX_VALUE;
		for (ServerPlayer p : list) {
			if (p.isCreative()) continue;
			double dd = p.distanceToSqr(this);
			if (dd < d) {
				d = dd;
				best = p;
			}
		}
		return best;
	}

	/** Lebegés: az 1. fázisban a terem közepe fölött, utána a célpont közelében. */
	private void drift(ServerLevel level, LivingEntity target) {
		Vec3 goal;
		if (phase == 1 || target == null) {
			goal = Vec3.atBottomCenterOf(home).add(Math.sin(this.tickCount * 0.01) * 4, 6 + Math.sin(this.tickCount * 0.03), Math.cos(this.tickCount * 0.01) * 4);
		} else {
			Vec3 away = this.position().subtract(target.position()).multiply(1, 0, 1);
			if (away.lengthSqr() < 0.01) away = new Vec3(1, 0, 0);
			double keep = phase >= 3 ? 2.5 : 7.0;
			goal = target.position().add(away.normalize().scale(keep)).add(0, phase >= 3 ? 0 : 2, 0);
			// Ne hagyja el a termet
			Vec3 c = Vec3.atBottomCenterOf(home);
			Vec3 off = goal.subtract(c);
			if (off.horizontalDistance() > 13) goal = c.add(off.multiply(1, 0, 1).normalize().scale(13)).add(0, goal.y - c.y, 0);
			if (goal.y < home.getY()) goal = new Vec3(goal.x, home.getY(), goal.z);
		}
		Vec3 dir = goal.subtract(this.position());
		double speed = phase >= 3 ? 0.32 : 0.18;
		Vec3 motion = dir.lengthSqr() > 1 ? dir.normalize().scale(speed) : dir.scale(0.1);
		this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(motion.scale(0.4)));
		if (target != null) {
			this.getLookControl().setLookAt(target, 20F, 20F);
			double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
			float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90F;
			this.setYRot(yaw);
			this.yBodyRot = yaw;
			this.yHeadRot = yaw;
		}
	}

	// 1. fázis: láthatatlan nyomás
	private void phaseOne(ServerLevel level, List<ServerPlayer> near) {
		this.setInvisible(true);
		if (this.tickCount % 40 == 0 && !pylons.isEmpty() && litCount(level) >= pylons.size()) {
			pylonLit(level, null);
			return;
		}
		if (pressureCooldown <= 0) {
			pressureCooldown = 40;
			for (ServerPlayer p : near) {
				if (p.isCreative()) continue;
				if (level.getMaxLocalRawBrightness(p.blockPosition()) < 6) {
					Compat.hurt(p, level.damageSources().magic(), 2.0F);
					WorldUtil.playTo(p, ModSounds.WHISPER, 0.8F, 0.6F);
				}
				if (this.random.nextInt(4) == 0) p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
			}
		}
		if (graspCooldown <= 0 && !near.isEmpty()) {
			graspCooldown = 20 * 12;
			ServerPlayer p = near.get(this.random.nextInt(near.size()));
			if (!p.isCreative()) {
				Vec3 pull = Vec3.atBottomCenterOf(home).subtract(p.position()).normalize().scale(1.1);
				p.push(pull.x, 0.3, pull.z);
				Compat.needsSync(p);
				p.addEffect(new MobEffectInstance(Compat.SLOWNESS, 60, 1));
				level.sendParticles(ParticleTypes.SQUID_INK, p.getX(), p.getY() + 1, p.getZ(), 30, 0.3, 0.8, 0.3, 0.02);
				WorldUtil.playTo(p, ModSounds.WHISPER, 1.0F, 0.5F);
			}
		}
		tickTendrils(level, near);
		if (snuffCooldown <= 0) {
			snuffCooldown = 90;
			for (ServerPlayer p : near) snuffLights(level, p.blockPosition(), 7, 2);
		}
	}

	/** Kiolt néhány fényforrást a játékos körül (a kristályoszlopokat nem). */
	private void snuffLights(ServerLevel level, BlockPos around, int r, int max) {
		int done = 0;
		for (BlockPos p : BlockPos.betweenClosed(around.offset(-r, -3, -r), around.offset(r, 4, r))) {
			BlockState s = level.getBlockState(p);
			if (s.getLightEmission() <= 0 || s.is(DarkBlocks.DARK_PYLON) || s.is(DarkBlocks.THRONE_SEAL)) continue;
			float hard = s.getDestroySpeed(level, p);
			if (hard < 0 || hard > 5) continue;
			level.destroyBlock(p, true);
			level.sendParticles(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 10, 0.2, 0.2, 0.2, 0.01);
			level.playSound(null, p, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.8F, 0.6F);
			if (++done >= max) return;
		}
	}

	// 2. fázis: az óriás árnyék
	private void phaseTwo(ServerLevel level, List<ServerPlayer> near, ServerPlayer target) {
		this.setInvisible(false);
		if (target == null) return;
		// Ha egy oszlop kialudt, a Sötétség gyógyul
		int lit = litCount(level);
		if (lit < pylons.size() && this.tickCount % 20 == 0) {
			this.heal(3.0F);
			level.sendParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 4, this.getZ(), 12, 1.5, 2, 1.5, 0.02);
		}
		// Csapás: előbb jelzi a helyet, aztán lecsap
		if (slamAt != null && slamTimer <= 0) {
			level.sendParticles(ParticleTypes.EXPLOSION, slamAt.getX() + 0.5, slamAt.getY() + 0.5, slamAt.getZ() + 0.5, 6, 1.5, 0.2, 1.5, 0);
			level.playSound(null, slamAt, Compat.EXPLODE, SoundSource.HOSTILE, 1.5F, 0.5F);
			for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(slamAt).inflate(3.5, 2, 3.5), p -> !p.isCreative() && !p.isSpectator())) {
				Compat.hurt(p, level.damageSources().mobAttack(this), 12.0F);
				p.push(0, 0.9, 0);
				Compat.needsSync(p);
			}
			slamAt = null;
			beamCooldown = Math.max(beamCooldown, 30);
		} else if (slamAt == null && this.tickCount % 120 == 0) {
			slamAt = target.blockPosition();
			slamTimer = 25;
			Compat.swing(this);
			level.playSound(null, this.blockPosition(), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 2.0F, 0.5F);
		}
		if (slamAt != null && this.tickCount % 3 == 0) {
			level.sendParticles(ParticleTypes.SCULK_SOUL, slamAt.getX() + 0.5, slamAt.getY() + 0.2, slamAt.getZ() + 0.5, 8, 1.5, 0.05, 1.5, 0.0);
		}
		// Szemsugár
		if (beamCooldown <= 0 && this.hasLineOfSight(target)) {
			beamCooldown = 70;
			Vec3 from = this.getEyePosition(), to = target.getEyePosition();
			Vec3 step = to.subtract(from).scale(1 / 20.0);
			for (int i = 0; i < 20; i++) {
				Vec3 at = from.add(step.scale(i));
				level.sendParticles(ParticleTypes.WITCH, at.x, at.y, at.z, 2, 0.05, 0.05, 0.05, 0.0);
			}
			Compat.hurt(target, level.damageSources().indirectMagic(this, this), 6.0F);
			target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
			level.playSound(null, target.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 0.8F, 1.4F);
		}
		// Árnyak hívása
		if (summonCooldown <= 0) {
			summonCooldown = 20 * 20;
			summon(level, ModEntities.SHADOW_WOLF, 2, target);
			summon(level, ModEntities.ECHO, 1, target);
		}
		// Kiolt egy égő oszlopot: a kristály kiesik belőle
		if (snuffCooldown <= 0) {
			snuffCooldown = 20 * 25;
			List<BlockPos> order = new ArrayList<>(pylons);
			java.util.Collections.shuffle(order, new java.util.Random(this.random.nextLong()));
			for (BlockPos p : order) {
				BlockState s = level.getBlockState(p);
				if (s.is(DarkBlocks.DARK_PYLON) && s.getValue(PylonBlock.LIT)) {
					setLit(level, p, false);
					ItemEntity crystal = new ItemEntity(level, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, new ItemStack(DarkBlocks.LIGHT_CRYSTAL));
					crystal.setDeltaMovement((this.random.nextDouble() - 0.5) * 0.3, 0.3, (this.random.nextDouble() - 0.5) * 0.3);
					level.addFreshEntity(crystal);
					level.playSound(null, p, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5F, 0.6F);
					for (ServerPlayer pl : near) Compat.actionBar(pl, Component.translatable("darkness_boss.herobrine.snuffed").withStyle(ChatFormatting.DARK_PURPLE));
					break;
				}
			}
		}
		// Közelharc
		if (this.distanceToSqr(target) < 16 && this.tickCount % 25 == 0) {
			Compat.swing(this);
			Compat.meleeHit(this, target);
		}
		if (this.getHealth() <= this.getMaxHealth() * 0.3F) enterPhaseThree(level, near);
	}

	/** Csápok törnek fel a padlóból: előbb jelzés a célpont lába alatt, aztán lecsapnak. */
	private void tickTendrils(ServerLevel level, List<ServerPlayer> near) {
		if (tendrilAt != null) {
			tendrilTimer--;
			level.sendParticles(ParticleTypes.SCULK_SOUL, tendrilAt.getX() + 0.5, tendrilAt.getY() + 0.1, tendrilAt.getZ() + 0.5, 3, 0.6, 0.0, 0.6, 0.0);
			if (tendrilTimer <= 0) {
				for (int h = 0; h < 4; h++) level.sendParticles(ParticleTypes.SQUID_INK, tendrilAt.getX() + 0.5, tendrilAt.getY() + h, tendrilAt.getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.02);
				for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(tendrilAt).inflate(1.6, 2, 1.6), p -> !p.isCreative() && !p.isSpectator())) {
					Compat.hurt(p, level.damageSources().mobAttack(this), phase == 1 ? 5.0F : 8.0F);
					p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20, 1));
				}
				level.playSound(null, tendrilAt, SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.HOSTILE, 1.2F, 0.7F);
				tendrilAt = null;
			}
			return;
		}
		if (tendrilCooldown <= 0 && !near.isEmpty()) {
			tendrilCooldown = phase == 1 ? 20 * 9 : 20 * 6;
			ServerPlayer p = near.get(this.random.nextInt(near.size()));
			if (!p.isCreative()) {
				tendrilAt = p.blockPosition();
				tendrilTimer = 22;
			}
		}
	}

	/** A változó aréna (2. fázistól): közelednek a falak, vándorló fények, árnyékhullám, a saját árnyékod. */
	private void tickArena(ServerLevel level, List<ServerPlayer> near) {
		if (graspCooldown > 0) graspCooldown--;
		if (tendrilCooldown > 0) tendrilCooldown--;
		if (waveCooldown > 0) waveCooldown--;
		if (wallCooldown > 0) wallCooldown--;
		if (handCooldown > 0) handCooldown--;
		if (shadowCooldown > 0) shadowCooldown--;
		tickTendrils(level, near);
		// Közeledő falak: a terem egyre szűkül (15 → 9)
		if (wallCooldown <= 0) {
			wallCooldown = 20 * 20;
			int next = ringRadius == 0 ? 15 : Math.max(9, ringRadius - 2);
			if (next != ringRadius) {
				clearWalls(level);
				ringRadius = next;
				for (int dx = -ringRadius - 1; dx <= ringRadius + 1; dx++) {
					for (int dz = -ringRadius - 1; dz <= ringRadius + 1; dz++) {
						double d = Math.sqrt(dx * dx + dz * dz);
						if (Math.abs(d - ringRadius) > 0.5) continue;
						for (int h = 0; h < 4; h++) {
							BlockPos p = home.offset(dx, h, dz);
							if (level.getBlockState(p).isAir()) {
								level.setBlock(p, DarkBlocks.UMBRAL_OBSIDIAN.defaultBlockState(), Block.UPDATE_ALL);
								walls.add(p.immutable());
							}
						}
					}
				}
				level.playSound(null, home, SoundEvents.PISTON_EXTEND, SoundSource.HOSTILE, 2.0F, 0.4F);
				for (ServerPlayer p : near) Compat.actionBar(p, Component.translatable("darkness_boss.herobrine.walls").withStyle(ChatFormatting.DARK_GRAY));
			}
		}
		// Vándorló fények: két fénypont köröz a teremben
		for (int i = 0; i < 2; i++) {
			if (this.tickCount % 10 != 0) break;
			double a = this.tickCount * 0.02 + i * Math.PI;
			BlockPos at = home.offset((int) Math.round(Math.cos(a) * 6), 2 + i, (int) Math.round(Math.sin(a) * 6));
			if (wisps[i] != null && !wisps[i].equals(at) && level.getBlockState(wisps[i]).is(net.minecraft.world.level.block.Blocks.LIGHT)) {
				level.setBlock(wisps[i], net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
			if (phase == 2 && level.getBlockState(at).isAir()) {
				level.setBlock(at, net.minecraft.world.level.block.Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 12), Block.UPDATE_ALL);
				wisps[i] = at;
				level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 2, 0.1, 0.1, 0.1, 0.0);
			} else {
				wisps[i] = null;
			}
		}
		// Árnyékhullám: a padlón táguló gyűrű; aki a földön áll, azt eléri – ugorj!
		if (waveRadius >= 0) {
			waveRadius += 0.6;
			for (int k = 0; k < 24; k++) {
				double a = k * Math.PI / 12;
				level.sendParticles(ParticleTypes.SQUID_INK, home.getX() + 0.5 + Math.cos(a) * waveRadius, home.getY() + 0.2, home.getZ() + 0.5 + Math.sin(a) * waveRadius, 1, 0, 0, 0, 0);
			}
			for (ServerPlayer p : near) {
				if (p.isCreative() || !p.onGround()) continue;
				double d = Math.sqrt(p.distanceToSqr(home.getX() + 0.5, p.getY(), home.getZ() + 0.5));
				if (Math.abs(d - waveRadius) < 0.8) {
					Compat.hurt(p, level.damageSources().mobAttack(this), 7.0F);
					p.push(0, 0.6, 0);
					Compat.needsSync(p);
				}
			}
			if (waveRadius > 16) waveRadius = -1;
		} else if (waveCooldown <= 0 && phase >= 2) {
			waveCooldown = 20 * 15;
			waveRadius = 0;
			level.playSound(null, home, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 2.0F, 0.6F);
		}
		// A saját árnyékod: egy Visszhang kel életre a célpont mögött
		if (shadowCooldown <= 0 && phase >= 2 && !near.isEmpty()) {
			shadowCooldown = 20 * 30;
			ServerPlayer p = near.get(this.random.nextInt(near.size()));
			if (!p.isCreative()) {
				summon(level, ModEntities.ECHO, 1, p);
				Compat.actionBar(p, Component.translatable("darkness_boss.herobrine.your_shadow").withStyle(ChatFormatting.DARK_PURPLE));
			}
		}
		// Láthatatlan kezek (3. fázistól): a sötétből jövő ütések
		if (phase >= 3 && handCooldown <= 0 && !near.isEmpty()) {
			handCooldown = 20 * 6;
			ServerPlayer p = near.get(this.random.nextInt(near.size()));
			if (!p.isCreative()) {
				Vec3 dir = new Vec3(this.random.nextDouble() - 0.5, 0, this.random.nextDouble() - 0.5).normalize().scale(0.8);
				p.push(dir.x, 0.25, dir.z);
				Compat.needsSync(p);
				Compat.hurt(p, level.damageSources().magic(), 3.0F);
				WorldUtil.playTo(p, ModSounds.BREATH, 1.0F, 0.6F);
			}
		}
	}

	private void clearWalls(ServerLevel level) {
		for (BlockPos p : walls) {
			if (level.getBlockState(p).is(DarkBlocks.UMBRAL_OBSIDIAN)) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		walls.clear();
	}

	private void clearExtras(ServerLevel level) {
		clearWalls(level);
		ringRadius = 0;
		for (int i = 0; i < 2; i++) {
			if (wisps[i] != null && level.getBlockState(wisps[i]).is(net.minecraft.world.level.block.Blocks.LIGHT)) {
				level.setBlock(wisps[i], net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
			wisps[i] = null;
		}
	}

	/** A rejtett 4. fázis: ha túl könnyen ment (8 percen belül), a Sötétség nem hal meg – kétségbeesés jön. */
	public boolean tryDespair() {
		if (despairUsed || phase < 3 || !(this.level() instanceof ServerLevel level)) return false;
		if (level.getGameTime() - spawnTick > 20L * 60 * 8) return false;
		despairUsed = true;
		phase = 4;
		this.setHealth(this.getMaxHealth() * 0.25F);
		this.setInvisible(true);
		for (ServerPlayer p : nearby(level, 48)) {
			title(p, "darkness_boss.herobrine.phase4", "darkness_boss.herobrine.phase4.sub");
			p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 200, 0));
		}
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_ROAR, SoundSource.HOSTILE, 3.0F, 0.3F);
		return true;
	}

	/** 4. fázis: Kétségbeesés. A kép elsötétül, csak a szívverésed hallod; a Sötétség csak egy-egy villanásra látszik. */
	private void phaseFour(ServerLevel level, List<ServerPlayer> near, ServerPlayer target) {
		boolean flash = this.tickCount % 60 < 15;
		this.setInvisible(!flash);
		for (ServerPlayer p : near) {
			if (p.isCreative()) continue;
			p.addEffect(new MobEffectInstance(Compat.SLOWNESS, 40, 0, false, false));
			if (this.tickCount % 24 == 0) WorldUtil.playTo(p, ModSounds.HEARTBEAT, 1.2F, 0.8F + (1F - this.getHealth() / this.getMaxHealth()) * 0.6F);
		}
		if (target != null && this.distanceToSqr(target) < 12 && this.tickCount % 16 == 0) {
			Compat.swing(this);
			Compat.meleeHit(this, target);
		}
		if (target != null && summonCooldown <= 0) {
			summonCooldown = 20 * 20;
			summon(level, ModEntities.LIGHT_EATER, 1, target);
		}
	}

	private void enterPhaseThree(ServerLevel level, List<ServerPlayer> near) {
		phase = 3;
		for (BlockPos p : pylons) {
			setLit(level, p, false);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 30, 0.4, 0.6, 0.4, 0.02);
		}
		level.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 3.0F, 0.4F);
		snuffLights(level, home.above(4), 15, 64);
		for (ServerPlayer p : near) title(p, "darkness_boss.herobrine.phase3", "darkness_boss.herobrine.phase3.sub");
	}

	// 3. fázis: teljes sötétség, csak a saját fényed
	private void phaseThree(ServerLevel level, List<ServerPlayer> near, ServerPlayer target) {
		boolean seen = false;
		for (ServerPlayer p : near) {
			boolean light = holdsLight(p);
			if (light && p.distanceToSqr(this) < 9 * 9) seen = true;
			if (!light && !p.isCreative()) {
				p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false));
				if (this.tickCount % 40 == 0) Compat.hurt(p, level.damageSources().magic(), 1.0F);
			}
		}
		this.setInvisible(!seen);
		if (target != null && this.distanceToSqr(target) < 12 && this.tickCount % 18 == 0) {
			Compat.swing(this);
			Compat.meleeHit(this, target);
		}
		if (target != null && summonCooldown <= 0) {
			summonCooldown = 20 * 30;
			summon(level, ModEntities.LIGHT_EATER, 1, target);
		}
	}

	private void summon(ServerLevel level, EntityType<? extends Mob> type, int count, LivingEntity target) {
		if (level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(24), m -> m.getType() == type).size() >= 4) return;
		for (int i = 0; i < count; i++) {
			Mob mob = Compat.create(type, level);
			if (mob == null) continue;
			double a = this.random.nextDouble() * Math.PI * 2;
			Compat.snap(mob, home.getX() + 0.5 + Math.cos(a) * 6, home.getY(), home.getZ() + 0.5 + Math.sin(a) * 6, this.random.nextFloat() * 360F, 0F);
			mob.setTarget(target);
			level.addFreshEntity(mob);
			level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 15, 0.3, 0.6, 0.3, 0.02);
		}
	}

	private void reset(ServerLevel level) {
		idle = 0;
		clearExtras(level);
		hu.kriwdi.herobrine.block.TrophyBlock.award(level, this.position(), 80.0, hu.kriwdi.herobrine.ModItems.DARKNESS_TROPHY, "entity.herobrine.the_darkness");
		hu.kriwdi.herobrine.haunt.Epilogue.play(level, this.position());
		despairUsed = false;
		spawnTick = level.getGameTime();
		this.setHealth(this.getMaxHealth());
		for (BlockPos p : pylons) setLit(level, p, false);
		phase = 1;
		slamAt = null;
		this.setInvisible(true);
	}

	// ---------------- Vég ----------------

	@Override
	public void die(DamageSource source) {
		super.die(source);
		bar.removeAllPlayers();
		if (!(this.level() instanceof ServerLevel level)) return;
		clearExtras(level);
		level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 4, this.getZ(), 300, 3, 5, 3, 0.15);
		level.playSound(null, this.blockPosition(), ModSounds.BOSS_DEATH, SoundSource.HOSTILE, 3.0F, 0.6F);
		for (ServerPlayer p : nearby(level, 64)) {
			Achievements.award(p, "darkness_conquered");
			if (holdsLight(p)) Achievements.award(p, "only_your_own_light");
			if (despairUsed) Achievements.award(p, "beyond_despair");
			HauntData.get(level.getServer()).player(p.getUUID()).found.add("darkness_conquered");
			title(p, "darkness_boss.herobrine.defeated", "darkness_boss.herobrine.defeated.sub");
		}
		HauntData.get(level.getServer()).setDirty();
		// A terem kivilágosodik
		if (home != null) {
			for (BlockPos p : pylons) setLit(level, p, true);
		}
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		bar.removeAllPlayers();
		super.remove(reason);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return phase == 1 ? ModSounds.WHISPER : ModSounds.BOSS_GROWL;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.BOSS_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.BOSS_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F;
	}

	/** A trónterem pecsétje: a nyolc őrző-pecséttel nyílik, és felébreszti a Sötétséget. */
	public static void openThrone(ServerLevel level, BlockPos clicked, ServerPlayer player) {
		List<net.minecraft.world.item.Item> sigils = DarkBlocks.SIGILS;
		int have = 0;
		for (net.minecraft.world.item.Item s : sigils) if (player.getInventory().contains(new ItemStack(s))) have++;
		if (have < sigils.size() && !player.isCreative()) {
			Compat.actionBar(player, Component.translatable("darkness_boss.herobrine.seal_needs", have, sigils.size()).withStyle(ChatFormatting.DARK_PURPLE));
			WorldUtil.playTo(player, ModSounds.RUMBLE, 0.6F, 0.5F);
			return;
		}
		if (!player.isCreative()) {
			for (net.minecraft.world.item.Item s : sigils) {
				for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
					ItemStack st = player.getInventory().getItem(i);
					if (st.is(s)) {
						st.shrink(1);
						break;
					}
				}
			}
		}
		// A pecsét összes blokkja eltűnik
		List<BlockPos> seal = new ArrayList<>();
		java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
		Set<BlockPos> seen = new HashSet<>();
		queue.add(clicked);
		seen.add(clicked);
		while (!queue.isEmpty() && seal.size() < 400) {
			BlockPos p = queue.poll();
			if (!level.getBlockState(p).is(DarkBlocks.THRONE_SEAL)) continue;
			seal.add(p);
			for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
				BlockPos n = p.relative(d);
				if (seen.add(n)) queue.add(n);
			}
		}
		int minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
		long sx = 0;
		for (BlockPos p : seal) {
			level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.05);
			minY = Math.min(minY, p.getY());
			minZ = Math.min(minZ, p.getZ());
			sx += p.getX();
		}
		level.playSound(null, clicked, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 2.0F, 0.5F);
		for (ServerPlayer p : level.players()) {
			if (p.distanceToSqr(clicked.getX(), clicked.getY(), clicked.getZ()) < 64 * 64) {
				Achievements.award(p, "throne_opened");
				title(p, "darkness_boss.herobrine.awakens", "darkness_boss.herobrine.awakens.sub");
			}
		}
		if (seal.isEmpty()) return;
		// A trónterem közepe: a kapu belső síkjától 15 blokkra északra (a citadella tervrajza szerint)
		BlockPos center = new BlockPos((int) Math.floorDiv(sx, (long) seal.size()), minY, minZ - (hu.kriwdi.herobrine.world.feature.darkness.Blueprints.CITADEL_KEEP - 1));
		if (!level.getEntitiesOfClass(TheDarkness.class, new net.minecraft.world.phys.AABB(center).inflate(32)).isEmpty()) return;
		TheDarkness boss = Compat.create(ModEntities.THE_DARKNESS, level);
		if (boss == null) return;
		boss.home = center;
		// Erősség: egyjátékosban kb. 1100 életerő, minden további játékos +60%
		int players = 0;
		for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.distanceToSqr(center.getX(), center.getY(), center.getZ()) < 96 * 96) players++;
		players = Math.max(1, players);
		double health = 1100.0 * (1.0 + 0.6 * (players - 1));
		var maxHealth = boss.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null) maxHealth.setBaseValue(health);
		var damage = boss.getAttribute(Attributes.ATTACK_DAMAGE);
		if (damage != null) damage.setBaseValue(14.0 * (1.0 + 0.15 * (players - 1)));
		boss.setHealth((float) health);
		Compat.snap(boss, center.getX() + 0.5, center.getY() + 6, center.getZ() + 0.5, 180F, 0F);
		level.addFreshEntity(boss);
		boss.setupArena(level);
	}
}

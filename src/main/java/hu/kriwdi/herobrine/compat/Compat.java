package hu.kriwdi.herobrine.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

/**
 * Verziófüggő hívások egy helyen (Minecraft 26.x változat).
 * Az új kód ezen keresztül hívja a játékot, így ugyanaz a forrás fut 1.21.1-en és 26.x-en is.
 */
public final class Compat {
	public static final Holder<MobEffect> SLOWNESS = MobEffects.SLOWNESS;
	public static final Holder<MobEffect> SPEED = MobEffects.SPEED;
	public static final Holder<MobEffect> STRENGTH = MobEffects.STRENGTH;
	public static final Holder<MobEffect> RESISTANCE = MobEffects.RESISTANCE;
	public static final Holder<MobEffect> MINING_FATIGUE = MobEffects.MINING_FATIGUE;
	public static final Holder<MobEffect> NAUSEA = MobEffects.NAUSEA;
	public static final Holder<MobEffect> JUMP_BOOST = MobEffects.JUMP_BOOST;
	public static final Holder<MobEffect> INSTANT_DAMAGE = MobEffects.INSTANT_DAMAGE;

	public static final SoundEvent SHIELD_BREAK = SoundEvents.SHIELD_BREAK.value();
	public static final SoundEvent EXPLODE = SoundEvents.GENERIC_EXPLODE.value();

	public static final BlockState CHAIN = net.minecraft.world.level.block.Blocks.IRON_CHAIN.defaultBlockState();

	/** Nyíl kilövése egy pontból (csapdák). */
	public static void shootArrow(ServerLevel level, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 dir,
								  float speed, float inaccuracy, double damage) {
		var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(level, from.x, from.y, from.z,
				new ItemStack(net.minecraft.world.item.Items.ARROW), null);
		arrow.shoot(dir.x, dir.y, dir.z, speed, inaccuracy);
		arrow.setBaseDamage(damage);
		arrow.pickup = net.minecraft.world.entity.projectile.arrow.AbstractArrow.Pickup.DISALLOWED;
		level.addFreshEntity(arrow);
	}

	public static net.minecraft.world.entity.LightningBolt lightning(ServerLevel level) {
		return net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
	}

	/**
	 * A mod saját villáma, a "lightning" beállítás szerint: "off" esetén nincs villám, "harmless" esetén csak
	 * látvány (nem gyújt, nem sebez). Igazzal tér vissza, ha villám csapott le.
	 */
	public static boolean strike(ServerLevel level, double x, double y, double z, boolean visualOnly) {
		String mode = hu.kriwdi.herobrine.config.HerobrineConfig.get().lightning;
		if ("off".equals(mode)) return false;
		net.minecraft.world.entity.LightningBolt bolt = lightning(level);
		if (bolt == null) return false;
		snap(bolt, x, y, z, 0F, 0F);
		if (visualOnly || "harmless".equals(mode)) bolt.setVisualOnly(true);
		level.addFreshEntity(bolt);
		return true;
	}

	public static void shootWitherSkull(ServerLevel level, LivingEntity owner, net.minecraft.world.phys.Vec3 dir, boolean dangerous) {
		var skull = new net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull(level, owner, dir);
		skull.setPos(owner.getX(), owner.getEyeY(), owner.getZ());
		skull.setDangerous(dangerous);
		level.addFreshEntity(skull);
	}

	/** Részecskék csak egy játékosnak. */
	public static <T extends net.minecraft.core.particles.ParticleOptions> void particlesTo(ServerLevel level, ServerPlayer player, T type,
			double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
		level.sendParticles(player, type, false, false, x, y, z, count, dx, dy, dz, speed);
	}

	public static void shootSmallFireball(ServerLevel level, LivingEntity owner, net.minecraft.world.phys.Vec3 dir) {
		var ball = new net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball(level, owner, dir.normalize());
		ball.setPos(owner.getX(), owner.getY(0.5) + 0.5, owner.getZ());
		level.addFreshEntity(ball);
	}

	/** Csontváz ló a lovasnak (a lovas irányítja). */
	public static boolean mountSkeletonHorse(ServerLevel level, Mob rider) {
		Entity entity = create(net.minecraft.world.entity.EntityTypes.SKELETON_HORSE, level);
		if (!(entity instanceof net.minecraft.world.entity.animal.equine.AbstractHorse horse)) return false;
		horse.snapTo(rider.getX(), rider.getY(), rider.getZ(), rider.getYRot(), 0F);
		horse.setTamed(true);
		horse.setPersistenceRequired();
		if (!level.addFreshEntity(horse)) return false;
		return rider.startRiding(horse, true, false);
	}

	/** Játékost célzó cél, ami a kiengesztelt játékost békén hagyja. */
	public static net.minecraft.world.entity.ai.goal.Goal playerTarget(Mob mob, int interval, boolean mustSee) {
		return new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(mob, net.minecraft.world.entity.player.Player.class,
				interval, mustSee, false, (target, lvl) -> hu.kriwdi.herobrine.haunt.Appeasement.NOT_APPEASED.test(target));
	}

	public static net.minecraft.core.particles.ParticleOptions redDust() {
		return new net.minecraft.core.particles.DustParticleOptions(0x8A0303, 1.4F);
	}

	public static int selectedSlot(net.minecraft.world.entity.player.Player player) {
		return player.getInventory().getSelectedSlot();
	}

	/** Tábla szövege (elöl), viaszolva. */
	public static void writeSign(ServerLevel level, BlockPos pos, Component[] lines) {
		if (level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign) {
			var text = net.minecraft.world.level.block.entity.SignText.EMPTY.asMutable();
			for (int i = 0; i < Math.min(4, lines.length); i++) text.setLine(i, lines[i]);
			sign.setText(text.asImmutable(), net.minecraft.world.level.block.entity.SignTextSlot.FRONT);
			sign.setWaxed(true);
		}
	}

	public static <T extends Entity> T create(EntityType<T> type, ServerLevel level) {
		return type.create(level, EntitySpawnReason.EVENT);
	}

	public static <T extends Entity> T createForStructure(EntityType<T> type, ServerLevel level) {
		return type.create(level, EntitySpawnReason.STRUCTURE);
	}

	public static void finalizeSpawn(Mob mob, ServerLevel level, boolean structure) {
		mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()),
				structure ? EntitySpawnReason.STRUCTURE : EntitySpawnReason.EVENT, null);
	}

	public static void snap(Entity entity, double x, double y, double z, float yaw, float pitch) {
		entity.snapTo(x, y, z, yaw, pitch);
	}

	public static boolean hurt(Entity entity, DamageSource source, float amount) {
		return entity.level() instanceof ServerLevel level && entity.hurtServer(level, source, amount);
	}

	public static boolean meleeHit(Mob attacker, Entity target) {
		return attacker.level() instanceof ServerLevel level && attacker.doHurtTarget(level, target);
	}

	public static void swing(LivingEntity entity) {
		entity.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
	}

	public static void drop(Entity at, ItemStack stack) {
		if (at.level() instanceof ServerLevel level) {
			at.spawnAtLocation(level, stack);
		}
	}

	public static EntityType<?> vanillaEntity(String id) {
		return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(id));
	}

	public static Block vanillaBlock(String id) {
		return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(id));
	}

	public static void actionBar(ServerPlayer player, Component message) {
		player.sendOverlayMessage(message);
	}

	public static boolean isDark(Level level) {
		return level.isDarkOutside();
	}

	public static long dayTime(ServerLevel level) {
		return level.getOverworldClockTime();
	}

	/**
	 * A világidő beállítása ABSZOLÚT értékre (a napszámláló megmarad). A /time set 26.x-ben a teljes
	 * tick-számot írja felül, ezért soha nem szabad neki a 24000-es maradékot adni: az a 0. napra ugrana vissza
	 * (holdfázis, napszámlálás, napfogyatkozás és a természetes kísértés kezdőnapja mind elromlana).
	 */
	public static void setDayTime(ServerLevel level, long absoluteTime) {
		long time = Math.max(0L, Math.min(Integer.MAX_VALUE, absoluteTime));
		net.minecraft.server.MinecraftServer server = level.getServer();
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set " + time);
	}

	public static int minY(Level level) {
		return level.getMinY();
	}

	public static boolean solid(Level level, BlockPos pos, BlockState state) {
		return state.isSolidRender();
	}

	/** A mod egy enchantjának szintje a tárgyon (0, ha nincs). */
	public static int enchantLevel(net.minecraft.world.level.Level level, String id, ItemStack stack) {
		if (stack.isEmpty()) return 0;
		var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT, hu.kriwdi.herobrine.HerobrineMod.id(id));
		return level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(key)
				.map(h -> net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(h, stack)).orElse(0);
	}

	public static Set<String> tags(Entity entity) {
		return entity.entityTags();
	}

	public static void needsSync(Entity entity) {
		entity.needsSync = true;
	}

	/** Boss-csík (26.x-ben a konstruktor UUID-t is kér). */
	public static net.minecraft.server.level.ServerBossEvent bossEvent(Component name, net.minecraft.world.BossEvent.BossBarColor color,
			net.minecraft.world.BossEvent.BossBarOverlay overlay) {
		return new net.minecraft.server.level.ServerBossEvent(java.util.UUID.randomUUID(), name, color, overlay);
	}

	private Compat() {
	}

	// ---------------- Hamis tablista-bejegyzés ----------------

	/** Egy nem létező játékost mutat a tablistán (csak ennek a játékosnak). */
	public static void fakeTab(ServerPlayer to, java.util.UUID id, String name, boolean add) {
		if (!add) {
			to.connection.send(new net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket(java.util.List.of(id)));
			return;
		}
		var actions = java.util.EnumSet.of(
				net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.ADD_PLAYER,
				net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LISTED,
				net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY,
				net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE);
		var packet = new net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket(actions, java.util.List.of());
		var entry = new net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry(id,
				new com.mojang.authlib.GameProfile(id, name), true, 0, net.minecraft.world.level.GameType.SURVIVAL, null, true, 0, null);
		try {
			java.lang.reflect.Field field = net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.class.getDeclaredField("entries");
			field.setAccessible(true);
			field.set(packet, java.util.List.of(entry));
		} catch (ReflectiveOperationException | RuntimeException e) {
			return;
		}
		to.connection.send(packet);
	}

	/** Teljes, átlátszatlan blokk-e (világgenerálás közben is). */
	public static boolean solidRender(net.minecraft.world.level.BlockGetter getter, BlockPos pos, BlockState state) {
		return state.isSolidRender();
	}

	// ---------------- Tárgy-adatok, cooldown ----------------

	public static int customInt(ItemStack stack, String key) {
		return stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getIntOr(key, 0);
	}

	public static void setCustomInt(ItemStack stack, String key, int value) {
		net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(key, value));
	}

	public static boolean onCooldown(net.minecraft.world.entity.player.Player player, ItemStack stack) {
		return player.getCooldowns().isOnCooldown(stack);
	}

	public static void cooldown(net.minecraft.world.entity.player.Player player, ItemStack stack, int ticks) {
		player.getCooldowns().addCooldown(stack, ticks);
	}

	public static net.minecraft.core.Direction nearestDirection(double x, double y, double z) {
		return net.minecraft.core.Direction.getApproximateNearest(x, y, z);
	}

	public static String tagString(net.minecraft.nbt.CompoundTag tag, String key) {
		return tag.getStringOr(key, "");
	}

	public static int tagInt(net.minecraft.nbt.CompoundTag tag, String key) {
		return tag.getIntOr(key, 0);
	}

	public static ItemStack smelt(ServerLevel level, ItemStack stack) {
		net.minecraft.world.item.crafting.SingleRecipeInput input = new net.minecraft.world.item.crafting.SingleRecipeInput(stack);
		return level.recipeAccess().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, input, level)
				.map(holder -> holder.value().assemble(input)).orElse(ItemStack.EMPTY);
	}

	/** A pozíciót tartalmazó struktúrák azonosítói ("névtér:név"). */
	public static java.util.Set<String> structuresAt(ServerLevel level, BlockPos pos) {
		java.util.Set<String> ids = new java.util.HashSet<>();
		var registry = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
		for (net.minecraft.world.level.levelgen.structure.Structure structure : level.structureManager().getAllStructuresAt(pos).keySet()) {
			if (!level.structureManager().getStructureAt(pos, structure).isValid()) continue;
			var key = registry.getKey(structure);
			if (key != null) ids.add(key.toString());
		}
		return ids;
	}

	public static void teleport(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw, float pitch) {
		player.teleportTo(level, x, y, z, java.util.Set.of(), yaw, pitch, true);
	}

	public static final net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> DARKNESS_DAMAGE =
			net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, hu.kriwdi.herobrine.HerobrineMod.id("darkness"));

	public static DamageSource darknessDamage(ServerLevel level) {
		return new DamageSource(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE).getOrThrow(DARKNESS_DAMAGE));
	}

	public static String dimId(net.minecraft.world.level.Level level) {
		return level.dimension().identifier().toString();
	}

	public static BlockPos spawnPos(ServerLevel level) {
		return level.getRespawnData().pos();
	}

	public static String keyPath(net.minecraft.resources.ResourceKey<?> key) {
		return key.identifier().getPath();
	}
}

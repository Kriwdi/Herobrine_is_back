package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.block.HerobrineStatueBlock;
import hu.kriwdi.herobrine.block.ModBlocks;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Szertartások a rituális asztalon: dobd rá a hozzávalókat, majd kattints az asztalra egy lélekkristállyal (elfogy).
 * Ugyanitt: a Herobrine-szobrok feje néha a közeli játékos felé fordul.
 */
public final class Rituals {
	public record Ritual(String id, Map<Item, Integer> inputs, BiConsumer<ServerLevel, BlockPos> result, int players) {
	}

	public static final List<Ritual> ALL = new ArrayList<>();

	static {
		add("holy_arrows", Map.of(Items.ARROW, 16), (level, pos) -> drop(level, pos, new ItemStack(ModItems.HOLY_ARROW, 16)));
		add("soul_elixir", Map.of(Items.GLASS_BOTTLE, 3, Items.GLOWSTONE_DUST, 1), (level, pos) -> drop(level, pos, new ItemStack(ModItems.SOUL_ELIXIR, 3)));
		add("blessed_sword", Map.of(Items.IRON_SWORD, 1, Items.GOLD_INGOT, 2), (level, pos) -> drop(level, pos, new ItemStack(ModItems.BLESSED_SWORD)));
		add("blessed_candles", Map.of(Items.CANDLE, 4), (level, pos) -> drop(level, pos, new ItemStack(ModItems.BLESSED_CANDLE, 4)));
		add("purify", Map.of(Items.ROTTEN_FLESH, 16), (level, pos) -> drop(level, pos, new ItemStack(ModItems.SOUL_CRYSTAL, 2)));
		add("soul_companion", Map.of(ModItems.FILLED_SOUL_TRAP, 1, Items.BONE, 4), Rituals::companion);
		// Közös rituálék: csak több játékossal együtt (a résztvevők 8 blokkon belül állnak az asztal körül).
		ALL.add(new Ritual("binding_circle", new LinkedHashMap<>(Map.of(ModItems.BLESSED_CANDLE, 4, Items.ENDER_EYE, 1)), Rituals::bindingCircle, 2));
		ALL.add(new Ritual("soul_chorus", new LinkedHashMap<>(Map.of(Items.BONE, 3, Items.AMETHYST_SHARD, 3)), Rituals::soulChorus, 3));
	}

	private static void add(String id, Map<Item, Integer> inputs, BiConsumer<ServerLevel, BlockPos> result) {
		ALL.add(new Ritual(id, new LinkedHashMap<>(inputs), result, 1));
	}

	/** A szertartás résztvevői: az asztaltól 8 blokkon belül álló játékosok. */
	private static List<ServerPlayer> participants(ServerLevel level, BlockPos pos) {
		return level.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(8.0), p -> !p.isSpectator() && p.isAlive());
	}

	/** Kötő kör: minden résztvevőről lehúz a kísértésből. */
	private static void bindingCircle(ServerLevel level, BlockPos pos) {
		for (ServerPlayer p : participants(level, pos)) {
			HauntLog.change(p, HauntData.get(level.getServer()).player(p.getUUID()), -8.0F, "ritual");
			Achievements.award(p, "together");
			Compat.actionBar(p, Component.translatable("ritual.herobrine.binding_circle.done").withStyle(ChatFormatting.AQUA));
		}
		HauntData.get(level.getServer()).setDirty();
	}

	/** Lelkek kórusa: a lelkek mindenkinek hálásak, és mindenki kap egy lapot. */
	private static void soulChorus(ServerLevel level, BlockPos pos) {
		for (ServerPlayer p : participants(level, pos)) {
			PlayerHaunt h = HauntData.get(level.getServer()).player(p.getUUID());
			h.repSouls = Math.min(100, h.repSouls + 10);
			p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 20 * 15, 1));
			drop(level, pos, new ItemStack(ModItems.LOST_PAGE));
			Achievements.award(p, "together");
		}
		level.playSound(null, pos, ModSounds.CHILDREN, SoundSource.BLOCKS, 0.8F, 1.3F);
		HauntData.get(level.getServer()).setDirty();
	}

	/** A lélektárs szertartását a G4 lélektárs-része tölti ki; addig a lélek visszakerül a csapdába. */
	public static BiConsumer<ServerLevel, BlockPos> companionHook = (level, pos) -> drop(level, pos, new ItemStack(ModItems.FILLED_SOUL_TRAP));

	private static void companion(ServerLevel level, BlockPos pos) {
		companionHook.accept(level, pos);
	}

	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		BlockPos pos = hit.getBlockPos();
		if (!level.getBlockState(pos).is(ModBlocks.RITUAL_TABLE)) return InteractionResult.PASS;
		ItemStack held = player.getItemInHand(hand);
		if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown()) {
			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.sendSystemMessage(Component.translatable("ritual.herobrine.list").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD));
				for (Ritual ritual : ALL) {
					serverPlayer.sendSystemMessage(Component.literal(" • ").withStyle(ChatFormatting.DARK_GRAY)
							.append(Component.translatable("ritual.herobrine.recipe." + ritual.id()).withStyle(ChatFormatting.GRAY)));
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (!held.is(ModItems.SOUL_CRYSTAL)) return InteractionResult.PASS;
		if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer serverPlayer)) return InteractionResult.SUCCESS;
		List<ItemEntity> items = server.getEntitiesOfClass(ItemEntity.class, new AABB(pos.above()).inflate(0.2, 0.3, 0.2), ItemEntity::isAlive);
		int present = participants(server, pos).size();
		for (Ritual ritual : ALL) {
			if (!matches(ritual, items)) continue;
			if (present < ritual.players()) {
				Compat.actionBar(serverPlayer, Component.translatable("ritual.herobrine.need_players", ritual.players()).withStyle(ChatFormatting.GRAY));
				return InteractionResult.SUCCESS;
			}
			consume(ritual, items);
			if (!player.isCreative()) held.shrink(1);
			perform(server, pos, ritual, serverPlayer);
			return InteractionResult.SUCCESS;
		}
		Compat.actionBar(serverPlayer, Component.translatable("ritual.herobrine.nothing").withStyle(ChatFormatting.GRAY));
		return InteractionResult.SUCCESS;
	}

	private static boolean matches(Ritual ritual, List<ItemEntity> items) {
		for (Map.Entry<Item, Integer> e : ritual.inputs().entrySet()) {
			int have = 0;
			for (ItemEntity item : items) if (item.getItem().is(e.getKey())) have += item.getItem().getCount();
			if (have < e.getValue()) return false;
		}
		return true;
	}

	private static void consume(Ritual ritual, List<ItemEntity> items) {
		for (Map.Entry<Item, Integer> e : ritual.inputs().entrySet()) {
			int need = e.getValue();
			for (ItemEntity item : items) {
				if (need <= 0) break;
				if (!item.getItem().is(e.getKey())) continue;
				int take = Math.min(need, item.getItem().getCount());
				item.getItem().shrink(take);
				need -= take;
				if (item.getItem().isEmpty()) item.discard();
			}
		}
	}

	private static void perform(ServerLevel level, BlockPos pos, Ritual ritual, ServerPlayer player) {
		double x = pos.getX() + 0.5, y = pos.getY() + 1.0, z = pos.getZ() + 0.5;
		level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 0.6F);
		level.playSound(null, pos, ModSounds.WHISPER, SoundSource.BLOCKS, 0.8F, 0.8F);
		for (int i = 0; i < 40; i++) {
			double a = i * Math.PI * 2 / 40;
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(a) * 1.2, y, z + Math.sin(a) * 1.2, 1, 0, 0.05, 0, 0.01);
		}
		Scheduler.later(30, () -> {
			level.sendParticles(ParticleTypes.SOUL, x, y + 0.3, z, 30, 0.3, 0.5, 0.3, 0.05);
			level.sendParticles(ParticleTypes.END_ROD, x, y + 0.5, z, 20, 0.2, 0.6, 0.2, 0.08);
			level.playSound(null, pos, ModSounds.CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
			ritual.result().accept(level, pos);
			Achievements.award(player, "ritualist");
			// Közösen erősebb: minden más résztvevő is könnyebbül egy kicsit.
			for (ServerPlayer other : participants(level, pos)) {
				if (other != player) HauntLog.change(other, HauntData.get(level.getServer()).player(other.getUUID()), -1.0F, "ritual");
			}
		});
		Compat.actionBar(player, Component.translatable("ritual.herobrine." + ritual.id()).withStyle(ChatFormatting.AQUA));
	}

	public static void drop(ServerLevel level, BlockPos pos, ItemStack stack) {
		ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, stack);
		item.setDeltaMovement(0, 0.15, 0);
		level.addFreshEntity(item);
	}

	// ---------------- A szobrok ----------------

	/** Két másodpercenként: éjjel a közeli szobor feje néha a játékos felé fordul. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 40 != 0) return;
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (!(player.level() instanceof ServerLevel level) || player.isSpectator()) continue;
			boolean night = Compat.isDark(level);
			level.getPoiManager().getInRange(holder -> holder.is(ModBlocks.STATUE_POI), player.blockPosition(), 20,
					net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY).limit(6).forEach(poi -> {
				BlockPos pos = poi.getPos();
				BlockState state = level.getBlockState(pos);
				if (!state.is(ModBlocks.HEROBRINE_STATUE)) return;
				Direction toward = Compat.nearestDirection(player.getX() - pos.getX() - 0.5, 0, player.getZ() - pos.getZ() - 0.5);
				Direction current = state.getValue(HerobrineStatueBlock.HEAD);
				Direction facing = state.getValue(HerobrineStatueBlock.FACING);
				if (current != toward && level.getRandom().nextInt(night ? 6 : 30) == 0 && !Rituals.isLookedAt(player, pos)) {
					level.setBlock(pos, state.setValue(HerobrineStatueBlock.HEAD, toward), 3);
					level.playSound(null, pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.4F, 0.4F);
				} else if (current != facing && level.getRandom().nextInt(40) == 0 && !Rituals.isLookedAt(player, pos)) {
					level.setBlock(pos, state.setValue(HerobrineStatueBlock.HEAD, facing), 3);
				}
			});
		}
	}

	/** Csak akkor mozdul, ha éppen nem nézel oda. */
	static boolean isLookedAt(ServerPlayer player, BlockPos pos) {
		net.minecraft.world.phys.Vec3 to = net.minecraft.world.phys.Vec3.atCenterOf(pos).subtract(player.getEyePosition()).normalize();
		return player.getViewVector(1.0F).dot(to) > 0.75;
	}

	private Rituals() {
	}
}

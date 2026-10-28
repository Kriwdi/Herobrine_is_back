package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A nullit eszközök képességei (verziófüggetlen):
 * - csákány: 3x3-as bányászás (a nézési irányra merőleges síkban),
 * - balta: az egész fát kivágja (legfeljebb 30 rönk, csak ha levelek is vannak rajta, így házat nem bont),
 * - ásó: automatikusan kiolvasztja, amit kiás (homok -> üveg, agyag -> tégla...),
 * - kapa: jobb klikkel learatja az érett növényt és visszaülteti,
 * - kard: életlopás (a sebzés kb. ötöde),
 * - csákány és balta: a felvett tapasztalat javítja őket (mint a Mending) – lásd ExperienceOrbMixin.
 */
public final class NulliteTools {
	public static final int MAX_LOGS = 30;
	private static boolean busy;

	/** Blokk kiütése után (a 3x3 és a favágás). */
	public static void afterBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (busy || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel server)) return;
		ItemStack tool = player.getMainHandItem();
		busy = true;
		try {
			if (tool.is(ModItems.NULLITE_PICKAXE)) mine3x3(server, serverPlayer, pos, state);
			else if (tool.is(ModItems.NULLITE_AXE) && state.is(BlockTags.LOGS)) fellTree(server, serverPlayer, pos, state);
		} finally {
			busy = false;
		}
	}

	private static void mine3x3(ServerLevel level, ServerPlayer player, BlockPos center, BlockState centerState) {
		Vec3 look = player.getLookAngle();
		Direction.Axis axis = Math.abs(look.y) > 0.7 ? Direction.Axis.Y : Math.abs(look.x) > Math.abs(look.z) ? Direction.Axis.X : Direction.Axis.Z;
		float centerHardness = centerState.getDestroySpeed(level, center);
		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				if (a == 0 && b == 0) continue;
				BlockPos pos = switch (axis) {
					case X -> center.offset(0, a, b);
					case Y -> center.offset(a, 0, b);
					case Z -> center.offset(a, b, 0);
				};
				BlockState state = level.getBlockState(pos);
				if (state.isAir() || !level.getFluidState(pos).isEmpty()) continue;
				float hardness = state.getDestroySpeed(level, pos);
				if (hardness < 0 || hardness > centerHardness + 20F) continue;
				if (!player.getMainHandItem().isCorrectToolForDrops(state) && !state.is(BlockTags.MINEABLE_WITH_PICKAXE)) continue;
				player.gameMode.destroyBlock(pos);
			}
		}
	}

	private static void fellTree(ServerLevel level, ServerPlayer player, BlockPos start, BlockState startState) {
		Set<BlockPos> logs = new HashSet<>();
		ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		queue.add(start);
		boolean leaves = false;
		List<BlockPos> order = new ArrayList<>();
		while (!queue.isEmpty() && order.size() < MAX_LOGS - 1) {
			BlockPos pos = queue.poll();
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = 0; dy <= 1; dy++) {
					for (int dz = -1; dz <= 1; dz++) {
						BlockPos next = pos.offset(dx, dy, dz);
						if (next.equals(start) || logs.contains(next)) continue;
						BlockState state = level.getBlockState(next);
						if (state.is(BlockTags.LEAVES)) leaves = true;
						if (!state.is(BlockTags.LOGS) || order.size() >= MAX_LOGS - 1) continue;
						logs.add(next);
						order.add(next);
						queue.add(next);
					}
				}
			}
		}
		if (!leaves) return;
		for (BlockPos pos : order) player.gameMode.destroyBlock(pos);
	}

	/** Ásó: a kiásott blokk kiolvasztva esik le. Igazat ad, ha a vanilla törést mi helyettesítettük. */
	public static boolean beforeBreak(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if (!(level instanceof ServerLevel server) || !player.getMainHandItem().is(ModItems.NULLITE_SHOVEL) || player.isCreative()) return true;
		List<ItemStack> drops = Block.getDrops(state, server, pos, blockEntity, player, player.getMainHandItem());
		boolean changed = false;
		List<ItemStack> result = new ArrayList<>();
		for (ItemStack drop : drops) {
			ItemStack smelted = Compat.smelt(server, drop);
			if (!smelted.isEmpty()) {
				smelted.setCount(smelted.getCount() * drop.getCount());
				result.add(smelted);
				changed = true;
			} else {
				result.add(drop);
			}
		}
		if (!changed) return true;
		server.removeBlock(pos, false);
		for (ItemStack stack : result) Block.popResource(server, pos, stack);
		server.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.01);
		return false;
	}

	/** Kapa: az érett növényt learatja és visszaülteti. */
	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (!player.getItemInHand(hand).is(ModItems.NULLITE_HOE)) return InteractionResult.PASS;
		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		BlockState replant = null;
		if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) replant = crop.getStateForAge(0);
		else if (state.is(Blocks.NETHER_WART) && state.getValue(NetherWartBlock.AGE) >= 3) replant = state.setValue(NetherWartBlock.AGE, 0);
		if (replant == null) return InteractionResult.PASS;
		if (level instanceof ServerLevel server) {
			Block.dropResources(state, server, pos, null, player, player.getItemInHand(hand));
			server.setBlock(pos, replant, 3);
			server.playSound(null, pos, net.minecraft.sounds.SoundEvents.CROP_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	/** Kard: a sebzés kb. ötödét visszakapod életként. */
	public static void lifesteal(LivingEntity attacker) {
		float heal = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.2F;
		attacker.heal(heal);
		if (attacker.level() instanceof ServerLevel server) {
			server.sendParticles(net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR, attacker.getX(), attacker.getY() + 1.2, attacker.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
		}
	}

	/** A felvett XP-ből javuló eszközök (Mending helyett). Visszaadja a megmaradt XP-t. */
	public static int repairWithXp(Player player, int amount) {
		for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
			if (amount <= 0) break;
			if (!(stack.is(ModItems.NULLITE_PICKAXE) || stack.is(ModItems.NULLITE_AXE)) || !stack.isDamaged()) continue;
			int repair = Math.min(amount * 2, stack.getDamageValue());
			stack.setDamageValue(stack.getDamageValue() - repair);
			amount -= (repair + 1) / 2;
		}
		return Math.max(0, amount);
	}

	public static boolean isNullite(ItemStack stack) {
		return stack.is(ModItems.NULLITE_PICKAXE) || stack.is(ModItems.NULLITE_AXE) || stack.is(ModItems.NULLITE_SHOVEL)
				|| stack.is(ModItems.NULLITE_HOE) || stack.is(ModItems.NULLITE_SWORD);
	}

	private NulliteTools() {
	}
}

package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * Herobrine régi csákánya: a szívességek láncának jutalma. Kőzetben bányászva néha "megérzi" a közeli
 * érceket (rövid fénycsík). Ha elárulod, elátkozódik: bányászás közben néha elnehezül a kezed.
 */
public class OldPickaxeItem extends Item {
	public static final String CURSED = "hb_cursed";

	public OldPickaxeItem(Properties properties) {
		super(properties);
	}

	public static boolean isCursed(ItemStack stack) {
		return Compat.customInt(stack, CURSED) > 0;
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
		boolean result = super.mineBlock(stack, level, state, pos, miner);
		if (!(level instanceof ServerLevel server) || !(miner instanceof ServerPlayer player)) return result;
		if (isCursed(stack)) {
			if (level.getRandom().nextFloat() < 0.06F) {
				player.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 20 * 20, 1));
				Compat.actionBar(player, Component.translatable("item.herobrine.old_pickaxe.cursed_hit").withStyle(ChatFormatting.DARK_RED));
			}
			return result;
		}
		if (!state.is(BlockTags.BASE_STONE_OVERWORLD) || level.getRandom().nextFloat() > 0.04F) return result;
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-6, -6, -6), pos.offset(6, 6, 6))) {
			BlockState s = level.getBlockState(p);
			if (s.is(BlockTags.GOLD_ORES) || s.is(BlockTags.IRON_ORES) || s.is(BlockTags.COPPER_ORES)
					|| s.getBlock().getDescriptionId().contains("diamond_ore") || s.getBlock().getDescriptionId().contains("emerald_ore")) {
				double d = p.distSqr(pos);
				if (d < bestDist) {
					bestDist = d;
					best = p.immutable();
				}
			}
		}
		if (best != null) {
			Vec3 from = Vec3.atCenterOf(pos);
			Vec3 to = Vec3.atCenterOf(best);
			int steps = (int) Math.max(3, from.distanceTo(to) / 0.5);
			for (int i = 0; i <= steps; i++) {
				Vec3 p = from.lerp(to, i / (double) steps);
				Compat.particlesTo(server, player, ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.01, 0.01, 0.01, 0.0);
			}
		}
		return result;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display,
			Consumer<Component> tooltip, TooltipFlag flag) {
		if (isCursed(stack)) {
			tooltip.accept(Component.translatable("item.herobrine.old_pickaxe.cursed").withStyle(ChatFormatting.DARK_RED));
		} else {
			tooltip.accept(Component.translatable("item.herobrine.old_pickaxe.desc").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}
	}
}

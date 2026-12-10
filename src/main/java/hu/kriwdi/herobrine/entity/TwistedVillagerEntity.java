package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.Achievements;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Torz falusi: a torz falu fehér szemű lakója. Kereskedik, de minden alkuja rossz: az értéktelent drágán adja,
 * az értékest fillérekért veszi. Néha a kezedbe ad valamit, amit nem kértél.
 */
public class TwistedVillagerEntity extends WanderingTrader {
	public TwistedVillagerEntity(EntityType<? extends WanderingTrader> type, Level level) {
		super(type, level);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.removeAllGoals(goal -> goal instanceof net.minecraft.world.entity.ai.goal.UseItemGoal);
	}

	protected void fillOffers() {
		MerchantOffers offers = this.getOffers();
		offers.clear();
		offers.add(offer(new ItemCost(Items.EMERALD, 18), null, new ItemStack(Items.BREAD, 1), 4));
		offers.add(offer(new ItemCost(Items.DIAMOND, 2), null, new ItemStack(Items.EMERALD, 1), 4));
		offers.add(offer(new ItemCost(Items.EMERALD, 12), null, new ItemStack(Items.ROTTEN_FLESH, 3), 6));
		offers.add(offer(new ItemCost(Items.GOLD_INGOT, 6), null, new ItemStack(Items.STICK, 1), 6));
		offers.add(offer(new ItemCost(ModItems.SOUL_CRYSTAL, 3), null, new ItemStack(ModItems.WHITE_EYE), 1));
		offers.add(offer(new ItemCost(Items.EMERALD, 30), null, new ItemStack(ModItems.LOST_PAGE), 1));
	}

	private static MerchantOffer offer(ItemCost cost, ItemCost second, ItemStack result, int uses) {
		return new MerchantOffer(cost, Optional.ofNullable(second), result, 0, uses, 0, 0.2F);
	}

	@Override
	protected void updateTrades(ServerLevel level) {
		fillOffers();
	}

	@Override
	protected void rewardTradeXp(MerchantOffer offer) {
		Player customer = this.getTradingPlayer();
		if (customer instanceof ServerPlayer player) {
			Compat.actionBar(player, Component.translatable("entity.herobrine.twisted_villager.deal").withStyle(ChatFormatting.GRAY));
			Achievements.award(player, "twisted_bargain");
		}
	}

	/** Éjjel: nem kereskedik, csak némán bámul és követ. */
	private boolean nightMode() {
		return hu.kriwdi.herobrine.compat.Compat.isDark(this.level());
	}

	@Override
	public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
		if (nightMode()) {
			if (player instanceof ServerPlayer sp) {
				Compat.actionBar(sp, Component.translatable("entity.herobrine.twisted_villager.night").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
				hu.kriwdi.herobrine.haunt.WorldUtil.playTo(sp, hu.kriwdi.herobrine.ModSounds.WHISPER, 0.5F, 0.6F);
			}
			return net.minecraft.world.InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!nightMode() || this.tickCount % 10 != 0) return;
		Player near = level.getNearestPlayer(this, 24);
		if (near == null || near.isSpectator()) return;
		this.getLookControl().setLookAt(near, 90F, 90F);
		double d = this.distanceToSqr(near);
		// Lassan közelít, de soha nem ér oda; ha ránézel, megáll.
		boolean looked = near.getViewVector(1F).dot(this.getEyePosition().subtract(near.getEyePosition()).normalize()) > 0.9;
		if (looked || d < 25) this.getNavigation().stop();
		else if (d > 64) this.getNavigation().moveTo(near, 0.45);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}
}

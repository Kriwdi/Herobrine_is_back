package hu.kriwdi.herobrine.haunt;

import hu.kriwdi.herobrine.HerobrineMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Herobrine ládái: a kincs megéri, de aki elveszi, arra Herobrine megharagszik,
 * és egy ideig gyakrabban jelenik meg körülötte.
 */
public final class LootWatcher {

	public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || player.isSpectator()) {
			return InteractionResult.PASS;
		}
		BlockEntity be = level.getBlockEntity(hit.getBlockPos());
		if (!(be instanceof RandomizableContainer container)) {
			return InteractionResult.PASS;
		}
		ResourceKey<LootTable> table = container.getLootTable();
		boolean endChest = table != null && level.dimension() == Level.END;
		if (table == null || !endChest && !table.identifier().getNamespace().equals(HerobrineMod.MOD_ID)) {
			return InteractionResult.PASS;
		}
		onLooted(serverPlayer, (ServerLevel) level, table.identifier().getPath());
		return InteractionResult.PASS;
	}

	private static void onLooted(ServerPlayer player, ServerLevel level, String path) {
		Achievements.award(player, "grave_robber");
		// Az End Null birodalma, a Sötétségben pedig nincs mérő: ott Herobrine mérője nem változik.
		if (level.dimension() == Level.END) {
			NullMeter.onLooted(player, path);
			return;
		}
		if (hu.kriwdi.herobrine.darkness.Darkness.clean(level)) return;
		HauntData data = HauntData.get(level.getServer());
		PlayerHaunt haunt = data.player(player.getUUID());
		if (haunt.appeased) {
			Appeasement.offend(player, false);
			return;
		}
		boolean major = path.contains("nether") || path.contains("crypt") || path.contains("prison");
		// A koponya és a kastély kincse a legféltettebb: ezek jobban feldühítik.
		float amount = path.contains("skull") ? 10F : path.contains("castle") ? 8F : major ? 6F : 3F;
		HauntLog.change(player, haunt, amount, path.contains("crypt") ? "loot_crypt" : "loot");
		haunt.lootedTick = level.getServer().getTickCount();
		data.setDirty();
		WorldUtil.playBehind(player, hu.kriwdi.herobrine.ModSounds.BREATH, 2.0, 0.8F, 0.8F);
		player.sendOverlayMessage(Component.translatable("loot.herobrine.taken").withStyle(ChatFormatting.DARK_RED));
	}

	private LootWatcher() {
	}
}

package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.world.Arena;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Elfeledett térkép: a Nether tornyok ritka kincse. Herobrine szentélyéhez (a boss arénához) vezet.
 */
public class ForgottenMapItem extends Item {
	public ForgottenMapItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player instanceof ServerPlayer serverPlayer) {
			HauntData data = HauntData.get(serverPlayer.getServer());
			if (!data.hasArena) {
				if (level.dimension() != Level.NETHER) {
					player.displayClientMessage(Component.translatable("map.herobrine_visszateres.only_nether").withStyle(ChatFormatting.GRAY), true);
					return InteractionResultHolder.fail(stack);
				}
				Arena.chooseLocation(serverPlayer, data);
				level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.6F);
				player.sendSystemMessage(Component.translatable("map.herobrine_visszateres.revealed").withStyle(ChatFormatting.DARK_RED));
			}
			show(serverPlayer, data);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
		if (level.isClientSide || !selected || !(entity instanceof ServerPlayer player) || entity.tickCount % 20 != 0) return;
		HauntData data = HauntData.get(player.getServer());
		if (data.hasArena) {
			show(player, data);
		}
	}

	private static void show(ServerPlayer player, HauntData data) {
		if (!data.hasArena) return;
		if (player.level().dimension() != Level.NETHER) {
			player.displayClientMessage(Component.translatable("map.herobrine_visszateres.coords", data.arenaX, data.arenaZ)
					.withStyle(ChatFormatting.GRAY), true);
			return;
		}
		double dx = data.arenaX - player.getX();
		double dz = data.arenaZ - player.getZ();
		int distance = (int) Math.sqrt(dx * dx + dz * dz);
		player.displayClientMessage(Component.translatable("map.herobrine_visszateres.direction", distance,
				ShadowCompassItem.direction(dx, dz)).withStyle(ChatFormatting.DARK_RED), true);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.herobrine_visszateres.forgotten_map.desc").withStyle(ChatFormatting.GRAY));
	}
}

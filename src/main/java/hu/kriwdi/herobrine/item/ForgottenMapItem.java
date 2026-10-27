package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.HerobrineMod;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.world.Arena;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.List;

/**
 * Elfeledett térkép: a Nether tornyok ritka kincse. A Netherben kibontva igazi felfedező-térképpé válik
 * (mint a fosztogató- vagy kastélytérkép), amelynek a közepén Herobrine szentélye van, saját jelöléssel.
 */
public class ForgottenMapItem extends Item {
	/** A szentély jelölése a térképen (textures/map/decorations/herobrine_sanctum.png). */
	public static final Holder<MapDecorationType> SANCTUM_MARKER = Registry.registerForHolder(
			BuiltInRegistries.MAP_DECORATION_TYPE, HerobrineMod.id("herobrine_sanctum"),
			new MapDecorationType(HerobrineMod.id("herobrine_sanctum"), true, 0x8B0000, true, false));

	public ForgottenMapItem(Properties properties) {
		super(properties);
	}

	public static void init() {
		// a statikus mező regisztrálja a jelölést
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
		if (level.dimension() != Level.NETHER) {
			player.displayClientMessage(Component.translatable("map.herobrine_visszateres.only_nether").withStyle(ChatFormatting.GRAY), true);
			return InteractionResultHolder.fail(stack);
		}
		HauntData data = HauntData.get(serverPlayer.getServer());
		if (!data.hasArena) {
			Arena.chooseLocation(serverPlayer, data);
		}
		ItemStack map = createMap(serverLevel, data);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.6F);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0F, 0.7F);
		player.sendSystemMessage(Component.translatable("map.herobrine_visszateres.revealed").withStyle(ChatFormatting.DARK_RED));
		stack.shrink(1);
		if (stack.isEmpty()) {
			return InteractionResultHolder.success(map);
		}
		if (!player.getInventory().add(map)) {
			player.drop(map, false);
		}
		return InteractionResultHolder.success(stack);
	}

	/** Kitöltött Nether térkép, a szentélyre központosítva, mint a vanilla felfedező-térképek. */
	public static ItemStack createMap(ServerLevel level, HauntData data) {
		BlockPos target = new BlockPos(data.arenaX, data.arenaY, data.arenaZ);
		ItemStack map = MapItem.create(level, target.getX(), target.getZ(), (byte) 2, true, true);
		MapItem.renderBiomePreviewMap(level, map);
		MapItemSavedData.addTargetDecoration(map, target, "+", SANCTUM_MARKER);
		map.set(DataComponents.ITEM_NAME, Component.translatable("item.herobrine_visszateres.forgotten_map.filled"));
		map.set(DataComponents.MAP_COLOR, new MapItemColor(0x6B0F12));
		map.set(DataComponents.LORE, new ItemLore(List.of(
				Component.translatable("item.herobrine_visszateres.forgotten_map.lore").withStyle(ChatFormatting.DARK_RED))));
		return map;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("item.herobrine_visszateres.forgotten_map.desc").withStyle(ChatFormatting.GRAY));
	}
}

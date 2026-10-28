package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.ModItems;
import hu.kriwdi.herobrine.compat.Compat;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Lélekfény-lámpás: kézben tartva hordozható kis védőkör. Amíg ég, Herobrine nem jelenhet meg a közeledben.
 * Lélekkristály az üzemanyaga (jobb klikk: újratöltés). A Sötétségben is fényt ad.
 */
public class SoulLightLanternItem extends Item {
	public static final String FUEL = "Fuel";
	/** Egy lélekkristály ennyi másodpercig ég. */
	public static final int PER_CRYSTAL = 600;
	public static final int MAX = 1800;
	public static final int RADIUS = 12;

	public SoulLightLanternItem(Properties properties) {
		super(properties);
	}

	public static int fuel(ItemStack stack) {
		return stack.is(ModItems.SOUL_LIGHT_LANTERN) ? Compat.customInt(stack, FUEL) : 0;
	}

	/** A játékos kezében égő lámpás (vagy üres). */
	public static ItemStack litLantern(Player player) {
		if (fuel(player.getMainHandItem()) > 0) return player.getMainHandItem();
		if (fuel(player.getOffhandItem()) > 0) return player.getOffhandItem();
		return ItemStack.EMPTY;
	}

	/** Védi-e egy égő lámpás ezt a helyet. */
	public static boolean protects(ServerLevel level, BlockPos pos) {
		for (ServerPlayer player : level.players()) {
			if (player.blockPosition().distSqr(pos) <= RADIUS * RADIUS && !litLantern(player).isEmpty()) return true;
		}
		return false;
	}

	/** Másodpercenként: fogy az üzemanyag, és lélekláng lobog a lámpás körül. */
	public static void tick(MinecraftServer server) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			ItemStack lantern = litLantern(player);
			if (lantern.isEmpty() || player.isSpectator()) continue;
			int left = fuel(lantern) - 1;
			Compat.setCustomInt(lantern, FUEL, Math.max(0, left));
			ServerLevel level = (ServerLevel) player.level();
			level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 1.0, player.getZ(), 2, 0.4, 0.3, 0.4, 0.0);
			if (left == 60) {
				Compat.actionBar(player, Component.translatable("item.herobrine.soul_light_lantern.low").withStyle(ChatFormatting.GOLD));
			} else if (left <= 0) {
				Compat.actionBar(player, Component.translatable("item.herobrine.soul_light_lantern.out").withStyle(ChatFormatting.GRAY));
				level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.6F, 0.8F);
			}
		}
	}

	/** Újratöltés egy lélekkristállyal a hátizsákból. */
	protected static boolean refuel(Level level, Player player, ItemStack stack) {
		int fuel = fuel(stack);
		if (fuel > MAX - PER_CRYSTAL / 2) return false;
		int slot = -1;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(ModItems.SOUL_CRYSTAL)) {
				slot = i;
				break;
			}
		}
		if (slot < 0 && !player.isCreative()) {
			if (player instanceof ServerPlayer sp) Compat.actionBar(sp, Component.translatable("item.herobrine.soul_light_lantern.needs_crystal").withStyle(ChatFormatting.GRAY));
			return false;
		}
		if (!level.isClientSide()) {
			if (!player.isCreative()) player.getInventory().getItem(slot).shrink(1);
			Compat.setCustomInt(stack, FUEL, Math.min(MAX, fuel + PER_CRYSTAL));
			level.playSound(null, player.blockPosition(), hu.kriwdi.herobrine.ModSounds.CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
		}
		return true;
	}

	@Override
	public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		return refuel(level, player, stack) ? net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide()) : net.minecraft.world.InteractionResultHolder.pass(stack);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F * Mth.clamp(fuel(stack) / (float) MAX, 0F, 1F));
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0x5EE6F0;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Component> tooltip, TooltipFlag flag) {
		int fuel = fuel(stack);
		tooltip.add(Component.translatable("item.herobrine.soul_light_lantern.desc").withStyle(ChatFormatting.AQUA));
		tooltip.add(Component.translatable("item.herobrine.soul_light_lantern.fuel", fuel / 60, fuel % 60).withStyle(fuel > 0 ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
	}
}

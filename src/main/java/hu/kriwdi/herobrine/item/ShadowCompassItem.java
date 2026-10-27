package hu.kriwdi.herobrine.item;

import hu.kriwdi.herobrine.ModSounds;
import hu.kriwdi.herobrine.entity.HerobrineEntity;
import hu.kriwdi.herobrine.haunt.HauntData;
import hu.kriwdi.herobrine.haunt.HauntDirector;
import hu.kriwdi.herobrine.haunt.Phase;
import hu.kriwdi.herobrine.haunt.WorldUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Árnyék-iránytű: kézben tartva megmutatja, merre van Herobrine, és "dobog", ha közel jár.
 */
public class ShadowCompassItem extends Item {
	public static Component direction(double dx, double dz) {
		float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
		int index = Math.floorMod(Math.round(yaw / 45.0F), 8);
		return Component.translatable("compass.herobrine_visszateres.dir." + DIRECTIONS[index]);
	}

	private static final String[] DIRECTIONS = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};

	public ShadowCompassItem(Properties properties) {
		super(properties);
	}

	@Override
	public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
		if (!(entity instanceof ServerPlayer player) || entity.tickCount % 20 != 0) {
			return;
		}
		if (slot != net.minecraft.world.entity.EquipmentSlot.MAINHAND && slot != net.minecraft.world.entity.EquipmentSlot.OFFHAND) {
			return;
		}
		Entity active = HauntDirector.getActive(player.level().getServer());
		if (active instanceof HerobrineEntity herobrine && herobrine.level() == level) {
			double dx = herobrine.getX() - player.getX();
			double dz = herobrine.getZ() - player.getZ();
			int distance = (int) Math.sqrt(dx * dx + dz * dz);
			float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
			int index = Math.floorMod(Math.round(yaw / 45.0F), 8);
			player.sendOverlayMessage(Component.translatable("compass.herobrine_visszateres.found",
					distance, Component.translatable("compass.herobrine_visszateres.dir." + DIRECTIONS[index]))
					.withStyle(ChatFormatting.DARK_RED));
			if (distance < 20) {
				WorldUtil.playTo(player, ModSounds.HEARTBEAT, 0.5F, 1.2F);
			}
		} else {
			Phase phase = HauntData.get(player.level().getServer()).player(player.getUUID()).phase();
			String key = phase.atLeast(Phase.MISCHIEF) ? "compass.herobrine_visszateres.watching" : "compass.herobrine_visszateres.quiet";
			player.sendOverlayMessage(Component.translatable(key).withStyle(ChatFormatting.GRAY));
		}
	}
}

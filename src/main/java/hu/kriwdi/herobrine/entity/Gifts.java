package hu.kriwdi.herobrine.entity;

import hu.kriwdi.herobrine.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A barátságos Herobrine ajándékai.
 */
public final class Gifts {
	public static ItemStack random(RandomSource random) {
		return switch (random.nextInt(12)) {
			case 0 -> new ItemStack(Items.DIAMOND, 1 + random.nextInt(2));
			case 1 -> new ItemStack(Items.GOLDEN_APPLE);
			case 2 -> new ItemStack(Items.ENDER_PEARL, 2);
			case 3 -> new ItemStack(ModItems.HOLY_WATER, 2);
			case 4 -> new ItemStack(ModItems.WARD_TORCH, 4);
			case 5 -> new ItemStack(Items.EMERALD, 2 + random.nextInt(3));
			case 6 -> new ItemStack(Items.EXPERIENCE_BOTTLE, 3 + random.nextInt(4));
			case 7 -> new ItemStack(Items.IRON_INGOT, 4 + random.nextInt(5));
			case 8 -> new ItemStack(Items.REDSTONE_TORCH, 4);
			case 9 -> new ItemStack(Items.COOKED_BEEF, 6);
			case 10 -> new ItemStack(Items.NAME_TAG);
			default -> new ItemStack(Items.GOLD_INGOT, 3 + random.nextInt(4));
		};
	}

	private Gifts() {
	}
}

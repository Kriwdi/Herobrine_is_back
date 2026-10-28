package hu.kriwdi.herobrine.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Nullit kard: életlopás. */
public class NulliteSwordItem extends Item {
	public NulliteSwordItem(Properties properties) {
		super(properties);
	}

	@Override
	public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		NulliteTools.lifesteal(attacker);
		super.hurtEnemy(stack, target, attacker);
	}
}

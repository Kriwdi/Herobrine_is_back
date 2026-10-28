package hu.kriwdi.herobrine.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

/** Nullit kard: életlopás. */
public class NulliteSwordItem extends SwordItem {
	public NulliteSwordItem(Tier tier, Properties properties) {
		super(tier, properties);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		NulliteTools.lifesteal(attacker);
		return super.hurtEnemy(stack, target, attacker);
	}
}

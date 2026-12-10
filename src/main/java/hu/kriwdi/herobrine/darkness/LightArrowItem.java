package hu.kriwdi.herobrine.darkness;

import hu.kriwdi.herobrine.compat.Compat;
import hu.kriwdi.herobrine.haunt.Scheduler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Fénykristály-nyíl: ahol megáll, egy percig erős fény marad (a Sötétségben is). */
public class LightArrowItem extends ArrowItem {
	static {
		hu.kriwdi.herobrine.WorldState.onReset(LightArrowItem::reset);
	}

	public static void reset() {
		LAST.clear();
	}

	public static final String TAG = "herobrine_light_arrow";
	private static final Map<UUID, Vec3> LAST = new HashMap<>();

	public LightArrowItem(Properties properties) {
		super(properties);
	}

	@Override
	public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity owner, ItemStack weapon) {
		AbstractArrow arrow = super.createArrow(level, ammo, owner, weapon);
		arrow.addTag(TAG);
		return arrow;
	}

	/** 5 tickenként: a megállt fénynyilak fényt hagynak. */
	public static void tick(MinecraftServer server) {
		if (server.getTickCount() % 5 != 0) return;
		for (ServerLevel level : server.getAllLevels()) {
			for (AbstractArrow arrow : level.getEntities(EntityTypeTest.forClass(AbstractArrow.class), a -> Compat.tags(a).contains(TAG))) {
				Vec3 last = LAST.put(arrow.getUUID(), arrow.position());
				if (last == null || last.distanceToSqr(arrow.position()) > 1.0E-4) continue;
				arrow.removeTag(TAG);
				LAST.remove(arrow.getUUID());
				BlockPos at = arrow.blockPosition();
				if (!level.getBlockState(at).isAir()) continue;
				level.setBlock(at, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14), 3);
				level.sendParticles(ParticleTypes.END_ROD, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.02);
				Scheduler.later(20 * 60, () -> {
					if (level.getBlockState(at).is(Blocks.LIGHT)) level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
				});
			}
		}
		if (LAST.size() > 512) LAST.clear();
	}
}
